# Roadmap

## Current: v1.4.0 Open Core

**Status:** Internal QA / Open-source preparation

**Delivered:**
- Professional open-source structure
- Bilingual documentation
- CI workflow
- Architecture documentation
- Privacy documentation
- Candidate ranking with FST priority
- Autocorrect policy foundation
- Intelligence layer interfaces
- Keyboard UX foundations (popup, long-press, symbols)

## Phase A — Intelligence Foundation (Target: v1.5.0)

| Feature | Status | Priority |
|---------|--------|----------|
| AutocorrectPolicy (threshold-based) | Scaffolded | P0 |
| Bigram language model (5MB binary) | Interface only | P0 |
| UserDictionary with frequency learning | Interface scaffolded | P1 |
| Fuzzy correction (1-edit distance) | Interface scaffolded | P1 |
| NextWordPredictor | Interface only | P1 |
| Context-aware candidate scoring | Placeholder | P1 |

**Target outcome:** `chaol Space` automatically commits "chào" without user selecting candidate. After "xin chào", strip suggests "bạn / anh / chị".

## Phase B — UX Polish (Target: v1.6.0)

| Feature | Status | Priority |
|---------|--------|----------|
| Popup key preview | Scaffolded | P0 |
| Long-press Vietnamese characters | Scaffolded | P0 |
| Symbols panel (2 pages) | Scaffolded | P0 |
| Emoji picker (grid + recent) | Scaffolded | P1 |
| Key press animation | Not started | P1 |
| Haptic feedback settings | Not started | P1 |
| Undo autocorrect button | Not started | P2 |

**Target outcome:** The keyboard feels professional within the first 5 seconds of use.

## Phase C — Advanced Vietnamese Differentiation (Target: v1.7.0)

| Feature | Status | Priority |
|---------|--------|----------|
| Micro-swipe tone input | Not started | P1 |
| Clipboard manager | Not started | P2 |
| One-handed mode | Not started | P2 |
| Hardware partial rendering | Not started | P2 |
| Vietnamese emoji search | Not started | P3 |

**Target outcome:** BilaKey has features that general-purpose keyboards do not offer for Vietnamese.

## Phase D — Production Polish (Target: v2.0.0)

| Feature | Status | Priority |
|---------|--------|----------|
| Full TalkBack accessibility | Not started | P0 |
| Theme engine (8+ themes) | Not started | P1 |
| Material You dynamic colors | Not started | P2 |
| Performance profiling (Systrace) | Not started | P1 |
| 12-tester closed test (14 days) | Not started | P0 |
| Play Console preparation | Not started | P1 |

**Target outcome:** Ready for wider public release.

## Non-Goals

These will NOT be implemented:

- Cloud sync of typing data
- Server-side language model
- Advertising or monetization in core
- Support for non-Vietnamese languages (beyond basic EN mode)
- Voice input
- Handwriting recognition
- Camera/OCR input
