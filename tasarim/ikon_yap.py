# -*- coding: utf-8 -*-
"""KPSS Ol simgesi: renkli zemin + beyaz optik form (renkli şıklar) + yeşil tik rozeti (Memur Ol / Ehliyet Ol çizgisi).
Çıktı: tasarim/ikon-1024.png, iOS AppIcon, Android mipmap'leri, Play 512 simgesi."""
import os
from PIL import Image, ImageDraw, ImageFilter

KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
S = 4096  # 4 kat büyük çiz, sonra küçült


def renk_gecis(boy, renkler):
    """Sol üstten sağ alta çok renkli geçiş"""
    kucuk = 256
    im = Image.new("RGB", (kucuk, kucuk))
    p = im.load()
    n = len(renkler) - 1
    for y in range(kucuk):
        for x in range(kucuk):
            t = (x + y) / (2 * (kucuk - 1))
            i = min(int(t * n), n - 1)
            f = t * n - i
            a, b = renkler[i], renkler[i + 1]
            p[x, y] = tuple(int(a[k] + (b[k] - a[k]) * f) for k in range(3))
    return im.resize((boy, boy), Image.BICUBIC)


def ciz():
    """SRC Ol: sarı-turuncu zemin, perspektifli yol (asfalt + kesik şerit), büyük SRC yazısı, yeşil tik rozeti"""
    from PIL import ImageFont
    im = renk_gecis(S, [(255, 202, 40), (255, 143, 0), (244, 81, 30)]).convert("RGBA")
    u = S / 1024

    # Yol: ufka doğru daralan asfalt
    yol = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    yd = ImageDraw.Draw(yol)
    yd.polygon([(430 * u, 470 * u), (594 * u, 470 * u), (1024 * u, 1024 * u), (0, 1024 * u)], fill=(38, 42, 56, 255))
    # kesik orta şerit (aşağı indikçe kalınlaşır)
    for y0, y1 in ((520, 575), (625, 705), (765, 870), (940, 1024)):
        w0, w1 = 6 + (y0 - 470) * 0.05, 6 + (y1 - 470) * 0.05
        yd.polygon([(512 * u - w0 * u, y0 * u), (512 * u + w0 * u, y0 * u), (512 * u + w1 * u, y1 * u), (512 * u - w1 * u, y1 * u)], fill=(255, 255, 255, 255))
    im.alpha_composite(yol)

    # SRC yazısı (gölgeli)
    yaz_tipi = None
    for ad in ("C:/Windows/Fonts/seguibl.ttf", "C:/Windows/Fonts/arialbd.ttf"):
        if os.path.exists(ad):
            yaz_tipi = ImageFont.truetype(ad, int(300 * u)); break
    golge = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    gd = ImageDraw.Draw(golge)
    gd.text((512 * u + 10 * u, 250 * u + 16 * u), "SRC", font=yaz_tipi, fill=(120, 40, 0, 150), anchor="mm")
    im.alpha_composite(golge.filter(ImageFilter.GaussianBlur(14 * u)))
    d = ImageDraw.Draw(im)
    d.text((512 * u, 250 * u), "SRC", font=yaz_tipi, fill=(255, 255, 255, 255), anchor="mm")

    # Tik rozeti (sağ alt, Memur Ol gibi): beyaz halka + yeşil daire + beyaz tik
    cx, cy, R = 705 * u, 715 * u, 165 * u
    d.ellipse((cx - R, cy - R, cx + R, cy + R), fill=(255, 255, 255, 255))
    R2 = 135 * u
    d.ellipse((cx - R2, cy - R2, cx + R2, cy + R2), fill=(27, 178, 108, 255))
    w = int(40 * u)
    tik = [(cx - 70 * u, cy + 2 * u), (cx - 18 * u, cy + 52 * u), (cx + 75 * u, cy - 52 * u)]
    d.line(tik, fill=(255, 255, 255, 255), width=w, joint="curve")
    for px, py in (tik[0], tik[2]):
        d.ellipse((px - w / 2, py - w / 2, px + w / 2, py + w / 2), fill=(255, 255, 255, 255))
    return im


def yaz(im, boy, yol):
    os.makedirs(os.path.dirname(yol), exist_ok=True)
    im.resize((boy, boy), Image.LANCZOS).convert("RGB").save(yol, optimize=True)
    print(yol)


if __name__ == "__main__":
    im = ciz()
    yaz(im, 1024, os.path.join(KOK, "tasarim", "ikon-1024.png"))
    yaz(im, 1024, os.path.join(KOK, "iosApp", "Sources", "Assets.xcassets", "AppIcon.appiconset", "ikon-1024.png"))
    yaz(im, 512, os.path.join(KOK, "magaza", "play", "simge_512.png"))
    res = os.path.join(KOK, "composeApp", "src", "androidMain", "res")
    for ad, boy in (("mdpi", 48), ("hdpi", 72), ("xhdpi", 96), ("xxhdpi", 144), ("xxxhdpi", 192)):
        yaz(im, boy, os.path.join(res, "mipmap-" + ad, "ic_launcher.png"))
