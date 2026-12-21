// MELİMARE HOTEL - Konaklama geçmişi

const gecmisListesi =
    document.getElementById("gecmisListesi");

const gecmisOzet =
    document.getElementById("gecmisOzet");

const toplamKonaklama =
    document.getElementById("toplamKonaklama");

const toplamOdeme =
    document.getElementById("toplamOdeme");

const sonKonaklama =
    document.getElementById("sonKonaklama");

const tabloAlani =
    document.getElementById("tabloAlani");

const bosListe =
    document.getElementById("bosListe");

const yukleniyor =
    document.getElementById("yukleniyor");

// Tablo hücresi oluştur
function hucreOlustur(deger) {

    const hucre = document.createElement("td");

    hucre.textContent = deger ?? "-";

    return hucre;
}

// Konaklama satırı oluştur
function konaklamaSatiriOlustur(konaklama) {

    const satir = document.createElement("tr");

    // Konaklama numarası
    satir.appendChild(
        hucreOlustur(
            "#" + konaklama.konaklama_id
        )
    );

    // Rezervasyon numarası
    satir.appendChild(
        hucreOlustur(
            "#" + konaklama.rezervasyon_id
        )
    );

    // Oda numarası
    satir.appendChild(
        hucreOlustur(konaklama.oda_no)
    );

    // Oda tipi
    satir.appendChild(
        hucreOlustur(
            odaTipiFormatla(konaklama.tip_adi)
        )
    );

    // Gerçek giriş tarihi
    satir.appendChild(
        hucreOlustur(
            tarihGoster(konaklama.gercek_giris)
        )
    );

    // Gerçek çıkış tarihi
    satir.appendChild(
        hucreOlustur(
            tarihGoster(konaklama.gercek_cikis)
        )
    );

    // Misafir sayısı
    satir.appendChild(
        hucreOlustur(konaklama.kisi_sayisi)
    );

    // Toplam ödeme
    satir.appendChild(
        hucreOlustur(
            fiyatFormatla(konaklama.toplam_odeme)
        )
    );

    mobilKartEtiketleriniEkle(satir);

return satir;
}

// Özet kartlarını güncelle
function ozetBilgileriniGoster(konaklamalar) {

    toplamKonaklama.textContent =
        konaklamalar.length;

    // Ödemeleri kuruş üzerinden topla
    const toplamKurus = konaklamalar.reduce(
        function (toplam, konaklama) {

            const tutar = Number(
                konaklama.toplam_odeme
            );

            return toplam + Math.round(tutar * 100);

        }, 0
    );

    toplamOdeme.textContent =
        fiyatFormatla(toplamKurus / 100);

    // Backend sonuçları en yeni çıkıştan başlayarak getirir
    if (konaklamalar.length > 0) {

        sonKonaklama.textContent =
            tarihGoster(
                konaklamalar[0].gercek_cikis
            );

    } else {

        sonKonaklama.textContent = "—";
    }

    gecmisOzet.hidden = false;
}

// Backend üzerinden konaklama geçmişini getir
async function konaklamaGecmisiniYukle() {

    yukleniyor.hidden = false;

    tabloAlani.hidden = true;
    bosListe.hidden = true;
    gecmisOzet.hidden = true;

    gecmisListesi.replaceChildren();

    mesajTemizle("gecmisMesaji");

    try {

        const konaklamalar = await apiIstek(
            "/konaklamalar/gecmisim"
        );

        if (!Array.isArray(konaklamalar)) {

            throw new Error(
                "Konaklama bilgileri alınamadı."
            );
        }

        // Özet bilgilerini hesapla
        ozetBilgileriniGoster(konaklamalar);

        // Geçmiş kayıt yoksa
        if (konaklamalar.length === 0) {

            bosListe.hidden = false;

            return;
        }

        // Konaklamaları tabloya ekle
        konaklamalar.forEach(function (konaklama) {

            const satir =
                konaklamaSatiriOlustur(konaklama);

            gecmisListesi.appendChild(satir);

        });

        tabloAlani.hidden = false;

    } catch (hata) {

        if (hata.status === 403) {

            mesajGoster(
                "gecmisMesaji",
                "Bu sayfaya erişim yetkiniz bulunmamaktadır."
            );

        } else {

            mesajGoster(
                "gecmisMesaji",
                hata.message ||
                "Konaklama geçmişi yüklenemedi."
            );
        }

    } finally {

        yukleniyor.hidden = true;
    }
}

// Sayfa açıldığında çalıştır
if (misafirYetkili) {

    konaklamaGecmisiniYukle();
}