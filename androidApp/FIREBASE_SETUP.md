# Firebase Setup (Android)

## Current behavior

- Firebase Analytics dependency is integrated.
- Google Services Gradle plugin is applied only when `androidApp/google-services.json` exists.
- Without `google-services.json`, app still builds and runs, but analytics events are dropped.

## Steps to activate real analytics

1. Create Android app in Firebase Console with package id: `codes.jlpt.start`.
2. Download `google-services.json`.
3. Place it at: `androidApp/google-services.json`.
4. Rebuild:

```bash
./gradlew :androidApp:assembleDebug
```

5. Verify events in Firebase DebugView.
