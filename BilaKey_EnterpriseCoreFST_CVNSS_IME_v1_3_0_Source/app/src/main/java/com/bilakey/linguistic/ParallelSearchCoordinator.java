package com.bilakey.linguistic;

/** Coordinates graph-search and context-search branches. This layer is intentionally lightweight in v1.3.0. */
public final class ParallelSearchCoordinator {
    private final RecoveryEngine recoveryEngine = new RecoveryEngine();
    public RecoveryEngine recovery() { return recoveryEngine; }
}
