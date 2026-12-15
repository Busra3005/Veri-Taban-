package com.otel.yonetim.repository;

import com.otel.yonetim.entity.EkHizmet;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EkHizmetRepository
        extends JpaRepository<EkHizmet, Integer> {

    boolean existsByHizmetAdiIgnoreCase(String hizmetAdi);

}