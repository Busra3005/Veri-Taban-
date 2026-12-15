package com.otel.yonetim.repository;

import com.otel.yonetim.entity.SezonFiyati;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface SezonFiyatiRepository
        extends JpaRepository<SezonFiyati, Integer> {

    List<SezonFiyati> findByTipId(Integer tipId);

    @Query("""
        SELECT COUNT(s)
        FROM SezonFiyati s
        WHERE s.tipId = :tipId
        AND s.baslangic <= :bitis
        AND s.bitis >= :baslangic
        AND (:sezonId IS NULL OR s.sezonId <> :sezonId)
        """)
    long cakisanSezonSayisi(
            @Param("tipId") Integer tipId,
            @Param("baslangic") LocalDate baslangic,
            @Param("bitis") LocalDate bitis,
            @Param("sezonId") Integer sezonId
    );
}