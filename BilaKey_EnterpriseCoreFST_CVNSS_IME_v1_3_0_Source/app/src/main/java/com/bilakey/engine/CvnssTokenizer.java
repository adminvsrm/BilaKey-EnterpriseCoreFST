package com.bilakey.engine;

/** Tokenizer for CVNSS4.0 raw tokens. Dấu câu không thuộc raw token. */
public final class CvnssTokenizer {
    private CvnssTokenizer() {}

    public static boolean isTokenCharacter(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    public static boolean isBoundary(char c) {
        return Character.isWhitespace(c) || ".,:;!?)]}、。！？".indexOf(c) >= 0;
    }

    public static boolean isPunctuation(char c) {
        return ".,:;!?".indexOf(c) >= 0;
    }

    public static boolean isHardBoundary(char c) {
        return Character.isWhitespace(c) || c == '\n' || c == '\r' || c == '\t';
    }
}
