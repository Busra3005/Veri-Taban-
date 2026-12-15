package com.otel.yonetim.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "kullanici")
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kullanici_id")
    private Integer kullaniciId;

    @Column(name = "eposta", nullable = false, unique = true, length = 100)
    private String eposta;

    @Column(name = "sifre_hash", nullable = false, length = 255)
    private String sifreHash;

    @Column(name = "rol", nullable = false, length = 20)
    private String rol;

    @Column(name = "misafir_id", unique = true)
private Integer misafirId;

@Column(name = "personel_id", unique = true)
private Integer personelId;

    public Integer getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(Integer kullaniciId) { this.kullaniciId = kullaniciId; }

    public String getEposta() { return eposta; }
    public void setEposta(String eposta) { this.eposta = eposta; }

    public String getSifreHash() { return sifreHash; }
    public void setSifreHash(String sifreHash) { this.sifreHash = sifreHash; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Integer getMisafirId() {
    return misafirId;
}

public void setMisafirId(Integer misafirId) {
    this.misafirId = misafirId;
}

public Integer getPersonelId() {
    return personelId;
}

public void setPersonelId(Integer personelId) {
    this.personelId = personelId;
}
}
