---
name: android-qa
description: >-
  Deploys the Android debug app to a connected emulator or device, inspects
  logcat for crashes, captures screenshots and UI hierarchy, tests interactive
  flows, verifies visual parity against docs/design-spec.md, and writes
  docs/qa-report.md. Use after building and unit testing an Android feature.
---

# Android QA & Device Verification Skill

Run this verification workflow to validate that the compiled Android UI matches the Figma design on a real device/emulator and functions without runtime issues.

## Step 1: Deploy to Device / Emulator
1. Call `studio_deploy`:
   - `type`: `"ANDROID_APP"`
   - `module`: `"<ProjectName>.app"` (e.g., `"MCPDemo.app"`)
   - `launchType`: `"DEFAULT_ACTIVITY"`
   - `deployMode`: `"RUN"`
2. Capture the deployed `applicationId` and target device serial (e.g., `emulator-5554`).

## Step 2: Check Startup Health via Logcat
1. Call `studio_read_logcat` with `applicationId`, `serialNumber`, `timestamp = 0`, `maxEntries = -40`.
2. Verify there are NO `FATAL EXCEPTION`, `AndroidRuntime` crashes, `InflateException`, or `Resources$NotFoundException`.

## Step 3: Visual Verification Against Figma
1. Call `studio_take_screenshot` (or `studio_ui_state` when XML hierarchy bounds are also needed).
2. Read the captured screenshot image and audit every item below against `docs/design-spec.md`:
   - **System Bar Clearance:** Top app bar clears the status bar; bottom CTA/footer clears BOTH gesture bar and 3-button navigation bar without overlap.
   - **No Clipping:** Circular buttons, shadows, cards, and text are not clipped at parent padding edges (check `clipToPadding="false"` or negative margins).
   - **Visual Parity:** Colors, corner radii, icon proportions, font weights, and visual hierarchy match Figma.
   - **Touch Targets & Contrast:** Interactive controls are clearly visible and comfortably tappable.

## Step 4: Functional Interaction Smoke Test (When Applicable)
If interactive testing is requested or needed for critical flows:
1. Call `studio_ui_state` to inspect exact node `bounds`.
2. Use `studio_adb_shell_input` (`tap`, `text`, `swipe`, `keyevent`) to verify:
   - Submitting empty form displays expected inline validation errors.
   - Toggling password visibility switches masked/plain text.
   - Entering valid data and submitting shows the success state cleanly.
3. Re-check `studio_read_logcat` after interactions.

## Step 5: Persist Visual Evidence, Write QA Report & Decide Gate
1. Save the captured PNG screenshots (Figma reference + emulator default/error/success states) into `reports/screenshots/<feature>/` and write `reports/<feature>-qa-log.md` embedding them as visual QA evidence.
2. Update `docs/qa-report.md` with:
   - Date, target device/emulator, `applicationId`
   - Checklist results (Startup/Logcat, Visual Parity, System Bars/Insets, Interactions)
   - Paths to saved screenshots in `reports/screenshots/<feature>/` and `reports/<feature>-qa-log.md`
   - Detailed defects list (if any) with exact XML/Kotlin file references
   - Final Verdict: **`PASS`** or **`FAIL`**
3. If **`FAIL`**:
   - Trigger the fix loop in `android-agent` to resolve every visual or functional issue.
   - Re-deploy and repeat Steps 2–5 until **`PASS`** (max 2 loops).
