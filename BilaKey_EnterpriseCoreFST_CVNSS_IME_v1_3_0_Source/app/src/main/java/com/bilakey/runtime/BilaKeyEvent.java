package com.bilakey.runtime;

public final class BilaKeyEvent {
    public enum Type { KEY_DOWN, KEY_UP, RAW_CHANGED, CANDIDATES_READY, COMMIT, BACKSPACE, MODE_CHANGED, DIAGNOSTIC }
    public final Type type;
    public final Object payload;
    public final long timestampMs;
    public BilaKeyEvent(Type type, Object payload) {
        this.type = type;
        this.payload = payload;
        this.timestampMs = System.currentTimeMillis();
    }
}
