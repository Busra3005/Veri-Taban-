package com.otel.yonetim.service;

import com.otel.yonetim.dto.EkHizmetRequest;
import com.otel.yonetim.entity.EkHizmet;
import com.otel.yonetim.repository.EkHizmetRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EkHizmetService {

    private final EkHizmetRepository ekHizmetRepository;

    public EkHizmetService(
            EkHizmetRepository ekHizmetRepository) {

        this.ekHizmetRepository = ekHizmetRepository;
    }

    @Transactional(readOnly = true)
    public List<EkHizmet> tumHizmetler() {
        return ekHizmetRepository.findAll();
    }

    @Transactional(readOnly = true)
    public EkHizmet hizmetGetir(Integer id) {

        return ekHizmetRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Hizmet bulunamadı."
                        ));
    }

    @Transactional
    public EkHizmet hizmetEkle(EkHizmetRequest request) {

        String hizmetAdi = request.hizmetAdi().trim();

        if (ekHizmetRepository
                .existsByHizmetAdiIgnoreCase(hizmetAdi)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu hizmet zaten kayıtlı."
            );
        }

        EkHizmet hizmet = new EkHizmet();

        hizmet.setHizmetAdi(hizmetAdi);
        hizmet.setBirimFiyat(request.birimFiyat());

        return ekHizmetRepository.saveAndFlush(hizmet);
    }

    @Transactional
    public EkHizmet hizmetGuncelle(
            Integer id, EkHizmetRequest request) {

        EkHizmet hizmet = hizmetGetir(id);

        String hizmetAdi = request.hizmetAdi().trim();

        if (!hizmet.getHizmetAdi().equalsIgnoreCase(hizmetAdi)
                && ekHizmetRepository
                .existsByHizmetAdiIgnoreCase(hizmetAdi)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu hizmet adı zaten kullanılıyor."
            );
        }

        hizmet.setHizmetAdi(hizmetAdi);
        hizmet.setBirimFiyat(request.birimFiyat());

        return ekHizmetRepository.saveAndFlush(hizmet);
    }

    @Transactional
    public void hizmetSil(Integer id) {

        EkHizmet hizmet = hizmetGetir(id);

        ekHizmetRepository.delete(hizmet);
        ekHizmetRepository.flush();
    }
}
