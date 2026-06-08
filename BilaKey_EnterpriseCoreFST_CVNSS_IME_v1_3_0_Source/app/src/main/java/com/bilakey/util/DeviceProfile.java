package com.bilakey.util;

import android.content.Context;
import android.content.res.Configuration;
import android.os.Build;
import android.util.DisplayMetrics;

public final class DeviceProfile {
    public final float density;
    public final int widthPx;
    public final int heightPx;
    public final boolean landscape;
    public final boolean samsung;
    public final boolean compact;

    private DeviceProfile(Context context) {
        DisplayMetrics dm = context.getResources().getDisplayMetrics();
        density = dm.density;
        widthPx = dm.widthPixels;
        heightPx = dm.heightPixels;
        landscape = context.getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE;
        samsung = "samsung".equalsIgnoreCase(Build.MANUFACTURER);
        compact = Math.min(widthPx, heightPx) / density < 360f;
    }
    public static DeviceProfile from(Context context) { return new DeviceProfile(context); }
    public int dp(float v) { return Math.round(v * density); }
}
