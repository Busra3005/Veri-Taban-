package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "konaklama_hizmeti")
public class KonaklamaHizmeti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kh_id")
    private Integer khId;

    @Column(name = "konaklama_id", nullable = false)
    private Integer konaklamaId;

    @Column(name = "hizmet_id", nullable = false)
    private Integer hizmetId;

    @Column(name = "adet", nullable = false)
    private Integer adet;

    @Column(name = "tarih", nullable = false)
    private LocalDate tarih;

    public Integer getKhId() {
        return khId;
    }

    public void setKhId(Integer khId) {
        this.khId = khId;
    }

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public Integer getHizmetId() {
        return hizmetId;
    }

    public void setHizmetId(Integer hizmetId) {
        this.hizmetId = hizmetId;
    }

    public Integer getAdet() {
        return adet;
    }

    public void setAdet(Integer adet) {
        this.adet = adet;
    }

    public LocalDate getTarih() {
        return tarih;
    }

    public void setTarih(LocalDate tarih) {
        this.tarih = tarih;
    }
}