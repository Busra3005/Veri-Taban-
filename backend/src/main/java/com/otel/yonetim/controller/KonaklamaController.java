package com.otel.yonetim.controller;

import com.otel.yonetim.service.KonaklamaService;

import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/konaklamalar")
public class KonaklamaController {

    private final KonaklamaService konaklamaService;

    public KonaklamaController(
            KonaklamaService konaklamaService) {

        this.konaklamaService = konaklamaService;
    }

    @GetMapping("/aktif")
    public List<Map<String, Object>> aktifKonaklamalar() {

        return konaklamaService.aktifKonaklamalar();
    }

    @GetMapping("/gecmisim")
    public List<Map<String, Object>> gecmisKonaklamalar(
            Authentication authentication) {

        return konaklamaService.gecmisKonaklamalar(
                authentication.getName()
        );
    }
}
