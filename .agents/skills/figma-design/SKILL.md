---
name: figma-design
description: >-
  Designs Material 3 Android screens directly on Figma using Figma MCP tools
  (whoami, create_new_file, create_session, use_figma, get_screenshot), verifies
  visual quality via screenshot inspection, and exports exact design tokens to
  docs/design-spec.md. Use when creating or updating Android UI mockups in Figma.
---

# Figma Design Skill (Android Material 3)

Standard operating procedure for generating high-craft Android screens in Figma via Figma MCP and handing off accurate tokens to Android developers.

## Step 1: Resolve Plan, File & Session
1. Call `whoami` to obtain the user's `planKey` (e.g., `team::...`). If the user belongs to multiple plans and did not specify one, ask before creating a file.
2. If no existing `fileKey` was provided, call `create_new_file` with:
   - `editorType`: `"design"`
   - `fileName`: `<feature-name>` (lowercase, concise, e.g., `register`)
   - `planKey`: `<key from whoami>`
3. Immediately call `create_session` with the `fileKey` and reuse the returned `sessionId` on every subsequent Figma tool call in this task.

## Step 2: Build the Screen with `use_figma`
Follow these strict Figma Plugin API rules to prevent runtime errors and visual bugs:

### Canvas & Viewport Standards
- Root screen frame size: **`412 × 915`** (Android Compact Material 3 standard), `cornerRadius = 28`, `clipsContent = true`.
- Name the root frame exactly after the requested screen/feature (e.g., `register`).
- Structure vertically with Auto Layout (`layoutMode = "VERTICAL"`):
  1. Android Status Bar (`40px`, time `9:41`, camera cutout, Wi-Fi/Signal/Battery vectors)
  2. Top App Bar (`48px`, `40 × 40` circular back button)
  3. Main Content Body (`padding: 24px` horizontal, clear visual hierarchy)
  4. Android Gesture Navigation Bar (`24px`, centered `108 × 4` pill)

### Critical Figma Plugin API Gotchas
1. **Font Loading:** Always `await figma.loadFontAsync(...)` before setting `.characters` or `.fontName`. Try `Roboto` (`Regular`, `Medium`, `Bold`) first and gracefully fall back to `Inter` (`Regular`, `Medium`, `Semi Bold`, `Bold` — note the space in `"Semi Bold"`).
2. **Unsupported APIs:** NEVER call `loadAllPagesAsync`, `setPluginData`, or `createImageAsync`. Use `await figma.setCurrentPageAsync(page)` when switching pages.
3. **Auto Layout Child Sizing Order:** Always `parent.appendChild(child)` FIRST, then set `child.layoutSizingHorizontal = "FILL"` or `"HUG"` / `"FIXED"`.
4. **Fixed Square/Circle Containers (Icon Badges, Back Buttons, Checkboxes):**
   When using Auto Layout to center an icon inside a square/circle container (e.g. `40×40`, `44×44`, `20×20`), ALWAYS set BOTH:
   ```js
   node.primaryAxisSizingMode = "FIXED";
   node.counterAxisSizingMode = "FIXED";
   node.resize(size, size);
   node.layoutSizingHorizontal = "FIXED";
   node.layoutSizingVertical = "FIXED";
   ```
   Omitting this causes Auto Layout to hug horizontally and squish circles/squares into thin pills!
5. **No Vertical Overflow:** Verify `contentHeight <= 915` in the script return value so nothing clips at the bottom.
6. **Vector Icons:** Use `figma.createNodeFromSvg(...)` with explicit `width`, `height`, and `viewBox` attributes.

## Step 3: Mandatory Visual Inspection Loop
1. Call `get_screenshot` on the created root `frameId` (`enableBase64Response: true`, `maxDimension: 1024`).
2. Read the rendered PNG image and inspect:
   - Are circular buttons, icon badges, and checkboxes perfectly proportional (not squished)?
   - Is all Vietnamese/English text rendered cleanly without clipping or wrapping bugs?
   - Is vertical spacing balanced above the gesture bar?
   - Is contrast clear for labels, hints, links, and primary CTA?
3. If ANY defect is found, run a targeted `use_figma` fix script and re-capture `get_screenshot` to confirm.

## Step 4: Export `docs/design-spec.md`
Write/update `docs/design-spec.md` containing:
- Direct Figma URL (`https://www.figma.com/design/<fileKey>?node-id=<nodeId>`)
- `fileKey`, `nodeId`, frame dimensions
- Exact color palette table (Hex + semantic role)
- Typography scale (font sizes, weights, line heights)
- Spacing, corner radii, stroke widths, and elevation values
- Component inventory (icons, fields, states, buttons)
