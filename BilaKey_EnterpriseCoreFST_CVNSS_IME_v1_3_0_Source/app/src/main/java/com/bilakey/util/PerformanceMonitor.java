package com.bilakey.util;

public final class PerformanceMonitor {
    private long startNs;
    public void start() { startNs = System.nanoTime(); }
    public long stopMs() { return (System.nanoTime() - startNs) / 1_000_000L; }
}
