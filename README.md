# FormFit — Camera-Based Exercise Form Coach

FormFit watches you train through your phone camera, checks whether each repetition is done with correct form, and counts **correct** and **incorrect** reps in real time — with a spoken reason when a rep is wrong (*"You didn't go low enough"*, *"Keep your elbow fixed to your side"*). Pose tracking runs **on-device** with MediaPipe Pose Landmarker, so video never leaves the phone.

Built with **Kotlin Multiplatform + Compose Multiplatform** for Android and iOS (plus a camera-less desktop build for quick previews).

> 🇹🇷 Türkçe doküman: [README.tr.md](README.tr.md)

---

## Screenshots

| Home | Exercise guide | Form feedback | Programs |
|---|---|---|---|
| ![Home](store/screenshots/1-home.png) | ![Guide](store/screenshots/2-howto.png) | ![Form feedback](store/screenshots/3-faults.png) | ![Programs](store/screenshots/4-prog.png) |

---|---|---|
| ![Workout](docs/screenshots/workout.png) | ![Guide](docs/screenshots/guide.png) | ![History](docs/screenshots/history.png) |

---

## The problem

People training alone at home or in the gym have no one to tell them when their form breaks down. Bad reps are wasted at best and cause injuries at worst, and most fitness apps only count reps — they don't judge them.

## Features

- **Live form analysis:** choose an exercise, the camera opens, a skeleton is drawn over the image and every rep is scored correct/incorrect with the reason.
- **Voice coach:** rep results, form warnings and camera-setup guidance are spoken aloud, rate-limited so the same warning isn't repeated constantly.
- **Camera placement check:** before starting, verifies the whole body is in frame and the camera angle (side / front) is right for the exercise — the most common cause of miscounts.
- **23 exercises:** bodyweight, dumbbell and machine movements — Squat, Push-up, Lunge, Deadlift, Bench Press, Pull-up, Lat Pulldown, Hip Thrust, Bulgarian Split Squat and more — each with an animated how-to demo, step-by-step cues and camera tips.
- **Programs & recommendations:** ready-made weekly programs, a program editor, and a rule-based recommender that builds a plan from goal, level, equipment, days per week and session length.
- **Rest timer:** rest length adapts to the set (longer for heavy/low-rep strength work, shorter for cardio).
- **History & progress:** per-workout correct/incorrect counts, accuracy, duration, most frequent faults and a progress chart per exercise.
- **Backup & restore:** single-file backup that merges with existing data instead of overwriting it.

---

## How rep counting works

```mermaid
flowchart LR
    CAM["Camera frame<br/>CameraX (Android) / AVFoundation (iOS)"] --> MP["MediaPipe Pose Landmarker<br/>33 landmarks · GPU, CPU fallback"]
    MP --> PF["PoseFrame<br/>(shared Kotlin model)"]
    PF --> RC["RepCounter state machine<br/>WAITING → REST → IN_REP"]
    RULES["ExerciseRule<br/>primary joint angle + thresholds<br/>+ form checks"] --> RC
    RC --> RES["RepResult<br/>correct / faults / tempo / peak angle"]
    RES --> UI["Compose UI overlay<br/>+ VoiceCoach"]
    RES --> HIST["History & progress"]
```

Each exercise is defined declaratively as an `ExerciseRule`:

- **Primary motion:** one joint angle drives the rep (knee for squats, elbow for push-ups, shoulder abduction for lateral raises). A rep **starts** when the angle crosses an *enter* threshold, is **complete** if it reaches the *target*, and **ends** when it returns past a separate *exit* threshold. The gap between enter and exit (hysteresis) stops angle jitter from double-counting.
- **Form checks:** rules such as torso lean, elbow stability, body line and left/right symmetry are evaluated every frame (or only at the bottom of the rep). A rep fails if a rule is broken in a meaningful share of measurable frames (default 35%), so a single noisy frame can't fail a good rep.
- **Tempo:** reps done too fast are marked incorrect.
- **Robustness:** angles are smoothed; if the person leaves the frame mid-rep, the half-finished rep is discarded.

All analysis logic lives in shared `commonMain` code, so Android and iOS behave identically and the logic is unit-tested without a device.

### Tech stack

| Layer | Choice |
|---|---|
| Language / UI | Kotlin 2.2, Compose Multiplatform 1.9 (Android, iOS, desktop) |
| Pose estimation | MediaPipe Tasks Vision 0.10 — Pose Landmarker (full), on-device |
| Camera | CameraX (Android), AVFoundation via SwiftUI shell (iOS) |
| Persistence | kotlinx.serialization (JSON) |
| Speech | Platform text-to-speech (Android / iOS) |
| Tests | Kotlin `commonTest` — 43 tests (rep counting, placement, rest, plans, progress, backup, voice/search) |

---

## How to run

### Android

Requires JDK 17 and the Android SDK.

```bash
./gradlew :composeApp:assembleDebug       # APK → composeApp/build/outputs/apk/debug/
./gradlew :composeApp:installDebug        # install on a connected phone
./gradlew :composeApp:testDebugUnitTest   # unit tests
```

### Desktop preview (no camera, ~250 MB RAM)

Opens the app as a phone-sized window — all screens, programs, history and animations work; camera analysis and voice coaching are phone-only. Data is stored in `~/.formfit`.

```bash
./gradlew :composeApp:run
```

### iOS (macOS required)

Requires [XcodeGen](https://github.com/yonaskolb/XcodeGen) and [CocoaPods](https://cocoapods.org) (`brew install xcodegen cocoapods`).

```bash
cd iosApp
xcodegen          # generate the Xcode project from project.yml
pod install       # fetch MediaPipeTasksVision
open iosApp.xcworkspace
```

Select your developer team in Xcode and run on a real iPhone (the simulator has no camera).

### Camera tips

Place the phone on a stable surface 2–3 m away with your whole body in frame. Film from the **side** for squat, push-up, lunge, glute bridge and curls; from the **front** for overhead press, lateral raise and jumping jacks. Good lighting noticeably improves tracking.

---

## Project structure

```
composeApp/src/commonMain   shared code: UI, exercise rules, rep counting, plans, history
composeApp/src/commonTest   unit tests
composeApp/src/androidMain  CameraX + MediaPipe analyzer, pose model (assets/)
composeApp/src/iosMain      iOS bridge (camera frames come from Swift)
composeApp/src/desktopMain  desktop preview build
iosApp/                     SwiftUI shell, AVFoundation + MediaPipe (PoseCamera.swift)
```

## Releasing

Step-by-step guide (Turkish): [`store/YAYIN-REHBERI.md`](store/YAYIN-REHBERI.md). Store texts, Play Console answers, screenshots and the feature graphic live in `store/`; the privacy policy is `docs/privacy.html` (served with GitHub Pages). The release signing key is read from `keystore.properties` or GitHub Actions secrets (see `keystore.properties.example`).

```bash
./gradlew :composeApp:bundleRelease -PversionCode=2   # AAB for Google Play
```

The app never connects to the internet: pose analysis runs fully on device and nothing is collected.

## Status

Android and iOS builds; Google Play release first (Turkey), App Store later.

## License & model

The pose model (`pose_landmarker_full.task`) is from Google MediaPipe and licensed under Apache 2.0.
