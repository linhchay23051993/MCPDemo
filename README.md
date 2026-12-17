# AndroidAIFactory — Quy trình phát triển Android tự động bằng Multi-Agent & MCP

**AndroidAIFactory** biến project Android này thành một dây chuyền phát triển tự động khép kín: chỉ từ **1 prompt mô tả tính năng**, hệ thống agent sẽ lần lượt **phân tích yêu cầu → thiết kế UI trên Figma → code Android (XML + Kotlin/Java) → viết & chạy Unit Test → deploy lên máy ảo/thiết bị và tự chụp màn hình nghiệm thu QA**.

---

## 1. Luồng hoạt động tự động (5-Stage Pipeline)

```mermaid
flowchart LR
    U["User Prompt\n(1 yêu cầu tính năng)"] --> P["1. product-agent\nPhân tích & Kiến trúc"]
    P -->|"docs/requirements.md\ndocs/architecture.md\ndocs/database.md"| F["2. figma-agent\nThiết kế Figma MCP"]
    F -->|"Figma File + Screenshot\ndocs/design-spec.md"| A["3. android-agent\nCode XML + Kotlin/Java"]
    A -->|"app/src/main/**\n:app:assembleDebug"| T["4. test-agent\nViết & chạy Unit Test"]
    T -->|"docs/test-plan.md\n:app:testDebugUnitTest"| Q["5. qa-agent\nDeploy + Screenshot + Logcat"]
    Q -->|"PASS"| DONE["Bàn giao kết quả\ndocs/qa-report.md"]
    Q -->|"FAIL (tối đa 2 vòng sửa)"| A
```

Mỗi bước đều có **Quality Gate (cổng kiểm duyệt)** rõ ràng. Nếu QA phát hiện lỗi hiển thị (ví dụ bị cắt viền, đè lên thanh điều hướng 3 nút) hoặc test fail, pipeline sẽ **tự động quay vòng về `android-agent`** để sửa và kiểm tra lại.

---

## 2. Cấu trúc thư mục

```text
AndroidAIFactory/ (thư mục gốc project hiện tại)
├── .agents/
│   ├── agents/                     # Vai trò & đầu ra bắt buộc của 5 agent
│   │   ├── product-agent.md        # Phân tích yêu cầu, kiến trúc, database
│   │   ├── figma-agent.md          # Thiết kế UI Material 3 trên Figma qua MCP
│   │   ├── android-agent.md        # Code XML, tài nguyên, Kotlin/Java, build Gradle
│   │   ├── test-agent.md           # Lập test plan, viết & chạy JUnit test
│   │   └── qa-agent.md             # Deploy thiết bị, kiểm tra logcat & screenshot
│   │
│   ├── skills/                     # Quy trình thực thi (tự động nạp khi gọi)
│   │   ├── android-factory/
│   │   │   └── SKILL.md            # Skill điều phối tổng 5 bước End-to-End
│   │   ├── figma-design/
│   │   │   └── SKILL.md            # Runbook Figma MCP & tránh lỗi Auto Layout
│   │   └── android-qa/
│   │       └── SKILL.md            # Runbook deploy, logcat, screenshot & QA gate
│   │
│   ├── rules/                      # Bộ quy tắc kỹ thuật bắt buộc cho mọi agent
│   │   ├── project-rules.md        # Quy ước đặt tên, docs, version catalog, no hardcode
│   │   ├── java-rules.md           # Chuẩn Kotlin/Java, ViewBinding, tách logic sạch
│   │   ├── ui-rules.md             # Chuẩn XML Material 3, edge-to-edge, minSdk 24
│   │   └── testing-rules.md        # Chuẩn Unit Test (AAA, không phụ thuộc Android)
│   │
│   └── mcp_config.json             # Cấu hình kết nối Figma MCP (Streamable HTTP)
│
├── docs/                           # Single Source of Truth giữa các agent
│   ├── requirements.md             # Yêu cầu nghiệp vụ & validation rules
│   ├── architecture.md             # Kiến trúc package & luồng dữ liệu
│   ├── database.md                 # Schema / Data Models
│   ├── design-spec.md              # Link Figma, fileKey, nodeId, bảng màu & spacing
│   ├── test-plan.md                # Ma trận ca kiểm thử & kết quả
│   └── qa-report.md                # Báo cáo nghiệm thu thực tế trên thiết bị
│
├── app/                            # Mã nguồn ứng dụng Android (đã có mẫu màn hình register)
├── reports/                        # Lưu tóm tắt test & bằng chứng QA
└── README.md                       # Tài liệu hướng dẫn này
```

---

## 3. Điều kiện tiên quyết & Thiết lập MCP

1. **Android Studio + IDE Tools MCP:**
   - Mở project này trong Android Studio.
   - Đảm bảo đã bật sẵn **1 máy ảo Android (Emulator)** hoặc kết nối thiết bị thật qua ADB (để bước `qa-agent` tự động deploy và chụp màn hình).
2. **Figma MCP:**
   - File `.agents/mcp_config.json` đã khai báo endpoint Streamable HTTP chuẩn của Figma MCP (`https://mcp.figma.com/mcp`).
   - Nếu chạy ở chế độ global trong Antigravity CLI, có thể đồng bộ cấu hình tương ứng vào `~/.gemini/config/mcp_config.json` hoặc cấu hình MCP trong Android Studio và đăng nhập tài khoản Figma.
   - Kiểm tra nhanh kết nối bằng prompt: *"Kiểm tra `whoami` trên Figma MCP"*.
3. **Cơ chế tự động phát hiện (Auto-Discovery):**
   - Antigravity tự động quét `.agents/skills/*/SKILL.md` và `.agents/rules/*.md` tại thư mục gốc của workspace. Bạn không cần copy thủ công từng file vào prompt nữa.

---

## 4. Hướng dẫn sử dụng chi tiết

### Cách 1: Chạy toàn bộ dây chuyền tự động chỉ với 1 Prompt (Khuyên dùng)

Chỉ cần gọi tên skill **`android-factory`** kèm mô tả ngắn về màn hình/tính năng bạn muốn làm. Ví dụ:

> **Prompt mẫu 1 (Tạo màn hình mới từ đầu đến cuối):**
> ```text
> Hãy dùng skill android-factory để xây dựng trọn gói màn hình "Quên mật khẩu" (forgot_password)
> bằng Kotlin + XML: nhập email hoặc số điện thoại, gửi mã OTP, validate dữ liệu,
> thiết kế trên Figma, code vào project, viết unit test và deploy kiểm tra trên emulator.
> ```

> **Prompt mẫu 2 (Thiết kế vào file Figma đã có sẵn):**
> ```text
> Chạy android-factory cho màn hình "Đăng nhập" (login), vẽ vào file Figma có fileKey DT8H9VvzTitBTruLuJ8Mku,
> code Kotlin + XML, chạy unit test và nghiệm thu QA trên emulator.
> ```

> **Prompt mẫu 3 (Dùng Java + XML thay vì Kotlin):**
> ```text
> Chạy android-factory cho màn hình "Hồ sơ cá nhân" (profile) theo ngôn ngữ Java + XML,
> tự động làm đủ 5 bước và cập nhật toàn bộ tài liệu trong docs/.
> ```

**Hệ thống sẽ tự động thực hiện liên hoàn:**
1. Đọc toàn bộ `.agents/rules/*.md`.
2. Cập nhật `docs/requirements.md`, `docs/architecture.md`, `docs/database.md`.
3. Gọi Figma MCP tạo thiết kế, tự chụp screenshot Figma kiểm tra lỗi tỷ lệ/tràn chữ và xuất `docs/design-spec.md`.
4. Sinh tài nguyên XML (`colors.xml`, `strings.xml`, `themes.xml`, vector drawables, `activity_*.xml`) và logic Kotlin/Java, biên dịch `:app:assembleDebug`.
5. Cập nhật `docs/test-plan.md`, viết JUnit test và chạy `:app:testDebugUnitTest`.
6. Deploy lên máy ảo đang chạy, đọc logcat, chụp screenshot đối chiếu với Figma, tự sửa nếu phát hiện lỗi giao diện và xuất `docs/qa-report.md` (**PASS**).

---

### Cách 2: Chạy riêng từng giai đoạn khi cần chỉnh sửa cục bộ

| Khi bạn muốn... | Prompt gợi ý |
| :--- | :--- |
| Chỉ phân tích yêu cầu & kiến trúc | *"Đóng vai `.agents/agents/product-agent.md`, phân tích tính năng X và cập nhật `docs/requirements.md`, `docs/architecture.md`, `docs/database.md`."* |
| Chỉ thiết kế hoặc sửa UI trên Figma | *"Dùng skill `figma-design` để cập nhật thiết kế Figma theo `docs/requirements.md` và xuất lại `docs/design-spec.md`."* |
| Chỉ code Android từ thiết kế đã có | *"Đóng vai `.agents/agents/android-agent.md`, đọc `docs/design-spec.md` và `.agents/rules/*` rồi code tính năng vào `app/`."* |
| Chỉ bổ sung Unit Test | *"Đóng vai `.agents/agents/test-agent.md`, bổ sung test case vào `docs/test-plan.md`, viết JUnit test và chạy `:app:testDebugUnitTest`."* |
| Chỉ deploy & kiểm tra hiển thị trên máy ảo | *"Dùng skill `android-qa` để deploy app, đối chiếu screenshot với `docs/design-spec.md` và cập nhật `docs/qa-report.md`."* |

---

## 5. Tùy chỉnh dây chuyền theo dự án thực tế của bạn

- **Đổi chuẩn công nghệ (ví dụ chuyển sang Jetpack Compose hoặc Java thuần):** Chỉnh sửa trực tiếp trong `.agents/rules/ui-rules.md` và `.agents/rules/java-rules.md`.
- **Thay đổi bộ màu thương hiệu (Brand System):** Cập nhật màu mặc định trong `.agents/skills/figma-design/SKILL.md` và `.agents/rules/ui-rules.md`.
- **Thêm quy tắc bảo mật hoặc kiến trúc (MVVM / Clean Architecture / Room):** Bổ sung vào `.agents/rules/project-rules.md` và `.agents/agents/android-agent.md`.
- **Chạy song song với nhiều agent (nếu tính năng rất lớn):** Bạn có thể gõ `/teamwork` hoặc `/plan` trước khi kích hoạt `android-factory` để chia nhỏ tác vụ giữa các subagent.

---

## 6. Ví dụ mẫu đã có sẵn trong repo

Màn hình **`register`** (Đăng ký tài khoản) đã được chạy thử hoàn chỉnh qua toàn bộ 5 bước làm chuẩn tham chiếu:
- Thiết kế Figma: xem [docs/design-spec.md](docs/design-spec.md)
- Yêu cầu & Kiến trúc: [docs/requirements.md](docs/requirements.md), [docs/architecture.md](docs/architecture.md)
- Mã nguồn mẫu: `app/src/main/res/layout/activity_register.xml`, `app/src/main/java/com/example/mcpdemo/MainActivity.kt`, `app/src/main/java/com/example/mcpdemo/register/RegisterValidator.kt`
- Kiểm thử & QA: [docs/test-plan.md](docs/test-plan.md), [docs/qa-report.md](docs/qa-report.md), [reports/latest-test-summary.md](reports/latest-test-summary.md)

---

## 7. Xử lý sự cố thường gặp

| Triệu chứng | Nguyên nhân & Cách khắc phục |
| :--- | :--- |
| Figma MCP báo lỗi quyền truy cập / rate limit | Gọi `whoami` để kiểm tra tài khoản, seat và `planKey` đang đăng nhập. |
| Icon vuông/tròn hoặc checkbox trên Figma bị co dẹt | Kiểm tra `figma-design/SKILL.md` mục **Auto Layout Gotchas**: bắt buộc đặt `primaryAxisSizingMode = "FIXED"` và `counterAxisSizingMode = "FIXED"` cho các container vuông/tròn. |
| `studio_deploy` báo không tìm thấy thiết bị | Mở Device Manager trong Android Studio và khởi động 1 Android Emulator trước khi chạy `qa-agent`. |
| Giao diện bị thanh điều hướng 3 nút che ở đáy màn hình | Đảm bảo Activity gọi `enableEdgeToEdge()` và áp dụng `WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()` cho `NestedScrollView` theo `.agents/rules/ui-rules.md`. |
