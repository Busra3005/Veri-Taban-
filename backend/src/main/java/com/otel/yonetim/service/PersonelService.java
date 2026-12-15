package com.otel.yonetim.service;

import com.otel.yonetim.dto.PersonelRequest;
import com.otel.yonetim.entity.Personel;
import com.otel.yonetim.repository.PersonelRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class PersonelService {

    private final PersonelRepository personelRepository;

    public PersonelService(
            PersonelRepository personelRepository) {

        this.personelRepository = personelRepository;
    }

    @Transactional(readOnly = true)
    public List<Personel> tumPersoneller() {
        return personelRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Personel personelGetir(Integer id) {

        return personelRepository.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Personel bulunamadı."
                        ));
    }

    @Transactional(readOnly = true)
    public List<Personel> goreveGoreListele(String gorev) {

        return personelRepository.findByGorev(gorev);
    }

    @Transactional
    public Personel personelEkle(PersonelRequest request) {

        Personel personel = new Personel();

        personel.setAd(request.ad().trim());
        personel.setSoyad(request.soyad().trim());
        personel.setGorev(request.gorev());
        personel.setIseGirisTarihi(request.iseGirisTarihi());

        return personelRepository.saveAndFlush(personel);
    }

    @Transactional
    public Personel personelGuncelle(
            Integer id, PersonelRequest request) {

        Personel personel = personelGetir(id);

        if (!personel.getGorev().equals(request.gorev())
                && personelRepository.kullaniciHesabiVarMi(id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kullanıcı hesabı bulunan personelin görevi değiştirilemez."
            );
        }

        personel.setAd(request.ad().trim());
        personel.setSoyad(request.soyad().trim());
        personel.setGorev(request.gorev());
        personel.setIseGirisTarihi(request.iseGirisTarihi());

        return personelRepository.saveAndFlush(personel);
    }

    @Transactional
    public void personelSil(Integer id) {

        Personel personel = personelGetir(id);

        personelRepository.delete(personel);
        personelRepository.flush();
    }
}