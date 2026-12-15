package com.otel.yonetim.service;

import com.otel.yonetim.dto.KonaklamaHizmetiRequest;
import com.otel.yonetim.entity.KonaklamaHizmeti;
import com.otel.yonetim.repository.EkHizmetRepository;
import com.otel.yonetim.repository.KonaklamaHizmetiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class KonaklamaHizmetiService {

    private final KonaklamaHizmetiRepository hizmetRepository;
    private final EkHizmetRepository ekHizmetRepository;

    public KonaklamaHizmetiService(
            KonaklamaHizmetiRepository hizmetRepository,
            EkHizmetRepository ekHizmetRepository) {

        this.hizmetRepository = hizmetRepository;
        this.ekHizmetRepository = ekHizmetRepository;
    }

    @Transactional
    public KonaklamaHizmeti hizmetEkle(
            Integer konaklamaId,
            KonaklamaHizmetiRequest request) {

        Boolean aktif = hizmetRepository
                .konaklamaAktifMi(konaklamaId)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Konaklama bulunamadı."
                        ));

        if (!aktif) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Çıkış yapılmış konaklamaya hizmet eklenemez."
            );
        }

        if (!ekHizmetRepository.existsById(request.hizmetId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Ek hizmet bulunamadı."
            );
        }

        KonaklamaHizmeti hizmet = new KonaklamaHizmeti();

        hizmet.setKonaklamaId(konaklamaId);
        hizmet.setHizmetId(request.hizmetId());
        hizmet.setAdet(request.adet());
        hizmet.setTarih(LocalDate.now());

        return hizmetRepository.saveAndFlush(hizmet);
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> hizmetleriListele(
            Integer konaklamaId) {

        return hizmetRepository.hizmetleriGetir(konaklamaId);
    }
}