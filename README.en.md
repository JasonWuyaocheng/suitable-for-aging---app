# ElderlyPhone (适老通话)

> A minimalist phone app designed for elderly users, making smartphone calling easy and accessible.

## Introduction

**ElderlyPhone** is an Android calling app built specifically for elderly users, aiming to lower the barrier of smartphone usage. It features large buttons, high-contrast UI, Cantonese voice feedback, and covers core functionalities such as contact management, quick dialing, and emergency calling — enabling elderly users to make phone calls with simple operations.

## Core Features

### Voice Feedback
All operations are accompanied by Cantonese pre-recorded audio:
- **Key feedback**: digits are spoken when pressed on the dial pad
- **Status feedback**: dial pad, emergency calling, call end etc. all have voice prompts
- **Contact feedback**: tapping a contact plays the recorded name audio
- **TTS fallback**: when pre-recorded audio is unavailable, falls back to TextToSpeech (Cantonese zh-HK → system default language)

### Contact Management
- Large photo card grid for intuitive recognition
- Double-tap a contact card to place a call
- Adding a contact requires: photo/take picture + voice recording (name) + phone number + display name
- Supports marking frequently used contacts
- Long-press empty area on home screen to enter settings (intended for caregivers)

### Emergency Calling
- Long-press the emergency button for 2 seconds to automatically dial the emergency number (default: 110)
- Emergency number is customizable in settings
- Triggers voice prompt "打紧紧急电话" + long vibration feedback

### Dial Pad
- Extra-large number buttons (88dp), suitable for elderly users with less precise touch
- Voice feedback + short vibration per key press
- Delete key supports long-press to clear all

### In-Call Screen
- Displays contact photo during the call
- Supports speaker/mute toggle during call
- Voice prompt when call ends + auto-return to home

### Immersive Experience
- Status bar hidden to prevent accidental exits
- Back button is trapped within the app — can only exit via Home button
- High-contrast color scheme, color-blind friendly

## Tech Stack

```
├── app/
│   ├── data/                     # Data layer
│   │   ├── local/                # Room database (AppDatabase, ContactDao)
│   │   ├── model/                # Contact entity
│   │   └── repository/           # ContactRepository
│   ├── service/                  # System service wrappers
│   │   ├── PhoneCallManager      # Phone dialing & emergency number management
│   │   └── VoiceFeedbackManager  # Voice feedback (pre-recorded → TTS → vibration)
│   ├── ui/                       # UI layer
│   │   ├── home/                 # Home screen (contact grid, emergency button, bottom nav)
│   │   ├── dialpad/              # Dial pad fragment
│   │   ├── setup/                # Contact management & editing (for caregivers)
│   │   └── call/                 # In-call activity
│   ├── util/                     # Utilities
│   │   ├── AudioPlayer           # Audio playback (assets + file system)
│   │   ├── AudioRecorder         # AMR audio recording
│   │   ├── PermissionsHelper     # Permission request wrapper
│   │   └── PhotoUtils            # Image crop/resize/save
│   └── widget/                   # Custom widgets
│       └── PhotoContactView      # Contact photo card view
```

| Category | Technology |
|----------|-----------|
| Language | Kotlin, Java 17 |
| Android | minSdk 21, targetSdk 34, compileSdk 34 |
| Architecture | MVVM (ViewModel + Repository + Room) |
| UI | ViewBinding, Fragment, Custom View |
| Database | Room (contacts table) |
| Image Loading | Coil |
| Permissions | PermissionX |
| Network | OkHttp (reserved for future use) |
| Camera | CameraX |
| Audio | MediaPlayer + MediaRecorder (AMR_NB) |
| Speech | TextToSpeech (Cantonese zh-HK fallback) |

## Build & Install

### Prerequisites
- Android Studio Hedgehog or later
- Android SDK 34 (API 34)
- Gradle 8.2+ (wrapper included)

### Build Steps

```bash
# Clone the repository
git clone https://gitee.com/your-username/suitable-for-aging---app.git
cd suitable-for-aging---app

# Debug build
./gradlew assembleDebug

# Install to device
./gradlew installDebug

# Release build
./gradlew assembleRelease
```

Alternatively, open the project in Android Studio and click **Run**.

## Permissions

| Permission | Purpose |
|------------|---------|
| `CALL_PHONE` | Place phone calls directly |
| `READ_PHONE_STATE` | Monitor call state (connected/ended) |
| `READ_CONTACTS` | Read system contacts (reserved) |
| `CAMERA` | Take contact photos |
| `RECORD_AUDIO` | Record contact voice names |
| `INTERNET` | TTS and network feature reserved |
| `WAKE_LOCK` | Keep screen awake |

## Project Stats

- **Kotlin files**: 17
- **Layout files**: 9
- **Audio assets**: 23 MP3 files (Cantonese pre-recorded)
- **Custom Drawables**: 11

## Contributing

1. Fork this repository
2. Create a `Feat_xxx` branch
3. Commit your changes
4. Create a Pull Request

## License

[To be added]

## Contact

- Author: [Your Name]
- Email: [Your Email]

## Links

- Gitee Blog: [blog.gitee.com](https://blog.gitee.com)
- Explore Projects: [https://gitee.com/explore](https://gitee.com/explore)
- GVP (Most Valuable Project): [https://gitee.com/gvp](https://gitee.com/gvp)
- Gitee Help: [https://gitee.com/help](https://gitee.com/help)
