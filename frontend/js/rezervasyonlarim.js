// MELİMARE HOTEL - Rezervasyonlarım

const rezervasyonListesi =
    document.getElementById("rezervasyonListesi");

const durumFiltre =
    document.getElementById("durumFiltre");

const rezervasyonSayisi =
    document.getElementById("rezervasyonSayisi");

const tabloAlani =
    document.getElementById("tabloAlani");

const bosListe =
    document.getElementById("bosListe");

const yukleniyor =
    document.getElementById("yukleniyor");

let rezervasyonlar = [];

const odaNumaralari = new Map();

let iptalIslemiSuruyor = false;

// Oda numaralarını getir
async function odaNumaralariniYukle() {

    const odalar = await apiIstek("/odalar");

    if (!Array.isArray(odalar)) {
        throw new Error("Oda bilgileri alınamadı.");
    }

    odaNumaralari.clear();

    odalar.forEach(function (oda) {

        const id = oda.odaId ?? oda.oda_id;
        const numara = oda.odaNo ?? oda.oda_no;

        if (id != null && numara != null) {
            odaNumaralari.set(Number(id), numara);
        }
    });
}

// Tablo hücresi oluştur
function hucreOlustur(deger) {

    const hucre = document.createElement("td");

    hucre.textContent = deger ?? "-";

    return hucre;
}

// Rezervasyon durum etiketi oluştur
function durumEtiketiOlustur(durum) {

    const etiket = document.createElement("span");

    etiket.className = "durum-etiket";

    const durumlar = [
        "beklemede",
        "onayli",
        "iptal",
        "tamamlandi"
    ];

    if (durumlar.includes(durum)) {
        etiket.classList.add("durum-" + durum);
    }

    etiket.textContent = durumFormatla(durum);

    return etiket;
}

// Rezervasyon satırı oluştur
function rezervasyonSatiriOlustur(rezervasyon) {

    const satir = document.createElement("tr");

    const odaNo = odaNumaralari.get(
        Number(rezervasyon.odaId)
    );

    // Rezervasyon numarası
    const numaraHucre = hucreOlustur(
        "#" + rezervasyon.rezervasyonId
    );

    numaraHucre.className = "rezervasyon-no";

    satir.appendChild(numaraHucre);

    // Oda numarası
    satir.appendChild(
        hucreOlustur(odaNo)
    );

    // Giriş tarihi
    satir.appendChild(
        hucreOlustur(
            tarihGoster(rezervasyon.girisTarihi)
        )
    );

    // Çıkış tarihi
    satir.appendChild(
        hucreOlustur(
            tarihGoster(rezervasyon.cikisTarihi)
        )
    );

    // Misafir sayısı
    satir.appendChild(
        hucreOlustur(rezervasyon.kisiSayisi)
    );

    // Rezervasyon durumu
    const durumHucre = document.createElement("td");

    durumHucre.appendChild(
        durumEtiketiOlustur(rezervasyon.durum)
    );

    satir.appendChild(durumHucre);

    // İşlem alanı
    const islemHucre = document.createElement("td");

    if (
        (rezervasyon.durum === "beklemede" ||
         rezervasyon.durum === "onayli") &&
        rezervasyon.konaklamaBasladi === false
    ) {

        const iptalButonu =
            document.createElement("button");

        iptalButonu.type = "button";
        iptalButonu.className = "buton-iptal";
        iptalButonu.textContent = "İptal Et";
        iptalButonu.disabled = iptalIslemiSuruyor;

        iptalButonu.addEventListener(
            "click",
            function () {

                rezervasyonIptalEt(
                    rezervasyon.rezervasyonId
                );
            }
        );

        islemHucre.appendChild(iptalButonu);

    } else {

        const bilgi = document.createElement("span");

        bilgi.className = "islem-yok";
        bilgi.textContent = "—";

        islemHucre.appendChild(bilgi);
    }

    satir.appendChild(islemHucre);

    mobilKartEtiketleriniEkle(satir);

    return satir;
}

// Rezervasyonları filtrele ve göster
function rezervasyonlariGoster() {

    const secilenDurum = durumFiltre.value;

    rezervasyonListesi.replaceChildren();

    const filtrelenmis = rezervasyonlar.filter(
        function (rezervasyon) {

            return !secilenDurum ||
                rezervasyon.durum === secilenDurum;
        }
    );

    rezervasyonSayisi.textContent =
        filtrelenmis.length + " rezervasyon bulundu.";

    if (filtrelenmis.length === 0) {

        tabloAlani.hidden = true;
        bosListe.hidden = false;

        return;
    }

    tabloAlani.hidden = false;
    bosListe.hidden = true;

    filtrelenmis.forEach(function (rezervasyon) {

        const satir =
            rezervasyonSatiriOlustur(rezervasyon);

        rezervasyonListesi.appendChild(satir);
    });
}

// Backend üzerinden rezervasyonları getir
async function rezervasyonlariYukle() {

    yukleniyor.hidden = false;
    tabloAlani.hidden = true;
    bosListe.hidden = true;

    durumFiltre.disabled = true;

    try {

        await odaNumaralariniYukle();

        const veri = await apiIstek(
            "/rezervasyonlar/benim"
        );

        if (!Array.isArray(veri)) {

            throw new Error(
                "Rezervasyon bilgileri alınamadı."
            );
        }

        // En yeni rezervasyonu en üstte göster
        rezervasyonlar = veri.sort(function (a, b) {

            return b.rezervasyonId - a.rezervasyonId;
        });

        rezervasyonlariGoster();

    } catch (hata) {

        mesajGoster(
            "rezervasyonMesaji",
            hata.message ||
            "Rezervasyonlar yüklenemedi."
        );

    } finally {

        yukleniyor.hidden = true;
        durumFiltre.disabled = false;
    }
}

// Rezervasyon iptal işlemi
async function rezervasyonIptalEt(rezervasyonId) {

    if (!misafirYetkili || iptalIslemiSuruyor) {
        return;
    }

    const onay = window.confirm(

        rezervasyonId +
        " numaralı rezervasyonunuzu iptal etmek " +
        "istediğinize emin misiniz?"
    );

    if (!onay) {
        return;
    }

    iptalIslemiSuruyor = true;

    mesajTemizle("rezervasyonMesaji");

    rezervasyonlariGoster();

    try {

        await apiIstek(
            "/rezervasyonlar/" +
            rezervasyonId +
            "/iptal",
            "PUT"
        );

        const kayit = rezervasyonlar.find(
            function (rezervasyon) {

                return rezervasyon.rezervasyonId
                    === rezervasyonId;
            }
        );

        if (kayit) {
            kayit.durum = "iptal";
        }

        mesajGoster(
            "rezervasyonMesaji",
            "Rezervasyonunuz başarıyla iptal edildi.",
            true
        );

    } catch (hata) {

        if (hata.status === 409) {

            mesajGoster(
                "rezervasyonMesaji",
                "Bu rezervasyon mevcut durumunda " +
                "iptal edilemez."
            );

        } else if (hata.status === 403) {

            mesajGoster(
                "rezervasyonMesaji",
                "Bu rezervasyonu iptal etme " +
                "yetkiniz bulunmamaktadır."
            );

        } else if (hata.status === 404) {

            mesajGoster(
                "rezervasyonMesaji",
                "Rezervasyon bulunamadı."
            );

        } else {

            mesajGoster(
                "rezervasyonMesaji",
                hata.message ||
                "Rezervasyon iptal edilemedi."
            );
        }

    } finally {

        iptalIslemiSuruyor = false;

        rezervasyonlariGoster();

        document.getElementById("rezervasyonMesaji")
            .scrollIntoView({
                behavior: "smooth",
                block: "center"
            });
    }
}

// Durum filtresi değiştiğinde
durumFiltre.addEventListener(
    "change",
    function () {

        mesajTemizle("rezervasyonMesaji");

        rezervasyonlariGoster();
    }
);

// Sayfa açıldığında çalıştır
if (misafirYetkili) {

    rezervasyonlariYukle();
}