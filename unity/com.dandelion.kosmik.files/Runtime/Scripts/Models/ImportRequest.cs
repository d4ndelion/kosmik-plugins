using System;
using System.IO;
using UnityEngine;

namespace Kosmik.Files
{
    public sealed class ImportRequest
    {
        public string DestinationDirectory { get; }
        public string[] AllowedExtensions { get; }

        public ImportRequest(string destinationDirectory, params string[] allowedExtensions)
        {
            if (string.IsNullOrWhiteSpace(destinationDirectory) || !Path.IsPathRooted(destinationDirectory))
                throw new ArgumentException("An absolute destination directory is required.", nameof(destinationDirectory));
            DestinationDirectory = destinationDirectory;
            AllowedExtensions = (string[])(allowedExtensions ?? Array.Empty<string>()).Clone();
        }

        public static ImportRequest ForContent(params string[] extensions) =>
            new ImportRequest(Path.Combine(Application.persistentDataPath, "Content"), extensions);
    }
}
