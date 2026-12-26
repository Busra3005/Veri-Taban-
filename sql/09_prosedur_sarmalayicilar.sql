CREATE OR REPLACE PROCEDURE sp_bos_odalari_listele(
    p_giris DATE,
    p_cikis DATE,
    p_tip_id INT,
    INOUT p_sonuc refcursor DEFAULT 'bos_odalar'
)
LANGUAGE plpgsql
AS $$
BEGIN
    OPEN p_sonuc FOR
    SELECT * FROM bos_odalari_listele(p_giris, p_cikis, p_tip_id);
END;
$$;

CREATE OR REPLACE PROCEDURE sp_konaklama_toplam_tutar(
    p_konaklama_id INT,
    OUT p_konaklama_tutari NUMERIC,
    OUT p_hizmet_tutari NUMERIC,
    OUT p_toplam_tutar NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    SELECT t.konaklama_tutari, t.hizmet_tutari, t.toplam_tutar
    INTO p_konaklama_tutari, p_hizmet_tutari, p_toplam_tutar
    FROM konaklama_toplam_tutar(p_konaklama_id) t;
END;
$$;

CREATE OR REPLACE PROCEDURE sp_aylik_rapor(
    p_yil INT,
    p_ay INT,
    OUT p_toplam_oda BIGINT,
    OUT p_dolu_oda_geceleri BIGINT,
    OUT p_doluluk_orani NUMERIC,
    OUT p_gelir NUMERIC
)
LANGUAGE plpgsql
AS $$
BEGIN
    SELECT r.toplam_oda, r.dolu_oda_geceleri, r.doluluk_orani, r.gelir
    INTO p_toplam_oda, p_dolu_oda_geceleri, p_doluluk_orani, p_gelir
    FROM aylik_rapor(p_yil, p_ay) r;
END;
$$;
