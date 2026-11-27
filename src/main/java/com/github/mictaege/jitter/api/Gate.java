package com.github.mictaege.jitter.api;

import java.util.List;
import java.util.function.Supplier;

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

    /**
     * Value-returning gate: returns {@code block.get()} only in the listed flavours; in every
     * other flavour the {@code block} branch is stripped and the {@code orElse} branch supplies
     * the value instead, so the caller always gets a well-typed result via a plain assignment
     * (e.g. {@code var policy = Gate.getOnlyIf(List.of("ESA"), EsaPolicy::new, OtherPolicy::new)}).
     *
     * <p>In the unstripped (150%) model this method returns {@code block.get()} and never
     * invokes {@code orElse}. When jitter strips a flavour, exactly one branch survives: the
     * {@code block} branch (with its compiled lambda/constructor-reference body) when the
     * flavour is listed, otherwise the {@code orElse} branch — the discarded branch is removed
     * from the bytecode entirely, as if it had never been written.
     *
     * <p>Deliberately a distinct name (not an {@code onlyIf} overload): an overload would
     * silently rebind existing expression-lambda {@code onlyIf} call sites to the
     * {@code Supplier} descriptor, and in Kotlin a trailing lambda would bind to the
     * {@code Runnable} overload. In Kotlin, wrap the non-trailing {@code block} argument in an
     * explicit SAM constructor and use a trailing lambda for {@code orElse}:
     * {@code Gate.getOnlyIf(listOf("ESA"), Supplier { "EU" }) { "NONE-EU" }}.
     *
     * <p>The generic {@code T} is inferred from both branches, so a common supertype works with
     * {@code var}: {@code var policy = getOnlyIf(list, EsaPolicy::new, OtherPolicy::new)}
     * infers {@code Policy}. Note {@code T} guarantees a type, not non-null — a non-null result
     * in every flavour requires a non-null {@code orElse}.
     */
    public static <T> T getOnlyIf(List<String> flavours, Supplier<T> block, Supplier<T> orElse) {
        return block.get();
    }

}
