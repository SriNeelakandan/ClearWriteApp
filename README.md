# ClearWrite (core, v0.1)
**Status: not compiled, not tested, no APK yet.**

## Engine choice: Harper (harper-core 3.2.0, Apache-2.0)
| | Harper | LanguageTool |
|---|---|---|
| Android fit | Rust, needs a JNI bridge (NDK) | Java server-grade library, hard to port to Android |
| Offline | Yes | Yes |
| Variants | American, British, Indian and more | American, British and more; no Indian variant as far as known |
| Coverage | Narrower | Broader |
| Size / memory | Small | Large |
| Licence | Apache-2.0 | LGPL 2.1+ |
The LanguageTool column is from background knowledge, not measured.

## Build
Push to GitHub; the `build` workflow produces the `app-debug` artifact.
Local: run the two `cargo`/`gradle` commands in the workflow (Gradle 8.9, JDK 17, NDK).
Install: copy app-debug.apk to an arm64 phone (Android 8+) and open it.

## Security
No permissions declared; backups disabled; text is held in memory only and never logged.
Not protected: compromised OS, unlocked stolen device, keyboards that send typing online,
clipboard readers, tampered APKs from untrusted sources.

## Not yet built
History with Room and AES-GCM, personal dictionary storage, LinkedIn mode, highlighting,
Settings and Final Text screens, dark theme, readability statistics, instrumentation tests,
release signing, full threat model, performance measurements.
