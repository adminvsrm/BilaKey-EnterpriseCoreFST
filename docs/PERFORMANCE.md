# Performance

## Target Metrics

| Metric | Target | Status |
|--------|--------|--------|
| Touch → visual feedback | ≤ 8ms | Estimated: achievable (Canvas direct draw) |
| Touch → commit | ≤ 16ms | Estimated: achievable (sync pipeline) |
| Suggestion latency | ≤ 20ms | Estimated: achievable (FST trie lookup) |
| Full keyboard draw | ≤ 4ms | Not yet measured |
| Dictionary lookup | ≤ 1ms | Estimated: achievable (HashMap) |
| APK size | ≤ 10MB | Current: ~2MB (well under target) |
| Memory footprint | ≤ 25MB | Estimated: ~15MB |
| Cold start to usable | ≤ 150ms | Not yet measured |

## Optimizations Implemented

### Zero-Allocation Hot Paths

- `BilaKeyCanvasRenderer`: Reuses single `Paint.FontMetrics` field (no allocation per key per frame)
- `BilaKeyTouchProcessor`: Reuses single `RectF tempRect` field (no allocation per touch event)
- `MemoryManager`: Object pool for RectF instances
- `EnglishNameGuard`: Pre-compiled Pattern (no regex compile per keystroke)

### Dictionary Loading

- `StaticDictionary`: Loaded once at IME startup on background thread via `JobScheduler`
- `CvnssFstRuntime`: Loaded once, trie structure stays in memory
- `CvnssRuleTable`: HashMap lookup (O(1) average)
- No asset parsing per keystroke

### Touch Processing

- Single active pointer tracking (reject multi-touch noise)
- 45ms duplicate suppression
- 22px move cancellation threshold
- 4px edge gesture guard (Samsung gesture nav)
- Hitbox shrink 2.5px for fat-finger prevention

### Rendering

- Canvas-based custom View (no XML inflation per key)
- Layout computation in `onMeasure` only (cached until size change)
- Theme colors cached in ThemeModel fields

## Profiling Plan

When Android SDK and real device are available:

1. **Systrace**: Capture 5-second typing session, verify no frame drops
2. **Android Profiler**: Monitor memory allocation during fast typing
3. **Method tracing**: Profile `commitCurrentToken` end-to-end latency
4. **Layout Inspector**: Verify no unnecessary redraws

## Known Risks

- Full keyboard `invalidate()` on every key press (vs partial invalidate of single key)
- `DeviceProfile.from(context)` called in `build()` — could cache
- `CandidateRanker` creates `ArrayList` copy per suggestion update
- Dictionary HashMap with 120K+ entries uses significant heap

## Future Optimizations (Roadmap)

- Hardware-accelerated layer for static keyboard background
- Partial invalidate for single pressed key
- Binary FST format (mmap, no parsing)
- LRU candidate cache for frequent tokens
- Bitmap cache for key rendering
