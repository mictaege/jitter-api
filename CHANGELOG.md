# Changelog

## 2026.9

- No changes since 2026.8 (version bump for family release)

## 2026.8

- No changes since 2026.7 (version bump for family release)

## 2026.7

- No changes since 2026.6 (version bump for family release)

## 2026.6

- Fix cross-family dependency versions: reference shared version via project.version instead of hardcoded literals (2026.5 POMs pointed at 2026.4)

# Changelog

## 2026.5

- Add `Gate.onlyIf` block-level flavour gate
- Add `Gate.getOnlyIf` value-returning flavour gate
- Declare `Gate` as Kotlin object with `@JvmStatic` (binary-compatible; enables named-parameter call sites in Kotlin)
