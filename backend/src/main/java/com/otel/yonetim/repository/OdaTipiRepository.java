package com.otel.yonetim.repository;

import com.otel.yonetim.entity.OdaTipi;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OdaTipiRepository
        extends JpaRepository<OdaTipi, Integer> {

    boolean existsByTipAdiIgnoreCase(String tipAdi);

}