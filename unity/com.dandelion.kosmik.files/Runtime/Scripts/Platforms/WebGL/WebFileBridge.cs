#if UNITY_WEBGL && !UNITY_EDITOR
using System;
using System.Runtime.InteropServices;

namespace Kosmik.Files
{
    internal sealed class WebFileBridge : IFileBridge
    {
        [DllImport("__Internal")]
        private static extern int kosmik_files_web_import(string destination, string extensions);

        [DllImport("__Internal")]
        private static extern IntPtr kosmik_files_web_take_result();

        [DllImport("__Internal")]
        private static extern void kosmik_files_web_free(IntPtr value);

        public bool Start(string destination, string extensions)
        {
            int result = kosmik_files_web_import(destination, extensions);
            if (result < 0)
                throw new InvalidOperationException("Kosmik Files JavaScript bundle is missing.");
            return result != 0;
        }

        public string TakeResult()
        {
            var pointer = kosmik_files_web_take_result();
            if (pointer == IntPtr.Zero) return null;
            try { return Marshal.PtrToStringUTF8(pointer); }
            finally { kosmik_files_web_free(pointer); }
        }
    }
}
#endif
