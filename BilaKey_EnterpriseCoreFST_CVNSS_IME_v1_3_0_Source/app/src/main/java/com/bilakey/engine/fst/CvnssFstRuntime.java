package com.bilakey.engine.fst;

import android.content.Context;
import com.bilakey.util.Logger;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Runtime Layer for CVNSS4.0 FST.
 * This is a deterministic prefix transducer over CVNSS raw strings. It is intentionally
 * standalone from Android InputConnection and can be replaced by a compact binary FST later.
 */
public final class CvnssFstRuntime {
    private static final int MAX_PREFIX_RESULTS = 32;
    private FstNode root;
    private volatile boolean loaded;

    public synchronized void load(Context context, String assetName) {
        if (loaded) return;
        CvnssFstCompiler compiler = new CvnssFstCompiler();
        int count = 0;
        try (InputStream is = context.getAssets().open(assetName);
             BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("#")) continue;
                String[] p = line.split("	", -1);
                if (p.length < 2) continue;
                compiler.add(p[0].trim(), p[1].trim(), 1.0f, "FST_STRICT");
                count++;
            }
        } catch (Exception e) {
            Logger.w("CvnssFstRuntime", "FST asset not loaded: " + assetName + "; fallback dictionary remains active");
        }
        root = compiler.root();
        loaded = true;
        Logger.d("CvnssFstRuntime", "loaded pairs=" + count);
    }

    public FstCandidate lookup(String raw) {
        if (!loaded || root == null || raw == null || raw.isEmpty()) return null;
        FstNode n = traverse(raw);
        if (n != null && n.terminal()) return new FstCandidate(raw, n.output, n.weight, n.source);
        String lower = raw.toLowerCase(Locale.ROOT);
        if (!lower.equals(raw)) {
            n = traverse(lower);
            if (n != null && n.terminal()) return new FstCandidate(raw, n.output, n.weight, n.source);
        }
        return null;
    }

    public List<FstCandidate> prefix(String raw, int limit) {
        if (!loaded || root == null || raw == null || raw.isEmpty()) return Collections.emptyList();
        FstNode n = traverse(raw.toLowerCase(Locale.ROOT));
        if (n == null) n = traverse(raw);
        if (n == null) return Collections.emptyList();
        ArrayList<FstCandidate> out = new ArrayList<>();
        collect(raw, n, out, Math.min(limit, MAX_PREFIX_RESULTS));
        Collections.sort(out, new Comparator<FstCandidate>() {
            @Override public int compare(FstCandidate a, FstCandidate b) { return Float.compare(b.weight, a.weight); }
        });
        return out.size() > limit ? out.subList(0, limit) : out;
    }

    private FstNode traverse(String raw) {
        FstNode n = root;
        for (int i = 0; i < raw.length() && n != null; i++) n = n.next(raw.charAt(i));
        return n;
    }

    private void collect(String prefix, FstNode node, List<FstCandidate> out, int limit) {
        if (node == null || out.size() >= limit) return;
        if (node.terminal()) out.add(new FstCandidate(prefix, node.output, node.weight, node.source));
        for (java.util.Map.Entry<Character, FstNode> e : node.arcs.entrySet()) {
            collect(prefix + e.getKey(), e.getValue(), out, limit);
            if (out.size() >= limit) break;
        }
    }
}
