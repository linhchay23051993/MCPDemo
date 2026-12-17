---
description: Always-on project guidelines and mandatory Git push confirmation rule for MCPDemo.
---

# MCPDemo Workspace Rules

## Mandatory Rule: Ask Before Pushing Code
Sau khi hoàn tất mọi thay đổi mã nguồn (**thêm chức năng, fix bug, refactor, cập nhật UI/tài nguyên/cấu hình...**) và chạy xong **unit test** (cũng như QA nếu có):
1. **KHÔNG** tự động chạy `git push`.
2. **LUÔN LUÔN** hỏi người dùng đúng 1 câu xác nhận:
   > **Bạn có muốn push code không? (Yes / No)**
3. Xử lý kết quả:
   - Nếu người dùng chọn **Yes** (hoặc đồng ý): kiểm tra `git status`, commit với thông điệp rõ ràng và chạy `git push`.
   - Nếu người dùng chọn **No** (hoặc từ chối): **KHÔNG** push code, giữ nguyên thay đổi ở máy local.
4. Ngoại lệ duy nhất: người dùng đã yêu cầu commit & push trực tiếp trong cùng prompt.

## Additional Project Rules
Follow all rules defined under `.agents/rules/`:
- `.agents/rules/git-rules.md` — Git commit & push confirmation workflow
- `.agents/rules/project-rules.md` — Documentation gates, naming, Gradle hygiene, and quality gates
- `.agents/rules/java-rules.md` — Kotlin/Java coding standards and lifecycle safety
- `.agents/rules/ui-rules.md` — Material 3 XML layout, Figma parity, and edge-to-edge rules
- `.agents/rules/testing-rules.md` — Automated unit test standards and coverage matrix
