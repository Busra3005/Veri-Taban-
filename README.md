# Melimare Hotel | Otel Rezervasyon ve Konaklama Yönetim Sistemi

Karadeniz Teknik Üniversitesi · Yazılım Mühendisliği · Veri Tabanı ve Yönetimi · 2026–2027

Melimare Hotel, misafirin oda aramasından resepsiyonun ödeme almasına ve odanın yeniden kullanıma açılmasına kadar konaklama sürecini yönetir. PostgreSQL tarih çakışmalarını denetler, gecelik fiyatları hesaplar ve işlem geçmişini tutar.

**13 tablo · 5 saklı prosedür · 4 tetikleyici · 2 görünüm · 3 kullanıcı rolü**

**Tanıtım videosu:** [YouTube üzerinde izle](https://youtu.be/1UyUTGlKV60)

[Kurulum](#kurulum) · [Test hesapları](#test-hesapları) · [Mimari](#mimari) · [Veritabanı](#veritabanı) · [REST API](#rest-api) · [Testler](#testler) · [Performans](#performans) · [Ekip](#ekip)

## Kurulum

### 1. Ortamı hazırlama

| Bileşen | Büşra’nın ortamı | Elifnur’un ortamı |
|---|---|---|
| İşletim sistemi | Ubuntu 22.04.5 LTS | Ubuntu 26.04 |
| Java | 17 | 25 |
| PostgreSQL | 14 | 18 |

Backend Spring Boot 3.4.1 kullanır. Kurulum için JDK, PostgreSQL sunucusu ve istemcisi, PostgreSQL sürümüne uygun `pgcrypto` eklentisi, Bash ve OpenSSL gerekir. Maven Wrapper proje içindedir.

Komutları proje kökünde başlatın. Klasör adı bilgisayarınızda farklı olabilir.

```bash
cd ~/otel-github
java -version
psql --version
```

### 2. Boş veritabanı oluşturma

**Bu adım ilk kurulum içindir.** Çalışan bir `otel` veritabanınız varsa mevcut tabloları ve örnek verileri tekrar yüklemeyin. Yalnızca yeni prosedürler eksikse 3. adımdaki güncelleme yolunu kullanın.

```bash
sudo -u postgres createuser --pwprompt otel_user
sudo -u postgres createdb --owner=otel_user otel
sudo -u postgres psql -d otel -v ON_ERROR_STOP=1 -c 'CREATE EXTENSION IF NOT EXISTS pgcrypto;'
```

İlk komutta belirlediğiniz veritabanı parolasını aşağıdaki bağlantıda ve yerel `.env` dosyasında kullanın.

### 3. SQL betikleri

| Sıra | Dosya | Görevi |
|---|---|---|
| 01 | [01_tablolar.sql](sql/01_tablolar.sql) | Tablolar, anahtarlar ve kısıtlar |
| 02 | [02_triggerlar.sql](sql/02_triggerlar.sql) | Çakışma, oda durumu ve işlem günlüğü |
| 03 | [03_prosedurler.sql](sql/03_prosedurler.sql) | Müsaitlik, konaklama tutarı ve aylık rapor fonksiyonları |
| 04 | [04_viewlar.sql](sql/04_viewlar.sql) | Günlük hareketler ve oda durumu |
| 05 | [05_checkout_indeksler.sql](sql/05_checkout_indeksler.sql) | Giriş, çıkış ve indeksler |
| 06 | [06_ornek_veri.sql](sql/06_ornek_veri.sql) | 20 oda, 50 misafir ve 200 rezervasyon |
| 07 | [07_duzeltmeler.sql](sql/07_duzeltmeler.sql) | Güncel giriş kontrolleri ve test hesapları |
| 09 | [09_prosedur_sarmalayicilar.sql](sql/09_prosedur_sarmalayicilar.sql) | Üç raporlama ve hesaplama prosedürü |

**İlk kurulumda** aşağıdaki komut sekiz dosyayı tek işlemde çalıştırır. Bir hata olursa betiklerin o çalıştırmadaki değişiklikleri geri alınır. 06 numaralı betiği yalnızca bir kez çalıştırın. 08 numaralı performans deneyi kurulumun dışında tutulur.

```bash
psql -X -h localhost -U otel_user -d otel -v ON_ERROR_STOP=1 --single-transaction \
  -f sql/01_tablolar.sql \
  -f sql/02_triggerlar.sql \
  -f sql/03_prosedurler.sql \
  -f sql/04_viewlar.sql \
  -f sql/05_checkout_indeksler.sql \
  -f sql/06_ornek_veri.sql \
  -f sql/07_duzeltmeler.sql \
  -f sql/09_prosedur_sarmalayicilar.sql
```

**01–07 kuruluysa ve yalnızca 09 eksikse** aşağıdaki komut yeterlidir.

```bash
psql -X -h localhost -U otel_user -d otel -v ON_ERROR_STOP=1 \
  --single-transaction -f sql/09_prosedur_sarmalayicilar.sql
```

### 4. Uygulama ayarları

Proje kökünde mevcut ayarları koruyarak örnek dosyayı kopyalayın ve bir JWT anahtarı üretin.

```bash
cp -n .env.example .env
openssl rand -hex 32
```

`.env` dosyasında aşağıdaki iki yer tutucuyu kendi değerlerinizle değiştirin. Gerçek parolaları, JWT anahtarını ve oturum token’larını depoya eklemeyin.

```dotenv
DB_HOST=localhost
DB_NAME=otel
DB_USER=otel_user
DB_PASSWORD=VERITABANI_PAROLANIZ
JWT_SECRET=URETILEN_64_KARAKTERLIK_DEGER
```

### 5. Sunucuyu başlatma

Uygulama, proje kökündeki `.env` dosyasına ve `frontend/` dizinine göreli yollarla erişir. Sunucuyu `backend/` dizininden başlatın.

```bash
cd backend
./mvnw spring-boot:run
```

Maven kuruluysa aynı dizinde `mvn spring-boot:run` da kullanılabilir. Terminalde `Started OtelYonetimApplication` mesajından sonra [giriş sayfasını](http://localhost:8080/login.html) açın.

## Test hesapları

Bu hesaplar yerel geliştirme ve ders gösterimi içindir.

| Rol | E-posta | Test parolası | İşlemler |
|---|---|---|---|
| Misafir | `misafir1@ornek.com` | `Misafir123` | Uygun oda arama, kendi rezervasyonlarını oluşturma, listeleme ve iptal etme, konaklama geçmişi |
| Resepsiyon | `resepsiyon@otel.com` | `Resepsiyon123` | Rezervasyon onayı, giriş, çıkış, hizmet ekleme, ödeme, temizlik ve günlük hareketler |
| Yönetici | `yonetici@otel.com` | `Yonetici123` | Resepsiyon işlemleri, aylık rapor ve oda, oda tipi, sezon fiyatı, ek hizmet, personel yönetimi |

Misafirler [Odalar](http://localhost:8080/misafir/odalar.html) sayfasına, personel [Resepsiyon Paneli](http://localhost:8080/yonetim/dashboard.html) sayfasına yönlendirilir. Yönetici ayrıca [Yönetim](http://localhost:8080/yonetim/yonetici.html) bağlantısını kullanır.

## Mimari

| Dizin | Sorumluluk |
|---|---|
| `frontend/` | HTML, CSS ve JavaScript ile geliştirilen misafir, resepsiyon ve yönetici ekranları |
| `backend/` | Spring Boot REST API, JWT doğrulaması ve rol denetimi |
| `sql/` | Veritabanı şeması, iş kuralları, örnek veri ve performans deneyi |
| `postman/` | Sıralı API istekleri ve otomatik doğrulamalar |
| `er-diyagrami/` | ER diyagramının PNG ve draw.io dosyaları |

Controller katmanı HTTP isteklerini karşılar. Service katmanı tarih, kullanıcı ve iş kurallarını denetler. Repository katmanı JPA ve Spring JDBC üzerinden PostgreSQL’e erişir. Entity sınıfları ilişkisel kayıtları Java nesnelerine eşler.

`RezervasyonService`, müsaitlik, toplam tutar ve aylık rapor isteklerini `OtelProsedurRepository` sınıfına iletir. Repository beş prosedürü `CALL` ile çağırır. Tutar ve aylık rapor çıktılarındaki `p_` önekini kaldırarak arayüzün kullandığı JSON alanlarını korur.

## Veritabanı

Şema üçüncü normal forma (3NF) göre tasarlanmıştır. Oda tipinin kapasitesi ve temel fiyatı tip tablosunda, dönemsel fiyatları ayrı sezon kayıtlarında tutulur. Bir konaklamada birden fazla hizmet kullanılabilir. Ara tablo her kullanımın miktarını ve tarihini saklar.

### ER Diyagramı

![Otel ER Diyagramı](er-diyagrami/Otel_ER_Diyagrami.png)

[ER diyagramını tam boyutta görüntüle](er-diyagrami/Otel_ER_Diyagrami.png)

[Düzenlenebilir draw.io dosyasını indir](er-diyagrami/Otel_ER_Diyagrami.drawio)

### Veritabanı Tabloları

| No | Tablo | Açıklama |
|---:|---|---|
| 1 | `oda_tipi` | Oda tipleri, kapasiteleri ve temel fiyatlar |
| 2 | `oda` | Oda numarası, kat, tip ve durum bilgileri |
| 3 | `sezon_fiyati` | Tarih aralığına göre gecelik fiyatlar |
| 4 | `misafir` | Misafir kimlik ve iletişim bilgileri |
| 5 | `kullanici` | Kullanıcı hesapları ve yetki bilgileri |
| 6 | `personel` | Personel bilgileri ve görevleri |
| 7 | `rezervasyon` | Rezervasyon bilgileri ve durumları |
| 8 | `konaklama` | Gerçek giriş ve çıkış bilgileri |
| 9 | `ek_hizmet` | Ek hizmetler ve birim fiyatları |
| 10 | `konaklama_hizmeti` | Konaklamalarda kullanılan ek hizmetler |
| 11 | `odeme` | Ödeme tutarı, türü ve tarihi |
| 12 | `temizlik_kaydi` | Oda temizlik görevleri |
| 13 | `islem_log` | Veritabanı işlem geçmişi |

### Beş saklı prosedür

| Prosedür | Davranış |
|---|---|
| `sp_bos_odalari_listele` | Giriş ve çıkış tarihleri ile isteğe bağlı oda tipini alır. Sonucu `INOUT refcursor` üzerinden döndürür. |
| `sp_konaklama_toplam_tutar` | Konaklama, ek hizmet ve toplam ücretleri ayrı OUT alanlarında verir. |
| `sp_aylik_rapor` | Yıl ve aya göre oda sayısını, dolu oda gecelerini, doluluk yüzdesini ve geliri döndürür. |
| `sp_checkin` | Rezervasyonu, tarihleri, personel yetkisini ve oda durumunu denetleyerek konaklama açar. |
| `sp_checkout` | Konaklamayı kilitler, tutarı hesaplar, çıkışı ve ödemeyi kaydeder, rezervasyonu tamamlar. |

İlk üç prosedür sırasıyla `bos_odalari_listele`, `konaklama_toplam_tutar` ve `aylik_rapor` fonksiyonlarını çağırır. Müsaitlik sorgusunda imleç aynı bağlantı ve işlem içinde açılır, okunur ve kapatılır. Java tarafında bu sınırı `@Transactional(readOnly = true)` sağlar.

Aşağıdaki örnekleri aynı PostgreSQL oturumunda çalıştırın. Oda tipi için `NULL` tüm tipleri kapsar. Tutar örneği mevcut ilk konaklamayı seçer.

```sql
BEGIN;
CALL sp_bos_odalari_listele(CURRENT_DATE, CURRENT_DATE + 1, NULL, 'bos_odalar');
FETCH ALL FROM bos_odalar;
CLOSE bos_odalar;
COMMIT;

CALL sp_aylik_rapor(2026, 11, NULL, NULL, NULL, NULL);
```

```sql
-- psql içinde, en az bir konaklama kaydı varsa
SELECT MIN(konaklama_id) AS ornek_id FROM konaklama \gset
CALL sp_konaklama_toplam_tutar(:ornek_id, NULL, NULL, NULL);
```

### Dört tetikleyici ve iki görünüm

| Nesne | Görev |
|---|---|
| `trg_rezervasyon_cakisma` | Ekleme ve güncelleme öncesinde aynı odadaki bekleyen veya onaylı rezervasyonlarla tarih çakışmasını denetler. |
| `trg_konaklama_oda_durumu` | Girişte odayı `dolu`, çıkışta `temizlikte` durumuna geçirir. |
| `trg_rezervasyon_log` | Rezervasyon ekleme, güncelleme ve silme işlemlerini `islem_log` tablosuna yazar. |
| `trg_odeme_log` | Ödeme değişikliklerini aynı günlüğe yazar. |
| `v_bugun_giris_cikis` | Bugün için planlanan giriş ve çıkışları listeler. |
| `v_oda_durumu` | Oda durumunu ve tamamlanan son temizlik tarihini gösterir. |

Çıkış günü konaklanan gecelere dahil edilmez. Yeni giriş mevcut çıkıştan önce ve yeni çıkış mevcut girişten sonraysa aralıklar örtüşür. Tek başına aynı çıkış ve giriş tarihini paylaşmak çakışma oluşturmaz.

### Ücret ve doluluk hesabı

Her gece için ilgili sezon fiyatı kullanılır. Eşleşme yoksa oda tipinin temel fiyatı geçerlidir. Hizmet bedeli, adet ile birim fiyatın çarpımından hesaplanır. Oda kartları temel fiyatı gösterir. Örneğin 23–25 Aralık 2026 tarihli standart oda konaklamasında iki gece için 2 × 2.100 TL = 4.200 TL hesaplanmıştır.

Doluluk hesabı, onaylı ve tamamlanmış rezervasyonların ilgili aya düşen gecelerini dikkate alır. Payda, bakım dışındaki oda sayısı ile ayın gün sayısının çarpımıdır. Gelir hesabında ödeme tarihi esas alınır.

## REST API

Sunucu adresi (aşağıdaki yollar `/api` önekini içerir)

```text
http://localhost:8080
```

Girişten alınan JWT, korumalı isteklere `Authorization: Bearer <token>` başlığıyla eklenir. Token bulunmadığında `401`, rol yetkisi yetersiz olduğunda `403` beklenir. Aynı e-posta ile tekrar kayıt denemesi `409` döndürür.

<details>
<summary><strong>01. Kimlik Doğrulama</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| POST | `/api/auth/login` | Kullanıcı girişi |
| POST | `/api/auth/register` | Misafir kaydı |

</details>

<details>
<summary><strong>02. Oda İşlemleri</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/odalar` | Tüm odaları listele |
| GET | `/api/odalar/{id}` | Oda detayını getir |
| GET | `/api/odalar/musait` | Müsait odaları listele |
| POST | `/api/odalar` | Oda oluştur |
| PUT | `/api/odalar/{id}` | Oda güncelle |
| DELETE | `/api/odalar/{id}` | Oda sil |

</details>

<details>
<summary><strong>03. Rezervasyon İşlemleri</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/rezervasyonlar` | Rezervasyonları listele |
| GET | `/api/rezervasyonlar/benim` | Kullanıcının rezervasyonlarını getir |
| POST | `/api/rezervasyonlar` | Rezervasyon oluştur |
| PUT | `/api/rezervasyonlar/{id}/onayla` | Rezervasyonu onayla |
| PUT | `/api/rezervasyonlar/{id}/iptal` | Rezervasyonu iptal et |
| POST | `/api/rezervasyonlar/{id}/checkin` | Konaklama başlat |

</details>

<details>
<summary><strong>04. Konaklama İşlemleri</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/konaklamalar/aktif` | Aktif konaklamaları getir |
| GET | `/api/konaklamalar/gecmisim` | Konaklama geçmişini getir |
| GET | `/api/konaklamalar/{id}/tutar` | Toplam tutarı hesapla |
| POST | `/api/konaklamalar/{id}/checkout` | Konaklamayı tamamla |
| POST | `/api/konaklamalar/{id}/hizmetler` | Ek hizmet ekle |
| GET | `/api/konaklamalar/{id}/hizmetler` | Ek hizmetleri listele |

</details>

<details>
<summary><strong>05. Oda Tipleri</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/oda-tipleri` | Oda tiplerini listele |
| GET | `/api/oda-tipleri/{id}` | Oda tipi getir |
| POST | `/api/oda-tipleri` | Oda tipi oluştur |
| PUT | `/api/oda-tipleri/{id}` | Oda tipi güncelle |
| DELETE | `/api/oda-tipleri/{id}` | Oda tipi sil |

</details>

<details>
<summary><strong>06. Sezon Fiyatları</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/sezon-fiyatlari` | Sezon fiyatlarını listele |
| GET | `/api/sezon-fiyatlari/{id}` | Sezon fiyatı getir |
| GET | `/api/sezon-fiyatlari/tip/{tipId}` | Oda tipine göre fiyatları getir |
| POST | `/api/sezon-fiyatlari` | Sezon fiyatı oluştur |
| PUT | `/api/sezon-fiyatlari/{id}` | Sezon fiyatı güncelle |
| DELETE | `/api/sezon-fiyatlari/{id}` | Sezon fiyatı sil |

</details>

<details>
<summary><strong>07. Ek Hizmetler</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/ek-hizmetler` | Ek hizmetleri listele |
| GET | `/api/ek-hizmetler/{id}` | Ek hizmet getir |
| POST | `/api/ek-hizmetler` | Ek hizmet oluştur |
| PUT | `/api/ek-hizmetler/{id}` | Ek hizmet güncelle |
| DELETE | `/api/ek-hizmetler/{id}` | Ek hizmet sil |

</details>

<details>
<summary><strong>08. Personel İşlemleri</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/personeller` | Personelleri listele |
| GET | `/api/personeller/{id}` | Personel getir |
| GET | `/api/personeller/gorev/{gorev}` | Göreve göre personel getir |
| POST | `/api/personeller` | Personel oluştur |
| PUT | `/api/personeller/{id}` | Personel güncelle |
| DELETE | `/api/personeller/{id}` | Personel sil |

</details>

<details>
<summary><strong>09. Temizlik İşlemleri</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/temizlik` | Temizlik kayıtlarını listele |
| GET | `/api/temizlik/bekleyen` | Bekleyen görevleri getir |
| GET | `/api/temizlik/oda/{odaId}` | Odaya ait kayıtları getir |
| POST | `/api/temizlik` | Temizlik görevi oluştur |
| PUT | `/api/temizlik/{id}/tamamla` | Görevi tamamla |

</details>

<details>
<summary><strong>10. Raporlar ve Görünümler</strong></summary>

| Metot | Endpoint | Açıklama |
|---|---|---|
| GET | `/api/raporlar/aylik` | Aylık doluluk ve gelir raporu |
| GET | `/api/view/bugun-hareketler` | Günlük giriş ve çıkış hareketleri |
| GET | `/api/view/oda-temizlik` | Oda durumları ve temizlik bilgileri |

</details>

---
## Testler

### Postman koleksiyonu

1. Yerel test veritabanını ve Spring Boot uygulamasını başlatın. Koleksiyon kayıt, rezervasyon, konaklama, ödeme ve temizlik verileri oluşturur.
2. [OtelRezervasyon.postman_collection.json](postman/OtelRezervasyon.postman_collection.json) dosyasını Postman’a aktarın. Koleksiyondaki `baseUrl` değerini `http://localhost:8080/api` olarak kontrol edin.
3. **Run collection** ekranında **No environment**, 1 tur ve 0 ms gecikme seçin. Yedi klasördeki 30 isteği sırasını değiştirmeden çalıştırın. Sonraki istekler oturum token’larını ve önceki adımlarda oluşturulan kayıt kimliklerini kullanır.

**27 Aralık 2026 tarihli yerel çalıştırma** kimlik doğrulama, odalar, rezervasyonlar, konaklama, temizlik, raporlar ve güvenlik testlerini kapsar.

| İstek | Başarılı doğrulama | Başarısız | Atlanan | Toplam süre | Ortalama yanıt |
|---:|---:|---:|---:|---:|---:|
| 30 | 47 / 47 | 0 | 0 | 2,183 sn | 21 ms |

Bir istek birden fazla doğrulama içerebilir. Tekrarlanan e-posta gibi olumsuz senaryolarda beklenen hata yanıtı testi başarılı kılar.

### Prosedür ve arayüz kontrolleri

Aşağıdaki sonuçlar aynı yerel test ortamında gözlenmiştir. Kurulum tarihi, rezervasyonlar ve önceki testler değiştikçe kayıt kimlikleri ve tutarlar farklılaşabilir.

| Senaryo | Gözlenen sonuç |
|---|---|
| 28–30 Aralık 2026 müsaitlik sorgusu | SQL çıktısında 7 standart, 5 deluxe ve 3 suit olmak üzere 15 oda |
| Kasım 2026 yönetici raporu | SQL ve panelde 20 oda, 119 dolu oda gecesi, %19,83 doluluk ve 305.300 TL gelir |
| Konaklama 127 | Tutar API’si HTTP 200 ile 4.200 TL konaklama ve 0 TL hizmet bedeli döndürdü. |
| Kartla çıkış ve temizlik | Oda 102, `dolu → temizlikte → bos` sırasını izledi. Son temizlik tarihi 26.12.2026 oldu. |
| Ek hizmet yönetimi | Bisiklet Kiralama 250 TL ile eklendi, listelendi, 350 TL’ye güncellendi ve silindi. |
| Rezervasyon çakışması | Oda kimliği 3 için mevcut 27 Aralık–1 Ocak kaydıyla örtüşen 28–30 Aralık denemesi tetikleyici tarafından reddedildi. |

### Başarısız çıkış ve ROLLBACK

Ödeme tablosu yalnızca `nakit` ve `kart` kabul eder. 27 Aralık’taki testte geçici rezervasyon 217 ve konaklama 132 açıldı. `sp_checkout(132, 'cek')` çağrısı, 2.100 TL’lik ödeme eklenirken `odeme_odeme_turu_check` kısıtına takıldı. `ROLLBACK TO SAVEPOINT` sonrasında aynı kayıtlar karşılaştırıldı.

| Kontrol | Çıkış öncesi | Geri alma sonrası |
|---|---|---|
| Oda 101 | dolu | dolu |
| Rezervasyon 217 | onayli | onayli |
| Gerçek çıkış | NULL | NULL |
| Konaklama 132 için ödeme sayısı | 0 | 0 |
| Toplam işlem günlüğü satırı | 365 | 365 |

Son `ROLLBACK` geçici rezervasyonu ve konaklamayı kaldırdı. İki kimlik için de sorgular sıfır satır döndürdü. Günlük kontrolü toplam satır sayısını karşılaştırır.

<details>
<summary>Deneyi psql ile ayrı bir test veritabanında tekrarlama</summary>

Aşağıdaki örneği yeni bir psql oturumunda adım adım uygulayın. En az bir misafir, bir resepsiyon görevlisi ve bugün için boş ve uygun bir oda gerekir. İlk sorgu satır döndürmezse `ROLLBACK;` çalıştırıp durun. Seri numaraları geri alma sonrasında ilerlemiş olabilir.

```sql
BEGIN;
SELECT b.oda_id AS oda, m.misafir_id AS misafir, p.personel_id AS personel
FROM bos_odalari_listele(CURRENT_DATE, CURRENT_DATE + 1, NULL) b
JOIN oda o ON o.oda_id = b.oda_id
CROSS JOIN misafir m
CROSS JOIN personel p
WHERE o.durum = 'bos' AND p.gorev = 'resepsiyon'
ORDER BY b.oda_id, m.misafir_id, p.personel_id
LIMIT 1 \gset

INSERT INTO rezervasyon
    (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES (:misafir, :oda, CURRENT_DATE, CURRENT_DATE + 1, 1, 'onayli')
RETURNING rezervasyon_id AS rez \gset
CALL sp_checkin(:rez, :personel);
SELECT konaklama_id AS kon FROM konaklama WHERE rezervasyon_id = :rez \gset

CREATE TEMP VIEW cikis_kontrol AS
SELECT k.konaklama_id, r.rezervasyon_id, o.oda_no, o.durum AS oda_durumu,
       r.durum AS rezervasyon_durumu, k.gercek_cikis,
       (SELECT COUNT(*) FROM odeme WHERE konaklama_id = k.konaklama_id) AS odeme_sayisi,
       (SELECT COUNT(*) FROM islem_log) AS toplam_log
FROM konaklama k
JOIN rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
JOIN oda o ON o.oda_id = r.oda_id
WHERE k.konaklama_id = :kon;

SELECT * FROM cikis_kontrol;
SAVEPOINT checkout_oncesi;
CALL sp_checkout(:kon, 'cek');
```

Ödeme türü hatasından sonra aynı oturumda aşağıdaki komutları uygulayın. Son iki sorgunun da sıfır döndürmesi beklenir.

```sql
ROLLBACK TO SAVEPOINT checkout_oncesi;
SELECT * FROM cikis_kontrol;
ROLLBACK;
SELECT COUNT(*) FROM rezervasyon WHERE rezervasyon_id = :rez;
SELECT COUNT(*) FROM konaklama WHERE konaklama_id = :kon;
```

</details>

## Performans

### İndeksler

| İndeks | İlgili sütunlar |
|---|---|
| `idx_rezervasyon_oda_tarih` | oda_id, giris_tarihi, cikis_tarihi |
| `idx_rezervasyon_giris` | giris_tarihi |
| `idx_rezervasyon_misafir` | misafir_id |
| `idx_konaklama_hizmeti_konaklama` | konaklama_id |

Oda numarası ve misafir e-posta adresi gibi benzersiz alanlarda PostgreSQL tarafından UNIQUE indeksleri oluşturulmaktadır.

### İndeksli ve indekssiz sorgular

[Ölçüm çıktısı](sql/08_explain_sonuc.txt) 500.000 yapay rezervasyon satırı üzerinde alınan `EXPLAIN ANALYZE` sonuçlarını içerir. İndeks oluşturulduktan sonra sorgu planlarında `Parallel Seq Scan` yerine `Bitmap Index Scan` ve `Bitmap Heap Scan` görüldü.

| Sorgu | Dönen satır | İndekssiz | İndeksli |
|---|---:|---:|---:|
| Misafir kimliği 777 | 27 | 10,089 ms | 0,051 ms |
| Oda kimliği 5, Ocak 2026 | 807 | 12,249 ms | 0,529 ms |

Süreler tek çalıştırmaya aittir. Rastgele üretilen veri, donanım ve önbellek koşulları sonuçları etkiler.

> **Dikkat** — [08_explain_analyze.sql](sql/08_explain_analyze.sql) başlangıçta varsa `rez_test` tablosunu siler ve deney sonunda oluşturduğu tabloyu kaldırır. Yalnızca bu deney için ayrılmış boş bir veritabanında çalıştırın.

```bash
sudo -u postgres createdb --owner=otel_user otel_performans && \
  psql -X -h localhost -U otel_user -d otel_performans -v ON_ERROR_STOP=1 -f sql/08_explain_analyze.sql
```

## Ekip

| Ekip üyesi | Katkı |
|---|---|
| **Büşra Yüksekler** | Spring Boot backend, REST API, JWT ve yetkilendirme, prosedür entegrasyonu, ER diyagramı, ana sayfa, kayıt ve giriş, misafir arayüzü, mobil uyumluluk ve Postman testleri |
| **Elifnur Özer** | PostgreSQL tasarımı, SQL betikleri, tetikleyiciler, fonksiyonlar, prosedürler, görünümler, indeksler, örnek veriler, performans analizi, resepsiyon ve yönetici arayüzleri |
