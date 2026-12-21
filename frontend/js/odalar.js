// MELİMARE HOTEL - Müsait oda işlemleri

const odaAramaForm = document.getElementById("odaAramaForm");
const girisTarihi = document.getElementById("girisTarihi");
const cikisTarihi = document.getElementById("cikisTarihi");
const kisiSayisi = document.getElementById("kisiSayisi");
const odaTipi = document.getElementById("odaTipi");
const odaListesi = document.getElementById("odaListesi");
const odaSayisi = document.getElementById("odaSayisi");
const odaAraButonu = document.getElementById("odaAraButonu");
const yukleniyor = document.getElementById("yukleniyor");

let sonIstek = 0;

// Ana sayfadaki arama bilgilerini getir
function aramaBilgileriniYukle() {

    const bugun = tarihFormatla(new Date());

    let bilgiler = null;

    try {
        bilgiler = JSON.parse(
            sessionStorage.getItem("aramaBilgileri")
        );
    } catch {
        sessionStorage.removeItem("aramaBilgileri");
    }

    girisTarihi.min = bugun;

    girisTarihi.value =
        bilgiler?.girisTarihi >= bugun
            ? bilgiler.girisTarihi
            : bugun;

    const minimumCikis = sonrakiGun(girisTarihi.value);

    cikisTarihi.min = minimumCikis;

    cikisTarihi.value =
        bilgiler?.cikisTarihi >= minimumCikis
            ? bilgiler.cikisTarihi
            : minimumCikis;

    kisiSayisi.value = bilgiler?.kisiSayisi || 2;

    odaTipi.value = bilgiler?.tipId || "";
}

// Giriş tarihi değiştiğinde çıkış tarihini güncelle
girisTarihi.addEventListener("change", function () {

    if (!girisTarihi.value) {
        return;
    }

    const minimumCikis = sonrakiGun(girisTarihi.value);

    cikisTarihi.min = minimumCikis;

    if (!cikisTarihi.value ||
        cikisTarihi.value < minimumCikis) {

        cikisTarihi.value = minimumCikis;
    }
});

// Oda kartı oluştur
function odaKartiOlustur(oda, arama) {

    const kart = document.createElement("article");
    kart.className = "oda-karti";

    // Oda görseli
    const gorselAlan = document.createElement("div");
    gorselAlan.className = "oda-gorsel";

    const gorsel = document.createElement("img");

    gorsel.src = odaGorseliGetir(oda.tip_adi);
    gorsel.alt = odaTipiFormatla(oda.tip_adi);
    gorsel.loading = "lazy";

    const numara = document.createElement("span");

    numara.className = "oda-no";
    numara.textContent = "Oda " + oda.oda_no;

    gorselAlan.append(gorsel, numara);

    // Oda bilgileri
    const bilgi = document.createElement("div");
    bilgi.className = "oda-bilgi";

    const baslik = document.createElement("h3");

    baslik.textContent = odaTipiFormatla(oda.tip_adi);

    // Oda özellikleri
    const ozellikler = document.createElement("div");
    ozellikler.className = "oda-ozellikler";

    const kapasite = document.createElement("span");

    kapasite.textContent = oda.kapasite + " Kişilik";

    const kat = document.createElement("span");

    kat.textContent = oda.kat + ". Kat";

    ozellikler.append(kapasite, kat);

    // Gecelik temel fiyat
    const fiyat = document.createElement("div");
    fiyat.className = "oda-fiyat";

    fiyat.textContent = fiyatFormatla(oda.temel_fiyat);

    const fiyatAciklama = document.createElement("small");

    fiyatAciklama.textContent = " / gece";

    fiyat.appendChild(fiyatAciklama);

    // Rezervasyon butonu
    const buton = document.createElement("button");

    buton.type = "button";
    buton.className = "buton buton-lacivert";
    buton.textContent = "Rezervasyon Yap";

    buton.addEventListener("click", function () {

        odaSec(oda, arama);
    });

    bilgi.append(baslik, ozellikler, fiyat, buton);

    kart.append(gorselAlan, bilgi);

    return kart;
}

// Rezervasyon için oda seç
function odaSec(oda, arama) {

    const secilenOda = {

        odaId: oda.oda_id,
        odaNo: oda.oda_no,
        tipAdi: oda.tip_adi,
        kapasite: oda.kapasite,
        kat: oda.kat,
        temelFiyat: oda.temel_fiyat,

        girisTarihi: arama.girisTarihi,
        cikisTarihi: arama.cikisTarihi,
        kisiSayisi: arama.kisiSayisi
    };

    sessionStorage.setItem(
        "secilenOda",
        JSON.stringify(secilenOda)
    );

    window.location.href = "rezervasyon.html";
}

// Backend üzerinden müsait odaları getir
async function musaitOdalariGetir() {

    const istekNo = ++sonIstek;

    const giris = girisTarihi.value;
    const cikis = cikisTarihi.value;
    const kisi = Number(kisiSayisi.value);
    const tip = odaTipi.value;

    const bugun = tarihFormatla(new Date());

    mesajTemizle("odaMesaji");

    odaListesi.replaceChildren();
    odaSayisi.textContent = "";

    if (!giris || !cikis) {

        mesajGoster(
            "odaMesaji",
            "Lütfen giriş ve çıkış tarihlerini seçiniz."
        );

        return;
    }

    if (giris < bugun) {

        mesajGoster(
            "odaMesaji",
            "Geçmiş tarihli rezervasyon yapılamaz."
        );

        return;
    }

    if (cikis <= giris) {

        mesajGoster(
            "odaMesaji",
            "Çıkış tarihi giriş tarihinden sonra olmalıdır."
        );

        return;
    }

    if (!Number.isInteger(kisi) || kisi < 1 || kisi > 4) {

        mesajGoster(
            "odaMesaji",
            "Geçerli bir misafir sayısı seçiniz."
        );

        return;
    }

    const arama = {

        girisTarihi: giris,
        cikisTarihi: cikis,
        kisiSayisi: kisi,
        tipId: tip ? Number(tip) : null
    };

    sessionStorage.setItem(
        "aramaBilgileri",
        JSON.stringify(arama)
    );

    // API sorgu parametreleri
    const parametreler = new URLSearchParams();

    parametreler.set("giris", giris);
    parametreler.set("cikis", cikis);

    if (tip) {
        parametreler.set("tipId", tip);
    }

    yukleniyor.hidden = false;

    odaAraButonu.disabled = true;
    odaAraButonu.textContent = "Aranıyor...";

    try {

        const odalar = await apiIstek(
            "/odalar/musait?" + parametreler.toString()
        );

        if (istekNo !== sonIstek) {
            return;
        }

        if (!Array.isArray(odalar)) {

            throw new Error(
                "Oda bilgileri beklenen formatta alınamadı."
            );
        }

        // Misafir sayısına uygun odaları filtrele
        const uygunOdalar = odalar.filter(function (oda) {

            return Number(oda.kapasite) >= kisi;
        });

        // Temel fiyata göre sırala
        uygunOdalar.sort(function (a, b) {

            return Number(a.temel_fiyat) -
                   Number(b.temel_fiyat);
        });

        odaSayisi.textContent =
            uygunOdalar.length + " müsait oda bulundu.";

        if (uygunOdalar.length === 0) {

            const bosListe = document.createElement("div");

            bosListe.className = "bos-liste";

            bosListe.textContent =
                "Seçtiğiniz kriterlere uygun müsait oda bulunamadı.";

            odaListesi.appendChild(bosListe);

            return;
        }

        // Odaları ekranda göster
        uygunOdalar.forEach(function (oda) {

            const kart = odaKartiOlustur(oda, arama);

            odaListesi.appendChild(kart);
        });

    } catch (hata) {

        if (istekNo !== sonIstek) {
            return;
        }

        mesajGoster(
            "odaMesaji",
            hata.message || "Odalar yüklenemedi."
        );

    } finally {

        if (istekNo === sonIstek) {

            yukleniyor.hidden = true;

            odaAraButonu.disabled = false;
            odaAraButonu.textContent = "Oda Ara";
        }
    }
}

// Filtre değiştiğinde eski sonuçları kaldır
odaAramaForm.addEventListener("change", function () {

    sonIstek++;

    odaListesi.replaceChildren();

    odaSayisi.textContent =
        "Sonuçları güncellemek için Oda Ara butonuna basınız.";

    yukleniyor.hidden = true;
    odaAraButonu.disabled = false;
    odaAraButonu.textContent = "Oda Ara";

    mesajTemizle("odaMesaji");
});

// Oda arama formu
odaAramaForm.addEventListener("submit", function (event) {

    event.preventDefault();

    if (misafirYetkili) {
        musaitOdalariGetir();
    }
});

// Sayfa açıldığında otomatik çalıştır
if (misafirYetkili) {

    aramaBilgileriniYukle();

    musaitOdalariGetir();
}