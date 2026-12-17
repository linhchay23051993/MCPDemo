---
description: Core repository conventions, documentation gates, Gradle hygiene, and handoff rules for AndroidAIFactory.
---

# Project Rules

## 1. Single Source of Truth (`docs/`)
- Every feature must be documented in `docs/` before and after implementation:
  - `docs/requirements.md` -> Business scope & validation rules
  - `docs/architecture.md` -> Package & component structure
  - `docs/database.md` -> Local/remote data schema
  - `docs/design-spec.md` -> Figma URL, tokens, and visual spec
  - `docs/test-plan.md` -> Verification matrix & unit test coverage
  - `docs/qa-report.md` -> Device QA & visual parity verdict
- Do not invent undocumented fields, behaviors, or design colors without updating the corresponding doc in `docs/`.

## 2. Package & Naming Conventions
- Group feature logic by feature package under `com.example.mcpdemo.<feature>` (e.g., `com.example.mcpdemo.register`).
- Layout XML filenames follow `<type>_<feature>.xml` (e.g., `activity_register.xml`, `fragment_profile.xml`, `item_order.xml`).
- Resource IDs use clear prefixes:
  - `btn*` (Button / ImageButton), `til*` (TextInputLayout), `et*` (EditText), `tv*` (TextView), `cb*` (CheckBox), `iv*` (ImageView), `rv*` (RecyclerView), `progress*` (ProgressBar).
- Drawables use `ic_*` for icons, `bg_*` for shapes/ripples, and `selector_*` for state lists.

## 3. Gradle & Version Catalog Hygiene
- Always declare new library versions and aliases in `gradle/libs.versions.toml`; never hardcode dependency versions directly in `app/build.gradle.kts`.
- Always check current stable versions via `studio_version_lookup` before adding dependencies.
- Run `studio_gradle_sync` immediately after modifying `libs.versions.toml` or `build.gradle.kts`.

## 4. Resource Discipline
- **Zero hardcoded UI strings** in XML layouts or Kotlin/Java code — put all visible text, content descriptions, error messages, and dialog copy in `app/src/main/res/values/strings.xml`.
- **Zero hardcoded hex colors** in XML layouts — define semantic color tokens in `app/src/main/res/values/colors.xml`.

## 5. Quality Gates
- Never declare a task complete until `:app:assembleDebug` and `:app:testDebugUnitTest` succeed cleanly.
- Prefer Android Studio MCP tools (`studio_read_file`, `studio_write_file`, `studio_replace_file_content`, `studio_gradle_build`, `studio_deploy`) over raw shell commands for editing and building.
- **Git Push Confirmation Gate (`.agents/rules/git-rules.md`):** After finishing any feature, bug fix, or code change and completing unit tests, always ask the user: *"Bạn có muốn push code không? (Yes / No)"*. Only commit and push if the user answers **Yes**; do not push if **No**.
