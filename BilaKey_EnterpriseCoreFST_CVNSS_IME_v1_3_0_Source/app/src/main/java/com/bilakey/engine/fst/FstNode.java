package com.bilakey.engine.fst;

import java.util.LinkedHashMap;
import java.util.Map;

final class FstNode {
    final Map<Character, FstNode> arcs = new LinkedHashMap<>();
    String output;
    float weight;
    String source;
    FstNode next(char c) { return arcs.get(c); }
    FstNode ensure(char c) { FstNode n = arcs.get(c); if (n == null) { n = new FstNode(); arcs.put(c, n); } return n; }
    boolean terminal() { return output != null; }
}
