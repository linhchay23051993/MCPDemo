# QA & Visual Verification Report

> **Owner:** `qa-agent`  
> **Active Feature:** `home` (`HomeActivity` + `activity_home.xml` + `item_home_activity.xml`) & luồng điều hướng `LoginActivity (login)` → `HomeActivity (home)` ↔ Đăng xuất  
> **Target Device:** `emulator-5554` (Pixel 7 Pro, 3-Button Navigation)  
> **Application ID:** `com.example.mcpdemo`  
> **Date:** 2026-12-17  
> **Final Verdict:** **PASS**

---

## 1. Tóm tắt kiểm tra (Home & Login → Home → Logout Flow)

| Hạng mục | Kết quả | Ghi chú |
| :--- | :--- | :--- |
| Build & Deploy (`studio_deploy`) | **PASS** | Biên dịch `:app:assembleDebug` sạch và deploy `com.example.mcpdemo` lên `emulator-5554` thành công |
| Startup & Runtime Logcat (`studio_read_logcat`) | **PASS** | 0 crash, 0 `FATAL EXCEPTION`, 0 `InflateException` trong toàn bộ phiên kiểm thử |
| Luồng Đăng nhập thành công → Trang chủ | **PASS** | Đăng nhập `nguyen.van.a@example.com` trên `LoginActivity` → tự động mở `HomeActivity` (`CLEAR_TASK`), hiển thị avatar `NA`, tên `Nguyen Van A`, email, `Ghi nhớ: Có` và thống kê `4 / 2 / 2` |
| Đối chiếu thị giác với Figma (`docs/design-spec.md`) | **PASS** | Khớp 1:1 với Figma `home` (`9Zvg98EfbQwYaNRay5ku2F`, node `1:2`): Hero card Indigo `#4F46E5`, thanh tìm kiếm, 4 tiện ích nhanh, chip lọc, danh sách hoạt động & Bottom Navigation |
| Edge-to-Edge & System Bars | **PASS** | Header thoáng dưới status bar; `BottomNavigationView` cộng bottom inset chính xác, nằm hoàn toàn phía trên thanh điều hướng 3 nút |
| Kiểm thử tương tác (Smoke Tests) | **PASS** | Lọc chip **Hoàn thành** cập nhật tức thì (`4 mục` → `2 mục`); nút **Đăng xuất** mở dialog xác nhận và quay về `LoginActivity` sạch sẽ |
| Unit Tests (`:app:testDebugUnitTest`) | **PASS** | `19 passed, 0 skipped, 0 failed` (`HomeDashboardLogicTest`: 8/8, `LoginValidatorTest`: 6/6, `RegisterValidatorTest`: 4/4, `ExampleUnitTest`: 1/1) |

---

## 2. Bằng chứng ảnh chụp màn hình kiểm thử (`reports/`)
- Báo cáo trực quan kèm ảnh đối chiếu Figma & các trạng thái tương tác: `reports/home-qa-log.md`
- Thư mục ảnh chụp:
  - `reports/screenshots/home/01-figma-home.png` — Bản thiết kế Figma `home`
  - `reports/screenshots/home/02-emulator-home-default.png` — Màn hình Trang chủ thực tế sau khi đăng nhập
  - `reports/screenshots/home/03-emulator-home-filtered.png` — Trạng thái lọc chip *"Hoàn thành"* (`2 mục`)
  - `reports/screenshots/home/04-emulator-home-logout-dialog.png` — Dialog xác nhận đăng xuất tài khoản

## 3. Danh sách lỗi phát hiện & Vòng sửa (Fix Loop)
- **Fix Loop #1 (Đã xử lý & xác minh PASS):** Khi chuyển sang `HomeActivity` bằng phím `KEYCODE_ENTER`, `NestedScrollView` nhận default focus highlight xám nhạt của Android API 26+. Đã thêm `android:defaultFocusHighlightEnabled="false"` trong `app/src/main/res/layout/activity_home.xml`, rebuild, chạy lại unit test (`19/19`) và chụp xác minh lại nền trắng `#FBFBFF` / `#FFFFFF` hoàn toàn sạch.
- **Số lỗi còn lại:** **0 lỗi**.

---

## 4. Lịch sử kiểm thử trước đó
- `login` (`LoginActivity` + `activity_login.xml`): **PASS** — xem `reports/login-qa-log.md`
- `register` (`MainActivity` + `activity_register.xml`): **PASS**
