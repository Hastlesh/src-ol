import SwiftUI
import ComposeApp

@main
struct SrcOlApp: App {
    var body: some Scene {
        WindowGroup {
            KotlinEkran().ignoresSafeArea()
        }
    }
}

/// Kotlin (Compose Multiplatform) arayüzünü SwiftUI içine yerleştirir
struct KotlinEkran: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController { MainViewControllerKt.MainViewController(kopru: Kopru.paylasilan) }
    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
