package com.otel.yonetim.controller;

import com.otel.yonetim.dto.OdaRequest;
import com.otel.yonetim.entity.Oda;
import com.otel.yonetim.service.OdaService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.Map;

@RestController
@RequestMapping("/api/odalar")
public class OdaController {

    private final OdaService odaService;

    public OdaController(OdaService odaService) {
        this.odaService = odaService;
    }

    @GetMapping("/{id}")
    public Oda odaGetir(@PathVariable Integer id) {

        return odaService.odaGetir(id);
    }

    @PostMapping
    public ResponseEntity<Oda> odaEkle(
            @Valid @RequestBody OdaRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(odaService.odaEkle(request));
    }

    @PutMapping("/{id}")
    public Oda odaGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody OdaRequest request) {

        return odaService.odaGuncelle(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> odaSil(
            @PathVariable Integer id) {

        try {
            odaService.odaSil(id);

            return ResponseEntity.ok(Map.of(
                    "mesaj", "Oda başarıyla silindi."
            ));

        } catch (DataIntegrityViolationException ex) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "hata",
                            "Geçmiş kayıtlarda kullanılan oda silinemez."
                    ));
        }
    }
}