package com.github.mictaege.jitter.api

import java.util.function.Supplier

/**
 * Block-level flavour gate. Marks a block of statements inside a method or lambda body as
 * belonging to specific flavours.
 *
 * In the unstripped (150%) model the block executes normally. When jitter strips a flavour
 * that is not listed in `flavours`, the whole gated call — including the compiled lambda
 * body — is removed from the bytecode, as if the statement had never been written.
 *
 * Works for Java and Kotlin lambdas alike: both compile to a synthetic body method plus a
 * call site, which is what the stripping removes. Declared as a Kotlin `object` with
 * `@JvmStatic` methods so the compiled class keeps the exact binary signatures of the former
 * Java class; as a Kotlin declaration it also enables named-parameter call sites
 * (`Gate.onlyIf(flavours = listOf("ESA")) { ... }`).
 */
object Gate {

    /**
     * Runs [then] only in the listed flavours; removed entirely in all other flavours.
     */
    @JvmStatic
    fun onlyIf(flavours: List<String>, then: Runnable) {
        then.run()
    }

    /**
     * Value-returning gate: returns [then].get() only in the listed flavours; in every
     * other flavour the [then] branch is stripped and the [orElse] branch supplies
     * the value instead, so the caller always gets a well-typed result via a plain assignment
     * (e.g. `var policy = Gate.getOnlyIf(listOf("ESA"), EsaPolicy::new, OtherPolicy::new)`).
     *
     * In the unstripped (150%) model this method returns [then].get() and never
     * invokes [orElse]. When jitter strips a flavour, exactly one branch survives: the
     * [then] branch (with its compiled lambda/constructor-reference body) when the
     * flavour is listed, otherwise the [orElse] branch — the discarded branch is removed
     * from the bytecode entirely, as if it had never been written.
     *
     * Deliberately a distinct name (not an `onlyIf` overload): an overload would
     * silently rebind existing expression-lambda `onlyIf` call sites to the
     * [Supplier] descriptor, and in Kotlin a trailing lambda would bind to the
     * [Runnable] overload. In Kotlin, either use named parameters
     * (`Gate.getOnlyIf(flavours = listOf("ESA"), then = { "EU" }, orElse = { "NONE-EU" })`)
     * or wrap the non-trailing [then] argument in an explicit SAM constructor and use a
     * trailing lambda for [orElse]:
     * `Gate.getOnlyIf(listOf("ESA"), Supplier { "EU" }) { "NONE-EU" }`.
     *
     * The generic `T` is inferred from both branches, so a common supertype works with
     * `var`: `var policy = getOnlyIf(list, EsaPolicy::new, OtherPolicy::new)`
     * infers `Policy`. Note `T` guarantees a type, not non-null — a non-null result
     * in every flavour requires a non-null [orElse].
     */
    @JvmStatic
    fun <T> getOnlyIf(flavours: List<String>, then: Supplier<T>, orElse: Supplier<T>): T {
        return then.get()
    }

}
