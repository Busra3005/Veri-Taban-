package com.otel.yonetim.controller;

import com.otel.yonetim.dto.SezonFiyatiRequest;
import com.otel.yonetim.entity.SezonFiyati;
import com.otel.yonetim.service.SezonFiyatiService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/sezon-fiyatlari")
public class SezonFiyatiController {

    private final SezonFiyatiService sezonService;

    public SezonFiyatiController(
            SezonFiyatiService sezonService) {

        this.sezonService = sezonService;
    }

    @GetMapping
    public List<SezonFiyati> tumSezonlar() {

        return sezonService.tumSezonlar();
    }

    @GetMapping("/{id}")
    public SezonFiyati sezonGetir(
            @PathVariable Integer id) {

        return sezonService.sezonGetir(id);
    }

    @GetMapping("/tip/{tipId}")
    public List<SezonFiyati> tipeGoreListele(
            @PathVariable Integer tipId) {

        return sezonService.tipeGoreListele(tipId);
    }

    @PostMapping
    public ResponseEntity<SezonFiyati> sezonEkle(
            @Valid @RequestBody SezonFiyatiRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(sezonService.sezonEkle(request));
    }

    @PutMapping("/{id}")
    public SezonFiyati sezonGuncelle(
            @PathVariable Integer id,
            @Valid @RequestBody SezonFiyatiRequest request) {

        return sezonService.sezonGuncelle(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> sezonSil(
            @PathVariable Integer id) {

        sezonService.sezonSil(id);

        return ResponseEntity.ok(Map.of(
                "mesaj", "Sezon fiyatı başarıyla silindi."
        ));
    }
}