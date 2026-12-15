package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "konaklama")
public class Konaklama {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "konaklama_id")
    private Integer konaklamaId;

    @Column(name = "rezervasyon_id",
            nullable = false, unique = true)
    private Integer rezervasyonId;

    @Column(name = "gercek_giris", nullable = false)
    private LocalDateTime gercekGiris;

    @Column(name = "gercek_cikis")
    private LocalDateTime gercekCikis;

    @Column(name = "personel_id", nullable = false)
    private Integer personelId;

    public Integer getKonaklamaId() {
        return konaklamaId;
    }

    public void setKonaklamaId(Integer konaklamaId) {
        this.konaklamaId = konaklamaId;
    }

    public Integer getRezervasyonId() {
        return rezervasyonId;
    }

    public void setRezervasyonId(Integer rezervasyonId) {
        this.rezervasyonId = rezervasyonId;
    }

    public LocalDateTime getGercekGiris() {
        return gercekGiris;
    }

    public void setGercekGiris(LocalDateTime gercekGiris) {
        this.gercekGiris = gercekGiris;
    }

    public LocalDateTime getGercekCikis() {
        return gercekCikis;
    }

    public void setGercekCikis(LocalDateTime gercekCikis) {
        this.gercekCikis = gercekCikis;
    }

    public Integer getPersonelId() {
        return personelId;
    }

    public void setPersonelId(Integer personelId) {
        this.personelId = personelId;
    }
}