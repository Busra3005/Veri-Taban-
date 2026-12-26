# Otel Rezervasyon ve Konaklama Yönetim Sistemi

Veritabanı Yönetim Sistemleri dersi dönem projesi. PostgreSQL (13 tablo, 3NF), Spring Boot REST API (JWT ile 3 rol) ve düz HTML/JS/CSS arayüzünden oluşur.

## Ortam

| Bileşen | Sürüm |
|---|---|
| İşletim sistemi | Ubuntu 26.04 |
| Veritabanı | PostgreSQL 18 |
| Java | 25 (Spring Boot 3.4.1, Maven Wrapper dahil) |

## Klasör yapısı

| Klasör | İçerik |
|---|---|
| `sql/` | Şema, trigger, prosedür, view, indeks, örnek veri, EXPLAIN ANALYZE |
| `backend/` | Spring Boot (Entity, Repository, Service, Controller katmanları) |
| `frontend/` | Misafir ve personel arayüzü (backend tarafından sunulur) |
| `postman/` | Postman koleksiyonu (47 test) |
| `er-diyagrami/` | ER diyagramı (`.png` ve `.drawio`) |

## Kurulum

### 1. Veritabanını oluştur

```bash
sudo -u postgres psql -c "create user otel_user with password 'BURAYA_SIFRE_YAZ';"
sudo -u postgres psql -c "create database otel owner otel_user;"
```

### 2. SQL dosyalarını sırayla çalıştır

Proje ana klasöründe:

```bash
export PGPASSWORD='BURAYA_SIFRE_YAZ'
for f in sql/0[1-79]_*.sql; do psql -h localhost -U otel_user -d otel -f "$f"; done
```

Sıra: `01_tablolar`, `02_triggerlar`, `03_prosedurler`, `04_viewlar`, `05_checkout_indeksler`, `06_ornek_veri`, `07_duzeltmeler`.
`06_ornek_veri.sql` yalnızca bir kez çalıştırılmalıdır (tekrar çalıştırılırsa tekrarlanan anahtar hatası verir).
`08_explain_analyze.sql` isteğe bağlıdır (aşağıya bakın).

### 3. Ortam değişkenlerini ayarla

```bash
cp .env.example .env
openssl rand -hex 32
```

`.env` dosyasını aç ve doldur:

```
DB_HOST=localhost
DB_NAME=otel
DB_USER=otel_user
DB_PASSWORD=BURAYA_SIFRE_YAZ
JWT_SECRET=<openssl ile üretilen 64 karakterlik değer>
```

### 4. Sunucuyu başlat

Sunucu `backend` klasöründen başlatılmalıdır (`.env` ve `frontend/` yolları buna göre):

```bash
cd backend
./mvnw spring-boot:run
```

`Started OtelYonetimApplication` yazısı görününce tarayıcıda şu adresi aç:

**http://localhost:8080/login.html**

## Test hesapları

| Rol | E-posta | Şifre |
|---|---|---|
| yonetici | yonetici@otel.com | Yonetici123 |
| resepsiyon | resepsiyon@otel.com | Resepsiyon123 |
| misafir | misafir1@ornek.com | Misafir123 |

Girişten sonra rol otomatik yönlendirilir: misafir `/misafir/odalar.html`, resepsiyon ve yönetici `/yonetim/dashboard.html`. Yönetici panelde ayrıca **Yönetim** bağlantısını görür (aylık rapor, personel, ek hizmetler).

## Veritabanı nesneleri

- **13 tablo:** oda_tipi, oda, sezon_fiyati, misafir, personel, kullanici, rezervasyon, konaklama, ek_hizmet, konaklama_hizmeti, odeme, temizlik_kaydi, islem_log
- **Trigger:** `trg_rezervasyon_cakisma` (aynı odada tarih çakışmasını engeller), `trg_konaklama_oda_durumu` (check-in/out'ta oda durumunu günceller), `trg_rezervasyon_log` ve `trg_odeme_log` (`islem_log`'a kayıt)
- **Fonksiyon:** `bos_odalari_listele`, `konaklama_toplam_tutar`, `aylik_rapor`
- **Prosedür:** `sp_checkin`, `sp_checkout` (tek transaction, hata olursa geri alınır)
- **View:** `v_bugun_giris_cikis`, `v_oda_durumu`
- **İndeksler:** `idx_rezervasyon_oda_tarih`, `idx_rezervasyon_misafir`, `idx_rezervasyon_giris`, `idx_konaklama_hizmeti_konaklama`

### Transaction (ROLLBACK) denemesi

Geçersiz ödeme türüyle check-out denemesi hata verir ve hiçbir kayıt değişmez:

```bash
psql -h localhost -U otel_user -d otel -c "call sp_checkout(<aktif_konaklama_id>, 'cek');"
```

### İndeksli / indeksiz karşılaştırma

```bash
psql -h localhost -U otel_user -d otel -f sql/08_explain_analyze.sql
```

Geçici bir test tablosunda 500.000 satırla iki sorguyu indeks öncesi ve sonrası ölçer, sonunda tabloyu siler. Örnek sonuç `sql/08_explain_sonuc.txt` dosyasındadır (misafire göre arama 10,1 ms → 0,05 ms; oda ve tarih aralığı 12,2 ms → 0,5 ms).

## API ve güvenlik

JWT ile korunan REST API `http://localhost:8080/api` altındadır. Token `POST /api/auth/login` ile alınır ve `Authorization: Bearer <token>` başlığıyla gönderilir.

| Rol | Yetkiler |
|---|---|
| misafir | oda arama, kendi rezervasyonlarını oluşturma/iptal/listeleme, konaklama geçmişi |
| resepsiyon | tüm rezervasyonlar, onay, check-in, check-out, ek hizmet, temizlik, günlük hareketler |
| yonetici | resepsiyonun tüm yetkileri + personel ve aylık rapor |

Yetkisiz rolde `403`, tokensız istekte `401` döner.

## Postman

`postman/OtelRezervasyon.postman_collection.json` dosyasını Postman'e aktarıp sunucu çalışırken **Run collection** ile çalıştırın. Beklenen sonuç: 47 test geçer, 0 kalır.