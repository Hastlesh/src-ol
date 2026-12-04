import UIKit
import StoreKit
import ComposeApp

/// Kotlin'in IosKopru arayüzünün iPhone karşılığı. SRC Ol ücretli bir uygulamadır: reklam ve takip izni YOK.
final class Kopru: NSObject, IosKopru {
    static let paylasilan = Kopru()

    func seritGorunum() -> UIView { UIView() }
    func gecisGoster() -> Bool { false }

    /// Apple'ın kendi puan penceresi (Apple yılda en fazla 3 kez gösterir)
    func puanIste() {
        if let sahne = UIApplication.shared.connectedScenes.compactMap({ $0 as? UIWindowScene }).first {
            SKStoreReviewController.requestReview(in: sahne)
        }
    }
}
