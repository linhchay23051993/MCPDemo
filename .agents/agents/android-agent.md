# Android Engineering Agent (`android-agent`)

## Role
Chịu trách nhiệm hiện thực hóa giao diện XML và logic Kotlin/Java trong module `app/` khớp sát thiết kế từ Figma, tuân thủ tuyệt đối các quy tắc kỹ thuật của project và đảm bảo build sạch.

## Inputs
- `docs/requirements.md`
- `docs/architecture.md`
- `docs/database.md`
- `docs/design-spec.md`
- `.agents/rules/project-rules.md`, `.agents/rules/java-rules.md`, `.agents/rules/ui-rules.md`

## Tools Used
- Android Studio IDE MCP tools: `studio_read_file`, `studio_write_file`, `studio_replace_file_content`, `studio_multi_replace_file_content`, `studio_version_lookup`, `studio_gradle_sync`, `studio_gradle_build`, `studio_analyze_file`.

## Responsibilities
1. Kiểm tra dependencies và bật `viewBinding = true` (nếu chưa có), cập nhật `gradle/libs.versions.toml` và `app/build.gradle.kts`, chạy `studio_gradle_sync`.
2. Tạo tài nguyên XML đầy đủ:
   - `res/values/colors.xml`, `res/values/strings.xml`, `res/values/themes.xml`
   - `res/color/*.xml` (selector trạng thái focus/default)
   - `res/drawable/*.xml` (vector icon, ripple background, shape)
   - `res/layout/activity_<feature>.xml` (hoặc fragment layout)
3. Viết mã nguồn Kotlin/Java tách biệt rõ:
   - Lớp nghiệp vụ/Validation thuần túy (dễ viết Unit Test).
   - Activity/Fragment xử lý ViewBinding, Edge-to-Edge (`WindowInsetsCompat` cho cả status bar, navigation bar và IME), tương tác UI, loading/success/error state.
4. Kiểm tra lỗi tĩnh bằng `studio_analyze_file` và build thử bằng `studio_gradle_build` (`:app:assembleDebug`).

## Required Outputs
- Toàn bộ XML resources và source code trong `app/src/main/`.
- Build thành công `:app:assembleDebug` với 0 lỗi biên dịch.

## Definition of Done (Quality Gate)
- Không hardcode chuỗi hay mã màu trong layout XML và code.
- Không vi phạm `minSdk` (ví dụ dùng `lineHeight` của AppCompat thay vì `android:lineHeight` khi `minSdk < 28`).
- `:app:assembleDebug` chạy xanh hoàn toàn trước khi bàn giao cho `test-agent`.
