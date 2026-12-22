import SwiftUI

/// Pure SwiftUI Neo-Brutalist primitives matching Android `Brutalist.kt`.
/// - Slightly curved corners: `8pt` for cards/buttons/dialogs, `6pt` for badges/chips
/// - Crisp solid borders: `2–2.5pt`
/// - Hard offset solid drop shadows: `3–4pt`
public struct BrutalistFrameModifier: ViewModifier {
    let backgroundColor: Color
    let borderColor: Color
    let shadowColor: Color
    let borderWidth: CGFloat
    let offsetX: CGFloat
    let offsetY: CGFloat
    let cornerRadius: CGFloat

    public func body(content: Content) -> some View {
        let shape = RoundedRectangle(cornerRadius: cornerRadius, style: .continuous)
        content
            .background(
                ZStack {
                    shape
                        .fill(shadowColor)
                        .offset(x: offsetX, y: offsetY)
                    shape
                        .fill(backgroundColor)
                }
            )
            .overlay(
                shape.stroke(borderColor, lineWidth: borderWidth)
            )
    }
}

public extension View {
    func brutalistFrame(
        background: Color,
        border: Color,
        shadow: Color,
        borderWidth: CGFloat = 2,
        offsetX: CGFloat = 3,
        offsetY: CGFloat = 3,
        cornerRadius: CGFloat = 8
    ) -> some View {
        modifier(
            BrutalistFrameModifier(
                backgroundColor: background,
                borderColor: border,
                shadowColor: shadow,
                borderWidth: borderWidth,
                offsetX: offsetX,
                offsetY: offsetY,
                cornerRadius: cornerRadius
            )
        )
    }
}

/// Slightly curved (`6pt`) Neo-Brutalist uppercase badge with crisp solid border.
public struct BrutalistBadge: View {
    let text: String
    let background: Color
    let foreground: Color
    let border: Color

    public init(text: String, background: Color, foreground: Color, border: Color) {
        self.text = text
        self.background = background
        self.foreground = foreground
        self.border = border
    }

    public var body: some View {
        Text(text.uppercased())
            .font(.system(size: 10, weight: .heavy, design: .rounded))
            .tracking(0.8)
            .foregroundColor(foreground)
            .lineLimit(1)
            .padding(.horizontal, 6)
            .padding(.vertical, 2)
            .background(background)
            .clipShape(RoundedRectangle(cornerRadius: 6, style: .continuous))
            .overlay(
                RoundedRectangle(cornerRadius: 6, style: .continuous)
                    .stroke(border, lineWidth: 1.5)
            )
    }
}
