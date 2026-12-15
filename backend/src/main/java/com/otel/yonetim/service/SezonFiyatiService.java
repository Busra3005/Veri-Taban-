package com.otel.yonetim.service;

import com.otel.yonetim.dto.SezonFiyatiRequest;
import com.otel.yonetim.entity.SezonFiyati;
import com.otel.yonetim.entity.OdaTipi;
import com.otel.yonetim.repository.SezonFiyatiRepository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class SezonFiyatiService {

    private final SezonFiyatiRepository sezonRepository;
    private final EntityManager entityManager;

    public SezonFiyatiService(
            SezonFiyatiRepository sezonRepository,
            EntityManager entityManager) {

        this.sezonRepository = sezonRepository;
        this.entityManager = entityManager;
    }

    @Transactional(readOnly = true)
    public List<SezonFiyati> tumSezonlar() {
        return sezonRepository.findAll();
    }

    @Transactional(readOnly = true)
    public SezonFiyati sezonGetir(Integer id) {

        return sezonRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Sezon fiyatı bulunamadı."
                        ));
    }

    @Transactional(readOnly = true)
    public List<SezonFiyati> tipeGoreListele(Integer tipId) {

        return sezonRepository.findByTipId(tipId);
    }

    private void kontrolEt(
            SezonFiyatiRequest request,
            Integer sezonId) {

        if (request.bitis().isBefore(request.baslangic())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Bitiş tarihi başlangıç tarihinden önce olamaz."
            );
        }

        OdaTipi odaTipi = entityManager.find(
                OdaTipi.class,
                request.tipId(),
                LockModeType.PESSIMISTIC_WRITE
        );

        if (odaTipi == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Oda tipi bulunamadı."
            );
        }

        long cakisma = sezonRepository.cakisanSezonSayisi(
                request.tipId(),
                request.baslangic(),
                request.bitis(),
                sezonId
        );

        if (cakisma > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Bu tarih aralığında sezon fiyatı mevcut."
            );
        }
    }

    @Transactional
    public SezonFiyati sezonEkle(SezonFiyatiRequest request) {

        kontrolEt(request, null);

        SezonFiyati sezon = new SezonFiyati();

        sezon.setTipId(request.tipId());
        sezon.setBaslangic(request.baslangic());
        sezon.setBitis(request.bitis());
        sezon.setGecelikFiyat(request.gecelikFiyat());

        return sezonRepository.saveAndFlush(sezon);
    }

    @Transactional
    public SezonFiyati sezonGuncelle(
            Integer id,
            SezonFiyatiRequest request) {

        SezonFiyati sezon = sezonGetir(id);

        kontrolEt(request, id);

        sezon.setTipId(request.tipId());
        sezon.setBaslangic(request.baslangic());
        sezon.setBitis(request.bitis());
        sezon.setGecelikFiyat(request.gecelikFiyat());

        return sezonRepository.saveAndFlush(sezon);
    }

    @Transactional
    public void sezonSil(Integer id) {

        SezonFiyati sezon = sezonGetir(id);

        sezonRepository.delete(sezon);
        sezonRepository.flush();
    }
}