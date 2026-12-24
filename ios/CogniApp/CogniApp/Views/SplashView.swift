import SwiftUI

/// Neo-Brutalist splash screen fallback (primary launch overlay is `BrutalistSplashView`).
/// Plays once per launch, supports tap-to-skip, and respects `accessibilityReduceMotion`.
public struct SplashView: View {
    @Binding public var isSplashActive: Bool
    @Environment(\.accessibilityReduceMotion) private var reduceMotion
    @State private var opacity: Double = 0.0
    @State private var scale: CGFloat = 0.94
    @State private var didFinish: Bool = false

    private var palette: CogniThemePalette { CogniThemePalette(isDark: false) }

    public var body: some View {
        ZStack {
            palette.background
                .ignoresSafeArea()

            VStack(spacing: 16) {
                ZStack {
                    Text("📖")
                        .font(.system(size: 46))
                }
                .frame(width: 96, height: 96)
                .brutalistFrame(
                    background: palette.primaryAction,
                    border: palette.cardBorder,
                    shadow: palette.shadowColor,
                    borderWidth: 2,
                    offsetX: 3,
                    offsetY: 3,
                    cornerRadius: 8
                )

                Text("CogniApp")
                    .font(CogniTypography.displayLarge(size: 32))
                    .foregroundColor(palette.primaryInk)

                Text("Fun clue & guessing game for all ages")
                    .font(CogniTypography.body(size: 16))
                    .foregroundColor(palette.secondaryInk)
                    .multilineTextAlignment(.center)
                    .padding(.horizontal, 32)
            }
            .opacity(reduceMotion ? 1.0 : opacity)
            .scaleEffect(reduceMotion ? 1.0 : scale)
        }
        .contentShape(Rectangle())
        .onTapGesture {
            finishSplash()
        }
        .task {
            if reduceMotion {
                opacity = 1.0
                scale = 1.0
                try? await Task.sleep(nanoseconds: 500_000_000)
                finishSplash()
                return
            }
            withAnimation(.easeOut(duration: 0.45)) {
                opacity = 1.0
                scale = 1.0
            }
            try? await Task.sleep(nanoseconds: 850_000_000)
            finishSplash()
        }
    }

    private func finishSplash() {
        guard !didFinish else { return }
        didFinish = true
        if reduceMotion {
            isSplashActive = false
        } else {
            withAnimation(.easeOut(duration: 0.16)) {
                isSplashActive = false
            }
        }
    }
}
