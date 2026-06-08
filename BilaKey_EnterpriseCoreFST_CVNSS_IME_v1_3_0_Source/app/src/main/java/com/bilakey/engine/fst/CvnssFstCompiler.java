package com.bilakey.engine.fst;

/** Rule Definition + Compilation Layer: builds a minimized-ready trie/FST from raw->Unicode pairs. */
public final class CvnssFstCompiler {
    private final FstNode root = new FstNode();
    public void add(String raw, String output, float weight, String source) {
        if (raw == null || raw.isEmpty() || output == null || output.isEmpty()) return;
        FstNode n = root;
        for (int i = 0; i < raw.length(); i++) n = n.ensure(raw.charAt(i));
        if (n.output == null || weight >= n.weight) {
            n.output = output; n.weight = weight; n.source = source == null ? "FST" : source;
        }
    }
    FstNode root() { return root; }
}
