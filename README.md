# Kosmik Plugins

Kotlin Multiplatform library collection for platform integrations used by Kosmik (Unity). Each feature is a separate Gradle library module, with shared contracts and platform-specific implementations in its own KMP source sets. There are no standalone applications or Compose dependencies.

## Structure

```
feature/
└── files/
    ├── build.gradle.kts
    └── src/
        ├── commonMain/  # Multiplatform contracts and shared logic
        ├── androidMain/ # Android implementations
        ├── iosMain/     # iOS implementations (device and ARM simulator)
        ├── nativeMain/     # Shared Kotlin/Native logic (iOS and Desktop)
        ├── mingwX64Main/   # Windows x64 implementations
        ├── linuxX64Main/   # Linux x64 implementations
        ├── macosArm64Main/ # macOS Apple Silicon implementations
        ├── jsMain/         # Browser JavaScript implementations
        └── commonTest/  # Shared tests
```

The files feature defines the shared `FileImporter`, `ImportRequest`, and `ImportResult` contracts under `com.dandelion.kosmik.files.importer`. Koin Core is available in `commonMain` for future isolated, platform-configured DI containers. No platform importer or Unity bridge is implemented yet.

## Build

From the repository root:

```sh
./gradlew :feature:files:assemble
./gradlew :feature:files:check
```

| Target | Intended plugin binary |
| --- | --- |
| Android | AAR |
| Windows x64 (`mingwX64`) | DLL |
| Linux x64 (`linuxX64`) | SO |
| macOS Apple Silicon (`macosArm64`) | DYLIB |
| iOS ARM64 (`iosArm64`) | Static library (.a) |
| iOS ARM64 Simulator (`iosSimulatorArm64`) | Static library (.a) |
| Web (`js`) | Kotlin/JS library (JavaScript packaging and exports to be added) |

Native binaries use the base name `KosmikFiles` and provide debug and release build types. Individual release link tasks:

```sh
./gradlew :feature:files:linkReleaseSharedMingwX64
./gradlew :feature:files:linkReleaseSharedLinuxX64
./gradlew :feature:files:linkReleaseSharedMacosArm64
./gradlew :feature:files:linkReleaseStaticIosArm64
./gradlew :feature:files:linkReleaseStaticIosSimulatorArm64
```

Native targets require the appropriate toolchains and hosts; Apple targets require Apple Silicon macOS and Xcode with Kotlin 2.5.0. Intel macOS is not targeted because `macosX64` is no longer usable in Kotlin 2.5.0. Windows and Linux are x64 only in this initial configuration.

The module currently contains the common import contracts. Platform implementations, C exports or adapters, JavaScript bundling, and Unity-compatible interop and plugin packaging will be added in subsequent steps. The build configuration alone does not produce a usable Unity plugin.

## Add a feature

1. Create a KMP library module under `feature/<name>/`.
2. Register it using `include(":feature:<name>")` in `settings.gradle.kts`.
3. Declare the shared feature contract under `commonMain`, and implement it in the required platform source sets.
4. Keep platform dependencies local to their source set. Add tests alongside the module.
