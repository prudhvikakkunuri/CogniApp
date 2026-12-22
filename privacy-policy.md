# Privacy Policy for CogniApp

**Last Updated:** December 20, 2026

CogniApp ("we", "our", or "the app") is a fun, casual clue & guessing game designed for all ages (no age limit). We are committed to protecting your privacy and being transparent about how the app works.

> **Note:** CogniApp is made for entertainment and casual word & clue practice only.

---

## 1. Information We Collect

**CogniApp itself does not collect, sell, share, or transmit personal information to developer-operated servers.**

Specifically:
- **No accounts or logins:** You do not need to create an account or provide a name, email address, or phone number.
- **No analytics, advertising, or tracking SDKs:** CogniApp does not include Firebase, ad networks, crash-reporting SDKs, or third-party analytics libraries.
- **No internet permission:** On Android, CogniApp does not declare the `android.permission.INTERNET` permission in its manifest.

## 2. Game Progress & Local Storage

- All game decks and clues are bundled locally inside the app.
- Your active card answers exist **only in device memory** while you are playing a deck.
- Your **completed decks, previous/best scores, play counts, and recent game reports** (pruned per deck to only your **latest** and **best** completed session, including per-card attempt details for up to 20 cards) are saved **locally on your device** inside `cogniapp_preferences` (`SharedPreferences`). You can delete this history anytime using **Reports → Clear Progress** in the app, or by clearing app storage in Android settings.
- Non-personal local preferences in `cogniapp_preferences` may be included in Android Auto Backup or device-to-device transfer depending on your Android system settings. You can disable app backup in your device settings at any time.

## 3. Microphone & Speech-to-Text (Voice Input)

- CogniApp requests the **Microphone (`RECORD_AUDIO`)** permission only when you tap the **Speak** button during a practice session.
- If you deny microphone permission, voice input is disabled and you can continue using the app fully by typing your answers.
- CogniApp itself does **not** record, save, or upload audio files.
- **Important third-party / OS service disclosure:** When you use voice input, CogniApp delegates speech recognition to your Android device’s built-in system speech recognition service (`android.speech.RecognitionService`, such as Google Speech Services). Depending on your device, Android version, language packs, and system settings, that system service may process audio **on-device or send audio to its provider’s servers** to transcribe your speech into text. That processing is governed by the privacy policy of your device’s speech recognition provider.

## 4. Text-to-Speech (Read Aloud)

- CogniApp uses your device’s built-in system Text-to-Speech engine (`android.intent.action.TTS_SERVICE`) to read clues aloud when you tap **Read Aloud** or enable **Auto-Read Clues**.
- CogniApp prefers an installed offline English (US) voice when available. Depending on your device’s TTS engine and installed voice data, your system TTS provider may handle voice synthesis under its own privacy terms.

## 5. Audio & Haptics

- Confirmation chimes and gentle haptic vibrations are generated locally on your device and can be turned off at any time in the app settings.

## 6. All-Ages Audience & Children’s Privacy

CogniApp is a casual word, clue, and guessing game suitable for all ages (no age limit) and does **not** knowingly collect personal information from anyone, including children. All progress and scores stay strictly on the user’s device.

## 7. Data Security & Retention

Because CogniApp does not maintain user accounts, cloud databases, or developer-hosted servers, there is no remote user data for us to retain or delete. Closing the app or clearing app storage in Android settings removes all local app state.

## 8. Changes to This Privacy Policy

We may update this Privacy Policy if app features or platform requirements change. Any updates will be posted in the repository and at the published privacy policy URL listed on Google Play.

## 9. Contact

If you have questions about this Privacy Policy or CogniApp, please contact the developer:
- **Email:** `prudhvi.kakkunuri@gmail.com`
- **Google Play Store Listing:** Use the developer contact listed on the CogniApp Play Store page
- **Source Repository:** https://github.com/prudhvikakkunuri/CogniApp
