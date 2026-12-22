import SwiftUI

// MARK: - Color Hex Extension
extension Color {
    init(hex: String) {
        let hex = hex.trimmingCharacters(in: CharacterSet.alphanumerics.inverted)
        var int: UInt64 = 0
        Scanner(string: hex).scanHexInt64(&int)
        let a, r, g, b: UInt64
        switch hex.count {
        case 3:
            (a, r, g, b) = (255, (int >> 8) * 17, (int >> 4 & 0xF) * 17, (int & 0xF) * 17)
        case 6:
            (a, r, g, b) = (255, int >> 16, int >> 8 & 0xFF, int & 0xFF)
        case 8:
            (a, r, g, b) = (int >> 24, int >> 16 & 0xFF, int >> 8 & 0xFF, int & 0xFF)
        default:
            (a, r, g, b) = (255, 0, 0, 0)
        }

        self.init(
            .sRGB,
            red: Double(r) / 255,
            green: Double(g) / 255,
            blue: Double(b) / 255,
            opacity: Double(a) / 255
        )
    }
}

// MARK: - Editorial Neo-Brutalist Color Tokens (Identical Hex Parity with Android Color.kt)
/// Informed by Material 3 semantic color roles, Apple HIG contrast guidelines,
/// and restrained Neo-Brutalist surface framing (zero external UI dependencies).
public struct CogniColors {
    // Light Mode
    public static let canvas = Color(hex: "F7F5F0")
    public static let surface = Color(hex: "FFFFFF")
    public static let subtle = Color(hex: "EFECE6")
    public static let ink = Color(hex: "18181B")
    public static let inkSecondary = Color(hex: "52525B")
    public static let inkMuted = Color(hex: "71717A")

    public static let accent = Color(hex: "1D4ED8")
    public static let accentTint = Color(hex: "E8EFFE")
    public static let completedBg = Color(hex: "DCFCE7")
    public static let completedInk = Color(hex: "15803D")
    public static let bestBg = Color(hex: "FEF3C7")
    public static let bestInk = Color(hex: "B45309")
    public static let errorBg = Color(hex: "FEE2E2")
    public static let errorInk = Color(hex: "B91C1C")

    // Dark Mode
    public static let darkCanvas = Color(hex: "111315")
    public static let darkSurface = Color(hex: "1A1D21")
    public static let darkSubtle = Color(hex: "23272D")
    public static let darkInk = Color(hex: "E5E7EB")
    public static let darkInkSecondary = Color(hex: "A1A1AA")
    public static let darkInkMuted = Color(hex: "8C929C")

    public static let darkAccent = Color(hex: "60A5FA")
    public static let darkAccentTint = Color(hex: "1E2B3D")
    public static let darkCompletedBg = Color(hex: "132A1E")
    public static let darkCompletedInk = Color(hex: "4ADE80")
    public static let darkBestBg = Color(hex: "2C2211")
    public static let darkBestInk = Color(hex: "FBBF24")
    public static let darkErrorBg = Color(hex: "2D1418")
    public static let darkErrorInk = Color(hex: "F87171")
}

// MARK: - Dynamic Theme Palette Resolver
public struct CogniThemePalette {
    public let isDark: Bool

    public var background: Color {
        isDark ? CogniColors.darkCanvas : CogniColors.canvas
    }

    public var surface: Color {
        isDark ? CogniColors.darkSurface : CogniColors.surface
    }

    public var cardBorder: Color {
        isDark ? CogniColors.darkInk : CogniColors.ink
    }

    public var shadowColor: Color {
        isDark ? Color.black : CogniColors.ink
    }

    public var clueCardSurface: Color {
        isDark ? CogniColors.darkSurface : CogniColors.surface
    }

    public var revealCardSurface: Color {
        isDark ? CogniColors.darkCompletedBg : CogniColors.completedBg
    }

    public var revealCardBorder: Color {
        isDark ? CogniColors.darkInk : CogniColors.ink
    }

    public var accentTeal: Color {
        isDark ? CogniColors.darkCompletedInk : CogniColors.completedInk
    }

    public var primaryInk: Color {
        isDark ? CogniColors.darkInk : CogniColors.ink
    }

    public var secondaryInk: Color {
        isDark ? CogniColors.darkInkSecondary : CogniColors.inkSecondary
    }

    public var mutedInk: Color {
        isDark ? CogniColors.darkInkMuted : CogniColors.inkMuted
    }

    public var primaryAction: Color {
        isDark ? CogniColors.darkAccent : CogniColors.accent
    }

    public var primaryActionText: Color {
        isDark ? CogniColors.darkCanvas : CogniColors.surface
    }

    public var selectedOptionBg: Color {
        isDark ? CogniColors.darkAccentTint : CogniColors.accentTint
    }

    public var selectedOptionBorder: Color {
        isDark ? CogniColors.darkAccent : CogniColors.accent
    }

    public var selectedOptionText: Color {
        isDark ? CogniColors.darkInk : CogniColors.ink
    }

    public var badgeBg: Color {
        isDark ? CogniColors.darkSubtle : CogniColors.subtle
    }

    public var badgeBorder: Color {
        isDark ? CogniColors.darkInk : CogniColors.ink
    }

    public var badgeText: Color {
        isDark ? CogniColors.darkInkSecondary : CogniColors.inkSecondary
    }

    public var unmatchedBg: Color {
        isDark ? CogniColors.darkErrorBg : CogniColors.errorBg
    }

    public var unmatchedBorder: Color {
        isDark ? CogniColors.darkErrorInk : CogniColors.errorInk
    }

    public var unmatchedText: Color {
        isDark ? CogniColors.darkErrorInk : CogniColors.errorInk
    }

    public var bestBg: Color {
        isDark ? CogniColors.darkBestBg : CogniColors.bestBg
    }

    public var bestInk: Color {
        isDark ? CogniColors.darkBestInk : CogniColors.bestInk
    }
}
