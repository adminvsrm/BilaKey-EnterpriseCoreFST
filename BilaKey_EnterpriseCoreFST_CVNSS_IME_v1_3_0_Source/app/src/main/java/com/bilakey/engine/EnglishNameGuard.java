package com.bilakey.engine;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Conservative guard for English words, brand names and proper nouns.
 * It protects common mixed Vietnamese/English typing without blocking clear CVNSS tokens
 * such as Chaol, Duocx, chuw or wias.
 */
public final class EnglishNameGuard {
    private static final Set<String> KNOWN = new HashSet<>(Arrays.asList(
            "android", "samsung", "google", "gmail", "chrome", "zalo", "facebook",
            "messenger", "youtube", "tiktok", "iphone", "apple", "pixel", "oppo",
            "xiaomi", "long", "bilakey", "cvnss"
    ));
    private static final Pattern VOWEL_PATTERN = Pattern.compile(".*[aeiouy].*");

    private EnglishNameGuard() {}

    public static boolean shouldProtect(String raw) {
        if (raw == null || raw.isEmpty()) return true;
        String lower = raw.toLowerCase(Locale.ROOT);
        if (KNOWN.contains(lower)) return true;
        if (hasInternalUppercase(raw)) return true;
        if (startsUppercase(raw) && !hasStrongCvnssSignal(lower)) return true;
        return false;
    }

    private static boolean startsUppercase(String s) {
        return !s.isEmpty() && Character.isUpperCase(s.charAt(0));
    }

    private static boolean hasInternalUppercase(String s) {
        for (int i = 1; i < s.length(); i++) {
            if (Character.isUpperCase(s.charAt(i))) return true;
        }
        return false;
    }

    private static boolean hasStrongCvnssSignal(String s) {
        if (s.length() < 3) return false;
        if (s.equals("chuw") || s.equals("wias")) return true;
        if (s.endsWith("cx") || s.endsWith("cj") || s.endsWith("cr")) return true;
        char last = s.charAt(s.length() - 1);
        String toneOrRime = "lzsjrbdqgfxkvwhyop";
        if (toneOrRime.indexOf(last) >= 0 && VOWEL_PATTERN.matcher(s).matches()) return true;
        return s.startsWith("w") || s.startsWith("q") || s.startsWith("j") || s.startsWith("z");
    }
}
