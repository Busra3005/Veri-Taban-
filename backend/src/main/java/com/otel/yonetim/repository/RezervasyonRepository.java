package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Rezervasyon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.Lock;
import jakarta.persistence.LockModeType;
import java.util.Optional;

public interface RezervasyonRepository extends JpaRepository<Rezervasyon, Integer> {
    List<Rezervasyon> findByMisafirId(Integer misafirId);

    @Query(value = """
        SELECT EXISTS (
            SELECT 1
            FROM konaklama
            WHERE rezervasyon_id = :rezervasyonId
        )
        """, nativeQuery = true)
    boolean konaklamaVarMi(
            @Param("rezervasyonId") Integer rezervasyonId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT r FROM Rezervasyon r
        WHERE r.rezervasyonId = :id
        """)
    Optional<Rezervasyon> kilitleyerekBul(
            @Param("id") Integer id
    );

    // Konaklamasi baslamis rezervasyonlari toplu getir
    @Query(value = """
        SELECT k.rezervasyon_id
        FROM konaklama k
        JOIN rezervasyon r
            ON r.rezervasyon_id = k.rezervasyon_id
        WHERE r.misafir_id = :misafirId
        """, nativeQuery = true)
    List<Integer> konaklamaBaslayanRezervasyonlar(
            @Param("misafirId") Integer misafirId
    );
}
