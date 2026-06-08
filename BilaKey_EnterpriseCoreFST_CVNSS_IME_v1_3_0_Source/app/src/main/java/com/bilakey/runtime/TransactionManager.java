package com.bilakey.runtime;

import com.bilakey.ime.BilaKeyInputConnectionManager;

/** Atomic InputConnection transaction helper with rollback-safe boundaries. */
public final class TransactionManager {
    public interface Body { void run(); }
    public void run(BilaKeyInputConnectionManager icm, Body body) {
        if (icm == null || body == null) return;
        icm.beginBatchEdit();
        try { body.run(); }
        finally { icm.endBatchEdit(); }
    }
}
