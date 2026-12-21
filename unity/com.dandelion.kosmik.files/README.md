# Kosmik Files for Unity

Unity 6 package for importing one user-selected file into a game-owned directory.
The Kotlin implementation is built in KMP; Unity has a common C# API.

## Supported targets

| Target | Picker | Storage |
|---|---|---|
| macOS (ARM64 Editor and player, macOS 12+) | NSOpenPanel | Game content directory |
| iOS device (ARM64, iOS 15+) | UIDocumentPicker (copy mode) | App sandbox |
| Android (API 24+) | Storage Access Framework | App-specific directory |
| WebGL | Browser file input | Unity persistentDataPath (IDBFS) |

Windows, Linux and the iOS simulator are not shipped as usable Unity adapters yet.
The macOS Editor uses the macOS picker even with a mobile/WebGL build target selected.

## Build & install

In the root of kosmik-plugins, on an Apple Silicon Mac with Xcode,
Android SDK and JDK installed:

    ./gradlew buildUnityPlugin -Pmodule=files -Pplatforms=macos,ios,android,web

For local development, in Unity Package Manager select **Install package from disk**
and choose `unity/com.dandelion.kosmik.files/package.json`.

For Git installation, commit the package sources, .meta files **and the compiled
artifacts** listed below (Git installation does not run Gradle). Push and
optionally tag that commit, for example `files-v0.2.0`.

    https://github.com/d4ndelion/kosmik-plugins.git?path=/unity/com.dandelion.kosmik.files#files-v0.2.0

Use a tag only once it exists on the remote. Without the tag the Git package
uses the default branch.

Expected artifacts:
- `Runtime/Plugins/macOS/libKosmikFiles.dylib`
- `Runtime/Plugins/iOS/libKosmikFiles.a`
- `Runtime/Plugins/Android/files.aar`
- `Artifacts~/WebGL/kosmik-files.js` plus any other files emitted by webpack

Regenerate the macOS binary even if it was built earlier: it now exports a new C ABI.
Restart the Editor after replacing a loaded native library.

Android's Unity build processor adds the corresponding Kotlin stdlib and Koin
Maven dependencies to unityLibrary/build.gradle; the generated Android project
must have access to Maven Central. The AAR also contains JNI/Fragment keep rules.
No Storage permission or replacement Unity Activity is required. The Android
adapter uses a platform Fragment to receive the system result; an import is not
resumed after process death.

The WebGL build processor copies the webpack bundle and injects a script into
the generated index.html (a template with a closing head tag is required).
Serve the build over HTTPS or localhost. Use WebGL without browser-side
Wasm worker threads. The browser may require a second click on a DOM button
to open the picker; modern browsers report file chooser cancellation via the
input cancel event. Import uses the Unity filesystem, invokes syncfs and
loads the selected file into memory, so very large files may exceed browser
memory or storage quotas.

## Usage

Call from Unity's main thread (e.g. a Button event):

```csharp
using System.IO;
using Kosmik.Files;
using UnityEngine;

public class ImportTexture : MonoBehaviour
{
    public async void Pick()
    {
        var importer = FileImporterFactory.Create();
        var result = await importer.ImportAsync(ImportRequest.ForContent("png", "jpg", "jpeg"));

        if (result.Status == ImportStatus.Cancelled) return;
        if (result.Status == ImportStatus.Error)
        {
            Debug.LogError(result.Message);
            return;
        }

        var texture = new Texture2D(2, 2);
        if (texture.LoadImage(File.ReadAllBytes(result.FilePath)))
            Debug.Log($"Imported {result.FileName}: {result.Size} bytes");
        else
            Destroy(texture);
    }
}
```

The result points to a copy inside `Application.persistentDataPath/Content`,
not the original Android URI, iOS URL or browser file handle. Use normal
Unity/.NET file APIs to list and read imported files. Existing names are not
overwritten. Only one import is allowed at a time. The C# bridge polls a
small result payload per frame and does not cross the native boundary with
managed delegates. No Kotlin suspend or expect/actual is used.
