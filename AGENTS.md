# AGENTS.md — FretFlow (Guitar Chord & Progression Mastery App)

## 1. Product Vision & Principles
**FretFlow** (`com.fretflow.guitar`) is a native Android app (Kotlin + Jetpack Compose + Material 3) for beginner-to-intermediate guitarists.
- **Sensory-First, Theory-Second:** Start with physical chord shapes, finger placements, and clean string ringing before connecting shapes to functional harmony.
- **Guitar-Friendly Ergonomics:** Dark, high-contrast studio palette readable at arm's length; oversized tap targets (56–68dp+ buttons) for tapping while holding a guitar; screen kept awake during lessons, drills, and quizzes.
- **Horizontal Fretboard Default:** Nut on the left, high-E at top / low-E at bottom (standard guitarist view matching tab and TV presentation), responsive for portrait and landscape, with toggleable **Note Names**, **Full Neck (12 frets)** vs. **Auto-Zoom**, and **Left-Handed Mode**.
- **Mastery + Developer Mode:** Lessons track daily drill and flashcard quiz mastery. Guided soft-unlock shows recommended progression, and a **Developer Mode** toggle on the Home screen allows picking any lesson/quiz freely and resetting progress for fast testing.

---

## 2. Tech Stack & Architecture
- **Language / UI:** Kotlin, Jetpack Compose, Material 3, Navigation Compose.
- **Architecture:** Clean unidirectional state flow (`ViewModel` + `StateFlow`) with pluggable interfaces so Phase 2 (Audio) and Phase 3 (TV Casting) swap in without changing UI screens:
  - `data/model/` — Modular curriculum & fretboard data models (`Lesson`, `LessonSlide`, `FretboardState`, `FingerMarker`, `QuizCard`, `BackingTrackConfig`).
  - `data/curriculum/` — Seed curriculum repository (Lessons 1–3, easily expandable via JSON or Kotlin definitions).
  - `data/persistence/` — Local mastery & settings persistence (`SharedPreferences` / DataStore-backed `ProgressRepository`).
  - `audio/` — `GuitarAudioEngine` interface with `LowLatencyGuitarAudioEngine` (44.1kHz stereo low-latency `AudioTrack` mixer, Extended Karplus-Strong steel-string acoustic guitar physical model + Dreadnought body resonator, and sample-accurate acoustic drum grooves with 4-beat count-in and real-time BPM).
  - `cast/` — `TvPresentationState` & `TvCastController` interface (Phase 1: state emitter stub; Phase 3A: Android `Presentation` API; Phase 3B: Google Cast SDK).
  - `ui/components/` — Reusable `InteractiveFretboard`, `OversizedActionBar`, `MasteryBadge`, `DeveloperModeBanner`.
  - `ui/screens/` — `HomeScreen`, `LessonPlayerScreen`, `FlashcardQuizScreen`.

---

## 3. Complete 36-Lesson Curriculum (4 Stages, 12 Units)
- **Stage 1: Beginner Foundations (Lessons 1–12, Units 1–4)** — `Stage1Curriculum.kt`: All 8 essential open chords (`Em, Am, C, G, D, Dm, A, E`), `Cadd9/sus2/sus4`, pendulum strumming & percussive muting, `Fmaj7`, ear foundations, and Stage 1 Boss Jam.
- **Stage 2: Neck Map & Barre Chords (Lessons 13–21, Units 5–7)** — `Stage2Curriculum.kt`: Strings 6 & 5 inlay landmarks, movable Power Chords (`E5/A5`), mini-barre `F` ramp, E-shape & A-shape Major/Minor barres, open-to-barre drills, and Stage 2 Boss Jam.
- **Stage 3: Harmony, Keys & 7th Chords (Lessons 22–28, Units 8–9)** — `Stage3Curriculum.kt`: Chord Anatomy (`R–3–5`), Nashville Number System (`I–ii–iii–IV–V–vi`), Transposition & Capo Math, Minor Keys & Relative Minor, Dominant/Major/Minor 7th chords, and Stage 3 Boss Jam.
- **Stage 4: Triads, CAGED & Voice Leading (Lessons 29–36, Units 10–12)** — `Stage4Curriculum.kt`: Top-3 (`G–B–e`) & Middle-3 (`D–G–B`) Triads & Inversions, 1-zone Voice Leading, CAGED 5-position neck map, Slash Chords (`G/B, D/F#, C/G`), Soul/Hendrix triad fills, Secondary Dominants & Borrowed Chords (`E7→Am, Fm→C`), and Final Capstone.

---

## 4. Phased Milestones & Verification Checklist

### Phase 1: Core UI, Fretboard, Slide Lessons & Flashcards (Mock Audio)
- [x] **Milestone 0:** `AGENTS.md`, Gradle/Compose project setup, core data models, seed Lessons 1–3.
- [x] **Milestone 1A:** Interactive Horizontal Fretboard (`InteractiveFretboard`) with color-coded finger dots (`1–4`), `X`/`O` markers, anchor-finger glow, toggleable note names, auto-zoom vs. 12-fret full neck, left-handed flip, and animated strum sweep.
- [x] **Milestone 1B:** Home / Curriculum Dashboard with daily drill goals, mastery status, soft unlock, and **Developer Mode** toggle (pick any lesson/quiz + reset progress).
- [x] **Milestone 1C:** Slide-based Lesson Player with oversized `Previous` / `Play Demo` / `Next` controls, transition comparison + anchor highlights, visual beat-pulse practice drill, and keep-screen-awake.
- [x] **Milestone 1D:** Active-Recall Flashcard Quiz (Shape Recall, Transition, Note Recall) with flip reveal, `"Need Practice"` re-queuing, `"Got It"` mastery tracking, and persistent progress across restarts.
- **Exit Criteria:** `./gradlew testDebugUnitTest assembleDebug` succeeds cleanly and APK runs on Android device/emulator.

### Phase 2: Low-Latency Audio & Backing Tracks
- [x] **Milestone 2A:** Replaced `VisualPreviewAudioEngine` with `LowLatencyGuitarAudioEngine` + `AcousticGuitarSynth` (physical-modeling steel-string acoustic guitar with concert-pitch fractional delay, pick-position comb filtering, Dreadnought wooden body resonance, strum stagger, slow arpeggios, and interactive fretboard string taps).
- [x] **Milestone 2B:** Sample-accurate acoustic drum backing tracks (`AcousticDrumSynth` + 8th-note groove clock) with real-time BPM control (50–120 BPM), 4-beat woodblock count-in, Guitar+Drums vs. Drums-Only toggle, and synchronized visual chord-change cues.

### Phase 3: Dual-Screen TV Display & Phone Controller (Target: 2018 LG OLED65C8PUA webOS + Chromecast)
- [x] **Milestone 3A:** Native Android `DisplayManager` + `Presentation` API (`SecondaryTvDisplayManager`) for HDMI / LG Screen Share (Miracast) OLED big-screen Performance View while phone acts as touch remote.
- [x] **Milestone 3B:** Built-in Local Wi-Fi Smart TV Display Mode (`LocalTvWebServer`, ES5-compatible OLED Canvas view at `http://<phone-ip>:8088` for 2018 LG webOS 4.0 browser with zero fees) + `TvDisplayDialog` connection hub.

---

## 5. Build & Test Commands (Windows PowerShell)
Ensure `JAVA_HOME` points to Android Studio's JBR if `java` is not on `PATH`:
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat testDebugUnitTest assembleDebug
```
