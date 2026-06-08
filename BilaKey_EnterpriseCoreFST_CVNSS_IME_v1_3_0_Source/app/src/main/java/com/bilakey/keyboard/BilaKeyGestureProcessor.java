package com.bilakey.keyboard;

import android.view.MotionEvent;

/** Reserved for swipe/flick gestures. Disabled by default to keep core typing deterministic. */
public final class BilaKeyGestureProcessor {
    public boolean isGestureCandidate(MotionEvent event) { return false; }
}
