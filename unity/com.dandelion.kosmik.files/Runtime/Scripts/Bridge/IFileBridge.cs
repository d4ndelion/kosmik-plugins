namespace Kosmik.Files
{
    internal interface IFileBridge
    {
        bool Start(string destination, string extensions);
        string TakeResult();
    }
}
