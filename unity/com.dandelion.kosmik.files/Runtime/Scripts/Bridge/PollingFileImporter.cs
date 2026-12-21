using System;
using System.Linq;
using UnityEngine;

namespace Kosmik.Files
{
    internal sealed class PollingFileImporter : IFileImporter
    {
        private readonly IFileBridge _bridge;
        // All requests and polling run on Unity's main thread.
        private static bool _importing;

        internal PollingFileImporter(IFileBridge bridge) => _bridge = bridge;

        public async Awaitable<ImportResult> ImportAsync(ImportRequest request)
        {
            await Awaitable.MainThreadAsync();
            if (request == null) return ImportResult.Error("ImportRequest is required.");
            if (_importing) return ImportResult.Error("A file import is already in progress.");
            _importing = true;
            try
            {
                var extensions = request.AllowedExtensions
                    .Select(value => (value ?? "").Trim().TrimStart('.').ToLowerInvariant())
                    .Where(value => value.Length > 0).Distinct().ToArray();
                if (extensions.Any(value => value.Any(c => !char.IsLetterOrDigit(c) && c != '-' && c != '_')))
                    return ImportResult.Error("Invalid file extension.");
                // A stopped Editor play session may have left an already completed result.
                _bridge.TakeResult();
                if (!_bridge.Start(request.DestinationDirectory, string.Join("\n", extensions)))
                    return ImportResult.Error("The native file importer is busy.");

                while (true)
                {
                    var json = _bridge.TakeResult();
                    if (json != null) return BridgeResult.Decode(json, request.DestinationDirectory);
                    await Awaitable.NextFrameAsync();
                }
            }
            catch (Exception error)
            {
                return ImportResult.Error(error.Message);
            }
            finally
            {
                _importing = false;
            }
        }
    }
}
