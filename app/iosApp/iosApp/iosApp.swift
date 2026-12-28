import SwiftUI
import ComposeApp
import GoogleMaps
import heresdk

@main
struct ComposeApp: App {
    init() {
        if MapsProviderConfig.shared.IS_GOOGLE_MAPS {
            initGoogleMaps()
        } else {
            initHereSdk()
        }
    }

    var body: some Scene {
        WindowGroup {
            ContentView().ignoresSafeArea(.all)
        }
    }

    private func initGoogleMaps() {
        let apiKey = GoogleBuildConfig.shared.GOOGLE_MAPS_API_KEY
        guard !apiKey.isEmpty, GMSServices.provideAPIKey(apiKey) else {
            print("Google Maps SDK initialization failed: invalid or missing API key")
            return
        }
        GoogleSdkBridgeHolder.shared.mapsViewBridge = GoogleMapsViewBridgeImpl()
    }

    private func initHereSdk() {
        let authMode = AuthenticationMode.withKeySecret(
            accessKeyId: BuildConfig.shared.HERE_ACCESS_KEY_ID,
            accessKeySecret: BuildConfig.shared.HERE_ACCESS_KEY_SECRET
        )
        let options = SDKOptions(authenticationMode: authMode)
        do {
            try SDKNativeEngine.makeSharedInstance(options: options)
        } catch {
            print("HERE SDK initialization failed: \(error)")
            return
        }
        HereSdkBridgeHolder.shared.searchBridge = HereSearchBridgeImpl()
        HereSdkBridgeHolder.shared.mapsViewBridge = HereMapsViewBridgeImpl()
        HereSdkBridgeHolder.shared.routeBridge = HereRouteBridgeImpl()
    }
}

struct ContentView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainKt.mainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}
