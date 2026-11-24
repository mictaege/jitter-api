package com.github.mictaege.jitter.api;

import java.util.List;

/**
 * Block-level flavour gate. Marks a block of statements inside a method or lambda body as
 * belonging to specific flavours.
 *
 * <p>In the unstripped (150%) model the block executes normally. When jitter strips a flavour
 * that is not listed in {@code flavours}, the whole gated call — including the compiled lambda
 * body — is removed from the bytecode, as if the statement had never been written.
 *
 * <p>Works for Java and Kotlin lambdas alike: both compile to a synthetic body method plus a
 * call site, which is what the stripping removes.
 */
public final class Gate {

    private Gate() {
    }

    /**
     * Runs {@code block} only in the listed flavours; removed entirely in all other flavours.
     */
    public static void onlyIf(List<String> flavours, Runnable block) {
        block.run();
    }

}
