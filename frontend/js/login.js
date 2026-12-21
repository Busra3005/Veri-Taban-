// MELİMARE HOTEL - Kullanıcı giriş işlemleri

const girisForm = document.getElementById("girisForm");
const eposta = document.getElementById("eposta");
const sifre = document.getElementById("sifre");
const sifreGoster = document.getElementById("sifreGoster");
const girisButonu = document.getElementById("girisButonu");
const girisMesaji = document.getElementById("girisMesaji");

// Şifreyi göster ve gizle
sifreGoster.addEventListener("click", function () {

    const gizliMi = sifre.type === "password";

    sifre.type = gizliMi ? "text" : "password";

    sifreGoster.textContent = gizliMi ? "Gizle" : "Göster";

    sifreGoster.setAttribute("aria-pressed", String(gizliMi));
});

// Kullanıcıya mesaj göster
function mesajGoster(mesaj, basarili = false) {

    girisMesaji.textContent = mesaj;

    girisMesaji.className = basarili
        ? "mesaj mesaj-basarili"
        : "mesaj mesaj-hata";
}

// Giriş formu gönderildiğinde
girisForm.addEventListener("submit", async function (event) {

    event.preventDefault();

    const epostaDegeri = eposta.value.trim();
    const sifreDegeri = sifre.value;

    if (!epostaDegeri || !sifreDegeri) {

        mesajGoster("Lütfen e-posta ve şifrenizi giriniz.");
        return;
    }

    girisButonu.disabled = true;
    girisButonu.textContent = "Giriş yapılıyor...";

    girisMesaji.textContent = "";
    girisMesaji.className = "";

    try {

        // auth.js içerisindeki giriş fonksiyonu
        await girisYap(epostaDegeri, sifreDegeri);

        mesajGoster(
            "Giriş başarılı. Yönlendiriliyorsunuz...",
            true
        );

        sifre.value = "";

        setTimeout(function () {

            roleGoreYonlendir();

        }, 1000);

    } catch (hata) {

        if (hata.status === 401 || hata.status === 403) {

            mesajGoster("E-posta veya şifre hatalı.");

        } else if (hata.status === 400) {

            mesajGoster("Lütfen giriş bilgilerinizi kontrol ediniz.");

        } else {

            mesajGoster(
                hata.message || "Giriş sırasında bir hata oluştu."
            );
        }

        girisButonu.disabled = false;
        girisButonu.textContent = "Giriş Yap";
    }
});