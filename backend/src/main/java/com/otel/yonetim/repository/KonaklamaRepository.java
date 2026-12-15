package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Konaklama;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

public interface KonaklamaRepository
        extends JpaRepository<Konaklama, Integer> {

    // Aktif konaklamalar
    @Query(value = """
        SELECT
            k.konaklama_id,
            r.rezervasyon_id,
            m.ad,
            m.soyad,
            o.oda_no,
            ot.tip_adi,
            k.gercek_giris,
            r.cikis_tarihi,
            r.kisi_sayisi
        FROM konaklama k
        JOIN rezervasyon r
            ON k.rezervasyon_id = r.rezervasyon_id
        JOIN misafir m
            ON r.misafir_id = m.misafir_id
        JOIN oda o
            ON r.oda_id = o.oda_id
        JOIN oda_tipi ot
            ON o.tip_id = ot.tip_id
        WHERE k.gercek_cikis IS NULL
        ORDER BY k.gercek_giris DESC
        """, nativeQuery = true)
    List<Map<String, Object>> aktifKonaklamalar();


    // Misafirin geçmiş konaklamaları
    @Query(value = """
        SELECT
            k.konaklama_id,
            r.rezervasyon_id,
            o.oda_no,
            ot.tip_adi,
            k.gercek_giris,
            k.gercek_cikis,
            r.kisi_sayisi,
            COALESCE(
                (SELECT SUM(od.tutar)
                 FROM odeme od
                 WHERE od.konaklama_id = k.konaklama_id),
                0
            ) AS toplam_odeme
        FROM konaklama k
        JOIN rezervasyon r
            ON k.rezervasyon_id = r.rezervasyon_id
        JOIN oda o
            ON r.oda_id = o.oda_id
        JOIN oda_tipi ot
            ON o.tip_id = ot.tip_id
        WHERE r.misafir_id = :misafirId
        AND k.gercek_cikis IS NOT NULL
        ORDER BY k.gercek_cikis DESC
        """, nativeQuery = true)
    List<Map<String, Object>> gecmisKonaklamalar(
            @Param("misafirId") Integer misafirId);
}