mergeInto(LibraryManager.library, {
    kosmik_files_web_import__deps: ['$FS', '$UTF8ToString'],
    kosmik_files_web_import: function (destination, extensions) {
        var bridge = globalThis.KosmikFilesBridge;
        if (!bridge) return -1;
        return bridge.start(UTF8ToString(destination), UTF8ToString(extensions), FS) ? 1 : 0;
    },
    kosmik_files_web_take_result__deps: ['$lengthBytesUTF8', '$stringToUTF8', 'malloc'],
    kosmik_files_web_take_result: function () {
        var bridge = globalThis.KosmikFilesBridge;
        if (!bridge) return 0;
        var value = bridge.takeResult();
        if (value == null) return 0;
        var length = lengthBytesUTF8(value) + 1;
        var pointer = _malloc(length);
        stringToUTF8(value, pointer, length);
        return pointer;
    },
    kosmik_files_web_free__deps: ['free'],
    kosmik_files_web_free: function (pointer) {
        _free(pointer);
    }
});
