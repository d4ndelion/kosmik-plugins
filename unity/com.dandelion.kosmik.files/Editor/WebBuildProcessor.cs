using System;
using System.IO;
using UnityEditor;
using UnityEditor.Build;
using UnityEditor.Build.Reporting;

namespace Kosmik.Files.Editor
{
    internal sealed class WebBuildProcessor : IPreprocessBuildWithReport, IPostprocessBuildWithReport
    {
        private const string Bundle = "Artifacts~/WebGL/kosmik-files.js";
        private const string Script = "<script src=\"kosmik-files/kosmik-files.js\"></script>";
        public int callbackOrder => 100;

        public void OnPreprocessBuild(BuildReport report)
        {
            if (report.summary.platform == BuildTarget.WebGL)
                PackageArtifacts.Require(Bundle);
        }

        public void OnPostprocessBuild(BuildReport report)
        {
            if (report.summary.platform != BuildTarget.WebGL) return;
            var output = report.summary.outputPath;
            var index = Path.Combine(output, "index.html");
            if (!File.Exists(index))
                throw new BuildFailedException("Kosmik Files needs a WebGL template with index.html.");

            var source = Path.GetDirectoryName(PackageArtifacts.Require(Bundle));
            var destination = Path.Combine(output, "kosmik-files");
            Directory.CreateDirectory(destination);
            // Preserve webpack chunks and assets if they exist.
            foreach (var file in Directory.GetFiles(source, "*", SearchOption.AllDirectories))
            {
                var relative = file.Substring(source.Length + 1);
                var target = Path.Combine(destination, relative);
                Directory.CreateDirectory(Path.GetDirectoryName(target));
                File.Copy(file, target, true);
            }

            var html = File.ReadAllText(index);
            if (html.Contains(Script)) return;
            var endHead = html.IndexOf("</head>", StringComparison.OrdinalIgnoreCase);
            if (endHead < 0)
                throw new BuildFailedException("Kosmik Files WebGL template must contain </head>.");
            File.WriteAllText(index, html.Insert(endHead, Script + "\n"));
        }
    }
}
