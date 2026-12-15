package com.otel.yonetim.service;

import com.otel.yonetim.dto.OdaTipiRequest;
import com.otel.yonetim.entity.OdaTipi;
import com.otel.yonetim.repository.OdaTipiRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class OdaTipiService {

    private final OdaTipiRepository odaTipiRepository;

    public OdaTipiService(OdaTipiRepository odaTipiRepository) {
        this.odaTipiRepository = odaTipiRepository;
    }

    @Transactional(readOnly = true)
    public List<OdaTipi> tumOdaTipleri() {
        return odaTipiRepository.findAll();
    }

    @Transactional(readOnly = true)
    public OdaTipi odaTipiGetir(Integer id) {

        return odaTipiRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Oda tipi bulunamadı."
                        ));
    }

    @Transactional
    public OdaTipi odaTipiEkle(OdaTipiRequest request) {

        String tipAdi = request.tipAdi().trim();

        if (odaTipiRepository.existsByTipAdiIgnoreCase(tipAdi)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu oda tipi zaten kayıtlı."
            );
        }

        OdaTipi odaTipi = new OdaTipi();

        odaTipi.setTipAdi(tipAdi);
        odaTipi.setKapasite(request.kapasite());
        odaTipi.setAciklama(request.aciklama());
        odaTipi.setTemelFiyat(request.temelFiyat());

        return odaTipiRepository.saveAndFlush(odaTipi);
    }

    @Transactional
    public OdaTipi odaTipiGuncelle(
            Integer id, OdaTipiRequest request) {

        OdaTipi odaTipi = odaTipiGetir(id);

        String tipAdi = request.tipAdi().trim();

        if (!odaTipi.getTipAdi().equalsIgnoreCase(tipAdi)
                && odaTipiRepository.existsByTipAdiIgnoreCase(tipAdi)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu oda tipi adı zaten kullanılıyor."
            );
        }

        odaTipi.setTipAdi(tipAdi);
        odaTipi.setKapasite(request.kapasite());
        odaTipi.setAciklama(request.aciklama());
        odaTipi.setTemelFiyat(request.temelFiyat());

        return odaTipiRepository.saveAndFlush(odaTipi);
    }

    @Transactional
    public void odaTipiSil(Integer id) {

        OdaTipi odaTipi = odaTipiGetir(id);

        odaTipiRepository.delete(odaTipi);
        odaTipiRepository.flush();
    }
}