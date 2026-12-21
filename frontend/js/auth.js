// Kullanıcı girişi
async function girisYap(eposta, sifre) {

    const veri = await apiIstek("/auth/login", "POST", {
        eposta: eposta.trim(),
        sifre: sifre
    });

    if (!veri?.token || !["misafir", "resepsiyon", "yonetici"].includes(veri.rol)) {
        throw new Error("Geçersiz giriş yanıtı.");
    }

    oturumKaydet(veri);

    return veri;
}

// Misafir kaydı
async function kayitOl(kayitBilgileri) {

    return await apiIstek(
        "/auth/register",
        "POST",
        kayitBilgileri
    );
}

// Oturum kontrolü
function girisYapilmisMi() {
    return Boolean(tokenGetir());
}

// Kullanıcı e-postasını getir
function epostaGetir() {
    return sessionStorage.getItem("eposta");
}

// Kullanıcıyı rolüne göre yönlendir
function roleGoreYonlendir() {

    const rol = rolGetir();

    if (!girisYapilmisMi()) {
        window.location.replace("/login.html");
        return;
    }

    if (rol === "misafir") {

        window.location.replace("/misafir/odalar.html");

    } else if (rol === "yonetici" || rol === "resepsiyon") {

        window.location.replace("/yonetim/dashboard.html");

    } else {

        oturumTemizle();
        window.location.replace("/login.html");
    }
}

// Sayfa erişim kontrolü
function yetkiKontrol(izinliRoller) {

    if (!girisYapilmisMi()) {
        window.location.replace("/login.html");
        return false;
    }

    const rol = rolGetir();

    if (!izinliRoller.includes(rol)) {
        roleGoreYonlendir();
        return false;
    }

    return true;
}

// Kullanıcı çıkışı
function cikisYap() {

    oturumTemizle();

    window.location.replace("/login.html");
}