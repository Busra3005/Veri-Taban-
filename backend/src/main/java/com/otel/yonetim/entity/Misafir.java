package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "misafir")
public class Misafir {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "misafir_id")
    private Integer misafirId;

    @Column(name = "ad", nullable = false, length = 50)
    private String ad;

    @Column(name = "soyad", nullable = false, length = 50)
    private String soyad;

    @Column(name = "kimlik_no", nullable = false,
            unique = true, length = 20)
    private String kimlikNo;

    @Column(name = "telefon", length = 20)
    private String telefon;

    @Column(name = "eposta", nullable = false,
            unique = true, length = 100)
    private String eposta;

    @Column(name = "dogum_tarihi")
    private LocalDate dogumTarihi;

    public Integer getMisafirId() {
        return misafirId;
    }

    public void setMisafirId(Integer misafirId) {
        this.misafirId = misafirId;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getKimlikNo() {
        return kimlikNo;
    }

    public void setKimlikNo(String kimlikNo) {
        this.kimlikNo = kimlikNo;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public String getEposta() {
        return eposta;
    }

    public void setEposta(String eposta) {
        this.eposta = eposta;
    }

    public LocalDate getDogumTarihi() {
        return dogumTarihi;
    }

    public void setDogumTarihi(LocalDate dogumTarihi) {
        this.dogumTarihi = dogumTarihi;
    }
}