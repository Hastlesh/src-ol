# SRC Ol — SRC (mesleki yeterlilik) sınavı hazırlık uygulaması (Celik Games)

**Paket:** com.celikgames.srcol · **Sürüm:** 1.0 ÖRNEK (2026-12-04) · KPSS Ol altyapısından (Kotlin Multiplatform + Compose)
**İş modeli:** ÜCRETLİ (tek seferlik), REKLAM YOK, internet izni yok. Fiyat önerisi 49,99 TL ya da ücretsiz deneme + tek seferlik kilit.

## Derleme
- Android deneme: `powershell -ExecutionPolicy Bypass -File yap.ps1 -deneme -kur` → telefona "SRC Ol K"
- İçerik: `python -I icerik\birlestir.py` (4 şık zorunlu — SRC sınavı A-D)
- Simge: `python tasarim\ikon_yap.py` (turuncu zemin, yol, SRC yazısı, yeşil tik)

## İçerik (icerik\) — ders kimlikleri
mev Taşımacılık Mevzuatı · sur Çalışma Süreleri ve Takograf · tek Araç Tekniği ve Ekonomik Sürüş ·
emn Yük ve Yolcu Güvenliği · ilk İlk Yardım ve Sürücü Sağlığı · ulu Uluslararası Taşımacılık (yalnız SRC 1/3, bolum "ulus")
**1004 soru** (2026-12-04): mev 166, sur 294, tek 166, emn 131, ilk 135, ulu 112 · 38 konu, 97 özet, 135 kart — HEPSİ BİZİM YAZIMIMIZ.
- Bir dersin soruları birden çok dosyada: `sorular\<ders>.json`, `<ders>_2.json`, `<ders>_3.json`, `<ders>_hesap.json` (birlestir.py hepsini okur).
- `uret_hesap.py` → 241 hesap sorusu (süre kuralları, takip mesafesi, mil→km); kurallar değişirse yalnız bu dosya güncellenir, sonra birlestir.py.
- Çeldirici kalitesi: `celdirici_*.py` yamaları — doğru cevabın "en uzun şık" olarak göze batmaması için. Yeni soru yazarken yanlış şıklar da doğru cevap kadar ayrıntılı ve makul olmalı (saçma şık yazma). Ölçüm: doğru/en uzun yanlış ≥ 1,6 olan soru sayısı (şu an 42, çoğu tek terimlik cevap).

## Yayından önce yapılacaklar
1. Resmî sınav biçimini doğrula (soru sayısı, süre, ders dağılımı) — şimdilik "Sınav Provası" 40 soru / 60 dk varsayım (Durum.miniDeneme).
2. MEB'in herkese açık SRC soruları var mı araştır; yoksa her derste 50+ özgün soru yaz.
3. Mevzuat ayrıntılarını güncel kaynaktan doğrula (yetki belgeleri, cezalar, takograf saklama süreleri).
4. iOS: Kopru.swift'ten AdMob/ATT kaldır, project.yml'den GoogleMobileAds ve NSUserTrackingUsageDescription çıkar.
5. Ücret: App Store Connect "Paid Apps" sözleşmesi + banka/vergi (kullanıcı); Play'de ücretli uygulama için ödeme profili.
6. Uretec.kt (KPSS matematik üreteci) kullanılmıyor — silinebilir.
