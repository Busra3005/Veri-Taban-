package com.otel.yonetim.controller;

import com.otel.yonetim.entity.Rezervasyon;
import com.otel.yonetim.service.RezervasyonService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import com.otel.yonetim.dto.RezervasyonRequest;
import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;

@RestController
@RequestMapping("/api")
public class OtelController {

    private final RezervasyonService rezervasyonService;

    public OtelController(RezervasyonService rezervasyonService) {
        this.rezervasyonService = rezervasyonService;
    }

    @GetMapping("/odalar")
    public List<?> odalariGetir() {
        return rezervasyonService.tumOdalar();
    }

   @GetMapping("/odalar/musait")
public ResponseEntity<?> musaitOdalariGetir(
        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate giris,

        @RequestParam
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        LocalDate cikis,

        @RequestParam(required = false)
        Integer tipId) {

    try {
        return ResponseEntity.ok(
                rezervasyonService.musaitOdalariBul(
                        giris, cikis, tipId
                )
        );

    } catch (IllegalArgumentException ex) {
        return ResponseEntity
                .badRequest()
                .body(Map.of("hata", ex.getMessage()));
    }
}

    @GetMapping("/rezervasyonlar")
    public List<Rezervasyon> rezervasyonlariGetir() {
        return rezervasyonService.tumRezervasyonlar();
    }
    @GetMapping("/rezervasyonlar/benim")
public List<Rezervasyon> kendiRezervasyonlarim(
        Authentication authentication) {

    String eposta = authentication.getName();

    return rezervasyonService.kendiRezervasyonlarim(eposta);
}

    @PostMapping("/rezervasyonlar")
public ResponseEntity<?> rezervasyonOlustur(
        @Valid @RequestBody RezervasyonRequest request,
        Authentication authentication) {

    try {
        String eposta = authentication.getName();

        Rezervasyon kaydedilen =
                rezervasyonService.rezervasyonOlustur(
                        request, eposta
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(kaydedilen);

    } catch (IllegalArgumentException ex) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(Map.of("hata", ex.getMessage()));

    } catch (DataAccessException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("hata",
                        "Rezervasyon kaydedilemedi. Oda, misafir ve tarih bilgilerini kontrol ediniz."));
    }
}

    @GetMapping("/konaklamalar/{id}/tutar")
    public Map<String, Object> konaklamaTutar(@PathVariable Integer id) {
        return rezervasyonService.konaklamaTutarGetir(id);
    }

@PostMapping("/rezervasyonlar/{id}/checkin")
public ResponseEntity<?> checkin(
        @PathVariable Integer id,
        Authentication authentication) {

    try {
        String eposta = authentication.getName();

        rezervasyonService.checkinYap(id, eposta);

        return ResponseEntity.ok(Map.of(
                "mesaj", "Check-in başarıyla tamamlandı.",
                "rezervasyonId", id
        ));

    } catch (IllegalArgumentException ex) {
        return ResponseEntity
                .badRequest()
                .body(Map.of("hata", ex.getMessage()));

    } catch (DataAccessException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("hata",
                        "Check-in işlemi gerçekleştirilemedi."));
    }
}

    @PostMapping("/konaklamalar/{id}/checkout")
public ResponseEntity<?> checkout(
        @PathVariable Integer id,
        @RequestParam String odemeTuru) {

    try {
        rezervasyonService.checkoutYap(id, odemeTuru);

        return ResponseEntity.ok(Map.of(
                "mesaj", "Check-out başarıyla tamamlandı.",
                "konaklamaId", id
        ));

    } catch (IllegalArgumentException ex) {
        return ResponseEntity
                .badRequest()
                .body(Map.of("hata", ex.getMessage()));

    } catch (DataAccessException ex) {
        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("hata",
                        "Check-out işlemi gerçekleştirilemedi."));
    }
}

    @GetMapping("/raporlar/aylik")
    public Map<String, Object> aylikRapor(@RequestParam int yil, @RequestParam int ay) {
        return rezervasyonService.aylikRaporGetir(yil, ay);
    }

    @GetMapping("/view/bugun-hareketler")
    public List<Map<String, Object>> bugunHareketler() {
        return rezervasyonService.bugunGirisCikis();
    }

    @GetMapping("/view/oda-temizlik")
    public List<Map<String, Object>> odaTemizlik() {
        return rezervasyonService.odaDurumTemizlik();
    }
    @PutMapping("/rezervasyonlar/{id}/iptal")
public ResponseEntity<?> rezervasyonIptal(
        @PathVariable Integer id,
        Authentication authentication) {

    String eposta = authentication.getName();

    Rezervasyon rezervasyon =
            rezervasyonService.rezervasyonIptal(id, eposta);

    return ResponseEntity.ok(Map.of(
            "mesaj", "Rezervasyon başarıyla iptal edildi.",
            "rezervasyonId", rezervasyon.getRezervasyonId(),
            "durum", rezervasyon.getDurum()
    ));
}
@PutMapping("/rezervasyonlar/{id}/onayla")
public ResponseEntity<?> rezervasyonOnayla(
        @PathVariable Integer id,
        Authentication authentication) {

    String eposta = authentication.getName();

    Rezervasyon rezervasyon =
            rezervasyonService.rezervasyonOnayla(id, eposta);

    return ResponseEntity.ok(Map.of(
            "mesaj", "Rezervasyon başarıyla onaylandı.",
            "rezervasyonId", rezervasyon.getRezervasyonId(),
            "durum", rezervasyon.getDurum()
    ));
}
}
