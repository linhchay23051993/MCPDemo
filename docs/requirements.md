# Product Requirements Document (PRD)

> **Owner:** `product-agent`  
> **Active Features:** Màn hình Đăng ký (`register`) & Màn hình Đăng nhập (`login`)  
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
- **Success:** Ẩn loading, hiển thị `MaterialAlertDialog` xác nhận đăng nhập thành công (hiển thị email và trạng thái ghi nhớ đăng nhập).

### 6. Tiêu chí nghiệm thu (Acceptance Criteria)
- [x] Giao diện màn hình Đăng nhập khớp đặc tả thiết kế Figma `login` (đồng bộ phong cách Material 3 với màn hình Đăng ký).
- [x] Sau khi đăng ký thành công ở màn hình Đăng ký, ứng dụng tự động chuyển sang màn hình Đăng nhập, điền sẵn email vừa đăng ký và hiển thị thông báo chào mừng.
- [x] Nhấn *"Đăng nhập"* ở chân màn hình Đăng ký chuyển sang màn hình Đăng nhập; nhấn *"Đăng ký ngay"* hoặc nút quay lại ở màn hình Đăng nhập quay về màn hình Đăng ký.
- [x] Focus ô nhập đổi màu viền, icon và label sang `#4F46E5`; chỉnh sửa trường đang lỗi sẽ xóa lỗi tức thì.
- [x] Gửi form rỗng hoặc sai định dạng hiển thị đúng thông báo lỗi và tự focus vào trường lỗi đầu tiên.
- [x] Gửi form hợp lệ hiển thị trạng thái loading rồi mở dialog xác nhận đăng nhập thành công.
- [x] Nút bật/tắt mật khẩu hoạt động chính xác; *"Quên mật khẩu?"* mở dialog hỗ trợ; *"Tiếp tục với Google"* hiển thị Snackbar phản hồi.
- [x] Nội dung hiển thị gọn gàng với Edge-to-Edge, không bị che bởi status bar, thanh điều hướng (3 nút hoặc cử chỉ) hay bàn phím ảo.
