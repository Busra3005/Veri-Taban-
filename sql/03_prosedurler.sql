CREATE OR REPLACE FUNCTION bos_odalari_listele(
    p_giris DATE,
    p_cikis DATE,
    p_tip_id INT DEFAULT NULL
)
RETURNS TABLE (
    oda_id INT,
    oda_no VARCHAR,
    kat INT,
    tip_adi VARCHAR,
    kapasite INT,
    temel_fiyat NUMERIC
) AS $$
BEGIN
    IF p_cikis <= p_giris THEN
        RAISE EXCEPTION 'Cikis tarihi giris tarihinden sonra olmali';
    END IF;

    RETURN QUERY
    SELECT o.oda_id, o.oda_no, o.kat, t.tip_adi, t.kapasite, t.temel_fiyat
    FROM oda o
    JOIN oda_tipi t ON t.tip_id = o.tip_id
    WHERE o.durum <> 'bakimda'
      AND (p_tip_id IS NULL OR o.tip_id = p_tip_id)
      AND NOT EXISTS (
          SELECT 1
          FROM rezervasyon r
          WHERE r.oda_id = o.oda_id
            AND r.durum IN ('beklemede', 'onayli')
            AND p_giris < r.cikis_tarihi
            AND p_cikis > r.giris_tarihi
      )
    ORDER BY o.oda_no;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION konaklama_toplam_tutar(p_konaklama_id INT)
RETURNS TABLE (
    konaklama_tutari NUMERIC,
    hizmet_tutari NUMERIC,
    toplam_tutar NUMERIC
) AS $$
DECLARE
    v_konaklama NUMERIC;
    v_hizmet NUMERIC;
BEGIN
    IF NOT EXISTS (SELECT 1 FROM konaklama k WHERE k.konaklama_id = p_konaklama_id) THEN
        RAISE EXCEPTION 'Konaklama % bulunamadi', p_konaklama_id;
    END IF;

    SELECT COALESCE(SUM(COALESCE(sf.gecelik_fiyat, t.temel_fiyat)), 0)
    INTO v_konaklama
    FROM konaklama k
    JOIN rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
    JOIN oda o ON o.oda_id = r.oda_id
    JOIN oda_tipi t ON t.tip_id = o.tip_id
    CROSS JOIN generate_series(r.giris_tarihi, r.cikis_tarihi - 1, INTERVAL '1 day') AS g(gun)
    LEFT JOIN LATERAL (
        SELECT s.gecelik_fiyat
        FROM sezon_fiyati s
        WHERE s.tip_id = t.tip_id
          AND g.gun::DATE BETWEEN s.baslangic AND s.bitis
        ORDER BY s.baslangic DESC
        LIMIT 1
    ) sf ON TRUE
    WHERE k.konaklama_id = p_konaklama_id;

    SELECT COALESCE(SUM(kh.adet * h.birim_fiyat), 0)
    INTO v_hizmet
    FROM konaklama_hizmeti kh
    JOIN ek_hizmet h ON h.hizmet_id = kh.hizmet_id
    WHERE kh.konaklama_id = p_konaklama_id;

    RETURN QUERY SELECT v_konaklama, v_hizmet, v_konaklama + v_hizmet;
END;
$$ LANGUAGE plpgsql;

CREATE OR REPLACE FUNCTION aylik_rapor(p_yil INT, p_ay INT)
RETURNS TABLE (
    toplam_oda BIGINT,
    dolu_oda_geceleri BIGINT,
    doluluk_orani NUMERIC,
    gelir NUMERIC
) AS $$
DECLARE
    v_bas DATE;
    v_son DATE;
    v_oda BIGINT;
    v_dolu BIGINT;
    v_gelir NUMERIC;
BEGIN
    v_bas := make_date(p_yil, p_ay, 1);
    v_son := (v_bas + INTERVAL '1 month')::DATE;

    SELECT COUNT(*) INTO v_oda FROM oda o WHERE o.durum <> 'bakimda';

    SELECT COALESCE(SUM(GREATEST(0, LEAST(r.cikis_tarihi, v_son) - GREATEST(r.giris_tarihi, v_bas))), 0)
    INTO v_dolu
    FROM rezervasyon r
    WHERE r.durum IN ('onayli', 'tamamlandi')
      AND r.giris_tarihi < v_son
      AND r.cikis_tarihi > v_bas;

    SELECT COALESCE(SUM(od.tutar), 0)
    INTO v_gelir
    FROM odeme od
    WHERE od.tarih >= v_bas AND od.tarih < v_son;

    RETURN QUERY
    SELECT v_oda,
           v_dolu,
           CASE WHEN v_oda = 0 THEN 0
                ELSE ROUND(100.0 * v_dolu / (v_oda * (v_son - v_bas)), 2)
           END,
           v_gelir;
END;
$$ LANGUAGE plpgsql;