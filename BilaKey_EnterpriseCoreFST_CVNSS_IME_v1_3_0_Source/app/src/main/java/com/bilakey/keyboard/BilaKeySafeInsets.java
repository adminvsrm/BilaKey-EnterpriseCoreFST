package com.bilakey.keyboard;

import android.os.Build;
import android.view.View;
import android.view.WindowInsets;

public final class BilaKeySafeInsets {
    public int bottomInset(View view) {
        if (Build.VERSION.SDK_INT >= 23 && view != null && view.getRootWindowInsets() != null) {
            WindowInsets wi = view.getRootWindowInsets();
            return wi.getSystemWindowInsetBottom();
        }
        return 0;
    }
}
