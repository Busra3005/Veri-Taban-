package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;


@Entity
@Table(name = "rezervasyon")
public class Rezervasyon {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "rezervasyon_id")
    private Integer rezervasyonId;

    @Column(name = "misafir_id", nullable = false)
    private Integer misafirId;

    @Column(name = "oda_id", nullable = false)
    private Integer odaId;

    @Column(name = "giris_tarihi", nullable = false)
    private LocalDate girisTarihi;

    @Column(name = "cikis_tarihi", nullable = false)
    private LocalDate cikisTarihi;

    @Column(name = "kisi_sayisi", nullable = false)
    private Integer kisiSayisi;

    @Column(name = "durum", nullable = false, length = 20)
    private String durum;

    @Column(name = "olusturma_tarihi", insertable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;
    // Veritabaninda sutun olusturmaz.
    // Misafir rezervasyon listesinde kullanilir.
    @Transient
    private Boolean konaklamaBasladi;

    public Integer getRezervasyonId() { return rezervasyonId; }
    public void setRezervasyonId(Integer rezervasyonId) { this.rezervasyonId = rezervasyonId; }

    public Integer getMisafirId() { return misafirId; }
    public void setMisafirId(Integer misafirId) { this.misafirId = misafirId; }

    public Integer getOdaId() { return odaId; }
    public void setOdaId(Integer odaId) { this.odaId = odaId; }

    public LocalDate getGirisTarihi() { return girisTarihi; }
    public void setGirisTarihi(LocalDate girisTarihi) { this.girisTarihi = girisTarihi; }

    public LocalDate getCikisTarihi() { return cikisTarihi; }
    public void setCikisTarihi(LocalDate cikisTarihi) { this.cikisTarihi = cikisTarihi; }

    public Integer getKisiSayisi() { return kisiSayisi; }
    public void setKisiSayisi(Integer kisiSayisi) { this.kisiSayisi = kisiSayisi; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }

    public LocalDateTime getOlusturmaTarihi() { return olusturmaTarihi; }
    public Boolean getKonaklamaBasladi() {
        return konaklamaBasladi;
    }

    public void setKonaklamaBasladi(Boolean konaklamaBasladi) {
        this.konaklamaBasladi = konaklamaBasladi;
    }
}
