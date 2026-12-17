# Design Specification (`register` & `login`)

> **Owner:** `figma-agent`  
> **Viewport:** Android Compact Material 3 (`412 × 915`)

---

## 1. Figma Design Files

| Screen | Figma Link | File Key | Node ID |
| :--- | :--- | :--- | :--- |
| **Đăng ký (`register`)** | [register (node 1:2)](https://www.figma.com/design/DT8H9VvzTitBTruLuJ8Mku?node-id=1-2) | `DT8H9VvzTitBTruLuJ8Mku` | `1:2` |
| **Đăng nhập (`login`)** | [login (node 1:2)](https://www.figma.com/design/MNQgbOQu0kpXpkzYs4GDGZ?node-id=1-2) | `MNQgbOQu0kpXpkzYs4GDGZ` | `1:2` |

---

## 2. Shared Auth Color Tokens (`colors.xml`)

| Token (`colors.xml`) | Hex | Vai trò |
| :--- | :--- | :--- |
| `register_bg` | `#FBFBFF` | Nền màn hình chính (dùng chung Register & Login) |
| `register_surface` | `#FFFFFF` | Nền ô nhập liệu & nút Google |
| `register_primary` | `#4F46E5` | Màu chủ đạo (CTA, focus border, link, checkbox, icon badge) |
| `register_primary_soft` | `#EEF2FF` | Nền App Icon Badge (`44 × 44dp`) |
| `register_on_primary` | `#FFFFFF` | Chữ & ProgressBar trên nút chính |
| `register_on_surface` | `#18181B` | Tiêu đề, nội dung nhập, nút Google |
| `register_on_surface_variant` | `#52525B` | Mô tả, label, chữ điều khoản / ghi nhớ đăng nhập |
| `register_icon_inactive` | `#71717A` | Icon mặc định khi chưa focus |
| `register_placeholder` | `#A1A1AA` | Hint/Placeholder trong ô nhập |
| `register_outline` | `#D4D4D8` | Viền ô nhập mặc định & nút Google |
| `register_outline_variant` | `#E4E4E7` | Đường phân cách *"Hoặc đăng ký/đăng nhập với"* |
| `register_back_btn_bg` | `#F4F4F5` | Nền tròn nút quay lại |
| `register_error` | `#DC2626` | Viền & thông báo lỗi validation |

---

## 3. Typography Scale (Roboto / `sans-serif`)

| Thành phần | Size | Weight | Line Height | Color |
| :--- | :--- | :--- | :--- | :--- |
| Screen Title | `26sp` | Bold (`sans-serif-medium` + bold) | `32sp` | `register_on_surface` |
| Screen Subtitle | `14sp` | Regular | `20sp` | `register_on_surface_variant` |
| Field Label | `12sp` | Medium | `16sp` | `register_on_surface_variant` (focus: `register_primary`) |
| Input Text / Hint | `14sp` | Regular | `20sp` | `register_on_surface` / `register_placeholder` |
| Options Row (Remember / Forgot) | `13sp` | Regular / Medium | `18sp` | `register_on_surface_variant` / `register_primary` |
| Terms Text (Register) | `12.5sp` | Regular (links: Medium) | `18sp` | `register_on_surface_variant` / `register_primary` |
| Primary CTA Button | `15sp` | Medium | `20sp` | `register_on_primary` |
| Divider Label | `12sp` | Regular | `16sp` | `register_on_surface_variant` |
| Google Button | `14sp` | Medium | `20sp` | `register_on_surface` |
| Footer Action Link | `13.5sp` | Regular + Medium link | `20sp` | `register_on_surface_variant` / `register_primary` |

---

## 4. Shape, Spacing & Elevation (Login Screen `activity_login.xml`)
- **Horizontal screen margin:** `24dp`
- **Top padding / Bottom padding:** `8dp` top (cộng status bar inset), `20dp` bottom (cộng navigation bar / IME inset)
- **Back Button (`btnBack`):** `40 × 40dp` circle (`bg_back_button`), `ic_arrow_back` (`20dp`)
- **App Icon Badge:** `44 × 44dp`, corner radius `14dp` (`bg_app_icon_badge`), `marginTop="16dp"`, `ic_log_in` (`22dp`, tint `#4F46E5`)
- **Title (`tvTitle`):** `marginTop="14dp"`, `"Đăng nhập"`
- **Subtitle (`tvSubtitle`):** `marginTop="6dp"`, `"Chào mừng bạn quay trở lại! Vui lòng nhập thông tin để tiếp tục"`
- **Input Box (`TextInputLayout`):** corner radius `12dp`, stroke `1dp` (focus `1.5dp`), `minHeight="48dp"`, label gap `6dp`, field-to-field gap `16dp`
- **Options Row (`cbRememberMe` + `tvForgotPassword`):** `marginTop="14dp"`, checkbox `20dp` tint `#4F46E5`, forgot password link `#4F46E5`
- **Primary Button (`btnLogin`):** `marginTop="24dp"`, height `50dp`, pill radius `25dp`, fill `#4F46E5`, elevation `4dp`
- **Social Divider:** `marginTop="24dp"`, `1dp` `#E4E4E7` lines on both sides with `12dp` horizontal gap around `"Hoặc đăng nhập với"`
- **Google Outlined Button (`btnGoogle`):** `marginTop="20dp"`, height `46dp`, pill radius `23dp`, stroke `1dp` `#D4D4D8`, `iconTint="@null"`
- **Footer (`tvRegisterAction`):** anchored cleanly toward bottom via flexible spacer (`layout_weight="1"`, `minHeight="24dp"`), centered `"Chưa có tài khoản?"` + `"Đăng ký ngay"`

---

## 5. Vector Assets Inventory
- **Dùng chung:** `ic_arrow_back` (`20dp`), `ic_mail`, `ic_lock`, `ic_eye`, `ic_eye_off`, `ic_google` (`18dp`), `selector_password_toggle`
- **Register:** `ic_user_plus` (`22dp`), `ic_user`, `ic_phone`
- **Login (Mới):** `ic_log_in` (`22dp`, stroke `#4F46E5`, width `2`, round lineCap/lineJoin)
