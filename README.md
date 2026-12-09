# FretFlow — Guitar Chord & Progression Mastery (Android + Web App)

**FretFlow** is a 36-lesson beginner-to-intermediate guitar learning app with real-time physical-modeling acoustic guitar audio, humanized strumming dynamics, sample-accurate acoustic drum backing tracks, active-recall flashcards, Yousician-matched finger colors, and dual-screen LG OLED TV mode.

- **Android App:** Native Kotlin + Jetpack Compose (`app/`)
- **GitHub Pages Web App (PWA):** Zero-build static website in `docs/` (works on iPhone, Android, tablets, and laptops—no install required!)

---

## Publishing the Website on GitHub Pages (Free, ~2 Minutes)

1. Create a new repository on [GitHub](https://github.com/new) (e.g., `fretflow`).
2. From this project folder, push your files to GitHub:
   ```powershell
   git init
   git add .
   git commit -m "Initial FretFlow Android + Web App"
   git branch -M main
   git remote add origin https://github.com/<YOUR_USERNAME>/fretflow.git
   git push -u origin main
   ```
3. On GitHub, open your repo's **Settings → Pages**:
   - Under **Build and deployment → Source**, choose **Deploy from a branch**.
   - Select Branch **`main`** and Folder **`/docs`**, then click **Save**.
4. Wait ~60 seconds—GitHub will display your live link:
   `https://<YOUR_USERNAME>.github.io/fretflow/`
5. Send that link to your friend!
   - **On iPhone / iPad:** Open in Safari and tap **Share → Add to Home Screen** for a full-screen app experience.
   - **On Android / Laptop:** Open in Chrome, Edge, or Safari (laptop users also get keyboard shortcuts: `←`/`→` slides, `Space` play/pause groove, `P` play demo).

---

## Keeping Android & Web 100% in Sync

Whenever you edit or add lessons in Kotlin (`app/src/main/java/com/fretflow/guitar/data/curriculum/`), run:
```powershell
$env:JAVA_HOME = "C:\Program Files\Android\Android Studio\jbr"
$env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk"
.\gradlew.bat testDebugUnitTest
```
`ExportWebCurriculumTest` automatically regenerates `docs/data/curriculum.json` straight from the Kotlin curriculum!
