import SwiftUI

@main
struct OctaveTVApp: App {
    var body: some Scene {
        WindowGroup { PlaceholderScreen() }
    }
}

// Placeholder until the first designed screen replaces it.
private struct PlaceholderScreen: View {
    var body: some View {
        ZStack {
            Color.black.ignoresSafeArea()
            Text("Octave")
                .font(.largeTitle)
                .foregroundStyle(.white)
        }
    }
}
