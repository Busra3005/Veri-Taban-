CREATE OR REPLACE PROCEDURE sp_checkin(
    p_rezervasyon_id INT,
    p_personel_id INT
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_durum VARCHAR;
    v_oda_id INT;
    v_giris DATE;
    v_cikis DATE;
    v_oda_durum VARCHAR;
    v_gorev VARCHAR;
BEGIN
    SELECT durum, oda_id, giris_tarihi, cikis_tarihi
    INTO v_durum, v_oda_id, v_giris, v_cikis
    FROM rezervasyon
    WHERE rezervasyon_id = p_rezervasyon_id
    FOR UPDATE;

    IF v_durum IS NULL THEN
        RAISE EXCEPTION 'Rezervasyon % bulunamadi', p_rezervasyon_id;
    END IF;

    IF v_durum <> 'onayli' THEN
        RAISE EXCEPTION 'Rezervasyon % onayli degil, check-in yapilamaz (durum: %)', p_rezervasyon_id, v_durum;
    END IF;

    IF CURRENT_DATE < v_giris THEN
        RAISE EXCEPTION 'Check-in icin erken: giris tarihi %', v_giris;
    END IF;

    IF CURRENT_DATE >= v_cikis THEN
        RAISE EXCEPTION 'Rezervasyonun cikis tarihi (%) gecmis, check-in yapilamaz', v_cikis;
    END IF;

    IF EXISTS (SELECT 1 FROM konaklama WHERE rezervasyon_id = p_rezervasyon_id) THEN
        RAISE EXCEPTION 'Rezervasyon % icin check-in zaten yapilmis', p_rezervasyon_id;
    END IF;

    SELECT gorev INTO v_gorev FROM personel WHERE personel_id = p_personel_id;

    IF v_gorev IS NULL OR v_gorev NOT IN ('resepsiyon', 'yonetici') THEN
        RAISE EXCEPTION 'Personel % check-in yapmaya yetkili degil', p_personel_id;
    END IF;

    SELECT durum INTO v_oda_durum FROM oda WHERE oda_id = v_oda_id FOR UPDATE;

    IF v_oda_durum <> 'bos' THEN
        RAISE EXCEPTION 'Oda % su an bos degil (durum: %)', v_oda_id, v_oda_durum;
    END IF;

    INSERT INTO konaklama (rezervasyon_id, personel_id)
    VALUES (p_rezervasyon_id, p_personel_id);
END;
$$;

CREATE EXTENSION IF NOT EXISTS pgcrypto;

INSERT INTO kullanici (eposta, sifre_hash, rol, personel_id)
SELECT 'yonetici@otel.com', crypt('Yonetici123', gen_salt('bf', 10)), 'yonetici', personel_id
FROM personel
WHERE ad = 'Mehmet' AND soyad = 'Yildiz'
ON CONFLICT DO NOTHING;

INSERT INTO kullanici (eposta, sifre_hash, rol, personel_id)
SELECT 'resepsiyon@otel.com', crypt('Resepsiyon123', gen_salt('bf', 10)), 'resepsiyon', personel_id
FROM personel
WHERE ad = 'Ayse' AND soyad = 'Demir'
ON CONFLICT DO NOTHING;

INSERT INTO kullanici (eposta, sifre_hash, rol, misafir_id)
SELECT eposta, crypt('Misafir123', gen_salt('bf', 10)), 'misafir', misafir_id
FROM misafir
WHERE eposta = 'misafir1@ornek.com'
ON CONFLICT DO NOTHING;