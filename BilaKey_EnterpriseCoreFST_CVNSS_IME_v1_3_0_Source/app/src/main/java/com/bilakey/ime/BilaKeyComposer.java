package com.bilakey.ime;

/**
 * Holds raw CVNSS composing state only. It never converts text and never touches
 * InputConnection. This keeps raw input, Unicode candidates and committed text
 * strictly separated.
 */
public final class BilaKeyComposer {
    public enum TokenType { NONE, CVNSS_RAW, EN_RAW, PROTECTED }

    private final StringBuilder rawBuffer = new StringBuilder(48);
    private int cursorInRaw;
    private TokenType tokenType = TokenType.NONE;
    private long tokenStartedAtMs;

    public void reset() {
        rawBuffer.setLength(0);
        cursorInRaw = 0;
        tokenType = TokenType.NONE;
        tokenStartedAtMs = 0L;
    }

    public boolean isComposing() { return rawBuffer.length() > 0; }
    public int length() { return rawBuffer.length(); }
    public String raw() { return rawBuffer.toString(); }
    public int cursorInRaw() { return cursorInRaw; }
    public TokenType tokenType() { return tokenType; }

    public void startIfNeeded(TokenType type) {
        if (tokenType == TokenType.NONE) {
            tokenType = type;
            tokenStartedAtMs = System.currentTimeMillis();
        }
    }

    public void append(char c, TokenType type) {
        startIfNeeded(type);
        rawBuffer.insert(cursorInRaw, c);
        cursorInRaw++;
    }

    public boolean deleteBeforeCursor() {
        if (cursorInRaw <= 0 || rawBuffer.length() == 0) return false;
        rawBuffer.deleteCharAt(cursorInRaw - 1);
        cursorInRaw--;
        if (rawBuffer.length() == 0) reset();
        return true;
    }

    public void setRawForReopen(String raw) {
        rawBuffer.setLength(0);
        if (raw != null) rawBuffer.append(raw);
        cursorInRaw = rawBuffer.length();
        tokenType = rawBuffer.length() == 0 ? TokenType.NONE : TokenType.CVNSS_RAW;
        tokenStartedAtMs = System.currentTimeMillis();
    }

    public long ageMs() {
        return tokenStartedAtMs == 0L ? 0L : System.currentTimeMillis() - tokenStartedAtMs;
    }
}
