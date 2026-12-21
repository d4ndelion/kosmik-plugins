#if UNITY_EDITOR_OSX || (!UNITY_EDITOR && (UNITY_STANDALONE_OSX || UNITY_IOS))
using System;
using System.Runtime.InteropServices;

namespace Kosmik.Files
{
    internal sealed class AppleFileBridge : IFileBridge
    {
#if UNITY_IOS && !UNITY_EDITOR
        private const string Library = "__Internal";
#else
        private const string Library = "KosmikFiles";
#endif

        [DllImport(Library, CallingConvention = CallingConvention.Cdecl)]
        private static extern int kosmik_files_import(
            [MarshalAs(UnmanagedType.LPUTF8Str)] string destination,
            [MarshalAs(UnmanagedType.LPUTF8Str)] string extensions);

        [DllImport(Library, CallingConvention = CallingConvention.Cdecl)]
        private static extern IntPtr kosmik_files_take_result();

        [DllImport(Library, CallingConvention = CallingConvention.Cdecl)]
        private static extern void kosmik_files_free(IntPtr value);

        public bool Start(string destination, string extensions) =>
            kosmik_files_import(destination, extensions) != 0;

        public string TakeResult()
        {
            var pointer = kosmik_files_take_result();
            if (pointer == IntPtr.Zero) return null;
            try { return Marshal.PtrToStringUTF8(pointer); }
            finally { kosmik_files_free(pointer); }
        }
    }
}
#endif
