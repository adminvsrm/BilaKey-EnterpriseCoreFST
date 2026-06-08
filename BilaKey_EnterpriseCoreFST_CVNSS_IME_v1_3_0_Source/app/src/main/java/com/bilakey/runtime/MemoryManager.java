package com.bilakey.runtime;

import android.graphics.RectF;
import java.util.ArrayDeque;

/** Tiny object pool for zero-allocation hot paths. */
public final class MemoryManager {
    private final ArrayDeque<RectF> rectPool = new ArrayDeque<>();
    public RectF obtainRect() { RectF r = rectPool.pollFirst(); return r == null ? new RectF() : r; }
    public void recycle(RectF r) { if (r != null && rectPool.size() < 64) { r.setEmpty(); rectPool.offerFirst(r); } }
    public void clear() { rectPool.clear(); }
}
