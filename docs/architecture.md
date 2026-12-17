# Architecture Document

> **Owner:** `product-agent` & `android-agent`  
> **UI Stack:** Android XML Views + Material 3 + ViewBinding + Kotlin

---

## 1. Cấu trúc module & package

```text
app/src/main/
├── java/com/example/mcpdemo/
│   ├── MainActivity.kt                  # Màn hình Đăng ký (ViewBinding), điều hướng sang LoginActivity
│   ├── register/
│   │   └── RegisterValidator.kt         # Pure Kotlin validation logic & immutable models cho Đăng ký
│   └── login/
│       ├── LoginActivity.kt             # Màn hình Đăng nhập (ViewBinding + Edge-to-Edge)
│       └── LoginValidator.kt            # Pure Kotlin validation logic & immutable models cho Đăng nhập
└── res/
    ├── color/                           # ColorStateList cho focus stroke & icon tint (dùng chung)
    ├── drawable/                        # Vector drawables (ic_log_in, ic_mail, ic_lock, ...) & ripple shapes
    ├── layout/
    │   ├── activity_register.xml        # Layout Material 3 màn hình Đăng ký
    │   └── activity_login.xml           # Layout Material 3 màn hình Đăng nhập
    └── values/
        ├── colors.xml                   # Semantic color tokens dùng chung toàn bộ luồng Auth
        ├── strings.xml                  # Toàn bộ chuỗi hiển thị & thông báo lỗi (Register + Login)
        └── themes.xml                   # Theme.Material3.Light.NoActionBar & shared input styles
```

## 2. Phân tách trách nhiệm (Separation of Concerns)
- **Presentation Layer (`MainActivity` + `activity_register.xml`, `LoginActivity` + `activity_login.xml`):**
  - Sử dụng ViewBinding (`ActivityRegisterBinding`, `ActivityLoginBinding`), không dùng `findViewById`.
  - Áp dụng `enableEdgeToEdge()` và `WindowInsetsCompat` (`systemBars() or ime()`) trên `NestedScrollView` để đảm bảo an toàn với status bar, navigation bar (3-button & gesture) và bàn phím mềm.
  - Xử lý focus highlight cho label, xóa lỗi tức thì khi nhập liệu, hiển thị trạng thái loading qua `lifecycleScope` với `kotlin.time.Duration`.
- **Domain / Validation Layer (`RegisterValidator`, `LoginValidator`):**
  - Thuần Kotlin, bất biến (`data class`, `enum class`), không phụ thuộc bất kỳ lớp `android.*` nào.
  - Độc lập hoàn toàn để chạy JUnit unit test nhanh trên local JVM.

## 3. Chiến lược điều hướng (Navigation)

```text
[MainActivity (Đăng ký)]
   ├── Register valid & submit done ──► resetForm() + startActivity(LoginActivity.createIntent(email, fromRegister = true))
   └── Click "Đăng nhập"            ──► startActivity(LoginActivity.createIntent())

[LoginActivity (Đăng nhập)]
   ├── Click btnBack / "Đăng ký ngay" ──► finish() (trả về MainActivity sạch sẽ)
   ├── Click "Quên mật khẩu?"         ──► MaterialAlertDialog hướng dẫn đặt lại mật khẩu
   └── Login valid & submit done      ──► MaterialAlertDialog xác nhận đăng nhập thành công
```

### Intent Contract (`LoginActivity.Companion`)
- `EXTRA_EMAIL: String` — Tự động điền email vào `etEmail` khi chuyển từ màn hình Đăng ký.
- `EXTRA_FROM_REGISTER: Boolean` — Khi `true`, hiển thị Snackbar thông báo *"Đăng ký thành công! Vui lòng đăng nhập."* và focus vào ô mật khẩu.
- Factory method `LoginActivity.createIntent(context, prefilledEmail, fromRegister)` giúp đảm bảo an toàn kiểu và tránh magic key rải rác.

## 4. Luồng dữ liệu màn hình Đăng nhập

```text
User Input (activity_login.xml)
   │
   ▼
LoginActivity.attemptLogin()
   │  builds immutable LoginForm(email, password, rememberMe)
   ▼
LoginValidator.validate(form)
   │  returns LoginValidationResult
   ├──► Invalid -> renderValidationErrors() + focusFirstErrorField()
   └──► Valid   -> setSubmittingState(true) -> async submit (800ms) -> Success Dialog
```

## 5. Khả năng mở rộng
Khi tích hợp backend thật (Retrofit / Firebase Auth):
- Bổ sung `AuthRepository` và `LoginViewModel` (`StateFlow<LoginUiState>`), giữ nguyên `LoginValidator` cho tầng kiểm tra hợp lệ đầu vào.
- Bổ sung màn hình đích `HomeActivity` thay cho dialog xác nhận đăng nhập thành công.
