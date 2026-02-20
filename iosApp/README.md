# iOS App (Native SwiftUI + KMP Shared)

This folder now contains a real native iOS host wired to `SharedApp.framework`.

## Project generation

```bash
cd iosApp
xcodegen generate
```

Output:
- `iosApp/StartJlptIOS.xcodeproj`

## Build from CLI (simulator)

```bash
xcodebuild \
  -project iosApp/StartJlptIOS.xcodeproj \
  -scheme StartJlptIOS \
  -configuration Debug \
  -sdk iphonesimulator \
  -destination 'platform=iOS Simulator,name=iPhone 15' \
  build
```

## How shared framework is synced

- Target has pre-build script: `iosApp/scripts/sync_shared_framework.sh`.
- Script detects build platform/arch and runs proper Gradle task:
  - `:shared:app:linkDebugFrameworkIosSimulatorArm64`
  - `:shared:app:linkDebugFrameworkIosX64`
  - `:shared:app:linkDebugFrameworkIosArm64`
- Result framework is copied to `iosApp/Frameworks/SharedApp.framework` and linked by Xcode.

## Current scope in SwiftUI host

- Register
- Verify OTP
- Login
- Fetch user stats
- Logout

All business flow calls use `SharedAppBridge` from shared KMP code.
