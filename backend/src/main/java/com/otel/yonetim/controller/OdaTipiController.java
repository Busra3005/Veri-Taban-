package com.otel.yonetim.controller;

import com.otel.yonetim.dto.OdaTipiRequest;
import com.otel.yonetim.entity.OdaTipi;
import com.otel.yonetim.service.OdaTipiService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/oda-tipleri")
public class OdaTipiController {

    private final OdaTipiService odaTipiService;

    public OdaTipiController(OdaTipiService odaTipiService) {
        this.odaTipiService = odaTipiService;
    }

    @GetMapping
    public List<OdaTipi> tumOdaTipleri() {
        return odaTipiService.tumOdaTipleri();
    }

    @GetMapping("/{id}")
    public OdaTipi odaTipiGetir(@PathVariable Integer id) {
        return odaTipiService.odaTipiGetir(id);
    }

    @PostMapping
    public ResponseEntity<OdaTipi> odaTipiEkle(
            @Valid @RequestBody OdaTipiRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(odaTipiService.odaTipiEkle(request));
    }

    @PutMapping("/{id}")
    public OdaTipi odaTipiGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody OdaTipiRequest request) {

        return odaTipiService.odaTipiGuncelle(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> odaTipiSil(
            @PathVariable Integer id) {

        try {
            odaTipiService.odaTipiSil(id);

            return ResponseEntity.ok(Map.of(
                    "mesaj", "Oda tipi başarıyla silindi."
            ));

        } catch (DataIntegrityViolationException ex) {

            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(Map.of(
                            "hata",
                            "Kullanımda olan oda tipi silinemez."
                    ));
        }
    }
}