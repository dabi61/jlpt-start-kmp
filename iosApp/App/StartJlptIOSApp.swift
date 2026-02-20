import SharedApp
import SwiftUI

final class SharedBootstrap: ObservableObject {
    let bridge = SharedAppBridge()

    init() {
        bridge.startProduction(isDebug: true)
    }

    deinit {
        bridge.stop()
    }
}

@main
struct StartJlptIOSApp: App {
    @StateObject private var bootstrap = SharedBootstrap()

    var body: some Scene {
        WindowGroup {
            ContentView(bridge: bootstrap.bridge)
        }
    }
}
