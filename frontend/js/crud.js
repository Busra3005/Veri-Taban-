const KAYNAKLAR = [
    { baslik: "Odalar", yol: "/odalar", idAlani: "odaId", alanlar: [
        { ad: "odaNo", etiket: "Oda no", tip: "text" },
        { ad: "kat", etiket: "Kat", tip: "number" },
        { ad: "tipId", etiket: "Oda tipi (id)", tip: "number" }
    ] },
    { baslik: "Oda tipleri", yol: "/oda-tipleri", idAlani: "tipId", alanlar: [
        { ad: "tipAdi", etiket: "Tip adı", tip: "text" },
        { ad: "kapasite", etiket: "Kapasite", tip: "number" },
        { ad: "aciklama", etiket: "Açıklama", tip: "text" },
        { ad: "temelFiyat", etiket: "Temel fiyat", tip: "number" }
    ] },
    { baslik: "Sezon fiyatları", yol: "/sezon-fiyatlari", idAlani: "sezonId", alanlar: [
        { ad: "tipId", etiket: "Oda tipi (id)", tip: "number" },
        { ad: "baslangic", etiket: "Başlangıç", tip: "date" },
        { ad: "bitis", etiket: "Bitiş", tip: "date" },
        { ad: "gecelikFiyat", etiket: "Gecelik fiyat", tip: "number" }
    ] },
    { baslik: "Ek hizmetler", yol: "/ek-hizmetler", idAlani: "hizmetId", alanlar: [
        { ad: "hizmetAdi", etiket: "Hizmet adı", tip: "text" },
        { ad: "birimFiyat", etiket: "Birim fiyat", tip: "number" }
    ] },
    { baslik: "Personel", yol: "/personeller", idAlani: "personelId", alanlar: [
        { ad: "ad", etiket: "Ad", tip: "text" },
        { ad: "soyad", etiket: "Soyad", tip: "text" },
        { ad: "gorev", etiket: "Görev", secenekler: ["resepsiyon", "kat_gorevlisi", "yonetici"] },
        { ad: "iseGirisTarihi", etiket: "İşe giriş", tip: "date" }
    ] }
];

function crudBolumuKur(k) {
    const bolum = document.createElement("section");
    const baslik = document.createElement("h2");
    baslik.textContent = k.baslik;
    bolum.appendChild(baslik);

    const form = document.createElement("form");
    const girdiler = {};
    k.alanlar.forEach(function (a) {
        const etiket = document.createElement("label");
        etiket.textContent = a.etiket + " ";
        let g;
        if (a.secenekler) {
            g = document.createElement("select");
            a.secenekler.forEach(function (s) {
                const o = document.createElement("option");
                o.value = s;
                o.textContent = s;
                g.appendChild(o);
            });
        } else {
            g = document.createElement("input");
            g.type = a.tip;
            if (a.tip === "number") {
                g.step = "any";
            }
        }
        etiket.appendChild(g);
        form.appendChild(etiket);
        form.appendChild(document.createTextNode(" "));
        girdiler[a.ad] = g;
    });

    const kaydet = document.createElement("button");
    kaydet.type = "submit";
    kaydet.textContent = "Ekle";
    const vazgec = document.createElement("button");
    vazgec.type = "button";
    vazgec.textContent = "Vazgeç";
    vazgec.style.display = "none";
    form.appendChild(kaydet);
    form.appendChild(vazgec);
    bolum.appendChild(form);

    const tablo = document.createElement("table");
    const kafa = document.createElement("thead");
    const govde = document.createElement("tbody");
    tablo.appendChild(kafa);
    tablo.appendChild(govde);
    bolum.appendChild(tablo);

    let duzenlenen = null;

    function formuSifirla() {
        duzenlenen = null;
        k.alanlar.forEach(function (a) {
            if (!a.secenekler) {
                girdiler[a.ad].value = "";
            }
        });
        kaydet.textContent = "Ekle";
        vazgec.style.display = "none";
    }

    async function yukle() {
        const liste = await apiIstek(k.yol);
        kafa.innerHTML = "";
        govde.innerHTML = "";
        if (!liste || liste.length === 0) {
            const tr0 = document.createElement("tr");
            const td0 = document.createElement("td");
            td0.textContent = "Kayıt yok.";
            tr0.appendChild(td0);
            govde.appendChild(tr0);
            return;
        }
        const sutunlar = Object.keys(liste[0]);
        const basTr = document.createElement("tr");
        sutunlar.concat(["işlem"]).forEach(function (s) {
            const th = document.createElement("th");
            th.textContent = s;
            basTr.appendChild(th);
        });
        kafa.appendChild(basTr);
        liste.forEach(function (x) {
            const tr = document.createElement("tr");
            sutunlar.forEach(function (s) {
                const td = document.createElement("td");
                const d = x[s];
                td.textContent = (d === null || d === undefined) ? "" : String(d);
                tr.appendChild(td);
            });
            const islem = document.createElement("td");
            const duz = document.createElement("button");
            duz.type = "button";
            duz.textContent = "Düzenle";
            duz.addEventListener("click", function () {
                duzenlenen = x[k.idAlani];
                k.alanlar.forEach(function (a) {
                    const d = x[a.ad];
                    girdiler[a.ad].value = (d === null || d === undefined) ? "" : d;
                });
                kaydet.textContent = "Güncelle";
                vazgec.style.display = "";
            });
            const sil = document.createElement("button");
            sil.type = "button";
            sil.textContent = "Sil";
            sil.addEventListener("click", async function () {
                if (!confirm("Silinsin mi?")) {
                    return;
                }
                try {
                    await apiIstek(k.yol + "/" + x[k.idAlani], "DELETE");
                } catch (h) {
                    if (!/JSON|Unexpected/i.test(h.message)) {
                        mesajGoster(h.message, false);
                        return;
                    }
                }
                mesajGoster("Silindi.", true);
                yukle().catch(function (h) { mesajGoster(h.message, false); });
            });
            islem.appendChild(duz);
            islem.appendChild(sil);
            tr.appendChild(islem);
            govde.appendChild(tr);
        });
    }

    vazgec.addEventListener("click", formuSifirla);

    form.addEventListener("submit", async function (e) {
        e.preventDefault();
        const yuk = {};
        k.alanlar.forEach(function (a) {
            const v = girdiler[a.ad].value;
            yuk[a.ad] = (a.tip === "number") ? (v === "" ? null : Number(v)) : v;
        });
        try {
            if (duzenlenen === null) {
                await apiIstek(k.yol, "POST", yuk);
            } else {
                await apiIstek(k.yol + "/" + duzenlenen, "PUT", yuk);
            }
            mesajGoster("Kaydedildi.", true);
            formuSifirla();
            await yukle();
        } catch (h) {
            mesajGoster(h.message, false);
        }
    });

    (document.querySelector("main") || document.body).appendChild(bolum);
    yukle().catch(function (h) { mesajGoster(h.message, false); });
}

if (yetkiKontrol(["yonetici"])) {
    KAYNAKLAR.forEach(crudBolumuKur);
}