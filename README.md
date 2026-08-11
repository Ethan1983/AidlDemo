# AidlDemo

AidlDemo is an Android demo project showing how to use AIDL (Android Interface Definition Language) for IPC between processes (service ↔ client). It demonstrates defining AIDL interfaces, generating bindings, and invoking remote methods from an app.

## Contents
- Overview of how AIDL is used in the project
- How to build and run the project
- Where to find AIDL files
- Troubleshooting and contribution notes

## Prerequisites
- Android Studio (recommended)
- Android SDK and an emulator or device
- JDK 11+ (or the version configured in the project)

## Build & run
1. Open the project directory in Android Studio and let Gradle sync.
2. Build and run using the Run configuration in Android Studio on an emulator or device.

Command-line:

```bash
# From repository root
./gradlew assembleDebug
# Install an APK (if module is 'app')
./gradlew installDebug
```

## Where to find AIDL files
AIDL files are typically located under module source sets, for example:

- app/src/main/aidl/
- service/src/main/aidl/

Search the repo for `*.aidl` to find the exact locations.

## Project structure (typical)
- app/ — client app module that binds to the remote service
- service/ — separate module or APK that hosts the remote service
- build.gradle / settings.gradle — Gradle build files

Adjust names as necessary if this repo uses a different module layout.

## Troubleshooting
- If AIDL bindings are missing, run a clean build: `./gradlew clean assembleDebug`.
- Ensure the package declarations in `.aidl` files match the Java/Kotlin usage.
- Confirm `targetSdkVersion` and permission settings if binding fails.

## Contributing
Contributions, bug reports, and PRs are welcome. Please include steps to reproduce and target device/emulator details.

## License

Licensed under the Apache License, Version 2.0 (the "License"); you may not use this file except in compliance with the License. You may obtain a copy of the License at

http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software distributed under the License is distributed on an "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied. See the License for the specific language governing permissions and limitations under the License.

This project is licensed under the Apache License 2.0. For the full license text, add a LICENSE file at the repository root or copy it from the URL above.

---

If you want a README customized with exact module names, build flavors, or a quick start for this repo, tell me and I will update it to match the codebase.