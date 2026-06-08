package com.bilakey.engine;

import android.content.Context;
import com.bilakey.util.Logger;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * Rule-derived fallback table.
 *
 * v1.2.4 removes legacy non-canonical QA overrides because the official
 * CVNSS4.0 converter maps:
 *   được -> dush
 *   đước -> dusx
 * Non-canonical aliases belong to evkmacro_compat_aliases.tsv and must not be
 * silently loaded in strict VI mode.
 */
public final class CvnssRuleTable {
    private final Map<String, String> fallbackMap = new HashMap<>(120000);

    public void load(Context context) {
        loadTsv(context, "cvnss4_unified_primary.tsv");
        loadTsv(context, "bilakey_formula_code_to_cqn.tsv");
        fallbackMap.put("chaol", "chào");
        fallbackMap.put("banr", "bạn");
        fallbackMap.put("dusx", "đước");
        fallbackMap.put("dush", "được");
        fallbackMap.put("chuw", "chữ");
        fallbackMap.put("wias", "nghĩa");
    }

    private void loadTsv(Context context, String asset) {
        try (InputStream is = context.getAssets().open(asset);
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] parts = line.split("\t", -1);
                if (parts.length < 2) continue;
                String k = parts[0].trim();
                String v = parts[1].trim();
                if (!k.isEmpty() && !v.isEmpty()) fallbackMap.putIfAbsent(k, v);
            }
        } catch (Exception e) {
            Logger.w("CvnssRuleTable", "formula/unified table not loaded: " + asset);
        }
    }

    public String lookup(String raw) {
        if (raw == null) return null;
        String exact = fallbackMap.get(raw);
        if (exact != null) return exact;
        return fallbackMap.get(raw.toLowerCase(java.util.Locale.ROOT));
    }
}
