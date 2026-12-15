package com.otel.yonetim.service;

import com.otel.yonetim.entity.Kullanici;
import com.otel.yonetim.repository.KonaklamaRepository;
import com.otel.yonetim.repository.KullaniciRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Map;

@Service
public class KonaklamaService {

    private final KonaklamaRepository konaklamaRepository;
    private final KullaniciRepository kullaniciRepository;

    public KonaklamaService(
            KonaklamaRepository konaklamaRepository,
            KullaniciRepository kullaniciRepository) {

        this.konaklamaRepository = konaklamaRepository;
        this.kullaniciRepository = kullaniciRepository;
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> aktifKonaklamalar() {

        return konaklamaRepository.aktifKonaklamalar();
    }

    @Transactional(readOnly = true)
    public List<Map<String, Object>> gecmisKonaklamalar(
            String eposta) {

        Kullanici kullanici = kullaniciRepository
                .findByEposta(eposta)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Kullanıcı bulunamadı."
                        ));

        if (!"misafir".equals(kullanici.getRol())
                || kullanici.getMisafirId() == null) {

            throw new AccessDeniedException(
                    "Bu işlem yalnızca misafirler içindir."
            );
        }

        return konaklamaRepository.gecmisKonaklamalar(
                kullanici.getMisafirId()
        );
    }
}