package com.otel.yonetim.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "oda")
public class Oda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "oda_id")
    private Integer odaId;

    @Column(name = "oda_no", nullable = false, unique = true, length = 10)
    private String odaNo;

    @Column(name = "kat", nullable = false)
    private Integer kat;

    @Column(name = "tip_id", nullable = false)
    private Integer tipId;

    @Column(name = "durum", nullable = false, length = 20)
    private String durum;

    public Integer getOdaId() { return odaId; }
    public void setOdaId(Integer odaId) { this.odaId = odaId; }

    public String getOdaNo() { return odaNo; }
    public void setOdaNo(String odaNo) { this.odaNo = odaNo; }

    public Integer getKat() { return kat; }
    public void setKat(Integer kat) { this.kat = kat; }

    public Integer getTipId() { return tipId; }
    public void setTipId(Integer tipId) { this.tipId = tipId; }

    public String getDurum() { return durum; }
    public void setDurum(String durum) { this.durum = durum; }
}
