package com.otel.yonetim.controller;

import com.otel.yonetim.dto.TemizlikRequest;
import com.otel.yonetim.entity.TemizlikKaydi;
import com.otel.yonetim.service.TemizlikService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

@RestController
@RequestMapping("/api/temizlik")
public class TemizlikController {

    private final TemizlikService temizlikService;

    public TemizlikController(TemizlikService temizlikService) {
        this.temizlikService = temizlikService;
    }

    @GetMapping
    public List<TemizlikKaydi> tumKayitlar() {
        return temizlikService.tumKayitlar();
    }

    @GetMapping("/bekleyen")
    public List<TemizlikKaydi> bekleyenTemizlikler() {
        return temizlikService.bekleyenTemizlikler();
    }

    @GetMapping("/oda/{odaId}")
    public List<TemizlikKaydi> odaTemizlikGecmisi(
            @PathVariable Integer odaId) {

        return temizlikService.odaTemizlikGecmisi(odaId);
    }

    @PostMapping
    public ResponseEntity<TemizlikKaydi> temizlikAta(
            @Valid @RequestBody TemizlikRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(temizlikService.temizlikAta(request));
    }

    @PutMapping("/{id}/tamamla")
    public TemizlikKaydi temizlikTamamla(
            @PathVariable Integer id) {

        return temizlikService.temizlikTamamla(id);
    }
}