# Phase 5 Hardening Runbook

Updated: 2026-02-20

## 1. Goal

This runbook defines the release hardening workflow for:
1. Full matrix validation.
2. Performance verification baseline.
3. Release candidate monitoring and rollback.

## 2. One-command preflight

Use:

```bash
./scripts/release/run_phase5_preflight.sh
```

Optional: force a simulator ID.

```bash
IOS_SIM_ID=<SIMULATOR_UUID> ./scripts/release/run_phase5_preflight.sh
```

The script validates:
1. `:shared:test`
2. `:androidApp:lint` + `:androidApp:assembleDebug`
3. `:shared:app:linkDebugFrameworkIosX64`
4. iOS host app build via `xcodebuild`

## 3. Performance baseline checks

## 3.1 Android startup baseline

1. Install `androidApp/build/outputs/apk/debug/androidApp-debug.apk`.
2. Cold start the app 10 times.
3. Capture startup timing from logcat/Firebase debug events.
4. Fail hardening if median startup > 2.5s.

## 3.2 iOS startup baseline

1. Build and run `StartJlptIOS` on simulator and one real device.
2. Cold launch 10 times.
3. Measure startup with Xcode Instruments (Time Profiler) or run logs.
4. Fail hardening if median startup > 2.2s.

## 3.3 API latency sanity

1. Login + load home + open one lesson + load one content feed.
2. Record end-to-end response latency.
3. Fail hardening if P95 user-visible latency > 1.5s on stable network.

## 4. Release candidate checklist

1. Run preflight script successfully.
2. Confirm iOS device install works (no framework signature error).
3. Confirm Android debug build launches and can login.
4. Confirm core flows:
   - auth
   - learning home
   - practice submit
   - profile update
   - avatar upload URL flow
   - content feed load
5. Confirm analytics baseline events are visible in debug logs.

## 5. Rollout monitoring

Track for first rollout window:
1. Crash-free session rate (target >= 99.5%).
2. Auth/login failure rate.
3. Practice submit failure rate.
4. Profile/avatar API failure rate.
5. Content API failure rate.

## 6. Rollback criteria

Rollback immediately if one of these occurs:
1. Crash-free session < 99.0% for 30 minutes.
2. Login failure rate > 5% sustained for 15 minutes.
3. Practice submit failure rate > 3% sustained for 15 minutes.
4. iOS install/signature verification failures are reproducible in RC.

## 7. Rollback execution

1. Stop rollout and pin previous stable build.
2. Publish incident note with timestamp and scope.
3. Tag root cause bucket:
   - network/backend
   - data mapping
   - DI/session
   - platform signing/build
4. Create hotfix task and rerun phase-5 preflight before re-release.
