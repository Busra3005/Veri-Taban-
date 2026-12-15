package com.otel.yonetim.repository;

import com.otel.yonetim.entity.KonaklamaHizmeti;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.util.List;
import java.util.Map;

public interface KonaklamaHizmetiRepository
        extends JpaRepository<KonaklamaHizmeti, Integer> {

    List<KonaklamaHizmeti> findByKonaklamaId(
            Integer konaklamaId);

    @Query(value = """
        SELECT kh.kh_id,
               kh.konaklama_id,
               eh.hizmet_adi,
               eh.birim_fiyat,
               kh.adet,
               kh.tarih,
               (eh.birim_fiyat * kh.adet) AS toplam_tutar
        FROM konaklama_hizmeti kh
        JOIN ek_hizmet eh
            ON kh.hizmet_id = eh.hizmet_id
        WHERE kh.konaklama_id = :konaklamaId
        ORDER BY kh.tarih DESC
        """, nativeQuery = true)
    List<Map<String, Object>> hizmetleriGetir(
            @Param("konaklamaId") Integer konaklamaId);

@Query(value = """
    SELECT (gercek_cikis IS NULL)
    FROM konaklama
    WHERE konaklama_id = :konaklamaId
    FOR UPDATE
    """, nativeQuery = true)
Optional<Boolean> konaklamaAktifMi(
        @Param("konaklamaId") Integer konaklamaId
);
}