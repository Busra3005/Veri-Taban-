package com.otel.yonetim.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Repository
public class OtelProsedurRepository {

    private final JdbcTemplate jdbcTemplate;

    public OtelProsedurRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // Müsait odaları listeleme
    public List<Map<String, Object>> musaitOdalariListele(
            LocalDate giris,
            LocalDate cikis,
            Integer tipId) {

        String sql = "SELECT * FROM bos_odalari_listele(?, ?, ?)";

        return jdbcTemplate.queryForList(
                sql,
                Date.valueOf(giris),
                Date.valueOf(cikis),
                tipId
        );
    }

    // Konaklama toplam tutarı
    public Map<String, Object> konaklamaToplamTutar(
            Integer konaklamaId) {

        String sql = "SELECT * FROM konaklama_toplam_tutar(?)";

        return jdbcTemplate.queryForMap(sql, konaklamaId);
    }

    // Aylık doluluk ve gelir raporu
    public Map<String, Object> aylikDolulukGelirRaporu(
            int yil, int ay) {

        String sql = "SELECT * FROM aylik_rapor(?, ?)";

        return jdbcTemplate.queryForMap(sql, yil, ay);
    }

    // Bugünkü giriş ve çıkışlar
    public List<Map<String, Object>> bugunGirisCikisListesi() {

        return jdbcTemplate.queryForList(
                "SELECT * FROM v_bugun_giris_cikis"
        );
    }

    // Oda durumu ve temizlik bilgileri
    public List<Map<String, Object>> odaDurumTemizlikListesi() {

        return jdbcTemplate.queryForList(
                "SELECT * FROM v_oda_durumu"
        );
    }

    // Check-in işlemi
    public void checkinIslemiYap(
            Integer rezervasyonId,
            Integer personelId) {

        jdbcTemplate.update(
                "CALL sp_checkin(?, ?)",
                rezervasyonId,
                personelId
        );
    }

    // Check-out işlemi
    public void checkoutIslemiYap(
            Integer konaklamaId,
            String odemeTuru) {

        jdbcTemplate.update(
                "CALL sp_checkout(?, ?)",
                konaklamaId,
                odemeTuru
        );
    }
}