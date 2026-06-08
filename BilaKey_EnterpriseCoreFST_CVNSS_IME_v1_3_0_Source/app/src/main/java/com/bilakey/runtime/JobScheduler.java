package com.bilakey.runtime;

import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

/** Background scheduler for dictionary/suggestion jobs. Keeps UI thread non-blocking. */
public final class JobScheduler {
    private final Handler main = new Handler(Looper.getMainLooper());
    private final HandlerThread workerThread = new HandlerThread("BilaKeyWorker");
    private Handler worker;
    public synchronized void start() { if (worker == null) { workerThread.start(); worker = new Handler(workerThread.getLooper()); } }
    public void postWorker(Runnable r) { start(); if (r != null) worker.post(r); }
    public void postMain(Runnable r) { if (r != null) main.post(r); }
    public synchronized void shutdown() { if (worker != null) { workerThread.quitSafely(); worker = null; } }
}
