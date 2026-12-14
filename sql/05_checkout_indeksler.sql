CREATE OR REPLACE PROCEDURE sp_checkin(
    p_rezervasyon_id INT,
    p_personel_id INT
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_durum VARCHAR;
BEGIN
    SELECT durum INTO v_durum
    FROM rezervasyon
    WHERE rezervasyon_id = p_rezervasyon_id
    FOR UPDATE;

    IF v_durum IS NULL THEN
        RAISE EXCEPTION 'Rezervasyon % bulunamadi', p_rezervasyon_id;
    END IF;

    IF v_durum NOT IN ('beklemede', 'onayli') THEN
        RAISE EXCEPTION 'Rezervasyon % icin check-in yapilamaz, durum: %', p_rezervasyon_id, v_durum;
    END IF;

    UPDATE rezervasyon SET durum = 'onayli' WHERE rezervasyon_id = p_rezervasyon_id;

    INSERT INTO konaklama (rezervasyon_id, personel_id)
    VALUES (p_rezervasyon_id, p_personel_id);
END;
$$;

CREATE OR REPLACE PROCEDURE sp_checkout(
    p_konaklama_id INT,
    p_odeme_turu VARCHAR
)
LANGUAGE plpgsql
AS $$
DECLARE
    v_cikis TIMESTAMP;
    v_rezervasyon_id INT;
    v_tutar NUMERIC;
BEGIN
    SELECT k.gercek_cikis, k.rezervasyon_id
    INTO v_cikis, v_rezervasyon_id
    FROM konaklama k
    WHERE k.konaklama_id = p_konaklama_id
    FOR UPDATE;

    IF v_rezervasyon_id IS NULL THEN
        RAISE EXCEPTION 'Konaklama % bulunamadi', p_konaklama_id;
    END IF;

    IF v_cikis IS NOT NULL THEN
        RAISE EXCEPTION 'Konaklama % icin check-out zaten yapilmis', p_konaklama_id;
    END IF;

    SELECT t.toplam_tutar INTO v_tutar
    FROM konaklama_toplam_tutar(p_konaklama_id) t;

    UPDATE konaklama
    SET gercek_cikis = NOW()
    WHERE konaklama_id = p_konaklama_id;

    INSERT INTO odeme (konaklama_id, tutar, odeme_turu)
    VALUES (p_konaklama_id, v_tutar, p_odeme_turu);

    UPDATE rezervasyon
    SET durum = 'tamamlandi'
    WHERE rezervasyon_id = v_rezervasyon_id;
EXCEPTION
    WHEN OTHERS THEN
        RAISE NOTICE 'Check-out basarisiz, islem geri alindi: %', SQLERRM;
        RAISE;
END;
$$;

CREATE INDEX IF NOT EXISTS idx_rezervasyon_oda_tarih
ON rezervasyon (oda_id, giris_tarihi, cikis_tarihi);

CREATE INDEX IF NOT EXISTS idx_rezervasyon_giris
ON rezervasyon (giris_tarihi);

CREATE INDEX IF NOT EXISTS idx_rezervasyon_misafir
ON rezervasyon (misafir_id);

CREATE INDEX IF NOT EXISTS idx_konaklama_hizmeti_konaklama
ON konaklama_hizmeti (konaklama_id);