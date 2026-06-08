# BilaKey CVNSS4.0 Unified Dictionary Schema v1.2.4

Runtime strict dictionary files:

## `cvnss4_unified_primary.tsv`

```text
raw_cvnss<TAB>primary_unicode<TAB>source<TAB>score
```

Only rule-derived CVNSS4.0/CVSS keys are loaded by default in VI mode.

## `cvnss4_unified_candidates.tsv`

```text
raw_cvnss<TAB>candidate_unicode<TAB>source<TAB>freq<TAB>score
```

Used for suggestion ranking. Sources are ordered by trust:

1. `EVKMACRO_CANONICAL`
2. `CVNSS_PRIMARY`
3. `CVNSS_FREQ`
4. `CVNSS_ARRAY`
5. `CVSS_PRIMARY`
6. `CVSS_ARRAY`
7. `ROWS_CVNSS`

## `evkmacro_compat_aliases.tsv`

Contains EVKey/macro compatibility aliases that are **not** canonical CVNSS4.0 according to the official converter. These are not loaded in strict VI mode by default.

Example: `4a -> cha` is a macro alias; canonical CVNSS4.0 for `cha` is `cha`.

## Principle

CVNSS4.0 Rule Spec is the source of truth. Dictionary entries must be consistent with official CVNSS4.0 conversion, then merged with evkmacro only when synchronized with the rule output.
