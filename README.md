# Home Bounce

LSPosed module for Samsung One UI Home that adds a wave / staircase scroll animation to icons and widgets while swiping between home screen pages. By @q3lzxc.

## Features
- Wave, zigzag, middle-first and edges-first shapes, 3D flip, rotation, shrink and fade
- Bounce, return speed, slant and max shift settings
- Optional motion blur with level control
- Widgets can be animated too
- 23 languages, light/dark/system theme, accent color

## Setup
1. Install the APK and enable the module in LSPosed
2. Select **One UI Home** (`com.sec.android.app.launcher`) in the scope
3. Force stop One UI Home

## Build
Open in Android Studio, or run `gradle assembleDebug` (Gradle 8.9, JDK 17).
The Xposed API (`de.robv.android.xposed:api:82`) is a compile-only dependency.
