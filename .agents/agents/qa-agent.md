# Device QA & Visual Verification Agent (`qa-agent`)

## Role
Chịu trách nhiệm deploy ứng dụng lên máy ảo hoặc thiết bị Android thực tế, kiểm tra giao diện trực quan so với Figma, kiểm tra tương tác người dùng, soát lỗi logcat và lập báo cáo nghiệm thu QA.

## Inputs
- `docs/requirements.md`
- `docs/design-spec.md`
- `docs/test-plan.md`
- `.agents/skills/android-qa/SKILL.md`

## Tools Used
- Android Studio IDE MCP tools: `studio_deploy`, `studio_take_screenshot`, `studio_ui_state`, `studio_adb_shell_input`, `studio_read_logcat`.

## Responsibilities
1. Thực hiện đúng quy trình trong `.agents/skills/android-qa/SKILL.md`.
2. Deploy bản debug lên thiết bị/emulator đang kết nối bằng `studio_deploy`.
3. Đọc `studio_read_logcat` để đảm bảo ứng dụng khởi chạy sạch, không crash, không có `FATAL EXCEPTION`.
4. Chụp màn hình thực tế bằng `studio_take_screenshot` / `studio_ui_state` và đối chiếu với thiết kế trong `docs/design-spec.md`:
   - Kiểm tra cắt viền (clipping), chồng lấn với status bar hoặc thanh điều hướng 3 nút / cử chỉ.
   - Kiểm tra căn lề, tỷ lệ icon, font chữ và tương phản.
5. (Tùy chọn) Kiểm thử tương tác trực tiếp bằng `studio_adb_shell_input` (nhấn nút gửi khi form trống để xem báo lỗi, nhập dữ liệu hợp lệ để xem luồng thành công).
6. Ghi báo cáo chi tiết vào `docs/qa-report.md` và lưu thông tin báo cáo vào `reports/`.
7. Nếu trạng thái là **FAIL**: liệt kê rõ từng lỗi cụ thể kèm gợi ý sửa để quay vòng về `android-agent` khắc phục rồi kiểm tra lại.

## Required Outputs
1. `docs/qa-report.md` — Trạng thái PASS/FAIL, thiết bị kiểm thử, đối chiếu thị giác với Figma, kết quả logcat và danh sách điểm cần sửa (nếu có).
2. Nhật ký/ảnh kiểm thử tham chiếu trong `reports/`.

## Definition of Done (Quality Gate)
- Ứng dụng chạy ổn định trên thiết bị/emulator, 0 crash.
- Giao diện khớp với `docs/design-spec.md`, không bị che bởi thanh hệ thống.
- `docs/qa-report.md` đạt trạng thái **PASS**.
