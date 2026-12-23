const mesajKutusu = document.getElementById("mesaj");

function mesajGoster(metin, basarili) {
    mesajKutusu.textContent = metin;
    mesajKutusu.className = basarili ? "mesaj mesaj-basarili" : "mesaj mesaj-hata";
}

function al(satir, ...adlar) {
    for (const ad of adlar) {
        if (satir[ad] !== undefined && satir[ad] !== null) {
            return satir[ad];
        }
    }
    return "";
}

function tarihYaz(deger) {
    if (!deger) {
        return "";
    }
    if (typeof deger === "number") {
        return new Date(deger).toLocaleDateString("tr-TR");
    }
    return String(deger).substring(0, 10).split("-").reverse().join(".");
}

function para(deger) {
    return Number(deger).toLocaleString("tr-TR", { minimumFractionDigits: 2 }) + " TL";
}

function hucre(tr, metin) {
    const td = document.createElement("td");
    td.textContent = metin;
    tr.appendChild(td);
    return td;
}

function dugme(metin, sinif, tiklama) {
    const b = document.createElement("button");
    b.type = "button";
    b.className = "btn-kucuk " + sinif;
    b.textContent = metin;
    b.addEventListener("click", tiklama);
    return b;
}

function tabloDoldur(govdeId, satirlar, sutunSayisi, satirOlustur) {
    const govde = document.getElementById(govdeId);
    govde.replaceChildren();

    if (satirlar.length === 0) {
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.colSpan = sutunSayisi;
        td.className = "bos-mesaj";
        td.textContent = "Kayıt yok.";
        tr.appendChild(td);
        govde.appendChild(tr);
        return;
    }

    satirlar.forEach(function (x) {
        const tr = document.createElement("tr");
        satirOlustur(x, tr);
        govde.appendChild(tr);
    });
}

async function islemYap(istek, basariMesaji) {
    try {
        const cevap = await istek();
        mesajGoster((cevap && cevap.mesaj) || basariMesaji, true);
    } catch (hata) {
        mesajGoster(hata.message, false);
    }
    await tumunuYukle();
}

async function tutarGoster(id) {
    try {
        const t = await apiIstek("/konaklamalar/" + id + "/tutar");
        mesajGoster(
            "Konaklama: " + para(al(t, "konaklama_tutari", "konaklamaTutari")) +
            " + Hizmet: " + para(al(t, "hizmet_tutari", "hizmetTutari")) +
            " = Toplam: " + para(al(t, "toplam_tutar", "toplamTutar")),
            true
        );
    } catch (hata) {
        mesajGoster(hata.message, false);
    }
}

async function hareketleriYukle() {
    const liste = await apiIstek("/view/bugun-hareketler");

    const girisler = liste.filter(function (x) {
        return al(x, "islem_turu", "islemTuru") === "giris";
    });
    const cikislar = liste.filter(function (x) {
        return al(x, "islem_turu", "islemTuru") === "cikis";
    });

    function ortakSutunlar(x, tr) {
        hucre(tr, al(x, "rezervasyon_id", "rezervasyonId"));
        hucre(tr, al(x, "ad") + " " + al(x, "soyad"));
        hucre(tr, al(x, "telefon"));
        hucre(tr, al(x, "oda_no", "odaNo"));
        hucre(tr, tarihYaz(al(x, "giris_tarihi", "girisTarihi")));
        hucre(tr, tarihYaz(al(x, "cikis_tarihi", "cikisTarihi")));
        hucre(tr, al(x, "kisi_sayisi", "kisiSayisi"));
    }

    tabloDoldur("girisGovde", girisler, 8, function (x, tr) {
        ortakSutunlar(x, tr);
        const id = al(x, "rezervasyon_id", "rezervasyonId");
        const islem = document.createElement("td");
        islem.className = "islem-hucre";
        islem.appendChild(dugme("Onayla", "ikincil", function () {
            islemYap(function () {
                return apiIstek("/rezervasyonlar/" + id + "/onayla", "PUT");
            }, "Rezervasyon onaylandı.");
        }));
        islem.appendChild(dugme("Check-in", "ana", function () {
            islemYap(function () {
                return apiIstek("/rezervasyonlar/" + id + "/checkin", "POST");
            }, "Check-in tamamlandı.");
        }));
        tr.appendChild(islem);
    });

    tabloDoldur("cikisGovde", cikislar, 7, ortakSutunlar);
}

async function aktifleriYukle() {
    const liste = await apiIstek("/konaklamalar/aktif");
    const baslik = document.getElementById("aktifBaslik");
    const govde = document.getElementById("aktifGovde");
    baslik.replaceChildren();
    govde.replaceChildren();

    if (liste.length === 0) {
        const tr = document.createElement("tr");
        const td = document.createElement("td");
        td.className = "bos-mesaj";
        td.textContent = "Aktif konaklama yok.";
        tr.appendChild(td);
        govde.appendChild(tr);
        return;
    }

    const sutunlar = Object.keys(liste[0]);
    const baslikSatiri = document.createElement("tr");
    sutunlar.forEach(function (s) {
        const th = document.createElement("th");
        th.textContent = s.replace(/_/g, " ");
        baslikSatiri.appendChild(th);
    });
    const islemBaslik = document.createElement("th");
    islemBaslik.textContent = "İşlem";
    baslikSatiri.appendChild(islemBaslik);
    baslik.appendChild(baslikSatiri);

    liste.forEach(function (x) {
        const tr = document.createElement("tr");
        sutunlar.forEach(function (s) {
            const deger = x[s];
            const tarihMi = /(tarih|giris|cikis)/i.test(s) && typeof deger === "string";
            hucre(tr, tarihMi ? tarihYaz(deger) : (deger === null ? "" : deger));
        });

        const id = al(x, "konaklama_id", "konaklamaId", "id");
        const islem = document.createElement("td");
        islem.className = "islem-hucre";

        const secim = document.createElement("select");
        ["nakit", "kart"].forEach(function (tur) {
            const o = document.createElement("option");
            o.value = tur;
            o.textContent = tur === "nakit" ? "Nakit" : "Kart";
            secim.appendChild(o);
        });
        islem.appendChild(secim);

        islem.appendChild(dugme("Tutar", "ikincil", function () {
            tutarGoster(id);
        }));
        islem.appendChild(dugme("Check-out", "ana", function () {
            if (!confirm("Check-out yapılsın ve ödeme alınsın mı?")) {
                return;
            }
            islemYap(function () {
                return apiIstek(
                    "/konaklamalar/" + id + "/checkout?odemeTuru=" + secim.value,
                    "POST"
                );
            }, "Check-out tamamlandı.");
        }));
        tr.appendChild(islem);
        govde.appendChild(tr);
    });
}
async function odaIdBul(x) {
    const dogrudan = al(x, "oda_id", "odaId", "id");
    if (dogrudan) {
        return dogrudan;
    }
    const odalar = await apiIstek("/odalar");
    const bulunan = odalar.find(function (o) {
        return String(al(o, "odaNo", "oda_no")) === String(al(x, "oda_no", "odaNo"));
    });
    if (!bulunan) {
        throw new Error("Oda id bulunamadı.");
    }
    return al(bulunan, "id", "odaId", "oda_id");
}

async function odalariYukle() {
    const liste = await apiIstek("/view/oda-temizlik");
    liste.sort(function (a, b) {
        return String(al(a, "oda_no", "odaNo")).localeCompare(String(al(b, "oda_no", "odaNo")));
    });
    tabloDoldur("odaGovde", liste, 6, function (x, tr) {
        hucre(tr, al(x, "oda_no", "odaNo"));
        hucre(tr, al(x, "kat"));
        hucre(tr, al(x, "tip_adi", "tipAdi"));
        hucre(tr, al(x, "durum"));
        hucre(tr, tarihYaz(al(x, "son_temizlik_tarihi", "sonTemizlikTarihi")));
        const islem = document.createElement("td");
        if (al(x, "durum") === "temizlikte") {
            const secim = document.createElement("select");
            [["5", "Fatma Çelik"], ["6", "Hasan Öztürk"], ["7", "Selin Aydın"]].forEach(function (p) {
                const o = document.createElement("option");
                o.value = p[0];
                o.textContent = p[1];
                secim.appendChild(o);
            });
            islem.appendChild(secim);
            islem.appendChild(dugme("Temizlik ata", "ana", function () {
                islemYap(async function () {
                    const odaId = await odaIdBul(x);
                    return apiIstek("/temizlik", "POST", { odaId: odaId, personelId: Number(secim.value) });
                }, "Temizlik kat görevlisine atandı.");
            }));
        }
        tr.appendChild(islem);
    });
}
async function temizlikleriYukle() {
    const liste = await apiIstek("/temizlik/bekleyen");
    tabloDoldur("temizlikGovde", liste, 5, function (x, tr) {
        const id = al(x, "id", "temizlikId", "temizlik_id");
        hucre(tr, id);
        hucre(tr, al(x, "odaId", "oda_id"));
        hucre(tr, al(x, "personelId", "personel_id"));
        hucre(tr, tarihYaz(al(x, "tarih")));
        const islem = document.createElement("td");
        islem.appendChild(dugme("Tamamla", "ana", function () {
            islemYap(function () {
                return apiIstek("/temizlik/" + id + "/tamamla", "PUT");
            }, "Temizlik tamamlandı, oda boş.");
        }));
        tr.appendChild(islem);
    });
}async function hizmetFormunuYukle() {
    const aktifler = await apiIstek("/konaklamalar/aktif");
    const hizmetler = await apiIstek("/ek-hizmetler");
    const ks = document.getElementById("hizmetKonaklama");
    const hs = document.getElementById("hizmetSecim");
    ks.innerHTML = "";
    hs.innerHTML = "";
    aktifler.forEach(function (k) {
        const o = document.createElement("option");
        o.value = al(k, "konaklama_id", "konaklamaId", "id");
        o.textContent = "Oda " + al(k, "oda_no", "odaNo") + " - " + al(k, "ad") + " " + al(k, "soyad") + " (konaklama " + o.value + ")";
        ks.appendChild(o);
    });
    hizmetler.forEach(function (h) {
        const o = document.createElement("option");
        o.value = al(h, "id", "hizmetId", "hizmet_id");
        const ad = al(h, "hizmetAdi", "hizmet_adi", "ad", "adi");
        const fiyat = al(h, "birimFiyat", "birim_fiyat", "fiyat");
        o.textContent = (ad || ("Hizmet " + o.value)) + (fiyat ? " - " + fiyat + " TL" : "");
        hs.appendChild(o);
    });
}

document.getElementById("hizmetEkleDugme").addEventListener("click", function () {
    islemYap(function () {
        const ks = document.getElementById("hizmetKonaklama");
        const hs = document.getElementById("hizmetSecim");
        const adet = document.getElementById("hizmetAdet");
        if (!ks.value) {
            throw new Error("Aktif konaklama yok.");
        }
        return apiIstek("/konaklamalar/" + ks.value + "/hizmetler", "POST", {
            hizmetId: Number(hs.value),
            adet: Number(adet.value)
        });
    }, "Hizmet konaklamaya eklendi.");
});
    if (rolGetir() === "yonetici") {
        document.getElementById("yoneticiLink").style.display = "";
    }
function tumunuYukle() {
    return Promise.all([
        hareketleriYukle().catch(function (h) { mesajGoster(h.message, false); }),
        aktifleriYukle().catch(function (h) { mesajGoster(h.message, false); }),
        odalariYukle().catch(function (h) { mesajGoster(h.message, false); }),
        temizlikleriYukle().catch(function (h) { mesajGoster(h.message, false); }),
        hizmetFormunuYukle().catch(function (h) { mesajGoster(h.message, false); })
    ]);
}

if (yetkiKontrol(["resepsiyon", "yonetici"])) {
    document.getElementById("kullaniciEposta").textContent =
        epostaGetir() + " (" + rolGetir() + ")";
    document.getElementById("cikisDugmesi").addEventListener("click", cikisYap);
    tumunuYukle();
}