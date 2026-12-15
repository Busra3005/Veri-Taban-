package com.otel.yonetim.controller;

import com.otel.yonetim.entity.Kullanici;
import com.otel.yonetim.repository.KullaniciRepository;
import com.otel.yonetim.security.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.otel.yonetim.dto.KayitRequest;
import com.otel.yonetim.service.AuthService;
import jakarta.validation.Valid;
import java.util.Map;
import java.util.Optional;
import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final KullaniciRepository kullaniciRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthService authService;

  public AuthController(
        KullaniciRepository kullaniciRepository,
        JwtService jwtService,
        PasswordEncoder passwordEncoder,
        AuthService authService) {

    this.kullaniciRepository = kullaniciRepository;
    this.jwtService = jwtService;
    this.passwordEncoder = passwordEncoder;
    this.authService = authService;
}

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String eposta = body.get("eposta");
        String sifre = body.get("sifre");
        if (eposta == null || sifre == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("hata", "eposta ve sifre zorunludur"));
        }
       Optional<Kullanici> opt = kullaniciRepository
        .findByEposta(eposta.trim().toLowerCase(Locale.ROOT));
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("hata", "Kullanici bulunamadi"));
        }
        Kullanici kullanici = opt.get();
        String hash = kullanici.getSifreHash();
        boolean sifreDogru = hash != null && hash.startsWith("$2") && passwordEncoder.matches(sifre, hash);
      if (!sifreDogru) {
    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
        .body(Map.of("hata", "Gecersiz sifre"));
}
        String token = jwtService.tokenUret(kullanici.getEposta(), kullanici.getRol());
        return ResponseEntity.ok(Map.of("token", token, "eposta", kullanici.getEposta(), "rol", kullanici.getRol()));
    }
@PostMapping("/register")
public ResponseEntity<?> register(
        @Valid @RequestBody KayitRequest request) {

    try {
        authService.kayitOl(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of(
                        "mesaj", "Kayıt başarıyla oluşturuldu."
                ));

    } catch (IllegalArgumentException ex) {

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(Map.of("hata", ex.getMessage()));
    }
}
}
