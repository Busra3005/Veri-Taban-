// MELİMARE HOTEL - Ana sayfa işlemleri

const girisTarihi = document.getElementById("girisTarihi");
const cikisTarihi = document.getElementById("cikisTarihi");
const kisiSayisi = document.getElementById("kisiSayisi");
const aramaForm = document.getElementById("aramaForm");
const aramaMesaji = document.getElementById("aramaMesaji");
const girisAlani = document.getElementById("girisAlani");

// Tarihi YYYY-AA-GG formatına dönüştür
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

// Varsayılan tarihleri ayarla
function tarihleriAyarla() {

    const bugun = tarihFormatla(new Date());
    const yarin = sonrakiGun(bugun);

    girisTarihi.min = bugun;
    girisTarihi.value = bugun;

    cikisTarihi.min = yarin;
    cikisTarihi.value = yarin;
}

// Giriş tarihi değiştiğinde çıkış tarihini kontrol et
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

    aramaMesaji.textContent = "";
    aramaMesaji.className = "";
});

// Hata mesajı göster
function hataGoster(mesaj) {

    aramaMesaji.textContent = mesaj;
    aramaMesaji.className = "mesaj mesaj-hata";
}

// Oda arama işlemi
function odaAra(tipId = null) {

    const giris = girisTarihi.value;
    const cikis = cikisTarihi.value;
    const kisi = Number(kisiSayisi.value);

    const bugun = tarihFormatla(new Date());

    if (!giris || !cikis) {
        hataGoster("Lütfen giriş ve çıkış tarihlerini seçiniz.");
        return;
    }

    if (giris < bugun) {
        hataGoster("Geçmiş bir tarih seçemezsiniz.");
        return;
    }

    if (cikis <= giris) {
        hataGoster(
            "Çıkış tarihi giriş tarihinden sonra olmalıdır."
        );
        return;
    }

    if (!Number.isInteger(kisi) || kisi < 1 || kisi > 4) {
        hataGoster("Geçerli bir misafir sayısı seçiniz.");
        return;
    }

    // Oda kapasiteleri
    const kapasiteler = {
        1: 2,
        2: 3,
        3: 4
    };

    if (tipId && kisi > kapasiteler[tipId]) {

        hataGoster(
            "Seçtiğiniz oda tipi en fazla " +
            kapasiteler[tipId] +
            " kişiliktir."
        );

        aramaForm.scrollIntoView({
            behavior: "smooth",
            block: "center"
        });

        return;
    }

    // Arama bilgilerini sakla
    const aramaBilgileri = {
        girisTarihi: giris,
        cikisTarihi: cikis,
        kisiSayisi: kisi,
        tipId: tipId
    };

    sessionStorage.setItem(
        "aramaBilgileri",
        JSON.stringify(aramaBilgileri)
    );

    // Oturum kontrolü
    if (!girisYapilmisMi()) {
        window.location.href = "login.html";
        return;
    }

    if (rolGetir() === "misafir") {
        window.location.href = "misafir/odalar.html";
    } else {
        roleGoreYonlendir();
    }
}

// Müsait oda ara butonu
aramaForm.addEventListener("submit", function (event) {

    event.preventDefault();

    odaAra();
});

// Odayı incele butonları
const odaButonlari = document.querySelectorAll(".oda-sec");

odaButonlari.forEach(function (buton) {

    buton.addEventListener("click", function () {

        const tipId = Number(buton.dataset.tipId);

        odaAra(tipId);
    });
});

// Üst menüyü oturuma göre düzenle
function menuGuncelle() {

    if (!girisYapilmisMi()) {
        return;
    }

    girisAlani.replaceChildren();

    const panelButonu = document.createElement("button");

    panelButonu.type = "button";
    panelButonu.className = "buton buton-altin";

    panelButonu.textContent =
        rolGetir() === "misafir"
            ? "Hesabım"
            : "Yönetim Paneli";

    panelButonu.addEventListener("click", function () {
        roleGoreYonlendir();
    });

    const cikisButonu = document.createElement("button");

    cikisButonu.type = "button";
    cikisButonu.className = "buton buton-cerceve";
    cikisButonu.textContent = "Çıkış Yap";

    cikisButonu.addEventListener("click", function () {

        sessionStorage.removeItem("aramaBilgileri");

        cikisYap();
    });

    girisAlani.appendChild(panelButonu);
    girisAlani.appendChild(cikisButonu);
}

// Sayfa açıldığında çalıştır
tarihleriAyarla();
menuGuncelle();


// Mobil hamburger menü
const mobilMenuButonu = document.getElementById("mobilMenuButonu");
const anaMenu = document.getElementById("anaMenu");

if (mobilMenuButonu && anaMenu) {

    function menuDurumunuAyarla(acik) {

        anaMenu.classList.toggle("acik", acik);

        mobilMenuButonu.setAttribute(
            "aria-expanded",
            String(acik)
        );

        mobilMenuButonu.setAttribute(
            "aria-label",
            acik ? "Menüyü kapat" : "Menüyü aç"
        );
    }

    // Menü butonuna basıldığında
    mobilMenuButonu.addEventListener("click", function () {

        const acikMi = anaMenu.classList.contains("acik");

        menuDurumunuAyarla(!acikMi);
    });

    // Menü bağlantısına basıldığında kapat
    anaMenu.querySelectorAll("a").forEach(function (link) {

        link.addEventListener("click", function () {
            menuDurumunuAyarla(false);
        });
    });

    // Menü dışında bir yere basıldığında kapat
    document.addEventListener("click", function (event) {

        if (!anaMenu.contains(event.target) &&
            !mobilMenuButonu.contains(event.target)) {

            menuDurumunuAyarla(false);
        }
    });

    // Escape tuşuyla kapat
    document.addEventListener("keydown", function (event) {

        if (event.key === "Escape" &&
            anaMenu.classList.contains("acik")) {

            menuDurumunuAyarla(false);
            mobilMenuButonu.focus();
        }
    });

    // Masaüstü görünümüne geçildiğinde menüyü sıfırla
    window.matchMedia("(max-width: 768px)")
        .addEventListener("change", function () {
            menuDurumunuAyarla(false);
        });
}