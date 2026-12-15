package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "ek_hizmet")
public class EkHizmet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "hizmet_id")
    private Integer hizmetId;

    @Column(name = "hizmet_adi", nullable = false,
            unique = true, length = 50)
    private String hizmetAdi;

    @Column(name = "birim_fiyat", nullable = false,
            precision = 10, scale = 2)
    private BigDecimal birimFiyat;

    public Integer getHizmetId() {
        return hizmetId;
    }

    public void setHizmetId(Integer hizmetId) {
        this.hizmetId = hizmetId;
    }

    public String getHizmetAdi() {
        return hizmetAdi;
    }

    public void setHizmetAdi(String hizmetAdi) {
        this.hizmetAdi = hizmetAdi;
    }

    public BigDecimal getBirimFiyat() {
        return birimFiyat;
    }

    public void setBirimFiyat(BigDecimal birimFiyat) {
        this.birimFiyat = birimFiyat;
    }
}