import SwiftUI

@main
struct DeTodoUnTinApp: App {
    var body: some Scene {
        WindowGroup {
            StoreRootView()
                .preferredColorScheme(.light)
        }
    }
}
