# Jitter Annotations Specification

## Purpose

The public flavour-markup API of `jitter-api` (`com.github.mictaege.jitter.api`): annotations that
mark code/resources as flavour-specific. All are `@Documented`, `@Retention(RUNTIME)`; flavour
names are Strings matching the flavours configured in the Gradle build (apps should use String
constants, e.g. a `Flavour` class). The semantics are consumed by jitter-plugin's stripping.

## Requirements

### Requirement: `@OnlyIf` marks code present only in listed flavours

`@OnlyIf` SHALL target PACKAGE, TYPE, FIELD, CONSTRUCTOR, METHOD and take `String[] value()` —
the flavour names the annotated element belongs to. The element SHALL be removed from every other
active flavour (and kept in the full 150% model).

#### Scenario: Flavour-gated field
- **WHEN** a field is annotated `@OnlyIf(Flavour.CUSTOMER_A)` and the active flavour is CUSTOMER_B
- **THEN** the field is absent from the CUSTOMER_B flavour model and present in CUSTOMER_A

### Requirement: `@Fork` redirects a method per flavour

`@Fork` SHALL target METHOD, be `@Repeatable(Gateway.class)` (container `Gateway`), and take
`ifActive()` (flavour) and `to()` (the method to call instead in that flavour).

#### Scenario: Forked method
- **WHEN** a method is `@Fork(ifActive = "NASA", to = "nasaImpl")` and the active flavour is NASA
- **THEN** calls dispatch to `nasaImpl`; in other flavours the original body runs

### Requirement: `@Alter` swaps a type per flavour

`@Alter` SHALL target TYPE, be `@Repeatable(Alternatives.class)` (container `Alternatives`), and
take `ifActive()` and `with()` (the alternative class used in that flavour). An `@Alter` class
SHALL NOT declare constant variables (rejected — see jitter-plugin's inlined-constants spec).

#### Scenario: Altered class
- **WHEN** a class is `@Alter(ifActive = "ESA", with = EsaImpl.class)` and the active flavour is ESA
- **THEN** the ESA model uses `EsaImpl` in place of the altered class

### Requirement: `@AlterConstValue` sets a constant's value per flavour

`@AlterConstValue` SHALL target FIELD, be `@Repeatable(AlterConstValues.class)`, and take
`String[] ifActive()` plus `String with()` (the value in those flavours). It SHALL work with
wrapper types and String only (primitives are inlined by javac and cannot be altered
post-compile). Coverage of every visible flavour SHALL be verified by the plugin's audit.

#### Scenario: Flavour-variant constant
- **WHEN** a `String` constant is `@AlterConstValue(ifActive = {"ESA"}, with = "esa-endpoint")`
- **THEN** the ESA flavour model and the dejittered sources carry `"esa-endpoint"`

### Requirement: `@InlinedConstantApproved` marks reviewed constants

`@InlinedConstantApproved` SHALL target FIELD with no attributes: the developer's assertion that
every usage of a flavour-variant constant variable sits in code gated with a subset of the
constant's flavours, so the javac-inlined value is harmless. Without the marker, the audit fails
the build for flavour-variant constants.

#### Scenario: Approved gated constant
- **WHEN** a `final String` constant is `@OnlyIf("NASA")` and `@InlinedConstantApproved`, used only
  in `@OnlyIf("NASA")` code
- **THEN** the constant audit passes

### Requirement: `@Tags` attaches free-form tags

`@Tags` SHALL target PACKAGE, TYPE, FIELD, CONSTRUCTOR, METHOD and take `String[] value()` for
free-form classification tags (used e.g. by critical-terms verification).

#### Scenario: Tagged element
- **WHEN** a method is `@Tags({"critical", "billing"})`
- **THEN** the tags are visible to annotation processing / the plugin's critical-terms checks

### Requirement: `Gate.onlyIf` marks a statement block present only in listed flavours

jitter-api SHALL provide a static block-level gate `Gate.onlyIf(List<String> flavours, Runnable
block)` usable inside any method or lambda body (Java and Kotlin). In the 150% model the block
SHALL execute normally; when a flavour not in the list is stripped, the whole gated call is
removed from the bytecode.

#### Scenario: Gate executes in the 150% model
- **WHEN** code calls `Gate.onlyIf(List.of("ESA"), () -> ...)`
- **THEN** in the unstripped build the block runs exactly once, in place

#### Scenario: Gate compiles in Java and Kotlin
- **WHEN** the gate is used with a Java lambda and with a Kotlin lambda
- **THEN** both compile against jitter-api unchanged

### Requirement: `Gate.getOnlyIf` supplies a value present only in listed flavours

jitter-api SHALL provide a static value-returning gate `Gate.getOnlyIf(List<String> flavours,
Supplier<T> block, Supplier<T> orElse)` usable in any expression position (Java and Kotlin).
In the 150% model it SHALL return `block.get()` and never invoke `orElse`; when a flavour is
stripped, exactly one branch survives — `block` when the flavour is listed, otherwise `orElse` —
and the discarded branch is removed from the bytecode entirely.

#### Scenario: Value gate returns the block's value in the 150% model
- **WHEN** code calls `Gate.getOnlyIf(List.of("ESA"), () -> "EU", () -> "NONE-EU")`
- **THEN** in the unstripped build the block runs exactly once, its value is returned, and the
  orElse supplier is never invoked

#### Scenario: Value gate compiles in Java and Kotlin
- **WHEN** the gate is used with a Java lambda / constructor method reference and with a
  Kotlin lambda (`Gate.getOnlyIf(listOf("ESA"), Supplier { "EU" }) { "NONE-EU" }`)
- **THEN** both compile against jitter-api unchanged, and the common result type is inferred
  from both branches
