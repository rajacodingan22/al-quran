# Al-Qur'an

Aplikasi Al-Qur'an digital lengkap dengan terjemahan Indonesia, tafsir, audio murattal, doa harian, bookmark, dan statistik bacaan.

- Package: `com.aistudio.alquran.khmzqr`
- Android API 24+ (target SDK 36)
- Versi: 1.0 (versionCode 1)

Download APK terbaru di tab **Releases**, lalu install di HP (izinkan "install from unknown source" untuk browser/file manager kamu).

## Build dari source

Prasyarat: JDK 17, Android SDK platform 36.

1. Clone repo ini, buat `local.properties` berisi `sdk.dir=<path Android SDK Anda>`
2. Generate keystore sesuai `app/build.gradle.kts` (`debug.keystore` alias `androiddebugkey`; untuk release siapkan `my-upload-key.jks` dan env `STORE_PASSWORD`/`KEY_PASSWORD`) — file keystore dan `.env` tidak pernah di-commit
3. Windows: `.\gradlew.bat assembleRelease` — macOS/Linux: `./gradlew assembleRelease`
4. APK hasil build: `app/build/outputs/apk/release/app-release.apk`
5. Unit test: `.\gradlew.bat testDebugUnitTest`

Catatan: jalankan Gradle dari folder tanpa karakter apostrof (`'`) di path-nya — karakter tersebut membuat Gradle Test Executor gagal jalan. Bila folder proyekmu mengandung `'`, copy source ke folder lain untuk menjalankan test.
