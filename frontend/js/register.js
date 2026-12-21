// MELİMARE HOTEL - Misafir kayıt işlemleri

const kayitForm = document.getElementById("kayitForm");
const kayitButonu = document.getElementById("kayitButonu");
const kayitMesaji = document.getElementById("kayitMesaji");

const sifre = document.getElementById("sifre");
const sifreTekrar = document.getElementById("sifreTekrar");
const dogumTarihi = document.getElementById("dogumTarihi");

// Doğum tarihi için en geç dünü seçilebilir yap
const dun = new Date();

dun.setDate(dun.getDate() - 1);

const yil = dun.getFullYear();
const ay = String(dun.getMonth() + 1).padStart(2, "0");
const gun = String(dun.getDate()).padStart(2, "0");

dogumTarihi.max = `${yil}-${ay}-${gun}`;

// Şifre gösterme ve gizleme
function sifreGosterGizle(butonId, alan) {

    const buton = document.getElementById(butonId);

    buton.addEventListener("click", function () {

        const gizliMi = alan.type === "password";

        alan.type = gizliMi ? "text" : "password";

        buton.textContent = gizliMi ? "Gizle" : "Göster";

        buton.setAttribute("aria-pressed", String(gizliMi));
    });
}

sifreGosterGizle("sifreGoster", sifre);
sifreGosterGizle("sifreTekrarGoster", sifreTekrar);

// Başarı ve hata mesajları
function mesajGoster(mesaj, basarili = false) {

    kayitMesaji.textContent = mesaj;

    kayitMesaji.className = basarili
        ? "mesaj mesaj-basarili"
        : "mesaj mesaj-hata";
}

// Kayıt formu gönderildiğinde
kayitForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const ad = document.getElementById("ad").value.trim();
    const soyad = document.getElementById("soyad").value.trim();

    const kimlikNo =
        document.getElementById("kimlikNo").value.trim();

    const telefon =
        document.getElementById("telefon").value.trim();

    const eposta =
        document.getElementById("eposta").value.trim();

    // Zorunlu alan kontrolü
    if (!ad || !soyad || !kimlikNo || !eposta ||
        !sifre.value || !sifreTekrar.value) {

        mesajGoster("Lütfen zorunlu alanları doldurunuz.");
        return;
    }

    // Şifre uzunluğu kontrolü
    if (sifre.value.length < 8 || !sifre.value.trim()) {

        mesajGoster("Şifre en az 8 karakter olmalıdır.");
        return;
    }

    // Şifre eşleşme kontrolü
    if (sifre.value !== sifreTekrar.value) {

        mesajGoster("Girdiğiniz şifreler birbiriyle eşleşmiyor.");
        return;
    }

    // Doğum tarihi kontrolü
    if (dogumTarihi.value &&
        dogumTarihi.value > dogumTarihi.max) {

        mesajGoster("Geçerli bir doğum tarihi giriniz.");
        return;
    }

    // Backend'e gönderilecek bilgiler
    const kayitBilgileri = {

        ad: ad,
        soyad: soyad,
        kimlikNo: kimlikNo,
        telefon: telefon || null,
        eposta: eposta,
        sifre: sifre.value,
        dogumTarihi: dogumTarihi.value || null

    };

    kayitButonu.disabled = true;
    kayitButonu.textContent = "Kaydediliyor...";

    kayitMesaji.textContent = "";
    kayitMesaji.className = "";

    try {

        // auth.js içerisindeki kayıt fonksiyonu
        await kayitOl(kayitBilgileri);

        mesajGoster(
            "Kayıt başarılı! Giriş sayfasına yönlendiriliyorsunuz.",
            true
        );

        kayitForm.reset();

        setTimeout(function () {

            window.location.href = "login.html";

        }, 2000);

    } catch (hata) {

        if (hata.status === 409) {

            mesajGoster(
                "Bu e-posta veya kimlik numarası zaten kayıtlı."
            );

        } else if (hata.status === 400) {

            mesajGoster(
                "Girdiğiniz bilgileri kontrol ediniz."
            );

        } else if (hata.status === 403) {

            mesajGoster(
                "Kayıt işlemi reddedildi. Bilgilerinizi kontrol ediniz."
            );

        } else {

            mesajGoster(
                hata.message || "Kayıt sırasında bir hata oluştu."
            );
        }

        kayitButonu.disabled = false;
        kayitButonu.textContent = "Kayıt Ol";
    }
});