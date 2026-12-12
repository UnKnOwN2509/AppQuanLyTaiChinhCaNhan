# Lương Ngày (SafeSpend MVP) — Ứng dụng Android Quản lý Chi tiêu Cá nhân

Prototype/MVP Android được xây dựng cân bằng theo nội dung cốt lõi của cả 2 học phần bổ trợ:

1. **Tư duy Công nghệ & Thiết kế Kỹ thuật (Design Thinking 5 pha & EDP 9 bước)**:
   - Bám sát POV cho **tân sinh viên năm nhất sống tự lập tại Hà Nội**, thanh toán QR không tiền mặt.
   - Thiết kế luồng **Trust-first Onboarding** (xem trước định mức ngày theo mức trợ cấp), giao diện trực quan **Pin tài chính**, **Bảng phân cảnh nhập vai 4 cảnh (4. PROTOTYPE)**, bộ 4 bài kiểm thử chức năng EDP và **Lưới chụp phản hồi 4 ô + Đánh giá nguyên mẫu (5. TEST)**.

2. **Đổi mới Sáng tạo & Khởi nghiệp (Lean Startup MVP, Build–Measure–Learn, VPC & BMC)**:
   - Triển khai **MVP Đơn tính năng** (kiểm chứng hành vi giữ tiền tại thời điểm chuẩn bị quét QR qua nút `[Giữ lại tiền]`) kết hợp **MVP Cổng giả (Fake Door — Lương Ngày Plus)** để đo mức độ quan tâm và sẵn sàng chi trả cho Mô hình kinh doanh (BMC).
   - Theo dõi trực tiếp vòng lặp **Xây dựng – Đo lường – Học hỏi** (số lần bật khoảng dừng, lần giữ lại tiền, lượt quan tâm gói Plus, quyết định `Persevere / Iterate / Pivot`), tích hợp **VPC / BMC 9 ô / So sánh UVP** và xuất báo cáo số liệu cho báo cáo cuối kỳ.

## 1. Cấu trúc dự án

- `SafeSpendAndroid/` — Dự án Android gốc (**Kotlin + Jetpack Compose + Material 3**, `minSdk = 28` / Android 9.0+).
  - `domain/NotificationParser.kt` — **Khối 1**: Bộ lọc nhiễu (chặn OTP, quảng cáo, tin nhắn cá nhân) & Regex trích xuất biến động số dư (`+/-` VND) từ MB Bank, Vietcombank, BIDV, Techcombank, ACB, MoMo, ZaloPay + bộ 20 mẫu kiểm thử tự động.
  - `domain/BudgetCalculator.kt` — **Khối 1, 2, 4 & Lean Startup**: Tính định mức an toàn mỗi ngày, quy đổi `suất cơm cuối tháng` (mặc định 30.000đ/suất), ngưỡng Pin tài chính (`>50%` Xanh, `20–50%` Vàng, `<20%` Cam/Đỏ dịu), Burn-rate, chuỗi ngày an toàn, tái cân bằng không phán xét lúc `00:00` và tổng hợp quyết định vòng lặp MVP.
  - `service/BankNotificationListenerService.kt` — Đọc thông báo biến động số dư cục bộ trên máy (Offline-first).
  - `service/BankAppMonitorService.kt` & `notification/CognitivePauseNotifier.kt` — **Khối 3**: Theo dõi mở app ngân hàng bằng `UsageStatsManager`, đẩy **Heads-up Notification** ở mép trên màn hình (không che mã QR) kèm 3 nút `[Giữ lại tiền]`, `[Trả hộ / Chia tiền]` (treo 24h) và `[Chỉ xem số dư]` (Cooldown 10 phút).
  - `widget/FinancialBatteryWidgetProvider.kt` — **Khối 2**: Home Screen Widget **"Pin tài chính"** cập nhật real-time (tương thích Android 9.0+).
  - `worker/MidnightRecalibrationWorker.kt` — **Khối 4**: Chạy định kỳ lúc 00:05 sáng hôm sau để san đều khoản vượt chi (Delta) và gửi tổng kết nhẹ nhàng.
  - `ui/screens/` — 5 màn hình chính:
    - `OnboardingScreen.kt` (Trust-first Shield + xem nhanh định mức ngày theo mức trợ cấp),
    - `HomeDashboardScreen.kt` (Pin tài chính, Burn-rate, mô phỏng quét QR nhanh, quản lý khoản Trả hộ 24h),
    - `ShieldMonitorScreen.kt` (Bật/tắt lá chắn, xem trước & kích hoạt nhanh thông báo nổi, quản lý danh sách ngân hàng),
    - `MvpLabScreen.kt` (**Tab Thử nghiệm — TDCN & TKKT**: Bảng phân cảnh 4 cảnh, 4 test kỹ thuật EDP, Lưới chụp phản hồi 4 ô),
    - `StartupMvpScreen.kt` (**Tab Khởi nghiệp — ĐMST&KN**: Vòng lặp Xây dựng – Đo lường – Học hỏi, Cổng giả Fake Door Plus, VPC / BMC 9 ô / UVP & xuất báo cáo).
  - `app/src/test/java/com/tdcn/luongngay/BudgetAndParserTest.kt` — JUnit unit tests cho logic tính định mức, lọc nhiễu Regex, chuỗi an toàn và vòng lặp MVP.
- `prototype-preview.html` — Bản mô phỏng tương tác trực tiếp trên trình duyệt (đầy đủ cả 4 tab để demo nhanh khi trình chiếu).

## 2. Cách mở & build file `.APK` trên Android Studio

1. Mở **Android Studio** -> chọn **Open** -> trỏ tới thư mục `c:\App_TDCN_DMST\SafeSpendAndroid`.
2. Chờ Gradle Sync hoàn tất.
3. Chọn **Run ▶** để chạy trực tiếp trên điện thoại Android / Emulator, hoặc vào **Build -> Build Bundle(s) / APK(s) -> Build APK(s)** để xuất file `.apk` (`app/build/outputs/apk/debug/app-debug.apk`).
4. Khi trình diễn trên máy ảo hoặc thiết bị chưa có giao dịch ngân hàng thật:
   - Dùng cụm nút **Mô phỏng quét QR nhanh** ngay trên tab **Pin ngày**, hoặc
   - Dùng **Bảng phân cảnh 4 cảnh** ở tab **Thử nghiệm** và theo dõi số liệu học hỏi + Cổng giả ở tab **Khởi nghiệp**.
