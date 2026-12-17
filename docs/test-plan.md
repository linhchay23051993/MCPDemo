# Automated Test Plan

> **Owner:** `test-agent`  
> **Test Suites:**
> - `app/src/test/java/com/example/mcpdemo/register/RegisterValidatorTest.kt`
> - `app/src/test/java/com/example/mcpdemo/login/LoginValidatorTest.kt`
> - `app/src/test/java/com/example/mcpdemo/ExampleUnitTest.kt`  
> **Gradle Task:** `:app:testDebugUnitTest`

---

## 1. Ma trận ca kiểm thử — Đăng ký (`RegisterValidatorTest`)

| ID | Test Case | Đầu vào | Kết quả mong đợi | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| TC-REG-01 | Form hợp lệ chuẩn | Tên, email, SĐT `0912 345 678`, mật khẩu 11 ký tự khớp, đã tick điều khoản | `isValid = true`, không có lỗi | PASS |
| TC-REG-02 | SĐT định dạng `+84` có dấu cách & gạch nối | `+84 912-345-678` | `isValid = true`, `phoneError = null` | PASS |
| TC-REG-03 | Toàn bộ trường để trống & chưa tick điều khoản | Chuỗi rỗng / khoảng trắng, `isTermsAccepted = false` | Toàn bộ trả về lỗi `EMPTY` và `isTermsError = true` | PASS |
| TC-REG-04 | Dữ liệu sai định dạng & vi phạm biên | Tên 1 ký tự, email sai, SĐT 5 số, mật khẩu 7 ký tự, xác nhận khác mật khẩu | Trả đúng `TOO_SHORT`, `INVALID_FORMAT`, `MISMATCH` | PASS |

---

## 2. Ma trận ca kiểm thử — Đăng nhập (`LoginValidatorTest`)

| ID | Test Case | Đầu vào | Kết quả mong đợi | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| TC-LOG-01 | Happy Path: Email và mật khẩu hợp lệ | `nguyenvana@example.com`, `Password123`, `rememberMe = true` | `isValid = true`, `emailError = null`, `passwordError = null` | PASS |
| TC-LOG-02 | Variant & Boundary: Email có khoảng trắng + dấu `+`, mật khẩu đúng 8 ký tự | `"  user+demo@sub.example.vn  "`, `"12345678"` | `isValid = true`, không có lỗi | PASS |
| TC-LOG-03 | Empty / Blank: Email toàn khoảng trắng & mật khẩu rỗng | `"   "`, `""` | `isValid = false`, `LoginEmailError.EMPTY`, `LoginPasswordError.EMPTY` | PASS |
| TC-LOG-04 | Invalid Email Formats | Thiếu `@`, thiếu TLD, thiếu local part, chứa dấu cách, hai dấu `@` | `isValid = false`, `LoginEmailError.INVALID_FORMAT`, `passwordError = null` | PASS |
| TC-LOG-05 | Boundary Password Short (`min - 1`) | Email hợp lệ, mật khẩu 7 ký tự (`"1234567"`) | `isValid = false`, `emailError = null`, `LoginPasswordError.TOO_SHORT` | PASS |
| TC-LOG-06 | Combined Errors | Email sai (`"bad-email"`) + mật khẩu ngắn (`"short"`) | `isValid = false`, báo đồng thời `INVALID_FORMAT` và `TOO_SHORT` | PASS |

---

## 3. Baseline Sanity (`ExampleUnitTest`)

| ID | Test Case | Đầu vào | Kết quả mong đợi | Trạng thái |
| :--- | :--- | :--- | :--- | :--- |
| TC-BASE-01 | Sanity arithmetic | `2 + 2` | `4` | PASS |

---

## 4. Kết quả chạy gần nhất
- **Command:** `:app:testDebugUnitTest`
- **Result:** `11 passed, 0 skipped, 0 failed`
- **Artifact:** Xem thêm tại `reports/latest-test-summary.md`
