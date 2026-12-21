using UnityEngine;

namespace Kosmik.Files
{
    public interface IFileImporter
    {
        Awaitable<ImportResult> ImportAsync(ImportRequest request);
    }
}
