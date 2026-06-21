# Radar Clock

> Tactical times.

A radar-themed clock for Nothing OS. Sweeping radar display with a monospace
digital readout, 60-tick second indicator, and Zulu day-of-year header.

Inspired by the community app at
[playground.nothing.tech](https://playground.nothing.tech/detail/app/ftct0WwItv6kDJ2h).

## Stack

- Kotlin + Jetpack Compose (Material 3)
- AGP 8.5 / Kotlin 1.9.24 / Gradle 8.7
- `minSdk` 31, `targetSdk` / `compileSdk` 34

## Build

```bash
./gradlew :app:assembleDebug
```

The debug APK lands in `app/build/outputs/apk/debug/`.
This app needs to be updated and the new screens should be added like the ones that are newly designed.
## Run

Open in Android Studio (Iguana or newer) and deploy to a device or emulator.

## Layout

```
app/src/main/
├── AndroidManifest.xml
├── java/tech/nothing/radarclock/
│   ├── MainActivity.kt
│   └── ui/
│       ├── RadarClockScreen.kt
│       └── theme/Theme.kt
└── res/
    ├── drawable/        adaptive launcher icon
    ├── mipmap-anydpi-v26/
    ├── values/          strings, colors, themes
    └── xml/             backup rules
```

## Design

- Pure black background, phosphor-green primary (`#7FFFB2`).
- Four concentric range rings, 12 bearing tick marks, dashed crosshair.
- Sweep arc rotates every 4 seconds with a horizontal gradient trail.
- Digital readout overlays the radar center: `HH:mm:ss` + `DDD MMM YYYY`.
- 60-cell tick bar at the bottom fills with each elapsed second.
