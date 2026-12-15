package com.otel.yonetim.repository;

import com.otel.yonetim.entity.Personel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface PersonelRepository
        extends JpaRepository<Personel, Integer> {

    List<Personel> findByGorev(String gorev);
    @Query(value = """
    SELECT EXISTS (
        SELECT 1
        FROM kullanici
        WHERE personel_id = :personelId
    )
    """, nativeQuery = true)
boolean kullaniciHesabiVarMi(
        @Param("personelId") Integer personelId
);

}