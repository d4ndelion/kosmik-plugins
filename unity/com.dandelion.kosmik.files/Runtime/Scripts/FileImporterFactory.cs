using System;

namespace Kosmik.Files
{
    public static class FileImporterFactory
    {
        public static IFileImporter Create()
        {
#if UNITY_EDITOR_OSX || (!UNITY_EDITOR && (UNITY_STANDALONE_OSX || UNITY_IOS))
            return new PollingFileImporter(new AppleFileBridge());
#elif UNITY_EDITOR
            throw new PlatformNotSupportedException("Kosmik Files currently supports the macOS Editor only.");
#elif UNITY_ANDROID
            return new PollingFileImporter(new AndroidFileBridge());
#elif UNITY_WEBGL
            return new PollingFileImporter(new WebFileBridge());
#else
            throw new PlatformNotSupportedException("Kosmik Files is not implemented for this platform yet.");
#endif
        }
    }
}
