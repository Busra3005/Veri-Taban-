package com.otel.yonetim.controller;

import com.otel.yonetim.dto.KonaklamaHizmetiRequest;
import com.otel.yonetim.entity.KonaklamaHizmeti;
import com.otel.yonetim.service.KonaklamaHizmetiService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/konaklamalar")
public class KonaklamaHizmetiController {

    private final KonaklamaHizmetiService hizmetService;

    public KonaklamaHizmetiController(
            KonaklamaHizmetiService hizmetService) {

        this.hizmetService = hizmetService;
    }

    @PostMapping("/{id}/hizmetler")
    public ResponseEntity<KonaklamaHizmeti> hizmetEkle(
            @PathVariable Integer id,
            @Valid @RequestBody
            KonaklamaHizmetiRequest request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(hizmetService.hizmetEkle(id, request));
    }

    @GetMapping("/{id}/hizmetler")
    public List<Map<String, Object>> hizmetleriListele(
            @PathVariable Integer id) {

        return hizmetService.hizmetleriListele(id);
    }
}