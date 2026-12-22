# Product Requirements Document (PRD): CogniApp

## 1. Overview & Purpose
**CogniApp** is a fun, casual clue & guessing game built for **all ages (no age limit)** — from kids and students to families and adults. It features 10 familiar word & trivia decks, optional voice or typed answers, optional Read Aloud clues, local progress/score tracking, latest & best game reports, and light/dark themes.

## 2. Target Users
- **All-Ages Players (No Age Limit):** Anyone who enjoys relaxed, friendly clue-guessing games with clear text, large touch targets, optional 15-second pacing, natural voice input, randomized card order, and personal best score tracking.
- **Families & Helpers:** Can easily pick a favorite category, switch light/dark themes, toggle timer/read-aloud/sounds, and view or clear local game reports.

## 3. Core Functional Requirements
1. **Dedicated Launch / Home Screen:**
   - App opens on a welcoming launch screen with the CogniApp emblem, title, calm introduction, and accessible **Light / Dark mode toggle** (`>= 48dp` touch target).
   - Large selectable category cards for 10 familiar offline decks (Fruits, Vegetables, Animals, Everyday Things, Food & Drinks, Colors & Shapes, Clothes & Wearables, Nature & Weather, Daily Routines & Time, and Mixed All Decks).
   - Independent toggles for:
     - Optional 15-second timer (defaulting to OFF).
     - Soothing background music (defaulting to OFF).
     - Haptic & feedback sound cues (defaulting to ON).
   - Prominent `>= 60dp` "Play" button pinned to the bottom.
2. **Accessible Answer Input (Typing & Speech-to-Text):**
   - High-contrast text input box (`>= 58dp` height, `20sp` text) for effortless typing.
   - Large (`>= 60dp`) dedicated **Microphone** ("Speak" / "Listening...") button for natural voice input.
   - Forgiving, normalized matching: case-insensitive, trimmed, ignores leading articles ("a"/"an"/"the"), and tolerates minor singular/plural variations and conversational spoken phrases.
   - Accidental double-tap / tremor debounce protection (400ms guard).
3. **Calm Game Results Summary (`SessionCompleteView`):**
   - When finishing all cards in a deck, displays a calm, respectful summary showing the completed deck title and total cards completed.
   - Count of matched vs. revealed/skipped cards using friendly wording ("Matched Directly", "Answer Viewed", "Skipped" if any).
   - Clean scrollable card-by-card recap of clues, answers, and what was typed or spoken.
   - Primary action buttons (**"Play Again"**, **"Choose Another Category"**, **"Return to Home"**)—all `>= 60dp` tall, non-wrapping, and fitting within the visible viewport across phones and tablets.
4. **Light & Dark Mode Support:**
   - Clear, compact Light / Dark mode toggle button in the header of `HomeScreen`.
   - Calm, high-contrast dark theme: soft charcoal-slate canvas `#171A1F`, elevated slate cards `#22262E` with `#3A404B` borders, crisp off-white ink `#F3F1EC`, and calm sage/pine accents without harsh red error states.
   - Seamless palette synchronization across `HomeScreen`, `GameScreen`, and the results summary.
5. **Real, Soothing Ambient Background Music:**
   - Bundled seamless, warm ambient harmonic pad / soft electric piano chord progression (`Fmaj7` -> `Em7` -> `Dm7` -> `Cmaj7` in a warm lower-mid register) in `app/src/main/res/raw/ambient_calm_loop.wav`.
   - Gentle default volume (`~0.30f`), looping smoothly without clicks or pops.
   - Automatic pause during active voice listening (`isListening == true`) and automatic resume.
   - Full Android lifecycle integration (`onPause`, `onResume`, `onDestroy`).
6. **Randomized Card Order:**
   - Deck cards are automatically shuffled on session start, deck switch, and deck restart.
   - The active shuffled order is stored in `PracticeUiState.cards` so screen rotation retains current progress without reshuffling mid-session.
7. **Responsive Phone & Tablet Layout:**
   - Adapts cleanly from compact phones to larger tablets with `Modifier.widthIn(max = 680.dp)` content constraints, 2-to-3 column responsive grids, and pinned action bars (`Scaffold` + `bottomBar` + `navigationBarsPadding()`).
8. **Offline-First Library (86 Cards Total Across 10 Decks):**
   - 100% offline execution with zero network dependency.
9. **Single-Voice Offline Read Aloud (TTS):**
   - Free, 100% offline Read Aloud locked to a single calm US English voice: **English (US) - Voice 24** on Android (index 23 in sorted offline English voices, with a safe `Locale.US` fallback if unavailable on a test device) and default `en-US` voice (`AVSpeechSynthesisVoice(language: "en-US")`) on iOS—with no voice picker or preview clutter on screen.
   - **Auto-Read Clues** toggle on `HomeScreen` (defaults to OFF) and **Read Aloud / Stop** button on `GameScreen` (Android).
   - Calm, unhurried speech pacing (speech rate `0.88f` on Android, `0.45` on iOS, gentle pitch `0.98f`).

## 4. Non-Goals (v1)
- No accounts, ads, analytics, or non-game claims.
- No complex account walls, social feeds, or distracting ads during play.
- No cloud sync or remote leaderboards (all progress and game reports remain strictly local).
