---
description: Android XML Material 3 layout rules, Figma parity guidelines, edge-to-edge insets, and accessibility rules.
---

# Android UI & XML Rules

## 1. Fidelity to Figma (`docs/design-spec.md`)
- Match exact color tokens, typography hierarchy, corner radii, border widths, icon strokes, and button shapes specified in `docs/design-spec.md`.
- Preserve original brand colors on multi-color icons (such as Google logo) by setting `app:iconTint="@null"` on `MaterialButton`.
- Do **not** fake Android system status bars or gesture navigation bars inside XML layouts — rely on real system bars and handle insets properly.

## 2. Edge-to-Edge & Keyboard Handling
- Call `enableEdgeToEdge()` in every Activity and configure light/dark system bar icons via `WindowCompat.getInsetsController`.
- Apply `WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()` padding to the scrollable content container so:
  - Top bar never collides with status bar or display cutout.
  - Bottom actions/links remain fully clear above **both** Gesture Navigation and 3-Button Navigation bars.
  - Soft keyboard never obscures focused input fields or submit buttons.
- Wrap form screens in `NestedScrollView` with `android:fillViewport="true"` and `android:clipToPadding="false"`.

## 3. Material 3 XML Components & Compatibility
- App theme must inherit from `Theme.Material3.Light.NoActionBar` (or `DayNight.NoActionBar` when dark mode is enabled).
- Respect `minSdk = 24`:
  - Use AppCompat `lineHeight` instead of `android:lineHeight` (API 28+).
  - Avoid negative margins inside containers that clip children unless `android:clipToPadding="false"` is verified on device.
- Use `TextInputLayout` (`Widget.Material3.TextInputLayout.OutlinedBox`) with `hintEnabled="false"` when labels sit above the field, plus `selector_*` color lists so stroke and leading icon automatically highlight on focus.

## 4. Accessibility & UX Polish
- Provide meaningful `android:contentDescription` for every `ImageButton` and non-decorative `ImageView`.
- Ensure interactive controls have comfortable tap targets (`>= 40dp–48dp`).
- Always wire `android:autofillHints`, `android:inputType`, and `android:imeOptions` (`actionNext` -> `actionDone`) on form inputs.
- Clear field errors automatically as soon as the user edits the field, and auto-focus/scroll to the first invalid field on submit.
