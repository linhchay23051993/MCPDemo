# Database & Data Model Specification

> **Owner:** `product-agent`

---

## 1. Trạng thái lưu trữ hiện tại
- **Local Database (Room / SQLite):** Chưa yêu cầu cho phạm vi màn hình Đăng ký và Đăng nhập hiện tại (form xác thực đầu vào và mô phỏng luồng xác thực cục bộ).
- **Preferences / DataStore:** Chưa yêu cầu lưu bền vững; trạng thái `rememberMe` được giữ trong bộ nhớ phiên làm việc hiện tại.

## 2. Mô hình dữ liệu trong bộ nhớ (In-Memory Models)

### 2.1. Luồng Đăng ký (`com.example.mcpdemo.register`)

#### `RegisterForm`
| Field | Type | Mô tả |
| :--- | :--- | :--- |
| `fullName` | `String` | Họ và tên người dùng nhập |
| `email` | `String` | Địa chỉ email |
| `phone` | `String` | Số điện thoại (được chuẩn hóa bỏ dấu cách/gạch nối qua `normalizePhone`) |
| `password` | `String` | Mật khẩu (không log ra logcat, không lưu plain-text) |
| `confirmPassword` | `String` | Xác nhận mật khẩu |
| `isTermsAccepted` | `Boolean` | Trạng thái đồng ý Điều khoản & Chính sách bảo mật |

#### `RegisterValidationResult`
Chứa kết quả lỗi theo từng trường dưới dạng typed enum (`FullNameError`, `EmailError`, `PhoneError`, `PasswordError`, `ConfirmPasswordError`, `isTermsError`) cùng thuộc tính tính toán `isValid: Boolean`.

---

### 2.2. Luồng Đăng nhập (`com.example.mcpdemo.login`)

#### `LoginForm`
| Field | Type | Mô tả |
| :--- | :--- | :--- |
| `email` | `String` | Địa chỉ email đăng nhập (được `trim()` khi kiểm tra) |
| `password` | `String` | Mật khẩu đăng nhập (tối thiểu 8 ký tự, không log ra logcat) |
| `rememberMe` | `Boolean` | Trạng thái chọn *"Ghi nhớ đăng nhập"* |

#### `LoginValidationResult`
| Field | Type | Mô tả |
| :--- | :--- | :--- |
| `emailError` | `LoginEmailError?` | `EMPTY`, `INVALID_FORMAT` hoặc `null` |
| `passwordError` | `LoginPasswordError?` | `EMPTY`, `TOO_SHORT` hoặc `null` |
| `isValid` | `Boolean` | Thuộc tính tính toán: `emailError == null && passwordError == null` |

## 3. Hướng mở rộng khi tích hợp Backend / Room
- Ánh xạ `RegisterForm` sang DTO `RegisterRequest(fullName, email, normalizedPhone, password)` và `LoginForm` sang `LoginRequest(email, password)`.
- Lưu `accessToken` / `refreshToken` an toàn trong EncryptedSharedPreferences / Android Keystore khi `rememberMe == true` (tuyệt đối không lưu mật khẩu dạng plain-text ở local DB).
