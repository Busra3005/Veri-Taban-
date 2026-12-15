package com.otel.yonetim.controller;

import com.otel.yonetim.dto.EkHizmetRequest;
import com.otel.yonetim.entity.EkHizmet;
import com.otel.yonetim.service.EkHizmetService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ek-hizmetler")
public class EkHizmetController {

    private final EkHizmetService ekHizmetService;

    public EkHizmetController(EkHizmetService ekHizmetService) {
        this.ekHizmetService = ekHizmetService;
    }

    @GetMapping
    public List<EkHizmet> tumHizmetler() {
        return ekHizmetService.tumHizmetler();
    }

    @GetMapping("/{id}")
    public EkHizmet hizmetGetir(@PathVariable Integer id) {
        return ekHizmetService.hizmetGetir(id);
    }

    @PostMapping
    public ResponseEntity<EkHizmet> hizmetEkle(
            @Valid @RequestBody EkHizmetRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ekHizmetService.hizmetEkle(request));
    }

    @PutMapping("/{id}")
    public EkHizmet hizmetGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody EkHizmetRequest request) {

        return ekHizmetService.hizmetGuncelle(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> hizmetSil(
            @PathVariable Integer id) {

        try {
            ekHizmetService.hizmetSil(id);

            return ResponseEntity.ok(Map.of(
                    "mesaj", "Hizmet başarıyla silindi."
            ));

        } catch (DataIntegrityViolationException ex) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "hata",
                            "Başka kayıtlarda kullanılan hizmet silinemez."
                    ));
        }
    }
}