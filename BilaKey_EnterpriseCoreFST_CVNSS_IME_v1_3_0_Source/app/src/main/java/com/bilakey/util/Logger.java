package com.bilakey.util;

import android.util.Log;
import com.bilakey.BuildConfig;

public final class Logger {
    private Logger() {}
    public static void d(String tag, String message) {
        if (BuildConfig.DEBUG) Log.d(tag, ReleaseLog(message));
    }
    public static void w(String tag, String message) {
        if (BuildConfig.DEBUG) Log.w(tag, ReleaseLog(message));
    }
    public static void e(String tag, String message, Throwable t) {
        Log.e(tag, ReleaseLog(message), t);
    }
    private static String ReleaseLog(String s) {
        if (BuildConfig.BILAKEY_LOG_RAW_INPUT) return s;
        return s == null ? "" : s.replaceAll("raw=[^ ]+", "raw=<redacted>");
    }
}
