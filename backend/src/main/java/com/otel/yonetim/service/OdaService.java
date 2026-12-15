package com.otel.yonetim.service;

import com.otel.yonetim.dto.OdaRequest;
import com.otel.yonetim.entity.Oda;
import com.otel.yonetim.repository.OdaRepository;
import com.otel.yonetim.repository.OdaTipiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OdaService {

    private final OdaRepository odaRepository;
    private final OdaTipiRepository odaTipiRepository;

    public OdaService(
            OdaRepository odaRepository,
            OdaTipiRepository odaTipiRepository) {

        this.odaRepository = odaRepository;
        this.odaTipiRepository = odaTipiRepository;
    }

    @Transactional(readOnly = true)
    public Oda odaGetir(Integer id) {

        return odaRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Oda bulunamadı."
                        ));
    }

    @Transactional
    public Oda odaEkle(OdaRequest request) {

        String odaNo = request.odaNo().trim();

        if (odaRepository.existsByOdaNo(odaNo)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu oda numarası zaten kullanılıyor."
            );
        }

        if (!odaTipiRepository.existsById(request.tipId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oda tipi bulunamadı."
            );
        }

        Oda oda = new Oda();

        oda.setOdaNo(odaNo);
        oda.setKat(request.kat());
        oda.setTipId(request.tipId());
        oda.setDurum("bos");

        return odaRepository.saveAndFlush(oda);
    }

    @Transactional
    public Oda odaGuncelle(
            Integer id, OdaRequest request) {

        Oda oda = odaGetir(id);

        String odaNo = request.odaNo().trim();

        if ("dolu".equals(oda.getDurum())
                || odaRepository.aktifRezervasyonVarMi(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Aktif rezervasyonu veya konaklaması olan oda güncellenemez."
            );
        }

        if (odaRepository.existsByOdaNoAndOdaIdNot(
                odaNo, id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu oda numarası zaten kullanılıyor."
            );
        }

        if (!odaTipiRepository.existsById(request.tipId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oda tipi bulunamadı."
            );
        }

        oda.setOdaNo(odaNo);
        oda.setKat(request.kat());
        oda.setTipId(request.tipId());

        return odaRepository.saveAndFlush(oda);
    }

    @Transactional
    public void odaSil(Integer id) {

        Oda oda = odaGetir(id);

        if ("dolu".equals(oda.getDurum())
                || odaRepository.aktifRezervasyonVarMi(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Aktif rezervasyonu veya konaklaması olan oda silinemez."
            );
        }

        odaRepository.delete(oda);
        odaRepository.flush();
    }
}