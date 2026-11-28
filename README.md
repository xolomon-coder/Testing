# Isolated M7 regression verification

This repository contains a deliberately small JVM-only test harness for selected pure Java policy/state classes copied from the private Git Manager project's current `main`.

## Scope

Verified in isolation:
- normal transfer start/recovery/timeout policy decisions;
- Git write journal stage merging and per-file blob checkpoint retention;
- conservative recovery classification for ambiguous commit/ref stages;
- Git LFS process-death state conversion and recovery-history eligibility.

This is **not** the Android application, does not include Android services/stores/UI, and cannot prove integration correctness, Android compilation, SAF behavior, real GitHub API outcomes, or device behavior.

## Source provenance

The selected source and test files are mirrored only to exercise these isolated JVM tests. The authoritative implementation remains private at `xolomon-coder/git-manager-for-gpt`, branch `main`. Never copy this harness back into the application.

No credentials, tokens, signing material, private configuration, APKs, ZIPs, or build artifacts belong here.

## Run locally

Use Gradle 8.13 and JDK 17:

```sh
gradle test
```

GitHub Actions runs the same JVM test task. No artifacts are uploaded.


## Additional isolated account and LFS policy coverage

The harness also mirrors the small pure-Java policies for captured encrypted-credential identity, fail-closed account-removal cancellation, and exact Git LFS pointer read-back/overwrite confirmation. These tests validate policy decisions only; they do not exercise Android Keystore, SharedPreferences, service lifecycle, or real GitHub requests.


Per-file transfer record serialization and validation tests are included as a pure-Java check. The test still does not exercise SharedPreferences atomicity or Android service callbacks.


Credential identity coverage includes a transfer-checkpoint policy: fingerprinted active work is permitted to continue only while the exact captured encrypted credential remains saved. Legacy queued records without a fingerprint retain their compatibility path; the Android services are not included in this harness.
