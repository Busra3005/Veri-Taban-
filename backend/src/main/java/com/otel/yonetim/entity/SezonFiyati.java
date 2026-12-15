package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "sezon_fiyati")
public class SezonFiyati {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "sezon_id")
    private Integer sezonId;

    @Column(name = "tip_id", nullable = false)
    private Integer tipId;

    @Column(name = "baslangic", nullable = false)
    private LocalDate baslangic;

    @Column(name = "bitis", nullable = false)
    private LocalDate bitis;

    @Column(name = "gecelik_fiyat",
            nullable = false,
            precision = 10, scale = 2)
    private BigDecimal gecelikFiyat;

    public Integer getSezonId() {
        return sezonId;
    }

    public void setSezonId(Integer sezonId) {
        this.sezonId = sezonId;
    }

    public Integer getTipId() {
        return tipId;
    }

    public void setTipId(Integer tipId) {
        this.tipId = tipId;
    }

    public LocalDate getBaslangic() {
        return baslangic;
    }

    public void setBaslangic(LocalDate baslangic) {
        this.baslangic = baslangic;
    }

    public LocalDate getBitis() {
        return bitis;
    }

    public void setBitis(LocalDate bitis) {
        this.bitis = bitis;
    }

    public BigDecimal getGecelikFiyat() {
        return gecelikFiyat;
    }

    public void setGecelikFiyat(BigDecimal gecelikFiyat) {
        this.gecelikFiyat = gecelikFiyat;
    }
}
