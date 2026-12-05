# Omarchy Habits

Omarchy Habits - Habit tracker with app blocking, styled in the Omarchy design system.

## Features

- **Habit Tracking** - Create habits with targets (steps, minutes, pages, count)
- **App Blocking** - Distracting apps stay blocked until habits are complete
- **App Selection** - Pick which apps to block from all installed apps
- **Block Modes** - Any One / All / Any 2 of 3 habits required to unlock
- **Scheduled Blocks** - Time-based blocking (e.g., 9am-5pm)
- **Location-Based Blocks** - Block apps at specific locations
- **Habit Groups** - Group habits with OR/AND logic
- **Custom Colors** - Choose habit colors
- **Pomodoro Timer** - Focus timer
- **Analytics** - App usage stats, weekly reports, data export
- **Accessibility** - Required for app blocking
- **Time Lock** - Lock distracting apps for a set duration
- **AOD Widget** - Always-on display widget
- **Home Screen Widget** - Habit heatmap widget

## Omarchy Design

- Dark terminal canvas (`#1A1B26`)
- Omarchy green accent (`#9ECE6A`)
- Monospace typography for UI
- Square corners, thin borders
- Cockpit-dense layout

## Building

### Prerequisites
- Android Studio (latest)
- Android SDK 34
- JDK 17 or higher
- S26 Ultra with USB debugging (optional, for testing on device)

### Build Steps
1. Open Android Studio
2. Open this project
3. Wait for Gradle sync
4. Click Run (▶️) to build and install

Or build from command line:
```bash
./gradlew assembleDebug
```

The APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## Remote Updates

The app checks GitHub Releases for updates automatically. To set up:

1. Fork this repo to your GitHub account
2. Enable GitHub Actions in repo settings
3. Push a commit to trigger the first build
4. The app will check for updates on launch

To bump the version, edit `app/build.gradle.kts`:
```kotlin
versionCode = 2
versionName = "1.1.0"
```
Then commit and push - the app will detect the new version automatically.

## Accessibility Permission

Required for app blocking:
Settings → Accessibility → Installed apps → Omarchy Habits → ON

## S26 Ultra Specific

- S Pen integration supported
- DeX mode optimized
- Always-on Display widget
- Home screen widget

## License

Free for personal use. No subscriptions.
