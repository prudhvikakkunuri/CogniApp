import Foundation
import AVFoundation

/// Offline Text-to-Speech controller for CogniApp on iOS & iPadOS.
/// Locked to a single default US English (`en-US`) voice with calm speech rate (~0.45)
/// and gentle pitch (0.98), configuring `AVAudioSession` so speech plays reliably over the main speaker.
public final class CogniTtsController: NSObject, AVSpeechSynthesizerDelegate, ObservableObject {
    public static let shared = CogniTtsController()

    public static let defaultLocale = "en-US"
    public static let calmRate: Float = 0.45
    public static let calmPitch: Float = 0.98

    private let synthesizer = AVSpeechSynthesizer()
    @Published public private(set) var isSpeaking: Bool = false

    public override init() {
        super.init()
        synthesizer.delegate = self
    }

    /// Resolves the single default US English (`en-US`) voice, falling back to any English voice if needed.
    public func resolvedDefaultVoice() -> AVSpeechSynthesisVoice? {
        if let usVoice = AVSpeechSynthesisVoice(language: Self.defaultLocale) {
            return usVoice
        }
        return AVSpeechSynthesisVoice.speechVoices().first {
            $0.language.lowercased().hasPrefix("en")
        }
    }

    /// Configures AVAudioSession for speaker playback before speaking so TTS is never muted or routed to earpiece.
    private func configureSpeakerAudioSession() {
        let audioSession = AVAudioSession.sharedInstance()
        do {
            try audioSession.setCategory(.playAndRecord, mode: .default, options: [.defaultToSpeaker, .allowBluetoothA2DP])
            try audioSession.setActive(true)
        } catch {
            // Fallback to .playback if .playAndRecord fails
            do {
                try audioSession.setCategory(.playback, mode: .default, options: [])
                try audioSession.setActive(true)
            } catch {
                print("Failed to configure AVAudioSession for TTS: \(error.localizedDescription)")
            }
        }
    }

    /// Speaks the given text using the single default US English (`en-US`) voice with calm pacing.
    public func speak(text: String) {
        let trimmed = text.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty else { return }
        stop()
        configureSpeakerAudioSession()

        let utterance = AVSpeechUtterance(string: trimmed)
        utterance.rate = Self.calmRate
        utterance.pitchMultiplier = Self.calmPitch
        utterance.voice = resolvedDefaultVoice()

        synthesizer.speak(utterance)
    }

    /// Stops any active speech.
    public func stop() {
        if synthesizer.isSpeaking {
            synthesizer.stopSpeaking(at: .immediate)
        }
        DispatchQueue.main.async {
            self.isSpeaking = false
        }
    }

    // MARK: - AVSpeechSynthesizerDelegate

    public func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didStart utterance: AVSpeechUtterance) {
        DispatchQueue.main.async {
            self.isSpeaking = true
        }
    }

    public func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didFinish utterance: AVSpeechUtterance) {
        DispatchQueue.main.async {
            self.isSpeaking = false
        }
    }

    public func speechSynthesizer(_ synthesizer: AVSpeechSynthesizer, didCancel utterance: AVSpeechUtterance) {
        DispatchQueue.main.async {
            self.isSpeaking = false
        }
    }
}
