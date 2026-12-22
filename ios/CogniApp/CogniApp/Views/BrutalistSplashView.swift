import SwiftUI
import UIKit

/// Fast (~850 ms) Neo-Brutalist launch splash overlay matching Android `BrutalistSplashOverlay.kt`.
/// Respects `UIAccessibility.isReduceMotionEnabled` and supports tap-to-skip.
public struct BrutalistSplashView: View {
    @Binding public var isSplashActive: Bool
    public let palette: CogniThemePalette

    @State private var logoScale: CGFloat = 0.84
    @State private var textOpacity: Double = 0
    @State private var didFinish: Bool = false

    public init(isSplashActive: Binding<Bool>, palette: CogniThemePalette) {
        self._isSplashActive = isSplashActive
        self.palette = palette
    }

    private func finishSplash() {
        guard !didFinish else { return }
        didFinish = true
        withAnimation(.easeOut(duration: 0.16)) {
            isSplashActive = false
        }
    }

    public var body: some View {
        ZStack {
            palette.background
                .ignoresSafeArea()

            VStack(spacing: 20) {
                ZStack {
                    Text("📖")
                        .font(.system(size: 50))
                }
                .frame(width: 104, height: 104)
                .brutalistFrame(
                    background: palette.primaryAction,
                    border: palette.cardBorder,
                    shadow: palette.shadowColor,
                    borderWidth: 2.5,
                    offsetX: 5,
                    offsetY: 5,
                    cornerRadius: 8
                )
                .scaleEffect(logoScale)

                VStack(spacing: 8) {
                    Text("CogniApp")
                        .font(.system(size: 32, weight: .heavy, design: .rounded))
                        .foregroundColor(palette.primaryInk)

                    BrutalistBadge(
                        text: "Fun Clue & Guessing Game",
                        background: palette.selectedOptionBg,
                        foreground: palette.primaryInk,
                        border: palette.cardBorder
                    )
                }
                .opacity(textOpacity)
            }
            .padding(24)
        }
        .contentShape(Rectangle())
        .onTapGesture {
            finishSplash()
        }
        .onAppear {
            if UIAccessibility.isReduceMotionEnabled {
                finishSplash()
                return
            }
            withAnimation(.spring(response: 0.32, dampingFraction: 0.65)) {
                logoScale = 1.0
            }
            withAnimation(.easeOut(duration: 0.18).delay(0.18)) {
                textOpacity = 1.0
            }
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.85) {
                finishSplash()
            }
        }
    }
}
