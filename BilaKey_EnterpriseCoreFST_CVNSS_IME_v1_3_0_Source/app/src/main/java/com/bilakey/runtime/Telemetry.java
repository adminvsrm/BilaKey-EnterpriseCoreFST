package com.bilakey.runtime;

import com.bilakey.util.Logger;

/** Technical performance telemetry only. Never log raw user input. */
public final class Telemetry {
    private long touchDownMs;
    public void markTouchDown() { touchDownMs = System.nanoTime(); }
    public void logTouchToPressed(String tag) {
        if (touchDownMs == 0L) return;
        long ms = (System.nanoTime() - touchDownMs) / 1_000_000L;
        Logger.d("Telemetry", tag + " touch_to_pressed_ms=" + ms);
        touchDownMs = 0L;
    }
}
