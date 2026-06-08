# BilaKey v1.3.0 Enterprise Core FST Architecture

BilaKey v1.3.0 reorganizes the CVNSS4.0 IME around four enterprise layers:

```text
1. IME Runtime
   Event Bus · State Manager · Transaction Manager · Job Scheduler · Memory Manager · Telemetry

2. Linguistic Engine
   Touch Engine · CVNSS Parser · Syllable Validator · Parallel Search
   Graph Search via FST/DAWG-ready index · Recovery Engine · Context Search

3. Decision Engine
   Candidate Fusion · Scoring · Ranking · Business rules

4. Output Control
   Commit Manager · Safe Commit Layer · Android InputConnection
```

## Core invariant

- Raw CVNSS is never lost while composing.
- Unicode is a candidate or committed output.
- Space, punctuation, Enter, or focus change ends a token.
- Backspace after Space can restore the last raw CVNSS token via `LastCommitLedger`.
- Long-press Backspace never restores raw; it deletes normally.
- Protected fields are raw-only and never learn/log/ledger.

## FST design

`engine.fst` provides three layers:

1. Rule Definition Layer: raw→Unicode pairs from CVNSS4.0 strict dictionary.
2. Compilation Layer: `CvnssFstCompiler` builds a transducer trie.
3. Runtime Layer: `CvnssFstRuntime` performs exact and prefix lookup.

The current implementation is a Java runtime FST/trie that can later be replaced by a compact binary minimized FST without changing IME core contracts.
