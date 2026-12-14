CREATE OR REPLACE VIEW v_bugun_giris_cikis AS
SELECT 'giris' AS islem_turu,
       r.rezervasyon_id,
       m.ad,
       m.soyad,
       m.telefon,
       o.oda_no,
       r.giris_tarihi,
       r.cikis_tarihi,
       r.kisi_sayisi
FROM rezervasyon r
JOIN misafir m ON m.misafir_id = r.misafir_id
JOIN oda o ON o.oda_id = r.oda_id
WHERE r.giris_tarihi = CURRENT_DATE
  AND r.durum IN ('beklemede', 'onayli')
  AND NOT EXISTS (
      SELECT 1 FROM konaklama k WHERE k.rezervasyon_id = r.rezervasyon_id
  )
UNION ALL
SELECT 'cikis' AS islem_turu,
       r.rezervasyon_id,
       m.ad,
       m.soyad,
       m.telefon,
       o.oda_no,
       r.giris_tarihi,
       r.cikis_tarihi,
       r.kisi_sayisi
FROM rezervasyon r
JOIN misafir m ON m.misafir_id = r.misafir_id
JOIN oda o ON o.oda_id = r.oda_id
JOIN konaklama k ON k.rezervasyon_id = r.rezervasyon_id
WHERE r.cikis_tarihi = CURRENT_DATE
  AND k.gercek_cikis IS NULL;

CREATE OR REPLACE VIEW v_oda_durumu AS
SELECT o.oda_id,
       o.oda_no,
       o.kat,
       t.tip_adi,
       o.durum,
       (SELECT MAX(tk.tarih)
        FROM temizlik_kaydi tk
        WHERE tk.oda_id = o.oda_id
          AND tk.durum = 'tamamlandi') AS son_temizlik_tarihi
FROM oda o
JOIN oda_tipi t ON t.tip_id = o.tip_id;