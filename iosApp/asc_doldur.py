"""SRC Ol — App Store Connect kaydını API ile doldurur (tarayıcı gerekmez). Tekrar çalıştırılabilir.
Çalıştır: python iosApp\\asc_doldur.py [--ekran] [--video yol.mp4]
App Privacy (gizlilik etiketleri: "Veri toplanmıyor") API'de yok → ASC web sayfasından/iris ile girilir.
Fiyat: ÜCRETSİZ (AdMob reklamlı; kullanıcı kararı 2026-12-04, şirket yok).
"""
import argparse, glob, json, os, sys, uuid
sys.path.insert(0, r"C:\Users\GAMEPOWER\Desktop\Uygulamalar")
import asc

APP = "6842973638"
KOK = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
GIZLILIK = "https://hastlesh.github.io/src-ol/"
DESTEK = "https://hastlesh.github.io/src-ol/#destek"

ALT_BASLIK = "SRC 1-2-3-4 soru ve deneme"
ANAHTAR = "src,src4,src2,src belgesi,takograf,şoför,tır,kamyon,otobüs,mesleki yeterlilik,sınav,cmr,adr"
TANITIM = ("SRC belgeni ilk sınavda al: 1000'den fazla açıklamalı soru, süreli sınav provası, takograf ve süre "
           "kuralları. Ücretsiz, üyeliksiz, internetsiz.")
ACIKLAMA = """SRC Ol, SRC (mesleki yeterlilik) sınavına hazırlanan kamyon, tır, otobüs ve servis şoförleri için hazırlandı. Ücretsiz, üyelik yok, internet gerekmez.

• 1000'den fazla özgün soru: Taşımacılık Mevzuatı, Çalışma Süreleri ve Takograf, Araç Tekniği ve Ekonomik Sürüş, Yük ve Yolcu Güvenliği, İlk Yardım ve Sürücü Sağlığı, Uluslararası Taşımacılık.
• SRC 1, SRC 2, SRC 3 ve SRC 4: kendi belgeni seç; uluslararası türlerde CMR, TIR karnesi, gümrük ve kabotaj konuları da gelir.
• Her sorudan sonra doğru cevap ve açıklama.
• Sınav provası ve mini deneme: süreli, 100 üzerinden puan, geçme notu 70.
• Hesap soruları: 4,5 saat kuralı, 45 dakika mola, günlük 9 saat, haftalık 56 saat, iki haftalık 90 saat, günlük ve haftalık dinlenme… gerçek senaryolarla.
• 38 konu, konu özetleri ve 135 bilgi kartı: takograf kartları ve simgeleri, belgeler, ilk yardım.
• Yanlışlarım: yanlış yaptığın sorular aralıklı tekrarla yeniden gelir.
• Günlük hedef, seri, seviye ve rozetlerle her gün biraz çalış.
• Koyu tema, sınava kalan gün sayacı.

Soru çözerken ve kart çalışırken reklam gösterilmez. İlerlemen yalnızca telefonunda saklanır.

SRC Ol resmî bir uygulama değildir; Millî Eğitim Bakanlığı ile bağlantısı yoktur. Sorular ve konu özetleri tarafımızdan yazılmıştır; güncel mevzuat için resmî kaynakları esas alın."""

NOT = """{video}1. PURPOSE & AUDIENCE
SRC Ol is a study app for professional drivers in Turkey preparing for the SRC exam (Mesleki Yeterlilik / Certificate of Professional Competence for commercial truck, bus and coach drivers; the exam is held by the Turkish Ministry of National Education). It contains 1,000+ practice questions written by us in 6 subjects (transport regulations, driving and rest times and tachograph, vehicle technology and eco-driving, cargo and passenger safety, first aid and driver health, international transport), topic summaries, flashcards, timed practice exams and a mistakes review.

2. HOW TO USE
- No account, no login, no registration, no in-app purchases. The app is free.
- On first launch a short welcome screen asks for an optional first name, SRC type (1-4), exam date and daily goal; tap "Hadi baslayalim!" (Let's start).
- Home ("Ana Sayfa"): "Hizli 10" = 10 mixed questions, "Mini Deneme" = 20-question timed exam, "Yanlislarim" = mistakes, "Bilgi Kartlari" = flashcards.
- "Dersler" tab: pick a subject, then a topic summary or a topic test; "Sinav Provasi" = 40-question timed exam. "Kartlar" tab: flashcards. "Profil" tab: statistics and settings.
- All content is bundled in the app; it works offline.

3. EXTERNAL SERVICES
- Google AdMob only: a banner on the main tabs and at most one interstitial every 10 minutes after finishing a practice exam. The App Tracking Transparency prompt is shown before ads start; if the user declines, non-personalized ads are shown. Ads are NOT shown while solving questions or studying flashcards.
- Apple StoreKit rating prompt (SKStoreReviewController).
- No analytics SDK, no AI services, no payment processors, no authentication services, no user-generated content. Progress is stored only on the device.

4. REGIONAL DIFFERENCES
The app is in Turkish, is about a Turkish professional driver exam and is distributed only in Turkey. It works the same everywhere.

5. REGULATED CONTENT
SRC Ol is NOT a government app and is not affiliated with the Ministry of National Education; this is stated in the app, the store description and the privacy page. All questions, summaries and flashcards were written by us. The app does not issue certificates or register anyone for exams."""

YAS = {"advertising": True, "alcoholTobaccoOrDrugUseOrReferences": "NONE", "contests": "NONE",
       "datingAndRelationships": False, "gambling": False, "gamblingSimulated": "NONE", "gunsOrOtherWeapons": "NONE",
       "healthOrWellnessTopics": False, "lootBox": False, "medicalOrTreatmentInformation": "NONE",
       "messagingAndChat": False, "parentalControls": False, "profanityOrCrudeHumor": "NONE", "ageAssurance": False,
       "sexualContentGraphicAndNudity": "NONE", "sexualContentOrNudity": "NONE", "sharedLocation": False,
       "socialMedia": False, "socialMediaAgeRestricted": False, "horrorOrFearThemes": "NONE",
       "matureOrSuggestiveThemes": "NONE", "unrestrictedWebAccess": False, "userGeneratedContent": False,
       "violenceCartoonOrFantasy": "NONE", "violenceRealisticProlongedGraphicOrSadistic": "NONE",
       "violenceRealistic": "NONE"}


def adim(ad, f):
    try:
        f(); print("TAMAM ", ad)
    except Exception as e:
        print("HATA  ", ad, str(e)[:600])


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--ekran", action="store_true", help="magaza/ios_ham/*.png ekran görüntülerini yükle")
    p.add_argument("--video", help="inceleme için gerçek iPhone ekran kaydı (.mp4)")
    o = p.parse_args()
    assert len(ALT_BASLIK) <= 30 and len(ANAHTAR) <= 100 and len(TANITIM) <= 170, (len(ALT_BASLIK), len(ANAHTAR), len(TANITIM))
    a = asc.Asc()

    info = a.get(f"/v1/apps/{APP}/appInfos")["data"][0]["id"]
    iloc = a.get(f"/v1/appInfos/{info}/appInfoLocalizations")["data"][0]["id"]
    ver = next(v for v in a.get(f"/v1/apps/{APP}/appStoreVersions")["data"]
               if v["attributes"]["appStoreState"] in ("PREPARE_FOR_SUBMISSION", "DEVELOPER_REJECTED", "REJECTED", "METADATA_REJECTED"))
    vid = ver["id"]
    vloc = a.get(f"/v1/appStoreVersions/{vid}/appStoreVersionLocalizations")["data"][0]["id"]

    adim("ad bilgisi (alt başlık, gizlilik URL)", lambda: a.patch("appInfoLocalizations", iloc,
         {"subtitle": ALT_BASLIK, "privacyPolicyUrl": GIZLILIK}))
    adim("kategori Eğitim / Başvuru Kaynakları", lambda: a.patch("appInfos", info, iliski={
        "primaryCategory": {"data": {"type": "appCategories", "id": "EDUCATION"}},
        "secondaryCategory": {"data": {"type": "appCategories", "id": "REFERENCE"}}}))
    adim("yaş derecelendirmesi (4+, reklam var)", lambda: a.patch("ageRatingDeclarations", info, YAS))
    adim("içerik hakları (üçüncü taraf içerik yok)", lambda: a.patch("apps", APP,
         {"contentRightsDeclaration": "DOES_NOT_USE_THIRD_PARTY_CONTENT"}))

    def fiyat():
        try:
            a.istek("GET", f"/v1/appPriceSchedules/{APP}/manualPrices", sessiz=True); return
        except RuntimeError:
            pass
        pp = a.get(f"/v1/apps/{APP}/appPricePoints?filter[territory]=TUR&limit=1")["data"][0]
        assert float(pp["attributes"]["customerPrice"]) == 0, pp
        g = "${f}"
        a.istek("POST", "/v1/appPriceSchedules", {"data": {"type": "appPriceSchedules", "relationships": {
            "app": {"data": {"type": "apps", "id": APP}},
            "baseTerritory": {"data": {"type": "territories", "id": "TUR"}},
            "manualPrices": {"data": [{"type": "appPrices", "id": g}]}}},
            "included": [{"type": "appPrices", "id": g, "attributes": {"startDate": None},
                          "relationships": {"appPricePoint": {"data": {"type": "appPricePoints", "id": pp["id"]}}}}]})
    adim("fiyat: ücretsiz", fiyat)

    def bolge():
        try:
            a.istek("GET", f"/v1/apps/{APP}/appAvailabilityV2", sessiz=True); return
        except RuntimeError:
            pass
        # Apple tüm ülkelerin listelenmesini istiyor: Türkiye açık, diğerleri kapalı
        ulkeler = [t["id"] for t in a.get("/v1/territories?limit=200")["data"]]
        a.istek("POST", "/v2/appAvailabilities", {"data": {"type": "appAvailabilities",
            "attributes": {"availableInNewTerritories": False}, "relationships": {
                "app": {"data": {"type": "apps", "id": APP}},
                "territoryAvailabilities": {"data": [{"type": "territoryAvailabilities", "id": "${%s}" % u} for u in ulkeler]}}},
            "included": [{"type": "territoryAvailabilities", "id": "${%s}" % u, "attributes": {"available": u == "TUR"},
                          "relationships": {"territory": {"data": {"type": "territories", "id": u}}}} for u in ulkeler]})
    adim("satış bölgesi: yalnız Türkiye", bolge)

    adim("sürüm metinleri", lambda: a.patch("appStoreVersionLocalizations", vloc, {
        "description": ACIKLAMA, "keywords": ANAHTAR, "promotionalText": TANITIM, "supportUrl": DESTEK,
        "marketingUrl": "https://hastlesh.github.io/"}))  # AdMob app-ads.txt doğrulaması bu alan adına bakar

    def surum():
        yapilar = a.get(f"/v1/builds?filter[app]={APP}&filter[processingState]=VALID&sort=-uploadedDate&limit=1")["data"]
        a.patch("appStoreVersions", vid, {"copyright": "2026 Celik Games", "releaseType": "AFTER_APPROVAL"},
                {"build": {"data": {"type": "builds", "id": yapilar[0]["id"]}}})
        print("       yapı:", yapilar[0]["attributes"]["version"])
    adim("telif + yapı seçimi", surum)

    def inceleme():
        nit = {"contactFirstName": "Hasan", "contactLastName": "Çelik", "contactPhone": "+905534311699",
               "contactEmail": "celikgames.studio@gmail.com", "demoAccountRequired": False,
               "notes": NOT.format(video=(
                   f"SCREEN RECORDING: attached below ({os.path.basename(o.video)}) - recorded on a physical iPhone with "
                   "the TestFlight build, starting from launching the app from the Home Screen.\n\n") if o.video else "")}
        d = a.get(f"/v1/appStoreVersions/{vid}/appStoreReviewDetail").get("data")
        if d:
            a.patch("appStoreReviewDetails", d["id"], nit); rid = d["id"]
        else:
            rid = a.post("appStoreReviewDetails", nit, {"appStoreVersion": {"data": {"type": "appStoreVersions", "id": vid}}})["data"]["id"]
        if o.video:
            for ek in a.get(f"/v1/appStoreReviewDetails/{rid}/appStoreReviewAttachments")["data"]:
                a.istek("DELETE", f"/v1/appStoreReviewAttachments/{ek['id']}")
            a.dosya_yukle("appStoreReviewAttachments", "appStoreReviewDetail", "appStoreReviewDetails", rid, o.video)
    adim("inceleme iletişimi + notu" + (" + video" if o.video else ""), inceleme)

    if o.ekran:
        def ekran():
            setler = a.get(f"/v1/appStoreVersionLocalizations/{vloc}/appScreenshotSets")["data"]
            s = next((x for x in setler if x["attributes"]["screenshotDisplayType"] == "APP_IPHONE_67"), None)
            if s:
                for e in a.get(f"/v1/appScreenshotSets/{s['id']}/appScreenshots")["data"]:
                    a.istek("DELETE", f"/v1/appScreenshots/{e['id']}")
            else:
                s = a.post("appScreenshotSets", {"screenshotDisplayType": "APP_IPHONE_67"},
                           {"appStoreVersionLocalization": {"data": {"type": "appStoreVersionLocalizations", "id": vloc}}})["data"]
            for f in sorted(glob.glob(os.path.join(KOK, "magaza", "ios_ham", "*.png"))):
                a.dosya_yukle("appScreenshots", "appScreenshotSet", "appScreenshotSets", s["id"], f)
                print("       yüklendi", os.path.basename(f))
        adim("ekran görüntüleri (6,9\")", ekran)


if __name__ == "__main__":
    main()
