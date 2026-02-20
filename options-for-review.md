# Options For Review

Updated: 2026-02-20
Purpose: only remaining decisions or inputs needed after implementation.

## Closed Decisions (already approved + applied)

- Option 1: `1` -> Secure token storage implemented (`SecureTokenStore` with KVault on Android/iOS).
- Option 2: `1` -> Auto refresh token flow implemented in `HttpClientFactory`.
- Option 3: `1` -> Native SwiftUI host + shared KMP bridge implemented.
- Option 4: `1` -> Debug keeps production host (`https://jlpt.codes`).
- Option 5: `1` -> Sora + Manrope typography integrated.
- Option 6: `1` -> Firebase Analytics wrapper integrated.

## Option 7 - Firebase production activation (approved)

Selection:
- You chose: `1` (Activate now)

Current state:
- Build is safe without credentials.
- Analytics calls are wired, but real event delivery requires Firebase app config.

Next required action to complete Option 7:
1. Provide `androidApp/google-services.json` for package `codes.jlpt.start`.
2. Rebuild `:androidApp:assembleDebug`.
3. Validate events in Firebase DebugView.

---

Status:
- Pending only on credential file delivery (`google-services.json`).
