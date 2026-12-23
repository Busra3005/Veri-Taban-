// API adresini calisma ortamina gore belirle
const API_BASE =
    location.port === "5500" &&
    ["localhost", "127.0.0.1"].includes(location.hostname)
        ? "http://localhost:8080/api"
        : "/api";

// Oturum bilgilerini kaydet
function oturumKaydet(veri) {

    const oturumId = crypto.randomUUID();

    localStorage.setItem(
        "melimare_oturum_" + oturumId,
        "aktif"
    );

    sessionStorage.setItem("oturumId", oturumId);
    sessionStorage.setItem("token", veri.token);
    sessionStorage.setItem("rol", veri.rol);
    sessionStorage.setItem("eposta", veri.eposta);
}

// Token bilgisini getir
function tokenGetir() {

    const oturumId = sessionStorage.getItem("oturumId");

    if (!oturumId) {
        return null;
    }

    const aktifMi = localStorage.getItem(
        "melimare_oturum_" + oturumId
    );

    if (aktifMi !== "aktif") {
        return null;
    }

    return sessionStorage.getItem("token");
}

// Kullanıcı rolünü getir
function rolGetir() {
    return sessionStorage.getItem("rol");
}

// Oturum bilgilerini temizle
function oturumTemizle() {

    const oturumId = sessionStorage.getItem("oturumId");

    if (oturumId) {
        localStorage.removeItem(
            "melimare_oturum_" + oturumId
        );
    }

    sessionStorage.removeItem("oturumId");
    sessionStorage.removeItem("token");
    sessionStorage.removeItem("rol");
    sessionStorage.removeItem("eposta");
    sessionStorage.removeItem("aramaBilgileri");
    sessionStorage.removeItem("secilenOda");
}

// Backend ile iletişim kur
async function apiIstek(endpoint, method = "GET", body = null) {

    const headers = {};

    const token = tokenGetir();

    const herkeseAcik =
        endpoint === "/auth/login" ||
        endpoint === "/auth/register";

    if (token && !herkeseAcik) {
        headers["Authorization"] = `Bearer ${token}`;
    }

    const ayarlar = {
        method: method,
        headers: headers
    };

    if (body !== null) {
        headers["Content-Type"] = "application/json";
        ayarlar.body = JSON.stringify(body);
    }

    let response;

    try {
        response = await fetch(API_BASE + endpoint, ayarlar);
    } catch {
        throw new Error("Sunucuya bağlanılamadı.");
    }

    const metin = await response.text();

    let veri = null;

    if (metin) {
        try {
            veri = JSON.parse(metin);
        } catch {
            veri = metin;
        }
    }

    if (response.status === 401 && !herkeseAcik) {
        oturumTemizle();
        window.location.replace("/login.html");
        throw new Error("Lütfen tekrar giriş yapınız.");
    }

    if (!response.ok) {

        const hataMesajlari = {
            400: "Girilen bilgileri kontrol ediniz.",
            401: "E-posta veya şifre hatalı.",
            403: "Bu işlem için yetkiniz bulunmamaktadır.",
            404: "İstenen kayıt bulunamadı.",
            409: "İşlem mevcut bir kayıtla çakışıyor.",
            500: "Sunucuda bir hata oluştu."
        };

        const hata = new Error(
            veri?.hata ||
            hataMesajlari[response.status] ||
            "İşlem gerçekleştirilemedi."
        );

        hata.status = response.status;
        throw hata;
    }

    return veri;
}