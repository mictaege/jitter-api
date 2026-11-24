# Spec Delta

## ADDED Requirements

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
