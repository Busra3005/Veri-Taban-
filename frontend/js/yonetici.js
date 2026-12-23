function mesajGoster(metin, basarili) {
    const m = document.getElementById("mesaj");
    m.textContent = metin;
    m.className = "mesaj " + (basarili ? "basarili" : "hata");
}

function genelTablo(baslikId, govdeId, liste) {
    const bas = document.getElementById(baslikId);
    const gov = document.getElementById(govdeId);
    bas.innerHTML = "";
    gov.innerHTML = "";
    if (!liste || liste.length === 0) {
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.textContent = "Kayıt yok.";
        tr.appendChild(td);
        gov.appendChild(tr);
        return;
    }
    const sutunlar = Object.keys(liste[0]);
    const basTr = document.createElement("tr");
    sutunlar.forEach(function (s) {
        const th = document.createElement("th");
        th.textContent = s;
        basTr.appendChild(th);
    });
    bas.appendChild(basTr);
    liste.forEach(function (x) {
        const tr = document.createElement("tr");
        sutunlar.forEach(function (s) {
            const td = document.createElement("td");
            const d = x[s];
            td.textContent = (d === null || d === undefined) ? "" : String(d);
            tr.appendChild(td);
        });
        gov.appendChild(tr);
    });
}

async function raporYukle() {
    const yil = document.getElementById("raporYil").value;
    const ay = document.getElementById("raporAy").value;
    let veri = await apiIstek("/raporlar/aylik?yil=" + yil + "&ay=" + ay);
    if (!Array.isArray(veri)) {
        veri = [veri];
    }
    genelTablo("raporBaslik", "raporGovde", veri);
}

async function personelYukle() {
    const liste = await apiIstek("/personeller");
    genelTablo("personelBaslik", "personelGovde", liste);
}

async function hizmetYukle() {
    const liste = await apiIstek("/ek-hizmetler");
    genelTablo("hizmetBaslik", "hizmetGovde", liste);
}

function hepsiniYukle() {
    return Promise.all([
        raporYukle().catch(function (h) { mesajGoster(h.message, false); }),
        personelYukle().catch(function (h) { mesajGoster(h.message, false); }),
        hizmetYukle().catch(function (h) { mesajGoster(h.message, false); })
    ]);
}

if (yetkiKontrol(["yonetici"])) {
    document.getElementById("kullaniciEposta").textContent =
        epostaGetir() + " (" + rolGetir() + ")";
    document.getElementById("cikisDugmesi").addEventListener("click", cikisYap);
    document.getElementById("raporDugme").addEventListener("click", function () {
        raporYukle().catch(function (h) { mesajGoster(h.message, false); });
    });
    hepsiniYukle();
}