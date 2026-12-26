# Claude Portable - Android App

O aplicație Android care rulează interfața Claude Portable într-un WebView.
Se conectează la API-ul Anthropic (sau la un gateway local FreeLLMAPI).

## Caracteristici
- Interfață web responsive (HTML/CSS/JS)
- Suport pentru API Anthropic (claude-sonnet-4)
- Suport pentru gateway local (FreeLLMAPI pe 127.0.0.1:3001)
- Setări API key și gateway URL
- Dark theme
- Quick actions (bug, explică, Python, review, optimizează)

## Cerințe
- Android Studio (Hedgehog sau mai nou)
- Android SDK 34
- Kotlin 1.9+
- Gradle 8.2+

## Setup
1. Deschide proiectul în Android Studio
2. Conectează un dispozitiv Android sau pornește un emulator
3. Build & Run

## Configurare API
1. Deschide aplicația
2. Apasă pe meniul (3 puncte) → Settings
3. Introdu API key-ul Anthropic (sk-ant-...)
4. Opțional: schimbă gateway URL pentru FreeLLMAPI local
5. Salvează

## Structură
```
android-app/
├── app/
│   ├── build.gradle
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/claude/portable/
│       │   ├── MainActivity.kt      # WebView + meniu
│       │   ├── SettingsActivity.kt  # Setări API key
│       │   └── TerminalActivity.kt  # Terminal (opțional)
│       ├── assets/
│       │   └── index.html           # Interfața web
│       └── res/
│           ├── layout/              # Layouts
│           ├── drawable/            # Backgrounds
│           └── values/              # Strings, themes
├── build.gradle
├── settings.gradle
└── README.md
```

## Build APK
```bash
cd android-app
./gradlew assembleDebug
# APK va fi în: app/build/outputs/apk/debug/app-debug.apk
```

## Notă
- Aplicația necesită o cheie API Anthropic validă
- Obține una de la: https://console.anthropic.com/
- Pentru gateway local (FreeLLMAPI), rulează serverul pe PC și conectează telefonul la aceeași rețea