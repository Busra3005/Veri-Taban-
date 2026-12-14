

CREATE TABLE oda_tipi (
    tip_id       SERIAL PRIMARY KEY,
    tip_adi      VARCHAR(30) NOT NULL UNIQUE,
    kapasite     INT NOT NULL CHECK (kapasite > 0),
    aciklama     TEXT,
    temel_fiyat  NUMERIC(10,2) NOT NULL CHECK (temel_fiyat >= 0)
);

CREATE TABLE oda (
    oda_id   SERIAL PRIMARY KEY,
    oda_no   VARCHAR(10) NOT NULL UNIQUE,
    kat      INT NOT NULL,
    tip_id   INT NOT NULL REFERENCES oda_tipi(tip_id),
    durum    VARCHAR(20) NOT NULL DEFAULT 'bos'
             CHECK (durum IN ('bos','dolu','temizlikte','bakimda'))
);

CREATE TABLE sezon_fiyati (
    sezon_id       SERIAL PRIMARY KEY,
    tip_id         INT NOT NULL REFERENCES oda_tipi(tip_id),
    baslangic      DATE NOT NULL,
    bitis          DATE NOT NULL,
    gecelik_fiyat  NUMERIC(10,2) NOT NULL CHECK (gecelik_fiyat >= 0),
    CHECK (bitis >= baslangic)
);

CREATE TABLE misafir (
    misafir_id    SERIAL PRIMARY KEY,
    ad            VARCHAR(50) NOT NULL,
    soyad         VARCHAR(50) NOT NULL,
    kimlik_no     VARCHAR(20) NOT NULL UNIQUE,
    telefon       VARCHAR(20),
    eposta        VARCHAR(100) NOT NULL UNIQUE,
    dogum_tarihi  DATE
);

CREATE TABLE personel (
    personel_id       SERIAL PRIMARY KEY,
    ad                VARCHAR(50) NOT NULL,
    soyad             VARCHAR(50) NOT NULL,
    gorev             VARCHAR(20) NOT NULL
                      CHECK (gorev IN ('resepsiyon','kat_gorevlisi','yonetici')),
    ise_giris_tarihi  DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE kullanici (
    kullanici_id  SERIAL PRIMARY KEY,
    eposta        VARCHAR(100) NOT NULL UNIQUE,
    sifre_hash    VARCHAR(255) NOT NULL,
    rol           VARCHAR(20) NOT NULL
                  CHECK (rol IN ('misafir','resepsiyon','yonetici')),
    misafir_id    INT UNIQUE REFERENCES misafir(misafir_id),
    personel_id   INT UNIQUE REFERENCES personel(personel_id),
    CHECK (
        (rol = 'misafir' AND misafir_id IS NOT NULL AND personel_id IS NULL) OR
        (rol <> 'misafir' AND personel_id IS NOT NULL AND misafir_id IS NULL)
    )
);

CREATE TABLE rezervasyon (
    rezervasyon_id    SERIAL PRIMARY KEY,
    misafir_id        INT NOT NULL REFERENCES misafir(misafir_id),
    oda_id            INT NOT NULL REFERENCES oda(oda_id),
    giris_tarihi      DATE NOT NULL,
    cikis_tarihi      DATE NOT NULL,
    kisi_sayisi       INT NOT NULL CHECK (kisi_sayisi > 0),
    durum             VARCHAR(20) NOT NULL DEFAULT 'beklemede'
                      CHECK (durum IN ('beklemede','onayli','iptal','tamamlandi')),
    olusturma_tarihi  TIMESTAMP NOT NULL DEFAULT NOW(),
    CHECK (cikis_tarihi > giris_tarihi)
);

CREATE TABLE konaklama (
    konaklama_id    SERIAL PRIMARY KEY,
    rezervasyon_id  INT NOT NULL UNIQUE REFERENCES rezervasyon(rezervasyon_id),
    gercek_giris    TIMESTAMP NOT NULL DEFAULT NOW(),
    gercek_cikis    TIMESTAMP,
    personel_id     INT NOT NULL REFERENCES personel(personel_id),
    CHECK (gercek_cikis IS NULL OR gercek_cikis >= gercek_giris)
);

CREATE TABLE ek_hizmet (
    hizmet_id    SERIAL PRIMARY KEY,
    hizmet_adi   VARCHAR(50) NOT NULL UNIQUE,
    birim_fiyat  NUMERIC(10,2) NOT NULL CHECK (birim_fiyat >= 0)
);

CREATE TABLE konaklama_hizmeti (
    kh_id         SERIAL PRIMARY KEY,
    konaklama_id  INT NOT NULL REFERENCES konaklama(konaklama_id),
    hizmet_id     INT NOT NULL REFERENCES ek_hizmet(hizmet_id),
    adet          INT NOT NULL CHECK (adet > 0),
    tarih         DATE NOT NULL DEFAULT CURRENT_DATE
);

CREATE TABLE odeme (
    odeme_id      SERIAL PRIMARY KEY,
    konaklama_id  INT NOT NULL REFERENCES konaklama(konaklama_id),
    tutar         NUMERIC(10,2) NOT NULL CHECK (tutar > 0),
    odeme_turu    VARCHAR(10) NOT NULL CHECK (odeme_turu IN ('nakit','kart')),
    tarih         TIMESTAMP NOT NULL DEFAULT NOW()
);

CREATE TABLE temizlik_kaydi (
    temizlik_id  SERIAL PRIMARY KEY,
    oda_id       INT NOT NULL REFERENCES oda(oda_id),
    personel_id  INT NOT NULL REFERENCES personel(personel_id),
    tarih        DATE NOT NULL DEFAULT CURRENT_DATE,
    durum        VARCHAR(20) NOT NULL DEFAULT 'bekliyor'
                 CHECK (durum IN ('bekliyor','tamamlandi'))
);

CREATE TABLE islem_log (
    log_id      SERIAL PRIMARY KEY,
    tablo_adi   VARCHAR(50) NOT NULL,
    islem       VARCHAR(10) NOT NULL,
    kayit_id    INT,
    aciklama    TEXT,
    zaman       TIMESTAMP NOT NULL DEFAULT NOW()
);