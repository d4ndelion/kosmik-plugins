#if UNITY_IOS
using UnityEditor;
using UnityEditor.Build;
using UnityEditor.Build.Reporting;
using UnityEditor.iOS.Xcode;

namespace Kosmik.Files.Editor
{
    internal sealed class AppleBuildProcessor : IPreprocessBuildWithReport, IPostprocessBuildWithReport
    {
        public int callbackOrder => 100;

        public void OnPreprocessBuild(BuildReport report)
        {
            if (report.summary.platform != BuildTarget.iOS) return;
            if (PlayerSettings.iOS.sdkVersion == iOSSdkVersion.SimulatorSDK)
                throw new BuildFailedException("Kosmik Files currently packages the iOS device library only.");
            if (System.Version.TryParse(PlayerSettings.iOS.targetOSVersionString, out var version) &&
                version.Major < 15)
                throw new BuildFailedException("Kosmik Files requires iOS 15 or newer.");
            PackageArtifacts.Require("Runtime/Plugins/iOS/libKosmikFiles.a");
        }

        public void OnPostprocessBuild(BuildReport report)
        {
            if (report.summary.platform != BuildTarget.iOS) return;
            var path = PBXProject.GetPBXProjectPath(report.summary.outputPath);
            var project = new PBXProject();
            project.ReadFromFile(path);
            project.AddFrameworkToProject(project.GetUnityFrameworkTargetGuid(),
                "UniformTypeIdentifiers.framework", false);
            project.WriteToFile(path);
        }
    }
}
#endif
