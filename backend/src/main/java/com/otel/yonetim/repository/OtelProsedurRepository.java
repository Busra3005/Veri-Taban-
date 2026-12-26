package com.otel.yonetim.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class OtelProsedurRepository {

    private final JdbcTemplate jdbcTemplate;

    public OtelProsedurRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // PostgreSQL imleci CALL, FETCH ve CLOSE boyunca aynı bağlantıda kalmalı.
    @Transactional(readOnly = true)
    public List<Map<String, Object>> musaitOdalariListele(
            LocalDate giris, LocalDate cikis, Integer tipId) {

        jdbcTemplate.queryForObject(
                "CALL sp_bos_odalari_listele(?, ?, ?, 'melimare_odalar'::refcursor)",
                String.class, Date.valueOf(giris), Date.valueOf(cikis), tipId
        );
        List<Map<String, Object>> odalar =
                jdbcTemplate.queryForList("FETCH ALL FROM melimare_odalar");
        jdbcTemplate.execute("CLOSE melimare_odalar");
        return odalar;
    }

    public Map<String, Object> konaklamaToplamTutar(Integer konaklamaId) {
        return apiAlanlari(jdbcTemplate.queryForMap(
                "CALL sp_konaklama_toplam_tutar(?, NULL, NULL, NULL)",
                konaklamaId
        ));
    }

    public Map<String, Object> aylikDolulukGelirRaporu(int yil, int ay) {
        return apiAlanlari(jdbcTemplate.queryForMap(
                "CALL sp_aylik_rapor(?, ?, NULL, NULL, NULL, NULL)",
                yil, ay
        ));
    }

    // Prosedürün OUT parametrelerindeki p_ önekini kaldırarak API alanlarını korur.
    private static Map<String, Object> apiAlanlari(Map<String, Object> satir) {
        Map<String, Object> sonuc = new LinkedHashMap<>();
        satir.forEach((ad, deger) ->
                sonuc.put(ad.startsWith("p_") ? ad.substring(2) : ad, deger));
        return sonuc;
    }

    public List<Map<String, Object>> bugunGirisCikisListesi() {
        return jdbcTemplate.queryForList("SELECT * FROM v_bugun_giris_cikis");
    }

    public List<Map<String, Object>> odaDurumTemizlikListesi() {
        return jdbcTemplate.queryForList("SELECT * FROM v_oda_durumu");
    }

    public void checkinIslemiYap(Integer rezervasyonId, Integer personelId) {
        jdbcTemplate.update("CALL sp_checkin(?, ?)", rezervasyonId, personelId);
    }

    public void checkoutIslemiYap(Integer konaklamaId, String odemeTuru) {
        jdbcTemplate.update("CALL sp_checkout(?, ?)", konaklamaId, odemeTuru);
    }
}