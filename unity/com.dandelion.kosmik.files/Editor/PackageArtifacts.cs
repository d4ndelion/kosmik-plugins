using System.IO;
using UnityEditor.Build;
using UnityEditor.PackageManager;

namespace Kosmik.Files.Editor
{
    internal static class PackageArtifacts
    {
        internal static string PathFor(string relative)
        {
            var package = PackageInfo.FindForAssembly(typeof(PackageArtifacts).Assembly);
            if (package == null)
                throw new BuildFailedException("Cannot resolve the Kosmik Files package.");
            return Path.Combine(package.resolvedPath, relative);
        }

        internal static string Require(string relative)
        {
            var path = PathFor(relative);
            if (!File.Exists(path))
                throw new BuildFailedException("Kosmik Files artifact is missing: " + relative +
                    ". Run buildUnityPlugin for this platform in kosmik-plugins.");
            return path;
        }
    }
}
