# Home QA Visual Evidence & Verification Log

> **Feature:** `home` (`HomeActivity` + `activity_home.xml` + `item_home_activity.xml`) & luồng `LoginActivity (login)` → `HomeActivity (home)` ↔ Đăng xuất  
> **Target Device:** `emulator-5554` (Pixel 7 Pro, 3-Button Navigation)  
> **Date:** 2026-12-17  
> **Verdict:** **PASS**

---

## 1. Đối chiếu trực quan: Figma vs Emulator

| Thiết kế Figma (`home`, node `1:2`) | Giao diện thực tế trên Emulator (`Pixel 7 Pro`) |
| :---: | :---: |
| ![Figma Home Design](screenshots/home/01-figma-home.png) | ![Emulator Home Screen](screenshots/home/02-emulator-home-default.png) |

**Nhận xét đối chiếu:**
- Khớp sát 1:1 với bản thiết kế Figma `home` (bảng màu `#FBFBFF`, `#4F46E5`, `#EEF2FF`, `#FFFFFF`, `#ECFDF5` / `#059669`, `#FFFBEB` / `#D97706`, `#FEF2F2` / `#DC2626`), tỷ lệ icon, bo góc (`12dp`, `16dp`, `20dp`, `999dp`) và phân cấp chữ.
- Avatar badge tròn `NA`, lời chào theo khung giờ (`Chào buổi chiều,`), tên hiển thị `Nguyen Van A`, email `nguyen.van.a@example.com`, badge `Ghi nhớ: Có` và thống kê `4 / 2 / 2` hiển thị sắc nét.
- Edge-to-Edge xử lý chuẩn: Header thoáng dưới status bar; Bottom Navigation Bar (`Trang chủ`, `Khám phá`, `Thông báo`, `Cá nhân`) với pill indicator `#EEF2FF` nằm hoàn toàn phía trên thanh điều hướng 3 nút, không bị chồng lấn.
- Đã khắc phục 1 điểm nhỏ trong vòng kiểm tra: bổ sung `android:defaultFocusHighlightEnabled="false"` cho `NestedScrollView` để tránh nền phủ xám khi chuyển màn bằng phím `Enter` từ bàn phím cứng.

---

## 2. Kiểm thử tương tác trên Emulator

| Trạng thái lọc chip *"Hoàn thành"* | Hộp thoại xác nhận Đăng xuất |
| :---: | :---: |
| ![Emulator Home Filtered](screenshots/home/03-emulator-home-filtered.png) | ![Emulator Home Logout Dialog](screenshots/home/04-emulator-home-logout-dialog.png) |

**Chi tiết kịch bản đã chạy:**
1. **Đăng nhập → Trang chủ:** Nhập `nguyen.van.a@example.com` & `Password123` trên `LoginActivity` → bấm **Đăng nhập** → tự động điều hướng vào `HomeActivity` (`CLEAR_TASK`), hiển thị đúng avatar `NA`, tên `Nguyen Van A`, email và thống kê `4 / 2 / 2`.
2. **Lọc danh sách theo trạng thái:** Chạm chip **Hoàn thành** → chip chuyển nền `#4F46E5`, bộ đếm cập nhật `4 mục` → `2 mục`, chỉ còn 2 hoạt động hoàn thành.
3. **Đăng xuất → Quay lại Đăng nhập:** Chạm nút **Đăng xuất** góc trên phải → mở hộp thoại *"Đăng xuất tài khoản?"* → xác nhận **Đăng xuất** quay về `LoginActivity` với email đã điền sẵn (do `rememberMe = true`) và thông báo đăng xuất sạch sẽ.
4. **Logcat:** 0 crash, 0 `FATAL EXCEPTION`, 0 `InflateException`.
