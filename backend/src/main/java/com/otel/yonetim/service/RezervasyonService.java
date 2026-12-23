package com.otel.yonetim.service;

import com.otel.yonetim.entity.Rezervasyon;
import jakarta.persistence.EntityManager;
import com.otel.yonetim.repository.OdaRepository;
import com.otel.yonetim.repository.OtelProsedurRepository;
import com.otel.yonetim.repository.RezervasyonRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.otel.yonetim.entity.Kullanici;
import com.otel.yonetim.repository.KullaniciRepository;
import org.springframework.security.access.AccessDeniedException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.otel.yonetim.dto.RezervasyonRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.otel.yonetim.entity.Oda;
import java.util.Set;
import java.util.HashSet;

@Service
public class RezervasyonService {

    private final RezervasyonRepository rezervasyonRepository;
    private final OdaRepository odaRepository;
    private final OtelProsedurRepository prosedurRepository;
    private final KullaniciRepository kullaniciRepository;
    private final EntityManager entityManager;

    public RezervasyonService(
            RezervasyonRepository rezervasyonRepository,
            OdaRepository odaRepository,
            OtelProsedurRepository prosedurRepository,
            KullaniciRepository kullaniciRepository,
            EntityManager entityManager) {

        this.rezervasyonRepository = rezervasyonRepository;
        this.odaRepository = odaRepository;
        this.prosedurRepository = prosedurRepository;
        this.kullaniciRepository = kullaniciRepository;
        this.entityManager = entityManager;
    }

    public List<Rezervasyon> tumRezervasyonlar() {
        return rezervasyonRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Rezervasyon> kendiRezervasyonlarim(String eposta) {

        Kullanici kullanici = kullaniciRepository
                .findByEposta(eposta)
                .orElseThrow(() ->
                        new AccessDeniedException("Kullanici bulunamadi."));

        if (!"misafir".equals(kullanici.getRol())
                || kullanici.getMisafirId() == null) {

            throw new AccessDeniedException(
                    "Bu islem yalnizca misafirler icindir."
            );
        }

        List<Rezervasyon> rezervasyonlar = rezervasyonRepository
                .findByMisafirId(kullanici.getMisafirId());

        // Konaklamasi baslamis rezervasyonlar
        Set<Integer> konaklamaBaslayanlar = new HashSet<>(
                rezervasyonRepository
                        .konaklamaBaslayanRezervasyonlar(
                                kullanici.getMisafirId()
                        )
        );

        // Her rezervasyona konaklama bilgisini ekle
        for (Rezervasyon rezervasyon : rezervasyonlar) {
            rezervasyon.setKonaklamaBasladi(
                    konaklamaBaslayanlar.contains(
                            rezervasyon.getRezervasyonId()
                    )
            );
        }

        return rezervasyonlar;
    }

    @Transactional
    public Rezervasyon rezervasyonOlustur(
            RezervasyonRequest request, String eposta) {

        Kullanici kullanici = kullaniciRepository
                .findByEposta(eposta)
                .orElseThrow(() ->
                        new AccessDeniedException("Kullanici bulunamadi."));

        Integer misafirId;

        if ("misafir".equals(kullanici.getRol())) {

            misafirId = kullanici.getMisafirId();

            if (misafirId == null) {
                throw new AccessDeniedException(
                        "Misafir bilgisi bulunamadı."
                );
            }

        } else if ("resepsiyon".equals(kullanici.getRol())
                || "yonetici".equals(kullanici.getRol())) {

            misafirId = request.misafirId();

            if (misafirId == null) {
                throw new IllegalArgumentException(
                        "Misafir ID zorunludur."
                );
            }

        } else {
            throw new AccessDeniedException("Yetkisiz işlem.");
        }

        if (!request.cikisTarihi().isAfter(request.girisTarihi())) {
            throw new IllegalArgumentException(
                    "Çıkış tarihi giriş tarihinden sonra olmalıdır."
            );
        }

        Oda oda = odaRepository.findById(request.odaId())
                .orElseThrow(() ->
                        new IllegalArgumentException("Oda bulunamadı."));

        if ("bakimda".equals(oda.getDurum())) {
            throw new IllegalArgumentException(
                    "Bakımdaki oda için rezervasyon yapılamaz."
            );
        }

        Integer kapasite = odaRepository
                .odaKapasitesiGetir(request.odaId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Oda kapasitesi bulunamadı."
                        ));

        if (request.kisiSayisi() > kapasite) {
            throw new IllegalArgumentException(
                    "Bu odanın maksimum kapasitesi "
                    + kapasite + " kişidir."
            );
        }
        Rezervasyon rezervasyon = new Rezervasyon();

        rezervasyon.setMisafirId(misafirId);
        rezervasyon.setOdaId(request.odaId());
        rezervasyon.setGirisTarihi(request.girisTarihi());
        rezervasyon.setCikisTarihi(request.cikisTarihi());
        rezervasyon.setKisiSayisi(request.kisiSayisi());
        rezervasyon.setDurum("beklemede");

        Rezervasyon kaydedilen =
                rezervasyonRepository.saveAndFlush(rezervasyon);

        entityManager.refresh(kaydedilen);

        return kaydedilen;
    }

    public List<Map<String, Object>> musaitOdalariBul(
            LocalDate giris, LocalDate cikis, Integer tipId) {

        if (!cikis.isAfter(giris)) {
            throw new IllegalArgumentException(
                    "Çıkış tarihi giriş tarihinden sonra olmalıdır."
            );
        }

        return prosedurRepository.musaitOdalariListele(
                giris, cikis, tipId
        );
    }


    public Map<String, Object> konaklamaTutarGetir(Integer konaklamaId) {
        return prosedurRepository.konaklamaToplamTutar(konaklamaId);
    }

    public Map<String, Object> aylikRaporGetir(int yil, int ay) {
        return prosedurRepository.aylikDolulukGelirRaporu(yil, ay);
    }

    public List<Map<String, Object>> bugunGirisCikis() {
        return prosedurRepository.bugunGirisCikisListesi();
    }

    public List<Map<String, Object>> odaDurumTemizlik() {
        return prosedurRepository.odaDurumTemizlikListesi();
    }

    @Transactional
    public void checkoutYap(
            Integer konaklamaId, String odemeTuru) {

        if (!"nakit".equals(odemeTuru)
                && !"kart".equals(odemeTuru)) {

            throw new IllegalArgumentException(
                    "Ödeme türü nakit veya kart olmalıdır."
            );
        }

        prosedurRepository.checkoutIslemiYap(
                konaklamaId, odemeTuru
        );
    }

    @Transactional
    public void checkinYap(
            Integer rezervasyonId, String eposta) {

        Kullanici kullanici = kullaniciRepository
                .findByEposta(eposta)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Kullanıcı bulunamadı."
                        ));

        if (!"resepsiyon".equals(kullanici.getRol())
                && !"yonetici".equals(kullanici.getRol())) {

            throw new AccessDeniedException(
                    "Check-in yetkiniz bulunmamaktadır."
            );
        }

        Integer personelId = kullanici.getPersonelId();

        if (personelId == null) {
            throw new IllegalArgumentException(
                    "Personel bilgisi bulunamadı."
            );
        }

        Rezervasyon rezervasyon = rezervasyonRepository
                .kilitleyerekBul(rezervasyonId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rezervasyon bulunamadı."
                        ));

        if (!"onayli".equals(rezervasyon.getDurum())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Yalnızca onaylı rezervasyonlara check-in yapılabilir."
            );
        }

        LocalDate bugun = LocalDate.now();

        if (bugun.isBefore(rezervasyon.getGirisTarihi())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rezervasyonun giriş tarihi henüz gelmedi."
            );
        }

        if (!bugun.isBefore(rezervasyon.getCikisTarihi())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rezervasyonun süresi dolmuş."
            );
        }

        if (rezervasyonRepository
                .konaklamaVarMi(rezervasyonId)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu rezervasyona daha önce check-in yapılmış."
            );
        }

        Oda oda = odaRepository
                .kilitleyerekBul(rezervasyon.getOdaId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Oda bulunamadı."
                        ));

        if (!"bos".equals(oda.getDurum())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Oda check-in için uygun değil. Durum: "
                            + oda.getDurum()
            );
        }

        prosedurRepository.checkinIslemiYap(
                rezervasyonId,
                personelId
        );
    }
    public List<?> tumOdalar() {
        return odaRepository.findAll();
    }

    @Transactional
    public Rezervasyon rezervasyonIptal(
            Integer rezervasyonId, String eposta) {

        Kullanici kullanici = kullaniciRepository
                .findByEposta(eposta)
                .orElseThrow(() ->
                        new AccessDeniedException("Kullanıcı bulunamadı."));

        Rezervasyon rezervasyon = rezervasyonRepository
                .kilitleyerekBul(rezervasyonId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rezervasyon bulunamadı."
                        ));

        if ("misafir".equals(kullanici.getRol())) {

            if (!rezervasyon.getMisafirId()
                    .equals(kullanici.getMisafirId())) {

                throw new AccessDeniedException(
                        "Bu rezervasyonu iptal etme yetkiniz yok."
                );
            }

        } else if (!"resepsiyon".equals(kullanici.getRol())
                && !"yonetici".equals(kullanici.getRol())) {

            throw new AccessDeniedException("Yetkisiz işlem.");
        }

        if ("iptal".equals(rezervasyon.getDurum())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Rezervasyon zaten iptal edilmiş."
            );
        }

        if ("tamamlandi".equals(rezervasyon.getDurum())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Tamamlanmış rezervasyon iptal edilemez."
            );
        }

        if (rezervasyonRepository.konaklamaVarMi(rezervasyonId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Konaklaması başlamış rezervasyon iptal edilemez."
            );
        }

        rezervasyon.setDurum("iptal");

        return rezervasyonRepository.saveAndFlush(rezervasyon);
    }
    @Transactional
    public Rezervasyon rezervasyonOnayla(
            Integer rezervasyonId, String eposta) {

        Kullanici kullanici = kullaniciRepository
                .findByEposta(eposta)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Kullanıcı bulunamadı."
                        ));

        if (!"resepsiyon".equals(kullanici.getRol())
                && !"yonetici".equals(kullanici.getRol())) {

            throw new AccessDeniedException(
                    "Rezervasyon onaylama yetkiniz yok."
            );
        }

        Rezervasyon rezervasyon = rezervasyonRepository
                .kilitleyerekBul(rezervasyonId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Rezervasyon bulunamadı."
                        ));

        if (!"beklemede".equals(rezervasyon.getDurum())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Yalnızca bekleyen rezervasyonlar onaylanabilir."
            );
        }

        if (rezervasyon.getCikisTarihi()
                .isBefore(LocalDate.now())
                || rezervasyon.getCikisTarihi()
                .isEqual(LocalDate.now())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Süresi geçmiş rezervasyon onaylanamaz."
            );
        }

        rezervasyon.setDurum("onayli");

        return rezervasyonRepository.saveAndFlush(rezervasyon);
    }
}

