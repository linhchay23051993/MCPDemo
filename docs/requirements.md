# Product Requirements Document (PRD)

> **Owner:** `product-agent`  
> **Active Features:** Màn hình Đăng ký (`register`), Màn hình Đăng nhập (`login`) & Màn hình Trang chủ (`home`)  
> **Platform:** Android (minSdk 24, targetSdk 37, Material 3)

---

## Phần A: Màn hình Đăng ký tài khoản (`register`)

### 1. Mục tiêu tính năng
Cho phép người dùng mới tạo tài khoản nhanh chóng trên thiết bị Android thông qua biểu mẫu đăng ký trực quan (hỗ trợ kiểm tra hợp lệ dữ liệu tức thì) hoặc đăng ký nhanh qua Google. Sau khi đăng ký thành công, hệ thống tự động điều hướng người dùng sang màn hình **Đăng nhập** kèm email vừa đăng ký.

### 2. Danh sách thành phần giao diện
1. **Top App Bar:** Nút quay lại (`btnBack`).
2. **Header:** Biểu tượng tạo tài khoản (`ic_user_plus`), tiêu đề *"Tạo tài khoản"*, mô tả ngắn.
3. **Biểu mẫu nhập liệu:**
   - **Họ và tên** (`etFullName`): Văn bản viết hoa chữ cái đầu.
   - **Email** (`etEmail`): Định dạng email.
   - **Số điện thoại** (`etPhone`): Bàn phím số điện thoại.
   - **Mật khẩu** (`etPassword`): Ẩn ký tự kèm nút bật/tắt hiển thị mật khẩu.
   - **Xác nhận mật khẩu** (`etConfirmPassword`): Ẩn ký tự kèm nút bật/tắt hiển thị mật khẩu.
4. **Điều khoản sử dụng:** Checkbox đồng ý *"Tôi đồng ý với Điều khoản dịch vụ và Chính sách bảo mật"* với 2 liên kết bấm mở dialog xem nội dung.
5. **Hành động chính:** Nút **Đăng ký** (`btnRegister`) có trạng thái loading khi gửi.
6. **Đăng ký thay thế:** Đường phân cách *"Hoặc đăng ký với"* và nút **Tiếp tục với Google** (`btnGoogle`).
7. **Điều hướng phụ:** Dòng *"Đã có tài khoản? Đăng nhập"* (`tvLoginAction`) chuyển trực tiếp sang màn hình **Đăng nhập**.

### 3. Quy tắc kiểm tra hợp lệ (Register Validation Rules)

| Trường | Quy tắc | Thông báo lỗi |
| :--- | :--- | :--- |
| Họ và tên | Không rỗng, sau `trim()` tối thiểu 2 ký tự | *"Vui lòng nhập họ và tên"* / *"Họ và tên phải có ít nhất 2 ký tự"* |
| Email | Không rỗng, khớp định dạng email chuẩn | *"Vui lòng nhập email"* / *"Định dạng email không hợp lệ"* |
| Số điện thoại | Không rỗng, chuẩn di động Việt Nam (`0xxxxxxxxx` hoặc `+84xxxxxxxxx`, 10 chữ số) | *"Vui lòng nhập số điện thoại"* / *"Số điện thoại Việt Nam không hợp lệ (gồm 10 chữ số)"* |
| Mật khẩu | Không rỗng, tối thiểu 8 ký tự | *"Vui lòng nhập mật khẩu"* / *"Mật khẩu phải có ít nhất 8 ký tự"* |
| Xác nhận mật khẩu | Không rỗng, trùng khớp với Mật khẩu | *"Vui lòng xác nhận mật khẩu"* / *"Mật khẩu xác nhận không khớp"* |
| Điều khoản | Bắt buộc phải được chọn (`checked = true`) | *"Bạn cần đồng ý với Điều khoản dịch vụ và Chính sách bảo mật"* |

---

## Phần B: Màn hình Đăng nhập (`login`)

### 1. Mục tiêu tính năng
Cho phép người dùng đã có tài khoản (hoặc vừa hoàn tất đăng ký từ màn hình Đăng ký) xác thực vào ứng dụng bằng **Email** và **Mật khẩu**, hỗ trợ tùy chọn *Ghi nhớ đăng nhập*, *Quên mật khẩu*, đăng nhập nhanh qua **Google**, và quay lại màn hình **Đăng ký**.

### 2. Luồng điều hướng (Navigation Flow)
1. **Từ Đăng ký -> Đăng nhập (Sau khi đăng ký thành công):**
   - Khi người dùng gửi biểu mẫu Đăng ký hợp lệ và hoàn tất trạng thái loading, màn hình Đăng ký reset form và tự động mở `LoginActivity`.
   - Truyền `EXTRA_EMAIL` (email vừa đăng ký) và `EXTRA_REGISTERED_NAME` / `EXTRA_FROM_REGISTER = true`.
   - `LoginActivity` tự động điền sẵn ô Email, focus vào ô Mật khẩu và hiển thị Snackbar thông báo *"Đăng ký thành công! Vui lòng đăng nhập."*
2. **Từ Đăng ký -> Đăng nhập (Nút phụ):**
   - Nhấn liên kết *"Đăng nhập"* (`tvLoginAction`) ở chân màn hình Đăng ký để chuyển ngay sang `LoginActivity`.
3. **Từ Đăng nhập -> Đăng ký:**
   - Nhấn nút quay lại (`btnBack`) hoặc liên kết *"Đăng ký ngay"* (`tvRegisterAction`) ở chân màn hình Đăng nhập để quay về màn hình Đăng ký.

### 3. Danh sách thành phần giao diện (`activity_login.xml`)
1. **Top App Bar:** Nút quay lại hình tròn `40 × 40dp` (`btnBack`, `ic_arrow_back`).
2. **Header:**
   - App Icon Badge `44 × 44dp` bo góc `14dp` chứa icon đăng nhập (`ic_log_in`).
   - Tiêu đề (`tvTitle`): *"Đăng nhập"*.
   - Mô tả (`tvSubtitle`): *"Chào mừng bạn quay trở lại! Vui lòng nhập thông tin để tiếp tục"*.
3. **Biểu mẫu đăng nhập:**
   - **Email** (`tvLabelEmail`, `tilEmail`, `etEmail`): Leading icon `ic_mail`, hint *"example@email.com"*, `imeOptions="actionNext"`.
   - **Mật khẩu** (`tvLabelPassword`, `tilPassword`, `etPassword`): Leading icon `ic_lock`, nút bật/tắt ẩn hiện mật khẩu (`selector_password_toggle`), hint *"Nhập mật khẩu"*, `imeOptions="actionDone"`.
4. **Tùy chọn phụ (Options Row):**
   - Trái: Checkbox *"Ghi nhớ đăng nhập"* (`cbRememberMe`, mặc định được chọn).
   - Phải: Liên kết *"Quên mật khẩu?"* (`tvForgotPassword`) mở hộp thoại hướng dẫn khôi phục mật khẩu.
5. **Hành động chính:** Nút **Đăng nhập** (`btnLogin`, pill `50dp`) kèm `progressLogin` hiển thị trạng thái *"Đang đăng nhập…"* khi đang xử lý.
6. **Đăng nhập thay thế:** Đường phân cách *"Hoặc đăng nhập với"* và nút **Tiếp tục với Google** (`btnGoogle`).
7. **Điều hướng phụ:** Dòng *"Chưa có tài khoản?"* + liên kết *"Đăng ký ngay"* (`tvRegisterAction`).

### 4. Quy tắc kiểm tra hợp lệ (Login Validation Rules)

| Trường | Quy tắc | Thông báo lỗi |
| :--- | :--- | :--- |
| Email | Không rỗng sau `trim()`, khớp định dạng email chuẩn (`^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$`) | *"Vui lòng nhập email"* / *"Định dạng email không hợp lệ"* |
| Mật khẩu | Không rỗng, tối thiểu 8 ký tự | *"Vui lòng nhập mật khẩu"* / *"Mật khẩu phải có ít nhất 8 ký tự"* |

### 5. Trạng thái UI (UI States)
- **Default:** Các ô nhập có viền `#D4D4D8`, icon `#71717A`, label `#52525B`.
- **Focused:** Ô đang nhập chuyển viền `1.5dp`, icon và label sang màu primary `#4F46E5`.
- **Error:** Hiển thị thông báo lỗi đỏ `#DC2626` bên dưới trường lỗi, tự focus & cuộn tới trường lỗi đầu tiên; lỗi tự biến mất ngay khi người dùng chỉnh sửa nội dung.
- **Loading:** Vô hiệu hóa `btnLogin` và `btnGoogle`, đổi chữ nút thành *"Đang đăng nhập…"*, hiện `progressLogin`.
- **Success:** Ẩn loading, điều hướng trực tiếp sang màn hình **Trang chủ (`HomeActivity`)** kèm email, tên hiển thị (nếu có) và trạng thái `rememberMe` (`CLEAR_TASK`).

### 6. Tiêu chí nghiệm thu (Acceptance Criteria — Login)
- [x] Giao diện màn hình Đăng nhập khớp đặc tả thiết kế Figma `login` (đồng bộ phong cách Material 3 với màn hình Đăng ký).
- [x] Sau khi đăng ký thành công ở màn hình Đăng ký, ứng dụng tự động chuyển sang màn hình Đăng nhập, điền sẵn email vừa đăng ký và hiển thị thông báo chào mừng.
- [x] Nhấn *"Đăng nhập"* ở chân màn hình Đăng ký chuyển sang màn hình Đăng nhập; nhấn *"Đăng ký ngay"* hoặc nút quay lại ở màn hình Đăng nhập quay về màn hình Đăng ký.
- [x] Focus ô nhập đổi màu viền, icon và label sang `#4F46E5`; chỉnh sửa trường đang lỗi sẽ xóa lỗi tức thì.
- [x] Gửi form rỗng hoặc sai định dạng hiển thị đúng thông báo lỗi và tự focus vào trường lỗi đầu tiên.
- [x] Gửi form hợp lệ hiển thị trạng thái loading rồi chuyển trực tiếp sang màn hình Trang chủ (`HomeActivity`).
- [x] Nút bật/tắt mật khẩu hoạt động chính xác; *"Quên mật khẩu?"* mở dialog hỗ trợ; *"Tiếp tục với Google"* hiển thị Snackbar phản hồi.
- [x] Nội dung hiển thị gọn gàng với Edge-to-Edge, không bị che bởi status bar, thanh điều hướng (3 nút hoặc cử chỉ) hay bàn phím ảo.

---

## Phần C: Màn hình Trang chủ sau đăng nhập (`home`)

### 1. Mục tiêu tính năng
Cung cấp màn hình Trang chủ (`HomeActivity`) trực quan, hiện đại theo chuẩn Material 3 ngay sau khi người dùng đăng nhập thành công. Người dùng có thể xem nhanh thông tin phiên đăng nhập, tổng quan công việc, tìm kiếm & lọc hoạt động gần đây theo trạng thái, truy cập các tiện ích nhanh, chuyển đổi tab điều hướng đáy và đăng xuất an toàn quay lại màn hình Đăng nhập.

### 2. Luồng điều hướng (Navigation Flow)
1. **Từ Đăng nhập -> Trang chủ:**
   - Sau khi `LoginActivity` xác thực thành công và kết thúc trạng thái loading, ứng dụng mở `HomeActivity` kèm `EXTRA_USER_EMAIL`, `EXTRA_USER_NAME` (tùy chọn từ màn hình Đăng ký) và `EXTRA_REMEMBER_ME`, với cờ `FLAG_ACTIVITY_NEW_TASK or FLAG_ACTIVITY_CLEAR_TASK` để không quay ngược lại màn hình Đăng nhập khi bấm Back.
2. **Từ Trang chủ -> Đăng xuất -> Đăng nhập:**
   - Người dùng nhấn nút Đăng xuất (`btnLogout`) ở thanh trên cùng hoặc trong hộp thoại thông tin tài khoản (tab *Cá nhân*).
   - Hiển thị `MaterialAlertDialog` xác nhận: *"Đăng xuất tài khoản?"*.
   - Nếu chọn **Đăng xuất**: xóa phiên và mở `LoginActivity` (`CLEAR_TASK`, tự điền lại email nếu `rememberMe == true`, kèm Snackbar *"Đã đăng xuất thành công"*).

### 3. Danh sách thành phần giao diện (`activity_home.xml`)
1. **Header Bar:**
   - Trái: Avatar tròn `44 × 44dp` (`tvAvatarInitials`, nền `#EEF2FF`, chữ viết tắt `#4F46E5`), lời chào theo khung giờ (`tvGreeting`: sáng/chiều/tối) và tên hiển thị (`tvUserName`).
   - Phải: Nút thông báo tròn `40 × 40dp` (`btnNotification`, icon `ic_bell` + chấm đỏ chưa đọc `vNotificationDot`) và nút đăng xuất tròn `40 × 40dp` (`btnLogout`, nền `#FEF2F2`, icon `ic_log_out` màu `#DC2626`).
2. **Hero Overview Card (`cardHeroSummary`, nền `#4F46E5`, bo góc `20dp`):**
   - Hàng trên: Badge trạng thái *"Đang hoạt động"* (chấm xanh `#10B981`) và badge *"Ghi nhớ: Có / Không"*.
   - Email người dùng (`tvUserEmail`).
   - Đường kẻ mờ phân cách và 3 cột thống kê: **Tổng công việc** (`tvStatTotal`), **Hoàn thành** (`tvStatCompleted`), **Đang xử lý** (`tvStatInProgress`).
3. **Thanh tìm kiếm (`etSearch`, nền `#FFFFFF`, bo góc `12dp`, viền `#E4E4E7`):**
   - Leading icon `ic_search`, hint *"Tìm kiếm hoạt động…"*, nút xóa nhanh (`btnClearSearch`) hiện khi có nội dung.
4. **Tiện ích nhanh (4 nút trong lưới ngang đều nhau):**
   - **Tạo mới** (`btnActionCreate`, `ic_plus_circle`, badge `#EEF2FF`)
   - **Lịch trình** (`btnActionSchedule`, `ic_calendar`, badge `#ECFDF5`)
   - **Báo cáo** (`btnActionReport`, `ic_bar_chart`, badge `#FFFBEB`)
   - **Cài đặt** (`btnActionSettings`, `ic_settings`, badge `#F4F4F5`)
5. **Hoạt động gần đây:**
   - Tiêu đề *"Hoạt động gần đây"* + số lượng hiển thị (`tvActivityCount`).
   - 3 nút lọc trạng thái: **Tất cả** (`chipFilterAll`), **Hoàn thành** (`chipFilterCompleted`), **Đang xử lý** (`chipFilterInProgress`).
   - Danh sách thẻ hoạt động (`llActivityList`, mỗi item dùng `item_home_activity.xml`) gồm icon trạng thái, tiêu đề, mô tả + thời gian và nhãn trạng thái màu ngữ nghĩa.
   - Trạng thái rỗng (`tvEmptyActivities`): *"Không tìm thấy hoạt động phù hợp"* khi từ khóa hoặc bộ lọc không có kết quả.
6. **Bottom Navigation Bar (`bottomNav`):**
   - 4 mục: **Trang chủ**, **Khám phá**, **Thông báo**, **Cá nhân** — đồng bộ indicator `#EEF2FF` và màu active `#4F46E5`, hỗ trợ đầy đủ bottom system bar inset cho cả thanh điều hướng 3 nút lẫn cử chỉ.

### 4. Quy tắc nghiệp vụ (`HomeDashboardLogic`)
- **Lời chào theo khung giờ (`greetingPeriodForHour`):** `05–11` -> Buổi sáng, `12–17` -> Buổi chiều, các giờ còn lại (`18–23`, `00–04`) -> Buổi tối.
- **Tên hiển thị (`resolveDisplayName`):** Ưu tiên `explicitName.trim()`; nếu trống thì tách phần trước `@` của email theo `.`, `_`, `-`, `+` và viết hoa chữ cái đầu từng từ; nếu vẫn rỗng trả về `"Người dùng"`.
- **Chữ viết tắt Avatar (`resolveInitials`):** Lấy ký tự đầu của từ đầu và từ cuối (viết hoa); nếu chỉ có 1 từ thì lấy tối đa 2 ký tự đầu; nếu trống trả về `"U"`.
- **Thống kê (`calculateSummary`):** Đếm chính xác tổng số, số `COMPLETED`, số `IN_PROGRESS`.
- **Tìm kiếm & lọc (`filterActivities`):** Lọc theo `ActivityFilter` (`ALL`, `COMPLETED`, `IN_PROGRESS`) kết hợp tìm kiếm không phân biệt hoa thường trên cả `title` và `subtitle` (tự `trim()` query).

### 5. Tiêu chí nghiệm thu (Acceptance Criteria — Home)
- [x] Đăng nhập hợp lệ từ `LoginActivity` tự động chuyển sang `HomeActivity` hiển thị đúng tên, chữ viết tắt avatar, email và trạng thái ghi nhớ đăng nhập.
- [x] Giao diện `HomeActivity` khớp thiết kế Figma `home` (bảng màu Indigo `#4F46E5`, nền `#FBFBFF`, card trắng bo góc, khoảng cách hài hòa).
- [x] Tìm kiếm theo từ khóa và chuyển đổi 3 bộ lọc (*Tất cả / Hoàn thành / Đang xử lý*) cập nhật danh sách chính xác tức thì, có hiển thị trạng thái rỗng khi không khớp.
- [x] 4 tiện ích nhanh, nút thông báo và 4 tab Bottom Navigation phản hồi mượt mà.
- [x] Bấm Đăng xuất mở hộp thoại xác nhận; xác nhận đăng xuất quay về `LoginActivity` sạch sẽ.
- [x] Edge-to-Edge hiển thị chuẩn xác: header không đè status bar, Bottom Navigation không bị thanh điều hướng 3 nút hoặc cử chỉ che khuất, không crash trong logcat.
