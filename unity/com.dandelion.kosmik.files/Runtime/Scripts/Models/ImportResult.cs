namespace Kosmik.Files
{
    public enum ImportStatus { Success = 0, Cancelled = 1, Error = 2 }

    public sealed class ImportResult
    {
        public ImportStatus Status { get; }
        public string FileName { get; }
        public string FilePath { get; }
        public long Size { get; }
        public string Message { get; }

        internal ImportResult(ImportStatus status, string fileName = null,
            string filePath = null, long size = 0, string message = null)
        {
            Status = status;
            FileName = fileName;
            FilePath = filePath;
            Size = size;
            Message = message;
        }

        internal static ImportResult Error(string message) =>
            new ImportResult(ImportStatus.Error, message: message);
    }
}
