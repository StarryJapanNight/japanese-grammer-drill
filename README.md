# Japanese Grammer Drill

An offline Android app (Kotlin + Jetpack Compose + Material 3) for drilling Japanese verb, adjective, and noun conjugations across **JLPT N5 – N1** by typing full-sentence answers.

## Features

- **90 Grammar & Conjugation Forms (JLPT N5–N1):**
  - **N5 (16 forms):** Polite (`〜ます`/`〜ません`/`〜ました`/`〜ませんでした`), plain (`〜ない`/`〜た`/`〜なかった`/`〜て`), `〜ている`, `〜たい`, requests, permission, prohibition, `〜ましょう`, `〜たことがある`.
  - **N4 (20 forms):** Potential, volitional, imperative, prohibitive (`〜な`), conditionals (`〜ば`, `〜たら`, `〜なら`), obligation (`〜なければならない`, `〜なくてもいい`), passive, causative, causative-passive, `〜てみる`/`〜てしまう`/`〜ておく`, `〜そうだ`, `〜やすい`/`〜にくい`/`〜すぎる`, `〜かもしれない`.
  - **N3 (18 forms):** `〜ながら`, `〜たばかり`, `〜はずだ`, `〜べきだ`, `〜がちだ`, `〜ようだ`, `〜らしい`, `〜ずに`, `〜ても`, `〜わけにはいかない`, `〜わけがない`, `〜たとたん`, `〜ようとする`, `〜てある`, `〜のに`, `〜に違いない`, `〜てばかりいる`, `〜っぱなし`.
  - **N2 (18 forms):** `〜かねない`, `〜かねる`, `〜きれない`, `〜がたい`, `〜次第`, `〜つつある`, `〜ばかりだ`, `〜ざるを得ない`, `〜ずにはいられない`, `〜てたまらない`, `〜てならない`, `〜ものだ`, `〜ものか`, `〜くせに`, `〜どころか`, `〜恐れがある`, `〜上に`, `〜限り`.
  - **N1 (18 forms):** `〜まい`, `〜べく`, `〜べからず`, `〜そびれる`, `〜尽くす`, `〜が早いか`, `〜や否や`, `〜にあたって`, `〜に際して`, `〜ことなく`, `〜てやまない`, `〜たところで`, `〜ものの`, `〜からといって`, `〜に越したことはない`, `〜につけて`, `〜極まりない`, `〜とあれば`.
- **In-Box Full-Sentence Typing Drill:** Pre-fills the sentence prefix inside the input box and grades the complete conjugated sentence in **Kanji or Hiragana/Katakana**.
- **Reference & Word Charts:** Searchable grammar explanations and 195-word conjugation sheets across all 5 JLPT levels.
- **Progress Tracking & Dark Mode:** Local `SharedPreferences` accuracy/streak tracking, weak-spot drills, and a persistent Light/Dark mode toggle.

## Building

### Offline Web App (PWA)

A self-contained offline Progressive Web App version lives in `docs/` (`index.html`, `manifest.webmanifest`, `sw.js`, `css/`, `js/`, `icons/`). Serve `docs/` with any static web server (or enable GitHub Pages on `main` → `/docs`) to install and use offline on iOS, Android, and desktop.

### Android App

Open in Android Studio, or build from the command line with JDK 17:

```bash
./gradlew testDebugUnitTest assembleDebug
```

*(Note: `gradle.properties` sets `org.gradle.java.home` for Homebrew OpenJDK 17 on macOS; remove or adjust that line if building on another system or with Android Studio's embedded JDK.)*
