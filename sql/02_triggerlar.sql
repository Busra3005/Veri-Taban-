
CREATE OR REPLACE FUNCTION rezervasyon_cakisma_kontrol()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.durum IN ('iptal', 'tamamlandi') THEN
        RETURN NEW;
    END IF;

    IF EXISTS (
        SELECT 1
        FROM rezervasyon r
        WHERE r.oda_id = NEW.oda_id
          AND r.durum IN ('beklemede', 'onayli')
          AND r.rezervasyon_id <> COALESCE(NEW.rezervasyon_id, -1)
          AND NEW.giris_tarihi < r.cikis_tarihi
          AND NEW.cikis_tarihi > r.giris_tarihi
    ) THEN
        RAISE EXCEPTION 'Oda % bu tarih araliginda zaten rezerve edilmis', NEW.oda_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_rezervasyon_cakisma
BEFORE INSERT OR UPDATE ON rezervasyon
FOR EACH ROW EXECUTE FUNCTION rezervasyon_cakisma_kontrol();

CREATE OR REPLACE FUNCTION konaklama_oda_durumu()
RETURNS TRIGGER AS $$
DECLARE
    v_oda_id INT;
BEGIN
    SELECT oda_id INTO v_oda_id
    FROM rezervasyon
    WHERE rezervasyon_id = NEW.rezervasyon_id;

    IF TG_OP = 'INSERT' THEN
        UPDATE oda SET durum = 'dolu' WHERE oda_id = v_oda_id;
    ELSIF TG_OP = 'UPDATE'
          AND OLD.gercek_cikis IS NULL
          AND NEW.gercek_cikis IS NOT NULL THEN
        UPDATE oda SET durum = 'temizlikte' WHERE oda_id = v_oda_id;
    END IF;

    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_konaklama_oda_durumu
AFTER INSERT OR UPDATE ON konaklama
FOR EACH ROW EXECUTE FUNCTION konaklama_oda_durumu();

CREATE OR REPLACE FUNCTION islem_log_yaz()
RETURNS TRIGGER AS $$
DECLARE
    v_id INT;
    v_aciklama TEXT;
BEGIN
    IF TG_TABLE_NAME = 'rezervasyon' THEN
        IF TG_OP = 'DELETE' THEN
            v_id := OLD.rezervasyon_id;
            v_aciklama := 'Rezervasyon silindi, durum: ' || OLD.durum;
        ELSIF TG_OP = 'UPDATE' THEN
            v_id := NEW.rezervasyon_id;
            v_aciklama := 'Rezervasyon guncellendi, durum: ' || OLD.durum || ' -> ' || NEW.durum;
        ELSE
            v_id := NEW.rezervasyon_id;
            v_aciklama := 'Rezervasyon olusturuldu, durum: ' || NEW.durum;
        END IF;
    ELSE
        IF TG_OP = 'DELETE' THEN
            v_id := OLD.odeme_id;
            v_aciklama := 'Odeme silindi, tutar: ' || OLD.tutar;
        ELSIF TG_OP = 'UPDATE' THEN
            v_id := NEW.odeme_id;
            v_aciklama := 'Odeme guncellendi, tutar: ' || OLD.tutar || ' -> ' || NEW.tutar;
        ELSE
            v_id := NEW.odeme_id;
            v_aciklama := 'Odeme alindi, tutar: ' || NEW.tutar;
        END IF;
    END IF;

    INSERT INTO islem_log (tablo_adi, islem, kayit_id, aciklama)
    VALUES (TG_TABLE_NAME, TG_OP, v_id, v_aciklama);

    IF TG_OP = 'DELETE' THEN
        RETURN OLD;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_rezervasyon_log
AFTER INSERT OR UPDATE OR DELETE ON rezervasyon
FOR EACH ROW EXECUTE FUNCTION islem_log_yaz();

CREATE TRIGGER trg_odeme_log
AFTER INSERT OR UPDATE OR DELETE ON odeme
FOR EACH ROW EXECUTE FUNCTION islem_log_yaz();