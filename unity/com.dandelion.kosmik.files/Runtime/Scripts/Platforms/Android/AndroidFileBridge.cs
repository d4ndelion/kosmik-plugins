#if UNITY_ANDROID && !UNITY_EDITOR
using UnityEngine;

namespace Kosmik.Files
{
    internal sealed class AndroidFileBridge : IFileBridge
    {
        private const string ClassName = "com.dandelion.kosmik.files.bridge.AndroidFilesBridge";

        public bool Start(string destination, string extensions)
        {
            using var player = new AndroidJavaClass("com.unity3d.player.UnityPlayer");
            using var activity = player.GetStatic<AndroidJavaObject>("currentActivity");
            using var bridge = new AndroidJavaClass(ClassName);
            return bridge.CallStatic<bool>("start", activity, destination, extensions);
        }

        public string TakeResult()
        {
            using var bridge = new AndroidJavaClass(ClassName);
            return bridge.CallStatic<string>("takeResult");
        }
    }
}
#endif
