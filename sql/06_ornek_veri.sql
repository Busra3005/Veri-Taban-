INSERT INTO oda_tipi (tip_adi, kapasite, aciklama, temel_fiyat) VALUES
('standart', 2, 'Cift kisilik standart oda', 1500),
('deluxe', 3, 'Genis deluxe oda, deniz manzarali', 2500),
('suit', 4, 'Oturma alanli suit oda', 4500);

INSERT INTO oda (oda_no, kat, tip_id)
SELECT (((g - 1) / 5 + 1) * 100 + ((g - 1) % 5) + 1)::TEXT,
       (g - 1) / 5 + 1,
       (SELECT tip_id FROM oda_tipi
        WHERE tip_adi = CASE WHEN g <= 10 THEN 'standart'
                             WHEN g <= 17 THEN 'deluxe'
                             ELSE 'suit' END)
FROM generate_series(1, 20) g;

INSERT INTO sezon_fiyati (tip_id, baslangic, bitis, gecelik_fiyat)
SELECT t.tip_id, s.bas, s.bit, ROUND(t.temel_fiyat * s.carpan, 2)
FROM oda_tipi t
CROSS JOIN (VALUES
    (DATE '2026-09-01', DATE '2026-09-30', 1.5),
    (DATE '2026-10-01', DATE '2026-12-19', 1.0),
    (DATE '2026-12-20', DATE '2027-01-05', 1.4),
    (DATE '2027-01-06', DATE '2027-03-31', 0.9)
) AS s(bas, bit, carpan);

INSERT INTO personel (ad, soyad, gorev, ise_giris_tarihi) VALUES
('Mehmet', 'Yildiz', 'yonetici', '2022-03-01'),
('Ayse', 'Demir', 'resepsiyon', '2023-05-15'),
('Can', 'Kaya', 'resepsiyon', '2024-01-10'),
('Zeynep', 'Arslan', 'resepsiyon', '2024-09-01'),
('Fatma', 'Celik', 'kat_gorevlisi', '2023-02-20'),
('Hasan', 'Ozturk', 'kat_gorevlisi', '2023-07-03'),
('Selin', 'Aydin', 'kat_gorevlisi', '2025-04-14');

INSERT INTO ek_hizmet (hizmet_adi, birim_fiyat) VALUES
('Kahvalti', 350),
('Spa', 900),
('Otopark', 150),
('Oda servisi', 400),
('Camasir', 200),
('Havalimani transferi', 1200);

INSERT INTO misafir (ad, soyad, kimlik_no, telefon, eposta, dogum_tarihi)
SELECT (ARRAY['Ahmet','Mehmet','Ayse','Fatma','Ali','Zeynep','Mustafa','Emine','Hasan','Merve'])[(g - 1) % 10 + 1],
       (ARRAY['Yilmaz','Kaya','Demir','Sahin','Celik'])[((g - 1) / 10) % 5 + 1],
       (10000000000 + g)::TEXT,
       '0555' || LPAD(g::TEXT, 7, '0'),
       'misafir' || g || '@ornek.com',
       DATE '1970-01-01' + (g * 173 % 9000)
FROM generate_series(1, 50) g;

DO $$
DECLARE
    v_oda RECORD;
    v_giris DATE;
    v_cikis DATE;
    v_gece INT;
    v_misafir INT;
    v_durum VARCHAR;
    k INT;
BEGIN
    FOR v_oda IN
        SELECT o.oda_id, t.kapasite
        FROM oda o
        JOIN oda_tipi t ON t.tip_id = o.tip_id
        ORDER BY o.oda_id
    LOOP
        v_giris := DATE '2026-09-01' + (v_oda.oda_id % 7);
        FOR k IN 1..10 LOOP
            v_gece := 2 + (v_oda.oda_id + k) % 4;
            v_cikis := v_giris + v_gece;
            v_misafir := 1 + (v_oda.oda_id * 7 + k * 13) % 50;
            v_durum := CASE
                WHEN (v_oda.oda_id + k) % 10 = 0 THEN 'iptal'
                WHEN v_cikis < CURRENT_DATE THEN 'tamamlandi'
                WHEN (v_oda.oda_id + k) % 4 = 0 THEN 'beklemede'
                ELSE 'onayli'
            END;

            INSERT INTO rezervasyon
                (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
            VALUES
                (v_misafir, v_oda.oda_id, v_giris, v_cikis,
                 1 + (v_oda.oda_id + k) % v_oda.kapasite,
                 v_durum, (v_giris - 20)::TIMESTAMP);

            v_giris := v_cikis + 8 + (v_oda.oda_id + k * 3) % 10;
        END LOOP;
    END LOOP;
END $$;

DO $$
DECLARE
    r RECORD;
    v_kon INT;
    v_tutar NUMERIC;
    v_resp INT[];
    v_kat INT[];
BEGIN
    SELECT ARRAY_AGG(personel_id ORDER BY personel_id) INTO v_resp
    FROM personel WHERE gorev = 'resepsiyon';
    SELECT ARRAY_AGG(personel_id ORDER BY personel_id) INTO v_kat
    FROM personel WHERE gorev = 'kat_gorevlisi';

    FOR r IN
        SELECT * FROM rezervasyon WHERE durum = 'tamamlandi' ORDER BY rezervasyon_id
    LOOP
        INSERT INTO konaklama (rezervasyon_id, gercek_giris, gercek_cikis, personel_id)
        VALUES (r.rezervasyon_id,
                r.giris_tarihi + TIME '14:00',
                r.cikis_tarihi + TIME '11:00',
                v_resp[1 + r.rezervasyon_id % array_length(v_resp, 1)])
        RETURNING konaklama_id INTO v_kon;

        IF r.rezervasyon_id % 3 = 0 THEN
            INSERT INTO konaklama_hizmeti (konaklama_id, hizmet_id, adet, tarih)
            VALUES (v_kon, 1, r.kisi_sayisi * (r.cikis_tarihi - r.giris_tarihi), r.giris_tarihi + 1);
        END IF;

        IF r.rezervasyon_id % 5 = 0 THEN
            INSERT INTO konaklama_hizmeti (konaklama_id, hizmet_id, adet, tarih)
            VALUES (v_kon, 2, 1, r.giris_tarihi + 1);
        END IF;

        SELECT toplam_tutar INTO v_tutar FROM konaklama_toplam_tutar(v_kon);

        INSERT INTO odeme (konaklama_id, tutar, odeme_turu, tarih)
        VALUES (v_kon, v_tutar,
                CASE WHEN r.rezervasyon_id % 2 = 0 THEN 'kart' ELSE 'nakit' END,
                r.cikis_tarihi + TIME '11:00');

        INSERT INTO temizlik_kaydi (oda_id, personel_id, tarih, durum)
        VALUES (r.oda_id,
                v_kat[1 + r.rezervasyon_id % array_length(v_kat, 1)],
                r.cikis_tarihi, 'tamamlandi');
    END LOOP;

    UPDATE oda SET durum = 'bos';
END $$;