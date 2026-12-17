---
description: Automated testing standards for Unit Tests, Instrumented Tests, and QA verification gates.
---

# Testing Rules

## 1. Test Structure & Scope
- Every pure domain/validator/mapper class in `app/src/main/java/` must have a matching `*Test` class in `app/src/test/java/` under the same package.
- Structure every test following **Arrange – Act – Assert (AAA)** with descriptive backtick method names (Kotlin) or `method_condition_expectedResult` (Java).

## 2. Mandatory Coverage Matrix
For any form or business flow, cover at minimum:
1. **Happy Path:** Standard valid inputs pass cleanly.
2. **Variant Valid Inputs:** Alternate accepted formats (e.g., `+84` vs `0` Vietnamese phone numbers, whitespace trimming).
3. **Empty / Blank Inputs:** Required fields fail with specific `EMPTY` error codes.
4. **Invalid Formats & Boundaries:** Short strings (`length = min - 1`), malformed emails, invalid phone numbers, password mismatch, unchecked mandatory consent.

## 3. Determinism & Independence
- Local JVM unit tests (`app/src/test/`) must **not** depend on Android framework classes (`android.util.Patterns`, `Context`, `Handler`) unless explicitly using Robolectric.
- Tests must be deterministic, fast (< 5 seconds total), and independent of execution order or network state.

## 4. Execution & Reporting Gate
- Always run `:app:testDebugUnitTest` via `studio_gradle_build` after any logic or test change.
- **No silent skips:** Do not use `@Ignore` or weaken assertions to make a failing test pass.
- Record the test plan and execution summary in `docs/test-plan.md` and `reports/`.
