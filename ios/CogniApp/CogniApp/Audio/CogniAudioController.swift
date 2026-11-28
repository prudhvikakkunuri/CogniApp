import Foundation
import AVFoundation
import UIKit

/// Manages gentle tactile haptic feedback and confirmation chimes for CogniApp on iOS & iPadOS.
/// Parallels Android CogniAudioController with 100% feature parity.
public final class CogniAudioController: ObservableObject {
    public static let shared = CogniAudioController()

    private let impactFeedback = UIImpactFeedbackGenerator(style: .medium)
    private let notificationFeedback = UINotificationFeedbackGenerator()

    public init() {
        setupAudioSession()
    }

    private func setupAudioSession() {
        do {
            try AVAudioSession.sharedInstance().setCategory(.playback, mode: .default, options: [.mixWithOthers])
            try AVAudioSession.sharedInstance().setActive(true)
        } catch {
            print("Failed to set audio session category: \(error.localizedDescription)")
        }
    }

    // MARK: - Haptic & Sound Effects

    public func playMatchSuccess(hapticsAndSoundEnabled: Bool) {
        guard hapticsAndSoundEnabled else { return }
        notificationFeedback.notificationOccurred(.success)
        AudioServicesPlaySystemSound(1057) // Gentle system chime
    }

    public func playSubtleTap(hapticsAndSoundEnabled: Bool) {
        guard hapticsAndSoundEnabled else { return }
        impactFeedback.impactOccurred()
    }

    public func playTryAgain(hapticsAndSoundEnabled: Bool) {
        guard hapticsAndSoundEnabled else { return }
        notificationFeedback.notificationOccurred(.warning)
    }
}
