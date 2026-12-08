# Lương Ngày (SafeSpend MVP) — Ứng dụng Android Quản lý Chi tiêu Cá nhân

Prototype/MVP Android được xây dựng bám sát tài liệu thiết kế của 2 học phần:
- **Tư duy Công nghệ (EDP 9 bước & Design Thinking 5 pha)**: Tập trung vào đối tượng tân sinh viên năm nhất sống tự lập tại Hà Nội, thanh toán QR không tiền mặt.
- **Đổi mới Sáng tạo & Khởi nghiệp (MVP & Vòng lặp Xây dựng – Đo lường – Học hỏi)**: Tối giản tính năng cốt lõi để kiểm chứng giá trị nhanh và thu thập phản hồi UAT.

## 1. Cấu trúc dự án

- `SafeSpendAndroid/` — Dự án Android gốc (**Kotlin + Jetpack Compose + Material 3**, `minSdk = 28` / Android 9.0+).
  - `domain/NotificationParser.kt` — **Khối 1**: Bộ lọc nhiễu (chặn OTP, quảng cáo, tin nhắn cá nhân) & Regex trích xuất biến động số dư (`+/-` VND) từ MB Bank, Vietcombank, BIDV, Techcombank, ACB, MoMo, ZaloPay + bộ 20 mẫu kiểm thử tự động.
  - `domain/BudgetCalculator.kt` — **Khối 1, 2, 4**: Tính định mức an toàn mỗi ngày, quy đổi `suất cơm cuối tháng` (mặc định 30.000đ/suất), ngưỡng Pin tài chính (`>50%` Xanh, `20–50%` Vàng, `<20%` Cam/Đỏ dịu), Burn-rate, và thuật toán **tái cân bằng không phán xét** khi chi vượt định mức.
  - `service/BankNotificationListenerService.kt` — Đọc thông báo biến động số dư cục bộ trên máy (Offline-first).
  - `service/BankAppMonitorService.kt` & `notification/CognitivePauseNotifier.kt` — **Khối 3**: Theo dõi mở app ngân hàng bằng `UsageStatsManager`, đẩy **Heads-up Notification** ở mép trên màn hình (không che mã QR) kèm 2 nút `[Trả hộ / Chia tiền]` (treo 24h) và `[Chỉ xem số dư]` (Cooldown 10 phút).
  - `widget/FinancialBatteryWidgetProvider.kt` — **Khối 2**: Home Screen Widget **"Pin tài chính"** cập nhật real-time.
  - `worker/MidnightRecalibrationWorker.kt` — **Khối 4**: Chạy định kỳ lúc 00:05 sáng hôm sau để san đều khoản vượt chi (Delta) và gửi tổng kết nhẹ nhàng.
  - `ui/screens/` — 4 màn hình chính: `OnboardingScreen` (Trust-first Shield), `HomeDashboardScreen`, `ShieldMonitorScreen`, `MvpLabScreen` (chạy 4 Test Case & ghi nhận Evaluation Map).
  - `app/src/test/java/com/tdcn/luongngay/BudgetAndParserTest.kt` — JUnit unit tests cho toàn bộ 4 khối logic.
- `prototype-preview.html` — Bản mô phỏng tương tác trực tiếp trên trình duyệt (dùng để trải nghiệm/demo ngay lập tức trên Windows khi chưa cài Android Studio).

## 2. Cách build file `.APK` trên Android Studio

1. Cài đặt **Android Studio** (hoặc JDK 17 + Android SDK).
2. Mở thư mục `c:\App TDCN_DMST\SafeSpendAndroid` trong Android Studio (`File -> Open`).
3. Chờ Gradle Sync hoàn tất.
4. Chọn **Run ▶** để chạy trực tiếp trên điện thoại Android / Emulator, hoặc vào **Build -> Build Bundle(s) / APK(s) -> Build APK(s)** để xuất file `.apk` cài đặt lên điện thoại Android 9.0+.
5. Khi chạy lần đầu, có thể vào ngay tab **Demo & Test** trong app để trình diễn đủ 4 kịch bản kiểm thử mà không cần chờ giao dịch ngân hàng thật.
