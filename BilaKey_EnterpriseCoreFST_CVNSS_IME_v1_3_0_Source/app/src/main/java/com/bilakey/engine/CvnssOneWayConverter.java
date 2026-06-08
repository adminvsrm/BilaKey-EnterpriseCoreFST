package com.bilakey.engine;

import android.content.Context;
import com.bilakey.suggest.Candidate;
import com.bilakey.suggest.StaticDictionary;
import com.bilakey.engine.fst.CvnssFstRuntime;
import com.bilakey.engine.fst.FstCandidate;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Collections;

/**
 * One-way engine: CVNSS4.0/CVSS raw token -> Vietnamese Unicode.
 * UI policy: while composing, show raw CVNSS; Unicode only appears in suggestion strip and on commit.
 */
public final class CvnssOneWayConverter {
    private static volatile CvnssOneWayConverter instance;
    private final StaticDictionary dictionary = new StaticDictionary();
    private final CvnssRuleTable ruleTable = new CvnssRuleTable();
    private final CvnssFstRuntime fstRuntime = new CvnssFstRuntime();
    private volatile boolean loaded;

    private CvnssOneWayConverter() {}

    public static CvnssOneWayConverter getInstance() {
        if (instance == null) {
            synchronized (CvnssOneWayConverter.class) {
                if (instance == null) instance = new CvnssOneWayConverter();
            }
        }
        return instance;
    }

    public synchronized void load(Context context) {
        if (loaded) return;
        dictionary.load(context);
        ruleTable.load(context);
        fstRuntime.load(context, "cvnss4_unified_primary.tsv");
        loaded = true;
    }

    public ConversionResult convertResult(String raw) {
        Candidate c = convert(raw);
        if (c == null) c = Candidate.raw(raw);
        boolean protectedToken = c != null && ("PROTECTED_TOKEN".equals(c.source) || "RAW_SAFE".equals(c.source) || "ENGLISH_NAME".equals(c.source));
        return new ConversionResult(raw, c.text, Collections.singletonList(c.text), protectedToken,
                c.text != null && !c.text.equals(raw), c.source, "EnterpriseCoreFST v1.3.0: FST strict lookup + unified dictionary + CVNSS4.0 rule-derived fallback");
    }

    public Candidate convert(String raw) {
        if (raw == null || raw.isEmpty()) return Candidate.raw(raw);
        CvnssStrictPipeline.Decision decision = CvnssStrictPipeline.decide(raw);
        if (decision != CvnssStrictPipeline.Decision.CVNSS_ALLOWED) return Candidate.protectedRaw(raw);
        FstCandidate fst = fstRuntime.lookup(raw);
        if (fst != null) return new Candidate(raw, CapitalizationGuard.apply(raw, fst.output), 1.15f, "FST_STRICT");
        String dict = dictionary.lookup(raw);
        if (dict != null) return new Candidate(raw, CapitalizationGuard.apply(raw, dict), 1.0f, "DICTIONARY");
        String rule = ruleTable.lookup(raw);
        if (rule != null) return new Candidate(raw, CapitalizationGuard.apply(raw, rule), 0.78f, "FORMULA_FALLBACK");
        return Candidate.raw(raw);
    }

    public List<Candidate> suggest(String raw, int limit) {
        ArrayList<Candidate> out = new ArrayList<>();
        if (raw == null || raw.isEmpty() || CvnssStrictPipeline.decide(raw) != CvnssStrictPipeline.Decision.CVNSS_ALLOWED) return out;
        LinkedHashSet<String> seen = new LinkedHashSet<>();
        Candidate best = convert(raw);
        if (best != null && best.text != null && !best.text.equals(raw)) {
            out.add(best); seen.add(best.text);
        }
        for (FstCandidate fc : fstRuntime.prefix(raw, limit + 4)) {
            Candidate c = new Candidate(raw, CapitalizationGuard.apply(raw, fc.output), fc.weight, fc.source);
            if (seen.add(c.text)) out.add(c);
            if (out.size() >= limit) break;
        }
        for (Candidate c : dictionary.suggest(raw, limit + 4)) {
            if (seen.add(c.text)) out.add(c);
            if (out.size() >= limit) break;
        }
        String rule = ruleTable.lookup(raw);
        if (rule != null && seen.add(rule) && out.size() < limit) {
            out.add(new Candidate(raw, CapitalizationGuard.apply(raw, rule), 0.72f, "FORMULA_FALLBACK"));
        }
        return out;
    }
}
