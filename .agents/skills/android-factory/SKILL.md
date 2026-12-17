---
name: android-factory
description: >-
  Orchestrates the end-to-end automated Android feature factory pipeline:
  Product requirements & architecture -> Figma Material 3 design via Figma MCP ->
  Android XML + Kotlin/Java implementation -> Automated unit tests ->
  Device/Emulator deployment & visual QA verification. Use this skill whenever
  the user asks to build a new Android screen or feature automatically from idea
  to verified app using the AndroidAIFactory workflow.
---

# Android AI Factory — End-to-End Orchestrator

Use this workflow to turn a single feature request into a designed, coded, unit-tested, and visually verified Android screen with minimal manual back-and-forth.

## Pipeline Overview

```text
[1. product-agent] -> docs/requirements.md, docs/architecture.md, docs/database.md
        |
[2. figma-agent]   -> Figma design + docs/design-spec.md  (uses figma-design skill)
        |
[3. android-agent] -> app/src/main/** XML + Kotlin/Java + :app:assembleDebug
        |
[4. test-agent]    -> docs/test-plan.md + app/src/test/** + :app:testDebugUnitTest
        |
[5. qa-agent]      -> Deploy + Screenshot + Logcat + docs/qa-report.md (uses android-qa skill)
        |
   (If QA FAIL -> loop back to Stage 3 once or twice, re-test, re-verify)
```

## Pre-Flight Checks

Before starting Stage 1, read the workspace rules:
- `.agents/rules/project-rules.md`
- `.agents/rules/java-rules.md`
- `.agents/rules/ui-rules.md`
- `.agents/rules/testing-rules.md`
- `.agents/rules/git-rules.md`

Check the user request for:
- **Feature/Screen name** (used for Figma file/frame name and layout filename, e.g., `register` -> `activity_register.xml`).
- **Target language & UI stack** (default: Kotlin + XML ViewBinding unless the user specifies Java or Compose).
- **Existing Figma `fileKey`** (if omitted, Stage 2 creates a new file via `create_new_file`).

## Execution Steps

### Stage 1: Product & Architecture (`product-agent`)
Follow `.agents/agents/product-agent.md`:
1. Inspect existing `app/` structure so the new feature integrates cleanly.
2. Write/update:
   - `docs/requirements.md`
   - `docs/architecture.md`
   - `docs/database.md`
3. **Gate 1:** Confirm all fields, validation rules, error states, and acceptance criteria are explicitly documented.

### Stage 2: Figma Design (`figma-agent`)
Load and follow `.agents/skills/figma-design/SKILL.md` and `.agents/agents/figma-agent.md`:
1. Create or open the target Figma file (`whoami` -> `create_new_file` -> `create_session`).
2. Build the Android screen (`412 × 915`, Material 3) with `use_figma`.
3. Capture and visually inspect via `get_screenshot`. Fix any layout/proportion bugs (max 2 iterations).
4. Record file URL, `fileKey`, `nodeId`, colors, typography, spacing, and icons in `docs/design-spec.md`.
5. **Gate 2:** Figma screenshot verified clean and `docs/design-spec.md` complete.

### Stage 3: Android Implementation (`android-agent`)
Follow `.agents/agents/android-agent.md` and `.agents/rules/*`:
1. Ensure required dependencies (`appcompat`, `material`, `constraintlayout`, `viewBinding = true`) are configured in `gradle/libs.versions.toml` and `app/build.gradle.kts`; run `studio_gradle_sync` if build files changed.
2. Create XML resources (`colors.xml`, `strings.xml`, `themes.xml`, selectors, vector drawables, layout XML).
3. Implement pure validation/domain logic and Activity/Fragment UI wiring with Edge-to-Edge (`WindowInsetsCompat`) support.
4. Run `studio_analyze_file` on modified files and compile via `studio_gradle_build(":app:assembleDebug")`.
5. **Gate 3:** `:app:assembleDebug` succeeds with 0 compilation errors.

### Stage 4: Automated Testing (`test-agent`)
Follow `.agents/agents/test-agent.md` and `.agents/rules/testing-rules.md`:
1. Write `docs/test-plan.md` mapping acceptance criteria to automated test cases.
2. Create JUnit tests in `app/src/test/` covering valid inputs, empty inputs, invalid formats, and boundary conditions.
3. Run `studio_gradle_build(":app:testDebugUnitTest")`.
4. Save a brief test summary in `reports/`.
5. **Gate 4:** 100% unit tests pass (`0 failed, 0 skipped`).

### Stage 5: Device QA & Visual Verification (`qa-agent`)
Load and follow `.agents/skills/android-qa/SKILL.md` and `.agents/agents/qa-agent.md`:
1. Deploy app with `studio_deploy`.
2. Inspect `studio_read_logcat` for zero crashes/exceptions.
3. Capture live screen via `studio_take_screenshot` and visually compare against Figma screenshot / `docs/design-spec.md`.
4. Check clipping, alignment, edge-to-edge padding, and 3-button / gesture navigation bar clearance.
5. Write `docs/qa-report.md` with **PASS** or **FAIL**.

### Fix Loop (On QA or Build Failure)
- If Stage 5 finds visual or functional defects (**FAIL**):
  1. List exact defects in `docs/qa-report.md`.
  2. Return to Stage 3 to fix XML/Kotlin code.
  3. Re-run `:app:testDebugUnitTest`, re-deploy, and re-verify screenshot (maximum **2 fix loops**).
  4. Update `docs/qa-report.md` to **PASS** once verified.

## Final Handoff Format
Report concisely to the user with:
- Figma link (`file_url` + `nodeId`)
- Links to modified/created code and doc files
- Build & Unit Test summary
- QA Verdict (`PASS` / `FAIL`) on target device
- Mandatory Git Push Confirmation (per `.agents/rules/git-rules.md`): end by asking **"Bạn có muốn push code không? (Yes / No)"** and only commit & push if the user answers **Yes**.
