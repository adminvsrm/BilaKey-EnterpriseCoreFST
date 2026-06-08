package com.bilakey.ime;

import com.bilakey.util.UnicodeUtils;

/**
 * Stores the last CVNSS raw token and its committed Unicode result so Backspace
 * can reopen raw CVNSS for correction after Space. Session-only, no protected fields.
 */
public final class LastCommitLedger {
    public enum Status { EMPTY, COMMITTED, DELIMITER_DELETED }

    private String raw = "";
    private String unicodeNfc = "";
    private String delimiter = "";
    private int unicodeUtf16Length;
    private int delimiterUtf16Length;
    private boolean canReopen;
    private Status status = Status.EMPTY;
    private long timestampMs;

    public void save(String raw, String unicode, String delimiter, boolean canReopen) {
        this.raw = raw == null ? "" : raw;
        this.unicodeNfc = UnicodeUtils.nfc(unicode);
        this.delimiter = delimiter == null ? "" : delimiter;
        this.unicodeUtf16Length = this.unicodeNfc.length();
        this.delimiterUtf16Length = this.delimiter.length();
        this.canReopen = canReopen && !this.raw.isEmpty() && !this.unicodeNfc.isEmpty();
        this.status = this.canReopen ? Status.COMMITTED : Status.EMPTY;
        this.timestampMs = System.currentTimeMillis();
    }

    public void invalidate() {
        raw = ""; unicodeNfc = ""; delimiter = ""; unicodeUtf16Length = 0; delimiterUtf16Length = 0; canReopen = false;
        status = Status.EMPTY; timestampMs = 0L;
    }

    public boolean valid() { return status != Status.EMPTY && canReopen; }
    public String raw() { return raw; }
    public String unicode() { return unicodeNfc; }
    public String delimiter() { return delimiter; }
    public int unicodeUtf16Length() { return unicodeUtf16Length; }
    public int delimiterUtf16Length() { return delimiterUtf16Length; }
    public Status status() { return status; }
    public long ageMs() { return timestampMs == 0L ? Long.MAX_VALUE : System.currentTimeMillis() - timestampMs; }
    public boolean hasDelimiter() { return delimiter != null && !delimiter.isEmpty(); }
    public boolean isCommitted() { return status == Status.COMMITTED; }
    public boolean isDelimiterDeleted() { return status == Status.DELIMITER_DELETED; }
    public void markDelimiterDeleted() { if (valid()) status = Status.DELIMITER_DELETED; }
}
