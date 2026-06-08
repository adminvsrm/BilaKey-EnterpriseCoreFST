package com.bilakey.ime;

import android.os.Handler;
import android.os.Looper;
import android.view.HapticFeedbackConstants;
import android.view.View;

public final class BilaKeyBackspaceController {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final BilaKeyCommitController commitController;
    private final View hapticView;
    private boolean repeating;
    private long startMs;

    public BilaKeyBackspaceController(BilaKeyCommitController commitController, View hapticView) {
        this.commitController = commitController;
        this.hapticView = hapticView;
    }

    public void pressStart() {
        commitController.handleBackspaceOnce();
        haptic();
        repeating = true;
        startMs = System.currentTimeMillis();
        handler.postDelayed(repeatRunnable, 350);
    }

    public void pressEnd() {
        repeating = false;
        handler.removeCallbacks(repeatRunnable);
    }

    private final Runnable repeatRunnable = new Runnable() {
        @Override public void run() {
            if (!repeating) return;
            commitController.handleBackspaceOnce(false);
            haptic();
            long elapsed = System.currentTimeMillis() - startMs;
            handler.postDelayed(this, elapsed > 1000 ? 45 : 65);
        }
    };

    private void haptic() {
        if (hapticView != null) hapticView.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }
}
