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
│   ├── login/
│   │   ├── LoginActivity.kt             # Màn hình Đăng nhập (ViewBinding + Edge-to-Edge), điều hướng sang HomeActivity
│   │   └── LoginValidator.kt            # Pure Kotlin validation logic & immutable models cho Đăng nhập
│   └── home/
│       ├── HomeActivity.kt              # Màn hình Trang chủ sau đăng nhập (ViewBinding + Edge-to-Edge + BottomNav)
│       └── HomeDashboardLogic.kt        # Pure Kotlin models, greeting/initials formatter, summary & filter logic
└── res/
    ├── color/                           # ColorStateList cho focus stroke, icon tint & bottom navigation
    ├── drawable/                        # Vector drawables (ic_home, ic_bell, ic_log_out, ic_search, ...) & card/pill shapes
    ├── layout/
    │   ├── activity_register.xml        # Layout Material 3 màn hình Đăng ký
    │   ├── activity_login.xml           # Layout Material 3 màn hình Đăng nhập
    │   ├── activity_home.xml            # Layout Material 3 màn hình Trang chủ
    │   └── item_home_activity.xml       # Item card hoạt động gần đây trên màn hình Trang chủ
    ├── menu/
    │   └── menu_home_bottom_nav.xml     # 4 tab điều hướng đáy (Trang chủ, Khám phá, Thông báo, Cá nhân)
    └── values/
        ├── colors.xml                   # Semantic color tokens dùng chung toàn bộ luồng Auth & Home
        ├── strings.xml                  # Toàn bộ chuỗi hiển thị & thông báo lỗi (Register + Login + Home)
        └── themes.xml                   # Theme.Material3.Light.NoActionBar & shared styles
```

## 2. Phân tách trách nhiệm (Separation of Concerns)
- **Presentation Layer (`MainActivity`, `LoginActivity`, `HomeActivity`):**
  - Sử dụng ViewBinding (`ActivityRegisterBinding`, `ActivityLoginBinding`, `ActivityHomeBinding`, `ItemHomeActivityBinding`), không dùng `findViewById`.
  - Áp dụng `enableEdgeToEdge()` và `WindowInsetsCompat` (`systemBars() or ime()`) cho vùng nội dung và thanh điều hướng đáy để không chồng lấn status bar, navigation bar (3-button & gesture) hay bàn phím mềm.
  - Xử lý tương tác tìm kiếm tức thì, lọc chip trạng thái, quick actions, chuyển tab đáy và xác nhận đăng xuất.
- **Domain / Logic Layer (`RegisterValidator`, `LoginValidator`, `HomeDashboardLogic`):**
  - Thuần Kotlin, bất biến (`data class`, `enum class`), không phụ thuộc bất kỳ lớp `android.*` nào.
  - Độc lập hoàn toàn để chạy JUnit unit test nhanh trên local JVM.

## 3. Chiến lược điều hướng (Navigation)

```text
[MainActivity (Đăng ký)]
   ├── Register valid & submit done ──► resetForm() + startActivity(LoginActivity.createIntent(email, fullName, fromRegister = true))
   └── Click "Đăng nhập"            ──► startActivity(LoginActivity.createIntent())

[LoginActivity (Đăng nhập)]
   ├── Click btnBack / "Đăng ký ngay" ──► finish() (trả về MainActivity sạch sẽ)
   ├── Click "Quên mật khẩu?"         ──► MaterialAlertDialog hướng dẫn đặt lại mật khẩu
   └── Login valid & submit done      ──► startActivity(HomeActivity.createIntent(email, displayName, rememberMe)) + CLEAR_TASK

[HomeActivity (Trang chủ)]
   ├── Search / Filter Chips          ──► Lọc danh sách Hoạt động gần đây theo thời gian thực
   ├── Quick Actions / Activity Item  ──► Snackbar / Dialog chi tiết thao tác
   ├── Bottom Navigation Tabs         ──► Chuyển tab Trang chủ / Khám phá / Thông báo / Cá nhân
   └── Click Đăng xuất -> Xác nhận    ──► Quay về LoginActivity (+ CLEAR_TASK, giữ email nếu rememberMe = true)
```

### Intent Contracts
- **`LoginActivity.Companion`:**
  - `EXTRA_EMAIL: String` — Tự động điền email vào `etEmail`.
  - `EXTRA_FULL_NAME: String` — Chuyển tiếp họ tên từ Đăng ký sang Trang chủ sau khi đăng nhập.
  - `EXTRA_FROM_REGISTER: Boolean` — Hiển thị Snackbar chào mừng sau đăng ký.
  - `EXTRA_FROM_LOGOUT: Boolean` — Hiển thị Snackbar *"Đã đăng xuất thành công"* khi quay về từ Home.
- **`HomeActivity.Companion`:**
  - `EXTRA_USER_EMAIL: String` — Email tài khoản đã đăng nhập.
  - `EXTRA_USER_NAME: String` — Tên hiển thị (tùy chọn; nếu trống tự suy ra từ email).
  - `EXTRA_REMEMBER_ME: Boolean` — Trạng thái ghi nhớ phiên đăng nhập.

## 4. Luồng dữ liệu màn hình Trang chủ

```text
LoginActivity (valid login)
   │  HomeActivity.createIntent(email, displayName, rememberMe)
   ▼
HomeActivity.onCreate()
   │  HomeDashboardLogic.buildUserProfile(displayName, email, rememberMe)
   │  HomeDashboardLogic.greetingPeriodForHour(currentHour)
   │  HomeDashboardLogic.calculateSummary(allActivities)
   ▼
Render Header + Hero Summary Card + Quick Actions + Filtered Activity List
   │
   ├──► Search / Filter Chip change -> HomeDashboardLogic.filterActivities(all, query, filter) -> renderActivityList()
   └──► Logout confirm -> startActivity(LoginActivity.createIntent(prefilledEmail if rememberMe, fromLogout = true))
```

## 5. Khả năng mở rộng
Khi tích hợp backend thật (Retrofit / Firebase Auth / Room):
- Bổ sung `AuthRepository`, `HomeRepository` và `HomeViewModel` (`StateFlow<HomeUiState>`), giữ nguyên `HomeDashboardLogic` cho tầng định dạng và lọc dữ liệu thuần túy.
