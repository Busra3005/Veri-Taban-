package com.otel.yonetim.service;

import com.otel.yonetim.dto.KayitRequest;
import com.otel.yonetim.entity.Kullanici;
import com.otel.yonetim.entity.Misafir;
import com.otel.yonetim.repository.KullaniciRepository;
import com.otel.yonetim.repository.MisafirRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AuthService {

    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            KullaniciRepository kullaniciRepository,
            MisafirRepository misafirRepository,
            PasswordEncoder passwordEncoder) {

        this.kullaniciRepository = kullaniciRepository;
        this.misafirRepository = misafirRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void kayitOl(KayitRequest request) {

        String eposta = request.eposta()
                .trim().toLowerCase(Locale.ROOT);

        String kimlikNo = request.kimlikNo().trim();

        if (kullaniciRepository.findByEposta(eposta).isPresent()
                || misafirRepository.existsByEposta(eposta)) {
            throw new IllegalArgumentException(
                    "Bu e-posta zaten kayıtlı."
            );
        }

        if (misafirRepository.existsByKimlikNo(kimlikNo)) {
            throw new IllegalArgumentException(
                    "Bu kimlik numarası zaten kayıtlı."
            );
        }

        Misafir misafir = new Misafir();

        misafir.setAd(request.ad().trim());
        misafir.setSoyad(request.soyad().trim());
        misafir.setKimlikNo(kimlikNo);
        misafir.setTelefon(request.telefon());
        misafir.setEposta(eposta);
        misafir.setDogumTarihi(request.dogumTarihi());

        misafir = misafirRepository.save(misafir);

        Kullanici kullanici = new Kullanici();

        kullanici.setEposta(eposta);
        kullanici.setSifreHash(
                passwordEncoder.encode(request.sifre())
        );
        kullanici.setRol("misafir");
        kullanici.setMisafirId(misafir.getMisafirId());

        kullaniciRepository.save(kullanici);
    }
}