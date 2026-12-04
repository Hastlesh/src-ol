# -*- coding: utf-8 -*-
"""İçerik derleyici: icerik/dersler/*.json + icerik/sorular/*.json → composeResources/files/

Yazım kolaylığı için soru dosyalarında:
  {"k": "sur-surus", "s": "Soru kökü", "c": ["DOĞRU şık", "yanlış", "yanlış", "yanlış"], "a": "açıklama", "p": "isteğe bağlı paragraf"}
  - İlk şık her zaman doğru cevaptır; bu betik şıkları (sabit tohumla) karıştırır ve "d"yi yazar.
  - "sirali": true → şıklar yazıldığı sırada kalır (ör. "I ve II", "Yalnız I" gibi), doğru şık "d" ile verilir.
  - Kimlik (i) = konu + metnin kısa özeti (soru eklense de eskilerin kimliği değişmez → ilerleme korunur).
Denetimler: 4 şık, tekrar eden şık yok, konu dersler'de var, aynı soru iki kez yok.
Kullanım: python -I icerik/birlestir.py
"""
import hashlib
import json
import os
import random
import sys

KOK = os.path.dirname(os.path.abspath(__file__))
CIKTI = os.path.join(os.path.dirname(KOK), "composeApp", "src", "commonMain", "composeResources", "files")
SIRA = ["mev", "sur", "tek", "emn", "ilk", "ulu"]


def oku(yol):
    with open(yol, encoding="utf-8") as f:
        return json.load(f)


def main():
    hatalar = []
    dersler = []
    for ad in SIRA:
        yol = os.path.join(KOK, "dersler", ad + ".json")
        if os.path.exists(yol):
            dersler.append(oku(yol))
    konular = {k["id"]: k for d in dersler for k in d["konular"]}
    for k in konular.values():
        for h in k.get("hap", []):
            if not h.get("b") or not h.get("m"):
                hatalar.append(f"{k['id']}: boş hap kartı")
        for c in k.get("kart", []):
            if not c.get("o") or not c.get("a"):
                hatalar.append(f"{k['id']}: boş bilgi kartı")

    os.makedirs(CIKTI, exist_ok=True)
    with open(os.path.join(CIKTI, "dersler.json"), "w", encoding="utf-8") as f:
        json.dump(dersler, f, ensure_ascii=False, separators=(",", ":"))

    toplam = 0
    gorulen = set()
    ozet = {}
    import glob
    for ad in SIRA:
        # bir dersin soruları birden çok dosyada olabilir: mev.json, mev_2.json, mev_hesap.json ...
        dosyalar = sorted(glob.glob(os.path.join(KOK, "sorular", ad + ".json")) + glob.glob(os.path.join(KOK, "sorular", ad + "_*.json")))
        if not dosyalar:
            continue
        cikti = []
        hepsi = [(os.path.basename(y), n, s) for y in dosyalar for n, s in enumerate(oku(y))]
        for dosya, n, s in hepsi:
            yer = f"{dosya} #{n + 1}"
            k = s.get("k")
            if k not in konular:
                hatalar.append(f"{yer}: bilinmeyen konu {k}")
                continue
            c = s["c"]
            if len(c) != 4:
                hatalar.append(f"{yer}: {len(c)} şık (4 olmalı — SRC sınavı A-D)")
            if len(set(x.strip() for x in c)) != len(c):
                hatalar.append(f"{yer}: tekrar eden şık")
            anahtar = " ".join(s["s"].lower().split()) + "|" + (s.get("p") or "")[:60]
            if anahtar in gorulen:
                hatalar.append(f"{yer}: aynı soru tekrar: {s['s'][:50]}")
            gorulen.add(anahtar)
            ozetk = hashlib.sha1(anahtar.encode("utf-8")).hexdigest()[:8]
            kimlik = f"{k}-{ozetk}"
            if s.get("sirali"):
                siklar = c
                dogru = s["d"]
            elif all(x.strip().lstrip("-").isdigit() for x in c):
                # sayısal şıklar KPSS'deki gibi küçükten büyüğe
                siklar = sorted(c, key=lambda x: int(x))
                dogru = siklar.index(c[0])
            else:
                rnd = random.Random(ozetk)
                sira = list(range(len(c)))
                rnd.shuffle(sira)
                siklar = [c[i] for i in sira]
                dogru = sira.index(0)
            o = {"i": kimlik, "k": k, "s": s["s"], "c": siklar, "d": dogru}
            if s.get("a"):
                o["a"] = s["a"]
            if s.get("p"):
                o["p"] = s["p"]
            cikti.append(o)
            ozet[k] = ozet.get(k, 0) + 1
        with open(os.path.join(CIKTI, f"sorular_{ad}.json"), "w", encoding="utf-8") as f:
            json.dump(cikti, f, ensure_ascii=False, separators=(",", ":"))
        toplam += len(cikti)
        print(f"{ad}: {len(cikti)} soru")

    bos = [k for k, v in konular.items() if not v.get("uretec") and ozet.get(k, 0) == 0]
    kart = sum(len(k.get("kart", [])) for k in konular.values())
    hap = sum(len(k.get("hap", [])) for k in konular.values())
    print(f"TOPLAM: {toplam} soru, {len(konular)} konu, {hap} özet kartı, {kart} bilgi kartı")
    if bos:
        print("Sorusu olmayan konular:", ", ".join(bos))
    if hatalar:
        print("\nHATALAR:")
        for h in hatalar:
            print(" -", h)
        sys.exit(1)


if __name__ == "__main__":
    main()
