package com.bilakey.suggest;

import android.content.Context;
import com.bilakey.util.Logger;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Strict CVNSS4.0 dictionary loader.
 *
 * v1.2.4 policy:
 * - Runtime VI mode loads only cvnss4_unified_primary.tsv and candidates generated from
 *   the CVNSS4.0 Rule Spec + synchronized evkmacro canonical pairs.
 * - Non-canonical EVKey/macro aliases are kept in evkmacro_compat_aliases.tsv but are not
 *   loaded here by default. This prevents legacy shortcuts from silently becoming official
 *   CVNSS4.0 rules.
 */
public final class StaticDictionary {
    private final Map<String, String> exact = new LinkedHashMap<>(120000);
    private final Map<String, List<Candidate>> prefixBuckets = new HashMap<>(8192);
    private volatile boolean loaded;

    public synchronized void load(Context context) {
        if (loaded) return;
        loadPrimaryTsv(context, "cvnss4_unified_primary.tsv");
        loadCandidatesTsv(context, "cvnss4_unified_candidates.tsv");
        if (prefixBuckets.isEmpty()) rebuildBucketsFromPrimary();
        loaded = true;
    }

    private void loadPrimaryTsv(Context context, String asset) {
        try (InputStream is = context.getAssets().open(asset);
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\t", -1);
                if (parts.length < 2) continue;
                String k = parts[0].trim();
                String v = parts[1].trim();
                if (!k.isEmpty() && !v.isEmpty()) exact.putIfAbsent(k, v);
            }
        } catch (Exception e) {
            Logger.e("StaticDictionary", "Cannot load unified primary TSV", e);
        }
    }

    private void loadCandidatesTsv(Context context, String asset) {
        try (InputStream is = context.getAssets().open(asset);
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\t", -1);
                if (parts.length < 2) continue;
                String raw = parts[0].trim();
                String text = parts[1].trim();
                String source = parts.length > 2 && !parts[2].trim().isEmpty() ? parts[2].trim() : "DICTIONARY";
                float score = parseScore(parts.length > 4 ? parts[4] : "0");
                if (raw.isEmpty() || text.isEmpty()) continue;
                String bucket = bucketKey(raw.toLowerCase(Locale.ROOT));
                prefixBuckets.computeIfAbsent(bucket, ignored -> new ArrayList<>(16))
                        .add(new Candidate(raw, text, score, source));
            }
        } catch (Exception e) {
            Logger.w("StaticDictionary", "Unified candidate TSV not loaded; prefix suggestions will be rebuilt from primary");
        }
    }

    private static float parseScore(String value) {
        try { return Float.parseFloat(value); }
        catch (Exception ignored) { return 0.0f; }
    }

    private void rebuildBucketsFromPrimary() {
        prefixBuckets.clear();
        int count = 0;
        for (Map.Entry<String, String> e : exact.entrySet()) {
            if (count++ > 200000) break;
            String key = e.getKey().toLowerCase(Locale.ROOT);
            String bucket = bucketKey(key);
            prefixBuckets.computeIfAbsent(bucket, ignored -> new ArrayList<>(16))
                    .add(new Candidate(e.getKey(), e.getValue(), 0.6f, "DICTIONARY_PREFIX"));
        }
    }

    private static String bucketKey(String raw) {
        if (raw == null || raw.length() <= 2) return raw == null ? "" : raw;
        return raw.substring(0, Math.min(3, raw.length()));
    }

    public String lookup(String raw) {
        if (raw == null) return null;
        String direct = exact.get(raw);
        if (direct != null) return direct;
        return exact.get(raw.toLowerCase(Locale.ROOT));
    }

    public List<Candidate> suggest(String raw, int limit) {
        ArrayList<Candidate> out = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return out;
        String lower = raw.toLowerCase(Locale.ROOT);
        List<Candidate> bucket = prefixBuckets.get(bucketKey(lower));
        if (bucket == null) return out;
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        for (Candidate c : bucket) {
            if (c.raw.toLowerCase(Locale.ROOT).startsWith(lower) && seen.add(c.text)) {
                out.add(c);
            }
            if (out.size() >= limit) break;
        }
        return out;
    }
}
