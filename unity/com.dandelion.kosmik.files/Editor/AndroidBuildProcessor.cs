#if UNITY_ANDROID
using System.IO;
using UnityEditor.Android;
using UnityEditor.Build;
using UnityEditor.Build.Reporting;

namespace Kosmik.Files.Editor
{
    internal sealed class AndroidBuildProcessor :
        IPreprocessBuildWithReport, IPostGenerateGradleAndroidProject
    {
        private const string Marker = "// Kosmik Files dependencies";
        public int callbackOrder => 100;

        public void OnPreprocessBuild(BuildReport report)
        {
            if (report.summary.platform != UnityEditor.BuildTarget.Android) return;
            if ((int)UnityEditor.PlayerSettings.Android.minSdkVersion < 24)
                throw new BuildFailedException("Kosmik Files requires Android API 24 or newer.");
            PackageArtifacts.Require("Runtime/Plugins/Android/files.aar");
        }

        public void OnPostGenerateGradleAndroidProject(string path)
        {
            var gradle = Path.Combine(path, "build.gradle");
            if (!File.ReadAllText(gradle).Contains(Marker))
            {
                // Local AARs do not carry Maven dependency metadata.
                // Keep versions in sync with gradle/libs.versions.toml.
                File.AppendAllText(gradle, "\n" + Marker + "\ndependencies {\n" +
                    "    implementation 'org.jetbrains.kotlin:kotlin-stdlib:2.5.0'\n" +
                    "    implementation 'io.insert-koin:koin-core-jvm:4.2.2'\n" +
                    "}\n");
            }
        }
    }
}
#endif
