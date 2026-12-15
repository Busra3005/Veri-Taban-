package com.otel.yonetim.controller;

import com.otel.yonetim.dto.PersonelRequest;
import com.otel.yonetim.entity.Personel;
import com.otel.yonetim.service.PersonelService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/personeller")
public class PersonelController {

    private final PersonelService personelService;

    public PersonelController(PersonelService personelService) {
        this.personelService = personelService;
    }

    @GetMapping
    public List<Personel> tumPersoneller() {
        return personelService.tumPersoneller();
    }

    @GetMapping("/{id}")
    public Personel personelGetir(
            @PathVariable Integer id) {

        return personelService.personelGetir(id);
    }

    @GetMapping("/gorev/{gorev}")
    public List<Personel> goreveGoreListele(
            @PathVariable String gorev) {

        return personelService.goreveGoreListele(gorev);
    }

    @PostMapping
    public ResponseEntity<Personel> personelEkle(
            @Valid @RequestBody PersonelRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(personelService.personelEkle(request));
    }

    @PutMapping("/{id}")
    public Personel personelGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody PersonelRequest request) {

        return personelService.personelGuncelle(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> personelSil(
            @PathVariable Integer id) {

        try {
            personelService.personelSil(id);

            return ResponseEntity.ok(Map.of(
                    "mesaj", "Personel başarıyla silindi."
            ));

        } catch (DataIntegrityViolationException ex) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "hata",
                            "Başka kayıtlarda kullanılan personel silinemez."
                    ));
        }
    }
}