using System;
using System.IO;
using UnityEngine;

namespace Kosmik.Files
{
    internal static class BridgeResult
    {
        [Serializable]
        private sealed class Payload
        {
            public int status = -1;
            public string fileName = null;
            public long size = 0;
            public string message = null;
        }

        internal static ImportResult Decode(string json, string destination)
        {
            var payload = JsonUtility.FromJson<Payload>(json);
            if (payload == null)
                return ImportResult.Error("The files plugin returned an invalid result.");
            switch (payload.status)
            {
                case 0:
                    if (string.IsNullOrWhiteSpace(payload.fileName) ||
                        payload.fileName == "." || payload.fileName == ".." ||
                        payload.fileName.IndexOfAny(new[] { '/', '\\', '\0' }) >= 0)
                        return ImportResult.Error("The plugin returned an invalid file name.");
                    return new ImportResult(ImportStatus.Success, payload.fileName,
                        Path.Combine(destination, payload.fileName), payload.size);
                case 1:
                    return new ImportResult(ImportStatus.Cancelled);
                case 2:
                    return ImportResult.Error(payload.message ?? "File import failed.");
                default:
                    return ImportResult.Error("Unknown file import result.");
            }
        }
    }
}
