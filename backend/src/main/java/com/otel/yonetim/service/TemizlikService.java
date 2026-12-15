package com.otel.yonetim.service;

import com.otel.yonetim.dto.TemizlikRequest;
import com.otel.yonetim.entity.TemizlikKaydi;
import com.otel.yonetim.entity.Oda;
import com.otel.yonetim.entity.Personel;
import com.otel.yonetim.repository.TemizlikKaydiRepository;
import com.otel.yonetim.repository.PersonelRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@Service
public class TemizlikService {

    private final TemizlikKaydiRepository temizlikRepository;
    private final PersonelRepository personelRepository;
    private final EntityManager entityManager;

    public TemizlikService(
            TemizlikKaydiRepository temizlikRepository,
            PersonelRepository personelRepository,
            EntityManager entityManager) {

        this.temizlikRepository = temizlikRepository;
        this.personelRepository = personelRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<TemizlikKaydi> tumKayitlar() {
        return temizlikRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<TemizlikKaydi> bekleyenTemizlikler() {
        return temizlikRepository.findByDurum("bekliyor");
    }

    @Transactional(readOnly = true)
    public List<TemizlikKaydi> odaTemizlikGecmisi(
            Integer odaId) {

        return temizlikRepository.findByOdaId(odaId);
    }

    @Transactional
    public TemizlikKaydi temizlikAta(TemizlikRequest request) {

        Oda oda = entityManager.find(
                Oda.class,
                request.odaId(),
                LockModeType.PESSIMISTIC_WRITE
        );

        if (oda == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oda bulunamadı."
            );
        }

        if ("dolu".equals(oda.getDurum())
                || "bakimda".equals(oda.getDurum())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Dolu veya bakımdaki odaya temizlik atanamaz."
            );
        }

        Personel personel = personelRepository
                .findById(request.personelId())
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Personel bulunamadı."
                        ));

        if (!"kat_gorevlisi".equals(personel.getGorev())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Temizlik yalnızca kat görevlisine atanabilir."
            );
        }

        if (temizlikRepository.existsByOdaIdAndDurum(
                request.odaId(), "bekliyor")) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu odanın bekleyen temizlik kaydı var."
            );
        }

        TemizlikKaydi kayit = new TemizlikKaydi();

        kayit.setOdaId(request.odaId());
        kayit.setPersonelId(request.personelId());
        kayit.setTarih(LocalDate.now());
        kayit.setDurum("bekliyor");

        oda.setDurum("temizlikte");

        return temizlikRepository.saveAndFlush(kayit);
    }

    @Transactional
    public TemizlikKaydi temizlikTamamla(Integer id) {

        TemizlikKaydi kayit = entityManager.find(
                TemizlikKaydi.class,
                id,
                LockModeType.PESSIMISTIC_WRITE
        );

        if (kayit == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Temizlik kaydı bulunamadı."
            );
        }

        if ("tamamlandi".equals(kayit.getDurum())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Temizlik zaten tamamlanmış."
            );
        }

        Oda oda = entityManager.find(
                Oda.class,
                kayit.getOdaId(),
                LockModeType.PESSIMISTIC_WRITE
        );

        if (oda == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oda bulunamadı."
            );
        }

        if (!"temizlikte".equals(oda.getDurum())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Oda temizlik durumunda değil."
            );
        }

        kayit.setDurum("tamamlandi");
        kayit.setTarih(LocalDate.now());

        oda.setDurum("bos");

        return temizlikRepository.saveAndFlush(kayit);
    }
}