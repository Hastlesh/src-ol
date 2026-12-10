import UIKit
import StoreKit
import AppTrackingTransparency
import GoogleMobileAds
import ComposeApp

/// Kotlin'in IosKopru arayüzünün iPhone karşılığı: Google Mobile Ads + mağaza puanı.
final class Kopru: NSObject, IosKopru {
    static let paylasilan = Kopru()

    // Reklam birimleri (AdMob "SRC Ol iOS" ~5322272456). Deneme (Debug) derlemesinde Google'ın test birimleri.
    #if DEBUG
    private let seritBirimi = "ca-app-pub-3940256099942544/2435281174"
    private let gecisBirimi = "ca-app-pub-3940256099942544/4411468910"
    #else
    private let seritBirimi = "ca-app-pub-6396011409934303/9759164738"
    private let gecisBirimi = "ca-app-pub-6396011409934303/2380027309"
    #endif
    private var gecis: GADInterstitialAd?
    private var reklamBasladi = false
    private var izinSoruluyor = false
    private var bekleyenSeritler: [GADBannerView] = []

    /// Gösterim modu (yalnız simülatör testi, CI ortam değişkeni): reklam ve takip izni penceresi yok — mağaza ekran görüntüleri için
    static let gosterim = ProcessInfo.processInfo.environment["SRC_GOSTERIM"] == "1"

    /// Önce Apple'ın takip izni sorulur (iOS 14.5+ zorunlu). Pencere yalnız uygulama etkinken ve 1 sn sonra istenir;
    /// sistem cevapsız dönerse (notDetermined) bir sonraki öne gelişte tekrar sorulur. Hiçbir reklam cevaptan önce yüklenmez.
    func reklamlariBaslat() {
        guard !reklamBasladi, !izinSoruluyor, !Kopru.gosterim else { return }
        izinSoruluyor = true
        DispatchQueue.main.asyncAfter(deadline: .now() + 1.0) {
            guard UIApplication.shared.applicationState == .active else { self.izinSoruluyor = false; return }
            ATTrackingManager.requestTrackingAuthorization { durum in
                DispatchQueue.main.async {
                    self.izinSoruluyor = false
                    if durum == .notDetermined { return }
                    guard !self.reklamBasladi else { return }
                    self.reklamBasladi = true
                    GADMobileAds.sharedInstance().start { _ in
                        self.gecisYukle()
                        self.bekleyenSeritler.forEach { $0.load(GADRequest()) }
                        self.bekleyenSeritler.removeAll()
                    }
                }
            }
        }
    }
    private func gecisYukle() {
        GADInterstitialAd.load(withAdUnitID: gecisBirimi, request: GADRequest()) { ad, _ in self.gecis = ad }
    }
    func seritGorunum() -> UIView {
        if Kopru.gosterim { return UIView() }
        let b = GADBannerView(adSize: GADCurrentOrientationAnchoredAdaptiveBannerAdSizeWithWidth(UIScreen.main.bounds.width))
        b.adUnitID = seritBirimi
        b.rootViewController = Kopru.ustDenetleyici()
        if reklamBasladi { b.load(GADRequest()) } else { bekleyenSeritler.append(b) }
        return b
    }
    func gecisGoster() -> Bool {
        guard let ad = gecis, let kok = Kopru.ustDenetleyici() else { gecisYukle(); return false }
        gecis = nil
        ad.present(fromRootViewController: kok)
        DispatchQueue.main.asyncAfter(deadline: .now() + 2) { self.gecisYukle() }
        return true
    }
    /// Apple'ın kendi puan penceresi (Apple yılda en fazla 3 kez gösterir)
    func puanIste() {
        if let sahne = UIApplication.shared.connectedScenes.compactMap({ $0 as? UIWindowScene }).first {
            SKStoreReviewController.requestReview(in: sahne)
        }
    }
    static func ustDenetleyici() -> UIViewController? {
        let sahne = UIApplication.shared.connectedScenes.compactMap { $0 as? UIWindowScene }.first
        var v = sahne?.windows.first(where: { $0.isKeyWindow })?.rootViewController
        while let p = v?.presentedViewController { v = p }
        return v
    }
}
