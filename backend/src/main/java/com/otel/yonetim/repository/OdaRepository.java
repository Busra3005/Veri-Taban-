package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Oda;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;

public interface OdaRepository extends JpaRepository<Oda, Integer> {
    Optional<Oda> findByOdaNo(String odaNo);
    @Query(value = """
    SELECT ot.kapasite
    FROM oda o
    JOIN oda_tipi ot ON o.tip_id = ot.tip_id
    WHERE o.oda_id = :odaId
    """, nativeQuery = true)
Optional<Integer> odaKapasitesiGetir(
        @Param("odaId") Integer odaId
);
boolean existsByOdaNo(String odaNo);

boolean existsByOdaNoAndOdaIdNot(
        String odaNo,
        Integer odaId
);

@Query(value = """
    SELECT EXISTS (
        SELECT 1
        FROM rezervasyon r
        WHERE r.oda_id = :odaId
        AND r.durum IN ('beklemede', 'onayli')
    )
    """, nativeQuery = true)
boolean aktifRezervasyonVarMi(
        @Param("odaId") Integer odaId
);
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("""
    SELECT o FROM Oda o
    WHERE o.odaId = :odaId
    """)
Optional<Oda> kilitleyerekBul(
        @Param("odaId") Integer odaId
);
}
