package com.bilakey.runtime;

import java.util.ArrayList;
import java.util.List;

/** Small in-process pub/sub bus. No network, no persistence. */
public final class EventBus {
    public interface Subscriber { void onEvent(BilaKeyEvent event); }
    private final List<Subscriber> subscribers = new ArrayList<>();
    public synchronized void subscribe(Subscriber s) { if (s != null && !subscribers.contains(s)) subscribers.add(s); }
    public synchronized void unsubscribe(Subscriber s) { subscribers.remove(s); }
    public void publish(BilaKeyEvent e) {
        List<Subscriber> copy;
        synchronized (this) { copy = new ArrayList<>(subscribers); }
        for (Subscriber s : copy) s.onEvent(e);
    }
}
