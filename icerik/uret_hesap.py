# -*- coding: utf-8 -*-
"""Hesap soruları üreteci (çalışma-dinlenme süreleri, takip mesafesi). Kurallar sabit olduğundan cevaplar hesapla bulunur.
Çıktı: sorular/sur_hesap.json, sorular/mev_hesap.json (ilk şık doğru; birlestir.py karıştırır).
Kurallar: kesintisiz sürüş 4,5 sa → 45 dk mola; günlük 9 sa (haftada 2 kez 10); haftalık 56; iki haftalık 90;
günlük dinlenme 11 sa (indirilmiş 9); haftalık dinlenme 45 sa (indirilmiş 24); takip mesafesi = hız/2 metre.
Kullanım: python -I icerik/uret_hesap.py  (ardından birlestir.py)"""
import json, os, random

KOK = os.path.dirname(os.path.abspath(__file__))
R = random.Random(2026)
GUNLER = ["Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"]


def saat(dk):
    dk %= 24 * 60
    return f"{dk // 60:02d}:{dk % 60:02d}"


_EK = {0: "da", 1: "de", 2: "de", 3: "te", 4: "te", 5: "te", 6: "da", 7: "de", 8: "de", 9: "da",
       10: "da", 20: "de", 30: "da", 40: "ta", 50: "de"}


def saat_de(dk):
    """'12:00'de', '06:30'da' — bulunma eki okunuşun son kelimesine göre"""
    dk %= 24 * 60
    s, d = divmod(dk, 60)
    n = d if d else s
    son = n % 10 if n % 10 else (n if n else 0)
    return f"{saat(dk)}'{_EK[son]}"


def sure(dk):
    s, d = divmod(dk, 60)
    if d == 0:
        return f"{s} saat"
    if s == 0:
        return f"{d} dakika"
    return f"{s} saat {d} dakika"


def sik(dogru, adaylar):
    """doğru + adaylardan 3 farklı yanlış (doğruya eşit olmayan)"""
    yanlis = []
    for a in adaylar:
        if a != dogru and a not in yanlis:
            yanlis.append(a)
    R.shuffle(yanlis)
    assert len(yanlis) >= 3, (dogru, adaylar)
    return [dogru] + yanlis[:3]


def main():
    sur, mev = [], []

    # A) iki haftalık sınır: geçen hafta X saat → bu hafta en fazla min(56, 90 − X)
    for x in range(30, 57):
        d = min(56, 90 - x)
        aciklama = (f"Haftalık sınır **56 saat**, iki haftalık sınır **90 saat**. 90 − {x} = {90 - x}"
                    + (f"; bu 56'dan büyük olduğu için haftalık sınır geçerlidir: **56 saat**." if 90 - x > 56 else f" → en fazla **{d} saat**."))
        sur.append({"k": "sur-surus", "s": f"Bir sürücü geçen hafta toplam {x} saat araç kullandı. Bu hafta en fazla kaç saat araç kullanabilir?",
                    "c": sik(f"{d} saat", [f"{v} saat" for v in (56, 90 - x + 4, 90 - x - 4, 45, x, 34, 60)]), "a": aciklama})

    # B) günlük kalan süre
    for dk in range(300, 541, 30):
        for uzatma in (False, True):
            sinir = 600 if uzatma else 540
            if dk >= sinir:
                continue
            d = sinir - dk
            ek = "Bu hafta günlük sürüşü 10 saate uzatma hakkını henüz hiç kullanmadı ve bugün kullanacak." if uzatma else "Bu hafta iki uzatma hakkını da kullandı."
            sur.append({"k": "sur-surus", "s": f"Bir sürücü bugün {sure(dk)} araç kullandı. {ek} Bugün en fazla ne kadar daha araç kullanabilir?",
                        "c": sik(sure(d), [sure(v) for v in (d + 60, d + 30, max(30, d - 30), 600 - dk + 60, 540 - dk, 600 - dk, 270)]),
                        "a": f"Günlük sınır {'uzatmalı günde **10 saat**' if uzatma else '**9 saat**'}: {sure(sinir)} − {sure(dk)} = **{sure(d)}**."})

    # C) kesintisiz sürüş: en geç mola saati
    for bas in range(4 * 60, 15 * 60 + 1, 30):
        d = bas + 270
        sur.append({"k": "sur-surus", "s": f"Bir sürücü saat {saat_de(bas)} yola çıktı ve hiç mola vermeden araç kullanıyor. En geç saat kaçta mola vermelidir?",
                    "c": sik(saat(d), [saat(v) for v in (bas + 240, bas + 300, bas + 360, bas + 180, bas + 540)]),
                    "a": f"Kesintisiz sürüş en fazla **4,5 saattir**: {saat(bas)} + 4 saat 30 dakika = **{saat(d)}**. Bu saatte en az 45 dakika mola verilmelidir."})

    # E) günlük dinlenmenin bitişi
    for bas in range(17 * 60, 24 * 60, 30):
        for normal in (True, False):
            sa = 11 if normal else 9
            d = bas + sa * 60
            sur.append({"k": "sur-dinlenme", "s": f"Bir sürücü {'normal' if normal else 'indirilmiş'} günlük dinlenmesine saat {saat_de(bas)} başladı. Dinlenmesi en erken saat kaçta tamamlanır?",
                        "c": sik(saat(d), [saat(bas + v * 60) for v in (8, 9, 10, 11, 12, 24)]),
                        "a": f"{'Normal' if normal else 'İndirilmiş'} günlük dinlenme en az **{sa} saattir**: {saat(bas)} + {sa} saat = **{saat(d)}**."})

    # F) haftalık dinlenmenin bitişi
    for gun in (4, 5, 6):
        for bas in (8 * 60, 12 * 60, 16 * 60, 20 * 60):
            for normal in (True, False):
                sa = 45 if normal else 24
                t = gun * 1440 + bas + sa * 60
                cevap = f"{GUNLER[(t // 1440) % 7]} {saat(t)}"
                adaylar = [f"{GUNLER[((gun * 1440 + bas + v * 60) // 1440) % 7]} {saat(gun * 1440 + bas + v * 60)}" for v in (24, 36, 45, 48, 11, 30)]
                sur.append({"k": "sur-dinlenme", "s": f"Bir sürücü {'normal' if normal else 'indirilmiş'} haftalık dinlenmesine {GUNLER[gun]} saat {saat_de(bas)} başladı. Dinlenmesi en erken ne zaman tamamlanır?",
                            "c": sik(cevap, adaylar),
                            "a": f"{'Normal' if normal else 'İndirilmiş'} haftalık dinlenme en az **{sa} saattir**; {GUNLER[gun]} {saat(bas)} + {sa} saat = **{cevap}**."})

    # H) gün içindeki toplam sürüş (molalar sürüş değildir)
    for s1 in (180, 210, 240, 270):
        for mola in (45, 60):
            for s2 in (120, 150, 180, 210, 240):
                if s1 + s2 > 600:
                    continue
                d = s1 + s2
                sur.append({"k": "sur-surus", "s": f"Bir sürücü {sure(s1)} araç kullandı, {mola} dakika mola verdi, ardından {sure(s2)} daha araç kullandı. Bugünkü toplam sürüş süresi ne kadardır?",
                            "c": sik(sure(d), [sure(v) for v in (d + mola, d - 30, d + 60, d - mola)]),
                            "a": f"Mola sürüş süresine eklenmez: {sure(s1)} + {sure(s2)} = **{sure(d)}**."})

    # I) haftalık kalan (gün gün)
    desenler = [[9, 9, 9, 9, 9], [10, 10, 9, 9, 9], [9, 8, 9, 8, 9], [10, 9, 10, 9], [9, 9, 9, 9], [8, 8, 8, 8, 8], [10, 10, 9, 9, 8, 9],
                [7, 9, 9, 8], [9, 10, 9, 10], [6, 9, 9, 9, 9], [9, 9, 8, 9, 9], [10, 9, 9], [9, 9, 9], [8, 9, 10, 9, 10]]
    for d_ in desenler:
        top = sum(d_)
        if top >= 56:
            continue
        kalan = 56 - top
        gunler = ", ".join(f"{GUNLER[i]} {h}" for i, h in enumerate(d_))
        sur.append({"k": "sur-surus", "s": f"Bir sürücünün bu haftaki sürüş saatleri: {gunler}. Geçen hafta az çalıştığı için yalnızca haftalık sınır dikkate alınacaksa bu hafta en fazla kaç saat daha araç kullanabilir?",
                    "c": sik(f"{kalan} saat", [f"{v} saat" for v in (kalan + 9, max(1, kalan - 9), 90 - top, 45 - top if 45 - top > 0 else kalan + 4, kalan + 2, 9)]),
                    "a": f"Bu hafta toplam {top} saat sürdü. Haftalık sınır **56 saat**: 56 − {top} = **{kalan} saat**."})

    # C2) 4,5 saat + 45 dk mola → en erken yeniden yola çıkış
    for bas in range(4 * 60, 14 * 60 + 1, 30):
        d = bas + 270 + 45
        sur.append({"k": "sur-surus", "s": f"Bir sürücü saat {saat_de(bas)} yola çıktı, kesintisiz 4,5 saat araç kullandı ve gereken en kısa molayı verdi. En erken saat kaçta yeniden yola çıkabilir?",
                    "c": sik(saat(d), [saat(v) for v in (bas + 270, bas + 270 + 15, bas + 270 + 30, bas + 270 + 60, bas + 270 + 90)]),
                    "a": f"4 saat 30 dakika sürüş → {saat(bas + 270)}. En kısa mola **45 dakika**: {saat(bas + 270)} + 45 dk = **{saat(d)}**."})

    # M) iki haftalık sınır + bu haftaki sürüş → bu hafta kalan
    for gecen in (40, 44, 48, 52, 56):
        for bu in (20, 25, 30, 35, 40):
            d = min(56 - bu, 90 - gecen - bu)
            if d <= 0:
                continue
            hangisi = "iki haftalık **90 saat**" if 90 - gecen - bu < 56 - bu else "haftalık **56 saat**"
            sur.append({"k": "sur-surus", "s": f"Bir sürücü geçen hafta {gecen} saat, bu hafta ise şimdiye kadar {bu} saat araç kullandı. Bu hafta en fazla kaç saat daha araç kullanabilir?",
                        "c": sik(f"{d} saat", [f"{v} saat" for v in (56 - bu, 90 - gecen - bu, 90 - bu, d + 6, max(1, d - 6), 56 - gecen if 56 - gecen > 0 else d + 10)]),
                        "a": f"Haftalık kalan: 56 − {bu} = {56 - bu}. İki haftalık kalan: 90 − {gecen} − {bu} = {90 - gecen - bu}. Küçük olan geçerlidir ({hangisi} sınırı): **{d} saat**."})

    # K) mil/saat → km/sa (1 mil ≈ 1,6 km)
    for mil in (20, 30, 40, 50, 60, 70):
        km = round(mil * 1.6)
        mev.append({"k": "mev-trafik", "s": f"Hızın mil/saat ile gösterildiği bir ülkede {mil} mil/saat hız sınırı yaklaşık kaç km/sa'tir? (1 mil ≈ 1,6 km)",
                    "c": sik(f"{km} km/sa", [f"{v} km/sa" for v in (mil, round(mil / 1.6), km + 20, km - 15, mil * 2 + 5)]),
                    "a": f"{mil} × 1,6 ≈ **{km} km/sa**."})

    # G) takip mesafesi = hız / 2 metre
    for hiz in range(30, 121, 10):
        d = hiz // 2
        mev.append({"k": "mev-trafik", "s": f"İyi hava ve yol koşullarında {hiz} km/sa hızla giden bir sürücü öndeki araçla arasında en az kaç metre bırakmalıdır?",
                    "c": sik(f"{d} metre", [f"{v} metre" for v in (hiz, hiz // 4, d + 20, hiz * 2, max(5, d - 15))]),
                    "a": f"Takip mesafesi en az **hızın yarısı kadar metre**: {hiz} ÷ 2 = **{d} metre**."})
    for d in range(20, 61, 5):
        hiz = d * 2
        mev.append({"k": "mev-trafik", "s": f"İyi koşullarda öndeki araçla arasında {d} metre mesafe bırakan bir sürücü bu kurala göre en fazla kaç km/sa hızla gidebilir?",
                    "c": sik(f"{hiz} km/sa", [f"{v} km/sa" for v in (d, hiz + 20, d * 3, max(10, hiz - 20), hiz + 40, d + 10)]),
                    "a": f"Takip mesafesi = hız ÷ 2 → hız = mesafe × 2 = {d} × 2 = **{hiz} km/sa**."})

    for ad, liste in (("sur_hesap", sur), ("mev_hesap", mev)):
        with open(os.path.join(KOK, "sorular", ad + ".json"), "w", encoding="utf-8") as f:
            json.dump(liste, f, ensure_ascii=False, indent=1)
        print(ad, len(liste))


if __name__ == "__main__":
    main()
