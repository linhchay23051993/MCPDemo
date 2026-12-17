# QA & Visual Verification Report

> **Owner:** `qa-agent`  
> **Active Feature:** `login` (`LoginActivity` + `activity_login.xml`) & luồng điều hướng `MainActivity (register)` → `LoginActivity (login)`  
> **Target Device:** `emulator-5554` (Pixel 7 Pro, 3-Button Navigation)  
> **Application ID:** `com.example.mcpdemo`  
> **Date:** 2026-12-17  
> **Final Verdict:** **PASS**

---

## 1. Tóm tắt kiểm tra (Login & Register → Login Flow)

| Hạng mục | Kết quả | Ghi chú |
| :--- | :--- | :--- |
| Build & Deploy (`studio_deploy`) | **PASS** | Cài đặt và mở `com.example.mcpdemo/.MainActivity` trên `emulator-5554` thành công |
| Startup & Runtime Logcat (`studio_read_logcat`) | **PASS** | 0 crash, 0 `FATAL EXCEPTION`, 0 `InflateException` trong toàn bộ phiên kiểm thử |
| Luồng Đăng ký thành công → Đăng nhập | **PASS** | Điền form Đăng ký hợp lệ (`nguyenvana@example.com`) → bấm **Đăng ký** → tự động mở `LoginActivity`, điền sẵn email và focus ô Mật khẩu |
| Đối chiếu thị giác với Figma (`docs/design-spec.md`) | **PASS** | Khớp 1:1 với bản thiết kế Figma `login` (màu `#FBFBFF` / `#4F46E5`, icon badge `ic_log_in`, focus border `1.5dp`, checkbox, pill CTA, divider, nút Google giữ màu gốc) |
| Edge-to-Edge & System Bars | **PASS** | `btnBack` tròn đều không cắt mép dưới status bar; chân trang *"Chưa có tài khoản? Đăng ký ngay"* nằm gọn trên thanh điều hướng 3 nút |
| Kiểm thử tương tác (Smoke Tests) | **PASS** | Gửi form trống mật khẩu báo lỗi inline *"Vui lòng nhập mật khẩu"*; bật/tắt icon mắt hiện rõ mật khẩu; đăng nhập hợp lệ hiển thị dialog *"Đăng nhập thành công"* kèm email & trạng thái ghi nhớ |
| Unit Tests (`:app:testDebugUnitTest`) | **PASS** | `11 passed, 0 skipped, 0 failed` (`LoginValidatorTest`: 6/6, `RegisterValidatorTest`: 4/4, `ExampleUnitTest`: 1/1) |

---

## 2. Bằng chứng ảnh chụp màn hình kiểm thử (`reports/`)
- Báo cáo trực quan kèm ảnh đối chiếu Figma & các trạng thái tương tác: `reports/login-qa-log.md`
- Thư mục ảnh chụp:
  - `reports/screenshots/login/01-figma-login.png` — Bản thiết kế Figma `login`
  - `reports/screenshots/login/02-emulator-login-default.png` — Màn hình Đăng nhập sau khi đăng ký thành công
  - `reports/screenshots/login/03-emulator-login-validation-error.png` — Trạng thái báo lỗi validation mật khẩu trống
  - `reports/screenshots/login/04-emulator-login-success-dialog.png` — Dialog xác nhận đăng nhập thành công

## 3. Danh sách lỗi phát hiện (Defects)
- **0 lỗi** trên thiết bị thực tế — màn hình đạt **PASS** ngay ở vòng kiểm tra đầu tiên (không cần fix loop).

---

## 4. Lịch sử kiểm thử trước đó (`register`)
- `register` (`MainActivity` + `activity_register.xml`): **PASS** (đã xác minh ở vòng trước trên `emulator-5554`).
