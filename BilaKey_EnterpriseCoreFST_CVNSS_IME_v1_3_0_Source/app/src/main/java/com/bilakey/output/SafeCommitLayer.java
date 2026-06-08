package com.bilakey.output;

import com.bilakey.ime.BilaKeyInputConnectionManager;

/** Android Output Control layer: small safe wrapper around commit/delete calls. */
public final class SafeCommitLayer {
    private static final int MAX_COMMIT_CHUNK = 512;
    public void commitText(BilaKeyInputConnectionManager icm, String text) {
        if (icm == null || text == null || text.isEmpty()) return;
        if (text.length() <= MAX_COMMIT_CHUNK) { icm.commit(text); return; }
        for (int i = 0; i < text.length(); i += MAX_COMMIT_CHUNK) icm.commit(text.substring(i, Math.min(text.length(), i + MAX_COMMIT_CHUNK)));
    }
}
