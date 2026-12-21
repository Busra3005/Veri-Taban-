// MELİMARE HOTEL - Rezervasyon oluşturma işlemleri

const rezervasyonForm =
    document.getElementById("rezervasyonForm");

const rezervasyonButonu =
    document.getElementById("rezervasyonButonu");

const rezervasyonAlan =
    document.getElementById("rezervasyonAlan");

const bilgiOnay =
    document.getElementById("bilgiOnay");

let secilenOda = null;

// Gece sayısını hesapla
function geceSayisiHesapla(giris, cikis) {

    const girisZamani = Date.parse(giris);
    const cikisZamani = Date.parse(cikis);

    return (cikisZamani - girisZamani) / 86400000;
}

// Seçilen oda bilgilerini kontrol et
function odaBilgileriGecerliMi(oda) {

    if (!oda) {
        return false;
    }

    const bugun = tarihFormatla(new Date());

    const geceSayisi = geceSayisiHesapla(
        oda.girisTarihi,
        oda.cikisTarihi
    );

    return (
        Number.isInteger(oda.odaId) &&
        oda.odaId > 0 &&
        Number.isInteger(oda.kisiSayisi) &&
        oda.kisiSayisi > 0 &&
        oda.kisiSayisi <= Number(oda.kapasite) &&
        oda.girisTarihi >= bugun &&
        Number.isInteger(geceSayisi) &&
        geceSayisi > 0 &&
        oda.temelFiyat != null &&
        Number.isFinite(Number(oda.temelFiyat)) &&
        Number(oda.temelFiyat) >= 0
    );
}

// Seçilen oda bilgilerini getir
function rezervasyonBilgileriniYukle() {

    try {

        secilenOda = JSON.parse(
            sessionStorage.getItem("secilenOda")
        );

    } catch {

        secilenOda = null;
    }

    if (!odaBilgileriGecerliMi(secilenOda)) {

        mesajGoster(
            "rezervasyonMesaji",
            "Geçerli bir oda seçimi bulunamadı. " +
            "Lütfen odalar sayfasından yeniden seçim yapınız."
        );

        return;
    }

    const geceSayisi = geceSayisiHesapla(
        secilenOda.girisTarihi,
        secilenOda.cikisTarihi
    );

    // Tahmini toplam tutar
    const toplamTutar =
        geceSayisi * Number(secilenOda.temelFiyat);

    // Oda görseli
    const odaGorseli =
        document.getElementById("odaGorseli");

    odaGorseli.src =
        odaGorseliGetir(secilenOda.tipAdi);

    odaGorseli.alt =
        odaTipiFormatla(secilenOda.tipAdi);

    // Oda bilgileri
    document.getElementById("odaTipAdi").textContent =
        odaTipiFormatla(secilenOda.tipAdi);

    document.getElementById("odaNo").textContent =
        secilenOda.odaNo;

    document.getElementById("odaKat").textContent =
        secilenOda.kat + ". Kat";

    document.getElementById("odaKapasite").textContent =
        secilenOda.kapasite + " Kişilik";

    document.getElementById("odaFiyat").textContent =
        fiyatFormatla(secilenOda.temelFiyat);

    // Rezervasyon özeti
    document.getElementById("girisTarihi").textContent =
        tarihGoster(secilenOda.girisTarihi);

    document.getElementById("cikisTarihi").textContent =
        tarihGoster(secilenOda.cikisTarihi);

    document.getElementById("kisiSayisi").textContent =
        secilenOda.kisiSayisi + " Kişi";

    document.getElementById("geceSayisi").textContent =
        geceSayisi + " Gece";

    document.getElementById("toplamTutar").textContent =
        fiyatFormatla(toplamTutar);

    // Rezervasyon alanını görünür yap
    rezervasyonAlan.hidden = false;
}

// Rezervasyon oluşturma
rezervasyonForm.addEventListener(
    "submit",
    async function (event) {

        event.preventDefault();

        if (!misafirYetkili || rezervasyonButonu.disabled) {
            return;
        }

        if (!odaBilgileriGecerliMi(secilenOda)) {

            mesajGoster(
                "rezervasyonMesaji",
                "Oda veya tarih bilgileri geçersiz."
            );

            return;
        }

        if (!bilgiOnay.checked) {

            mesajGoster(
                "rezervasyonMesaji",
                "Lütfen rezervasyon bilgilerinizi onaylayınız."
            );

            return;
        }

        // Backend'e gönderilecek bilgiler
        const rezervasyonBilgileri = {

            odaId: secilenOda.odaId,

            girisTarihi: secilenOda.girisTarihi,

            cikisTarihi: secilenOda.cikisTarihi,

            kisiSayisi: secilenOda.kisiSayisi
        };

        rezervasyonButonu.disabled = true;

        rezervasyonButonu.textContent =
            "Rezervasyon oluşturuluyor...";

        mesajTemizle("rezervasyonMesaji");

        try {

            const sonuc = await apiIstek(
                "/rezervasyonlar",
                "POST",
                rezervasyonBilgileri
            );

            const rezervasyonNo =
                sonuc?.rezervasyonId ?? sonuc?.rezervasyon_id;

            let mesaj =
                "Rezervasyon talebiniz başarıyla oluşturuldu. " +
                "Otel yetkilisinin onayı bekleniyor.";

            if (rezervasyonNo != null) {

                mesaj += " Rezervasyon numaranız: " +
                    rezervasyonNo;
            }

            mesajGoster(
                "rezervasyonMesaji",
                mesaj,
                true
            );

            // Tekrar rezervasyon yapılmasını önle
            sessionStorage.removeItem("secilenOda");

            rezervasyonButonu.textContent =
                "Rezervasyon Oluşturuldu";

            bilgiOnay.disabled = true;

            document.getElementById("rezervasyonMesaji")
                .scrollIntoView({
                    behavior: "smooth",
                    block: "center"
                });

        } catch (hata) {

            if (hata.status === 409) {

                mesajGoster(
                    "rezervasyonMesaji",
                    "Bu oda seçilen tarihlerde artık müsait değil. " +
                    "Lütfen farklı bir oda veya tarih seçiniz."
                );

            } else if (hata.status === 400) {

                mesajGoster(
                    "rezervasyonMesaji",
                    "Rezervasyon bilgilerinizi kontrol ediniz."
                );

            } else if (hata.status === 403) {

                mesajGoster(
                    "rezervasyonMesaji",
                    "Bu işlem için yetkiniz bulunmamaktadır."
                );

            } else {

                mesajGoster(
                    "rezervasyonMesaji",
                    hata.message ||
                    "Rezervasyon oluşturulamadı."
                );
            }

            rezervasyonButonu.disabled = false;

            rezervasyonButonu.textContent =
                "Rezervasyon Oluştur";

            document.getElementById("rezervasyonMesaji")
                .scrollIntoView({
                    behavior: "smooth",
                    block: "center"
                });
        }
    }
);

// Sayfa açıldığında çalıştır
if (misafirYetkili) {

    rezervasyonBilgileriniYukle();
}