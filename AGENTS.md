# Farmeris Mobile — Kotlin Android App

## Cursor Cloud specific instructions

### Environment

- **JDK 17** is required (`JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64`). The system default may be JDK 21; Gradle will fail with the wrong version.
- **Android SDK** lives at `$HOME/android-sdk`. The update script installs it automatically.
- `local.properties` (gitignored) must contain `sdk.dir=/home/ubuntu/android-sdk`. The update script creates it.
- Environment variables (`JAVA_HOME`, `ANDROID_HOME`, `ANDROID_SDK_ROOT`) are set in `~/.bashrc`.

### Key commands

| Task | Command |
|---|---|
| Build debug APK | `./gradlew assembleDebug --no-daemon` |
| Run unit tests | `./gradlew testDebugUnitTest --no-daemon` |
| Run lint | `./gradlew lintDebug --no-daemon` |
| Clean build | `./gradlew clean --no-daemon` |

Always pass `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64` if the shell session hasn't sourced `~/.bashrc`.

### Project structure

Multi-module Gradle Android project (root name `farmeris`):
- `:app` — main app shell, DI, navigation, MainActivity
- `:core:common` — session management, RBAC, auth interceptor, serialization
- `:feature:auth` — login/register/Google OAuth
- `:feature:products` — product CRUD
- `:feature:maps` — MapLibre map data
- `:feature:userprofile` — user profile management
- `:feature:admin` — admin user/seller management

### Gotchas

- There is no backend server in this repo. The app talks to a REST API at `http://10.0.2.2:3006/` (Android emulator loopback to host). End-to-end runtime testing requires a separate backend.
- `GOOGLE_WEB_CLIENT_ID` is optional; it's read from `.env`, gradle property, or env var. Email/password auth works without it.
- The `kapt` warning about language version 2.0+ is expected and harmless.
- This is a headless cloud VM — there is no Android emulator available. Testing is limited to compilation, unit tests, and lint.
- Tests live only in `:app/src/test/` (11 test suites, 39 tests). Feature modules currently have no tests of their own.
