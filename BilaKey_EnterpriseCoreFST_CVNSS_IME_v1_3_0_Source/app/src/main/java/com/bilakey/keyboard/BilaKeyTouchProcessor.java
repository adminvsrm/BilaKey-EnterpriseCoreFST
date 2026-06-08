package com.bilakey.keyboard;

import android.graphics.RectF;
import android.view.MotionEvent;
import java.util.List;

/**
 * Touch hardening for 120Hz/240Hz devices and Samsung/One UI gesture navigation.
 * Guarantees: one active pointer, down/up same key, slop cancellation, duplicate suppression,
 * and modest hitbox shrinking on key edges to reduce fat-finger false positives.
 */
public final class BilaKeyTouchProcessor {
    public interface Listener { void onKey(BilaKeyKey key); void onBackspaceDown(); void onBackspaceUp(); }
    private static final long MIN_DUPLICATE_MS = 45L;
    private static final float MOVE_CANCEL_PX = 22f;
    private static final float HITBOX_SHRINK_PX = 2.5f;
    private static final float EDGE_GESTURE_GUARD_PX = 4f;
    private final RectF tempRect = new RectF();
    private int activePointerId = -1;
    private BilaKeyKey downKey;
    private float downX, downY;
    private long lastUpMs;
    private String lastLabel = "";

    public boolean onTouch(MotionEvent e, List<BilaKeyKey> keys, Listener listener) {
        if (e == null || keys == null || listener == null) return true;
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN) {
            activePointerId = e.getPointerId(0);
            downX = e.getX(); downY = e.getY();
            if (isLikelySystemEdgeGesture(downX, e)) { downKey = null; return true; }
            downKey = find(keys, downX, downY);
            if (downKey != null && downKey.type == BilaKeyKey.Type.BACKSPACE) listener.onBackspaceDown();
            return true;
        }
        if (action == MotionEvent.ACTION_POINTER_DOWN || action == MotionEvent.ACTION_POINTER_UP) return true;
        int index = activePointerId < 0 ? -1 : e.findPointerIndex(activePointerId);
        if (index < 0) return true;
        if (action == MotionEvent.ACTION_MOVE) {
            if (downKey != null) {
                float x = e.getX(index), y = e.getY(index);
                boolean movedTooFar = Math.abs(x - downX) > MOVE_CANCEL_PX || Math.abs(y - downY) > MOVE_CANCEL_PX;
                if (movedTooFar && !containsHardened(downKey, x, y)) {
                    if (downKey.type == BilaKeyKey.Type.BACKSPACE) listener.onBackspaceUp();
                    downKey = null;
                }
            }
            return true;
        }
        if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            if (downKey != null && downKey.type == BilaKeyKey.Type.BACKSPACE) {
                listener.onBackspaceUp();
            } else if (downKey != null && containsHardened(downKey, e.getX(index), e.getY(index))) {
                long now = System.currentTimeMillis();
                if (!(downKey.label.equals(lastLabel) && now - lastUpMs < MIN_DUPLICATE_MS)) {
                    listener.onKey(downKey);
                    lastUpMs = now;
                    lastLabel = downKey.label;
                }
            }
            activePointerId = -1; downKey = null;
            return true;
        }
        return true;
    }

    private boolean isLikelySystemEdgeGesture(float x, MotionEvent e) {
        // Avoid stealing near-edge back gestures on Samsung/One UI. Very small guard only; keyboard still works near edges.
        return x >= 0 && x < EDGE_GESTURE_GUARD_PX && e.getPointerCount() == 1;
    }

    private boolean containsHardened(BilaKeyKey key, float x, float y) {
        if (key == null) return false;
        if (key.type == BilaKeyKey.Type.SPACE || key.type == BilaKeyKey.Type.BACKSPACE || key.type == BilaKeyKey.Type.SHIFT) {
            return key.contains(x, y);
        }
        tempRect.set(key.bounds);
        tempRect.inset(Math.min(HITBOX_SHRINK_PX, tempRect.width() / 8f), Math.min(HITBOX_SHRINK_PX, tempRect.height() / 8f));
        return tempRect.contains(x, y);
    }

    private BilaKeyKey find(List<BilaKeyKey> keys, float x, float y) {
        for (BilaKeyKey k : keys) if (containsHardened(k, x, y)) return k;
        return null;
    }
}
