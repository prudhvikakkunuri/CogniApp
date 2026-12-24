import Foundation
import Speech
import AVFoundation

/// Manages Speech-to-Text (STT) voice recognition using Apple's SFSpeechRecognizer framework.
/// Implements live voice capturing, resilient AVAudioSession / simulator error handling,
/// and permission prompts triggered strictly on user tap.
public final class SpeechRecognizerManager: ObservableObject {
    public static let shared = SpeechRecognizerManager()

    /// OSStatus code raised by `IPCAUClient` when audio hardware/IPC is unavailable (e.g., simulator or missing mic).
    public static let ipcaClientErrorCode = -66748
    public static let voiceUnavailableMessage = "Voice input isn't available on this device right now. Please type your answer above instead."
    public static let permissionDeniedMessage = "Microphone and speech permissions are required to use voice input."

    private let speechRecognizer = SFSpeechRecognizer(locale: Locale(identifier: "en-US"))
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private let audioEngine = AVAudioEngine()
    private var isManuallyStopping: Bool = false

    @Published public var isListening: Bool = false
    @Published public var transcribedText: String = ""
    @Published public var errorMessage: String? = nil

    public init() {}

    /// Maps low-level `AVAudioSession`, `IPCAUClient` (`-66748`), or `SFSpeechRecognizer` errors
    /// into a calm, user-friendly prompt.
    public static func friendlyErrorMessage(for error: Error) -> String {
        let nsError = error as NSError
        let description = nsError.localizedDescription.lowercased()
        if nsError.code == ipcaClientErrorCode
            || description.contains("66748")
            || description.contains("ipcauclient")
            || description.contains("no input")
            || description.contains("input not available")
            || description.contains("format") {
            return voiceUnavailableMessage
        }
        if description.contains("permission") || description.contains("denied") || description.contains("authorized") {
            return permissionDeniedMessage
        }
        return "Could not hear clearly. Tap Speak again or type above."
    }

    public func requestAuthorization(completion: @escaping (Bool) -> Void) {
        SFSpeechRecognizer.requestAuthorization { authStatus in
            DispatchQueue.main.async {
                switch authStatus {
                case .authorized:
                    AVAudioSession.sharedInstance().requestRecordPermission { granted in
                        DispatchQueue.main.async {
                            completion(granted)
                        }
                    }
                default:
                    completion(false)
                }
            }
        }
    }

    public func startListening(
        onResult: @escaping (String) -> Void,
        onError: @escaping (String?) -> Void
    ) {
        // Cancel any active recognition session without thrashing the audio session back to .playback.
        stopListening(restorePlaybackSession: false)
        isManuallyStopping = false

        guard let speechRecognizer = speechRecognizer, speechRecognizer.isAvailable else {
            DispatchQueue.main.async {
                self.isListening = false
                self.errorMessage = Self.voiceUnavailableMessage
                onError(Self.voiceUnavailableMessage)
            }
            return
        }

        let audioSession = AVAudioSession.sharedInstance()
        do {
            try audioSession.setCategory(.playAndRecord, mode: .measurement, options: [.defaultToSpeaker, .allowBluetooth])
            try audioSession.setActive(true, options: .notifyOthersOnDeactivation)
        } catch {
            let friendly = Self.friendlyErrorMessage(for: error)
            DispatchQueue.main.async {
                self.isListening = false
                self.errorMessage = friendly
                onError(friendly)
            }
            return
        }

        guard audioSession.isInputAvailable else {
            stopListening(restorePlaybackSession: true)
            DispatchQueue.main.async {
                self.errorMessage = Self.voiceUnavailableMessage
                onError(Self.voiceUnavailableMessage)
            }
            return
        }

        let request = SFSpeechAudioBufferRecognitionRequest()
        request.shouldReportPartialResults = true
        self.recognitionRequest = request

        let inputNode = audioEngine.inputNode
        let recordingFormat = inputNode.outputFormat(forBus: 0)
        // Guard against invalid hardware format (0 Hz / 0 channels) on simulators or devices without a mic;
        // installing a tap with an invalid format throws an uncatchable NSException.
        guard recordingFormat.sampleRate > 0, recordingFormat.channelCount > 0 else {
            stopListening(restorePlaybackSession: true)
            DispatchQueue.main.async {
                self.errorMessage = Self.voiceUnavailableMessage
                onError(Self.voiceUnavailableMessage)
            }
            return
        }

        inputNode.removeTap(onBus: 0)
        inputNode.installTap(onBus: 0, bufferSize: 1024, format: recordingFormat) { [weak self] buffer, _ in
            self?.recognitionRequest?.append(buffer)
        }

        recognitionTask = speechRecognizer.recognitionTask(with: request) { [weak self] result, error in
            guard let self = self else { return }

            if let result = result {
                let text = result.bestTranscription.formattedString
                DispatchQueue.main.async {
                    self.transcribedText = text
                    onResult(text)
                }
            }

            if error != nil || (result?.isFinal ?? false) {
                let wasManualStop = self.isManuallyStopping
                self.stopListening(restorePlaybackSession: true)
                if let error = error, !wasManualStop {
                    let friendly = Self.friendlyErrorMessage(for: error)
                    DispatchQueue.main.async {
                        self.errorMessage = friendly
                        onError(friendly)
                    }
                }
            }
        }

        audioEngine.prepare()
        do {
            try audioEngine.start()
            DispatchQueue.main.async {
                self.isListening = true
                self.errorMessage = nil
            }
        } catch {
            stopListening(restorePlaybackSession: true)
            let friendly = Self.friendlyErrorMessage(for: error)
            DispatchQueue.main.async {
                self.errorMessage = friendly
                onError(friendly)
            }
        }
    }

    public func stopListening(restorePlaybackSession: Bool = true) {
        isManuallyStopping = true
        if audioEngine.isRunning {
            audioEngine.stop()
        }
        audioEngine.inputNode.removeTap(onBus: 0)
        recognitionRequest?.endAudio()
        recognitionTask?.cancel()
        recognitionTask = nil
        recognitionRequest = nil

        DispatchQueue.main.async {
            self.isListening = false
        }

        if restorePlaybackSession {
            // Restore playback audio session after mic recording stops so TTS plays cleanly.
            let audioSession = AVAudioSession.sharedInstance()
            do {
                try audioSession.setCategory(.playback, mode: .default, options: [.mixWithOthers])
                try audioSession.setActive(true)
            } catch {
                // Gracefully ignore restoration failures (e.g., missing audio hardware or -66748).
                print("Audio session restore skipped: \(error.localizedDescription)")
            }
        }
    }
}
