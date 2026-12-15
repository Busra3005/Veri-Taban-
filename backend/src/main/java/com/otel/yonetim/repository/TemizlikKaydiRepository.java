package com.otel.yonetim.repository;

import com.otel.yonetim.entity.TemizlikKaydi;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TemizlikKaydiRepository
        extends JpaRepository<TemizlikKaydi, Integer> {

    List<TemizlikKaydi> findByDurum(String durum);

    List<TemizlikKaydi> findByOdaId(Integer odaId);

    List<TemizlikKaydi> findByPersonelId(Integer personelId);

    boolean existsByOdaIdAndDurum(
            Integer odaId, String durum
    );
}