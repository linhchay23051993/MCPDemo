# Login QA Visual Evidence & Verification Log

> **Feature:** `login` (`LoginActivity` + `activity_login.xml`) & luồng `MainActivity (register)` → `LoginActivity (login)`  
> **Target Device:** `emulator-5554` (Pixel 7 Pro, 3-Button Navigation)  
> **Date:** 2026-12-17  
> **Verdict:** **PASS**

---

## 1. Đối chiếu trực quan: Figma vs Emulator

| Thiết kế Figma (`login`, node `1:2`) | Giao diện thực tế trên Emulator (`Pixel 7 Pro`) |
| :---: | :---: |
| ![Figma Login Design](screenshots/login/01-figma-login.png) | ![Emulator Login Screen](screenshots/login/02-emulator-login-default.png) |

**Nhận xét đối chiếu:**
- Khớp hoàn toàn bảng màu (`#FBFBFF`, `#4F46E5`, `#EEF2FF`, `#18181B`, `#52525B`, `#D4D4D8`), tỷ lệ icon, bo góc (`12dp`, `14dp`, `25dp`, `23dp`) và phân cấp chữ.
- Email `nguyenvana@example.com` được điền sẵn tự động sau khi đăng ký thành công ở màn Đăng ký; ô Mật khẩu tự động nhận focus với viền `1.5dp` và icon màu `#4F46E5`.
- Nút quay lại `btnBack` tròn đều không bị cắt mép; chân trang *"Chưa có tài khoản? Đăng ký ngay"* nằm gọn trên thanh điều hướng 3 nút.

---

## 2. Kiểm thử tương tác trên Emulator

| Trạng thái lỗi Validation (mật khẩu trống) | Trạng thái Đăng nhập thành công |
| :---: | :---: |
| ![Emulator Login Validation Error](screenshots/login/03-emulator-login-validation-error.png) | ![Emulator Login Success Dialog](screenshots/login/04-emulator-login-success-dialog.png) |

**Chi tiết kịch bản đã chạy:**
1. **Đăng ký → Đăng nhập:** Nhập hợp lệ trên màn Đăng ký (`NguyenAn`, `nguyenvana@example.com`, `0912345678`, `Password123`) → nhấn **Đăng ký** → tự động chuyển sang `LoginActivity` với email điền sẵn.
2. **Báo lỗi inline:** Để trống mật khẩu và nhấn **Đăng nhập** → viền ô mật khẩu chuyển đỏ `#DC2626`, hiển thị thông báo *"Vui lòng nhập mật khẩu"*.
3. **Ẩn/hiện mật khẩu & Đăng nhập thành công:** Nhập `Password123`, bật icon hiển thị mật khẩu, nhấn **Đăng nhập** → hiển thị hộp thoại *"Đăng nhập thành công"* kèm email và trạng thái *Ghi nhớ đăng nhập: Có*.
4. **Logcat:** 0 crash, 0 `FATAL EXCEPTION`, 0 `InflateException`.
