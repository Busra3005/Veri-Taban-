// MELİMARE HOTEL - Ortak misafir işlemleri

// Misafir yetkisini kontrol et
const misafirYetkili = yetkiKontrol(["misafir"]);

// Kullanıcı bilgilerini göster
function kullaniciBilgileriniGoster() {

    const kullaniciEposta =
        document.getElementById("kullaniciEposta");

    if (kullaniciEposta) {
        kullaniciEposta.textContent = epostaGetir() || "";
    }
}

// Çıkış işlemini hazırla
function cikisIsleminiHazirla() {

    const cikisButonu =
        document.getElementById("cikisButonu");

    if (cikisButonu) {

        cikisButonu.addEventListener("click", function () {

            sessionStorage.removeItem("aramaBilgileri");
            sessionStorage.removeItem("secilenOda");

            cikisYap();
        });
    }
}

// Fiyatları Türk lirası formatında göster
function fiyatFormatla(tutar) {

    if (tutar == null || !Number.isFinite(Number(tutar))) {
        return "-";
    }

    return new Intl.NumberFormat("tr-TR", {
        style: "currency",
        currency: "TRY",
        minimumFractionDigits: 2
    }).format(Number(tutar));
}

// Tarihleri kullanıcıya uygun biçimde göster
function tarihGoster(tarih) {

    if (!tarih) {
        return "-";
    }

    const tarihNesnesi = new Date(
        /^\d{4}-\d{2}-\d{2}$/.test(tarih)
            ? tarih + "T12:00:00"
            : tarih
    );

    if (isNaN(tarihNesnesi.getTime())) {
        return "-";
    }

    return tarihNesnesi.toLocaleDateString("tr-TR");
}

// Tarihi API için uygun formata dönüştür
function tarihFormatla(tarih) {

    const yil = tarih.getFullYear();

    const ay = String(
        tarih.getMonth() + 1
    ).padStart(2, "0");

    const gun = String(
        tarih.getDate()
    ).padStart(2, "0");

    return `${yil}-${ay}-${gun}`;
}

// Bir sonraki günü hesapla
function sonrakiGun(tarih) {

    const yeniTarih = new Date(tarih + "T12:00:00");

    yeniTarih.setDate(yeniTarih.getDate() + 1);

    return tarihFormatla(yeniTarih);
}

// Oda tiplerini Türkçe göster
function odaTipiFormatla(tip) {

    const odaTipleri = {
        standart: "Standart Oda",
        deluxe: "Deluxe Oda",
        suit: "Suit Oda"
    };

    return odaTipleri[tip] || "Oda";
}

// Oda tipine göre görsel belirle
function odaGorseliGetir(tip) {

    const gorseller = {
        standart: "../assets/images/standart.png",
        deluxe: "../assets/images/deluxe.png",
        suit: "../assets/images/suit.png"
    };

    return gorseller[tip] || "../assets/images/otel.png";
}

// Rezervasyon durumlarını Türkçe göster
function durumFormatla(durum) {

    const durumlar = {
        beklemede: "Beklemede",
        onayli: "Onaylandı",
        iptal: "İptal Edildi",
        tamamlandi: "Tamamlandı"
    };

    return durumlar[durum] || "Bilinmeyen Durum";
}

// Başarı ve hata mesajlarını göster
function mesajGoster(alanId, mesaj, basarili = false) {

    const alan = document.getElementById(alanId);

    if (!alan) {
        return;
    }

    alan.textContent = mesaj;

    alan.className = basarili
        ? "mesaj mesaj-basarili"
        : "mesaj mesaj-hata";
}

// Mesaj alanını temizle
function mesajTemizle(alanId) {

    const alan = document.getElementById(alanId);

    if (alan) {
        alan.textContent = "";
        alan.className = "";
    }
}

// Yetkili misafir için paneli hazırla
if (misafirYetkili) {

    kullaniciBilgileriniGoster();
    cikisIsleminiHazirla();
}

// Sayfadan ayrılırken kullanıcı bilgilerini gizle
window.addEventListener("pagehide", function () {
    document.documentElement.style.visibility = "hidden";
});

// Sayfa her görüntülendiğinde oturumu doğrula
window.addEventListener("pageshow", function (event) {

    if (!yetkiKontrol(["misafir"])) {
        document.documentElement.style.visibility = "hidden";
        return;
    }

    if (event.persisted) {
        window.location.reload();
        return;
    }

    document.documentElement.style.visibility = "visible";
});

// Başka bir sekmede aynı oturum kapatılırsa kontrol et
window.addEventListener("storage", function (event) {

    const oturumId = sessionStorage.getItem("oturumId");

    if (event.key === "melimare_oturum_" + oturumId
        && event.newValue === null) {

        document.documentElement.style.visibility = "hidden";

        oturumTemizle();

        window.location.replace("/login.html");
    }
});


// Misafir paneli mobil menü
function misafirMobilMenuHazirla() {

    const menuIcerik = document.querySelector(".menu-icerik");
    const navigasyon = document.querySelector(".menu-icerik nav");
    const kullaniciAlani = document.querySelector(".kullanici-alani");

    if (!menuIcerik || !navigasyon || !kullaniciAlani) {
        return;
    }

    // Hamburger butonunu oluştur
    const menuButonu = document.createElement("button");

    menuButonu.type = "button";
    menuButonu.className = "misafir-menu-butonu";

    navigasyon.id = "misafirNavigasyon";
    kullaniciAlani.id = "misafirKullaniciAlani";

    menuButonu.setAttribute("aria-label", "Menüyü aç");
    menuButonu.setAttribute("aria-expanded", "false");

    menuButonu.setAttribute(
        "aria-controls",
        "misafirNavigasyon misafirKullaniciAlani"
    );

    // Hamburger çizgileri
    for (let i = 0; i < 3; i++) {
        const cizgi = document.createElement("span");
        menuButonu.appendChild(cizgi);
    }

    menuIcerik.insertBefore(menuButonu, navigasyon);
    menuIcerik.classList.add("mobil-hazir");

    // Menü durumunu güncelle
    function menuDurumunuAyarla(acik) {

        menuIcerik.classList.toggle("menu-acik", acik);

        menuButonu.setAttribute(
            "aria-expanded",
            String(acik)
        );

        menuButonu.setAttribute(
            "aria-label",
            acik ? "Menüyü kapat" : "Menüyü aç"
        );
    }

    // Menü butonuna tıklama
    menuButonu.addEventListener("click", function () {

        const acikMi = menuIcerik.classList.contains("menu-acik");

        menuDurumunuAyarla(!acikMi);
    });

    // Bağlantıya tıklanınca kapat
    navigasyon.querySelectorAll("a").forEach(function (link) {

        link.addEventListener("click", function () {
            menuDurumunuAyarla(false);
        });
    });

    // Menü dışına tıklanınca kapat
    document.addEventListener("click", function (event) {

        if (!menuIcerik.contains(event.target)) {
            menuDurumunuAyarla(false);
        }
    });

    // Escape tuşuyla kapat
    document.addEventListener("keydown", function (event) {

        if (event.key === "Escape" &&
            menuIcerik.classList.contains("menu-acik")) {

            menuDurumunuAyarla(false);
            menuButonu.focus();
        }
    });

    // Ekran boyutu değiştiğinde menüyü sıfırla
    window.matchMedia("(max-width: 768px)")
        .addEventListener("change", function () {
            menuDurumunuAyarla(false);
        });
}

// Yetkili misafir için mobil menüyü hazırla
if (misafirYetkili) {
    misafirMobilMenuHazirla();
}

// Mobil kartlar için tablo başlıklarını hücrelere aktar
function mobilKartEtiketleriniEkle(satir) {

    const basliklar = document.querySelectorAll(
        "#tabloAlani .otel-tablo thead th"
    );

    const hucreler = satir.querySelectorAll("td");

    hucreler.forEach(function (hucre, index) {

        if (basliklar[index]) {

            hucre.dataset.baslik =
                basliklar[index].textContent.trim();
        }
    });
}