package com.tdcn.luongngay.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tdcn.luongngay.data.AppUiState
import com.tdcn.luongngay.domain.BudgetCalculator
import com.tdcn.luongngay.ui.theme.CautionAmberBg
import com.tdcn.luongngay.ui.theme.PrimaryBlue
import com.tdcn.luongngay.ui.theme.SafeGreen
import com.tdcn.luongngay.ui.theme.SafeGreenBg
import com.tdcn.luongngay.ui.theme.TextDark
import com.tdcn.luongngay.ui.theme.TextMuted
import java.util.Locale

@Composable
fun StartupMvpScreen(
    uiState: AppUiState,
    onRecordFakeDoorInterest: (String) -> Unit,
    onShareReport: () -> Unit
) {
    var selectedCanvasTab by remember { mutableIntStateOf(0) }
    var selectedPlan by remember {
        mutableStateOf(
            uiState.metrics.fakeDoorSelectedPlan.ifBlank { "15.000đ / tháng" }
        )
    }

    val metrics = uiState.metrics
    val feedbacks = uiState.feedbackList
    val avgScoreText = if (feedbacks.isEmpty()) {
        "—"
    } else {
        val avg = feedbacks.map { (it.usefulnessScore + it.easeOfUseScore + it.emotionScore) / 3.0 }.average()
        String.format(Locale.US, "%.1f/5", avg)
    }
    val (decisionTitle, decisionDesc) = BudgetCalculator.computeLearningDecision(metrics, feedbacks)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header: Khai niem MVP & Vong lap Xay dung - Do luong - Hoc hoi
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E3A8A))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Khởi nghiệp ĐMST • Vòng lặp Xây dựng – Đo lường – Học hỏi",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Loại hình: MVP Đơn tính năng (kiểm chứng hành vi giữ tiền) + MVP Cổng giả (kiểm chứng nhu cầu gói Plus cho BMC).",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFDBEAFE)
                    )
                }
            }
        }

        // 1. Do luong (Measure) & Hoc hoi (Learn)
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "1. Đo lường & Học hỏi từ MVP thực tế",
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricTile(
                            label = "Khoảng dừng đã bật",
                            value = "${metrics.pauseTriggeredCount}",
                            accent = PrimaryBlue,
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Lần [Giữ lại tiền]",
                            value = "${metrics.impulseAvoidedCount}",
                            accent = SafeGreen,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        MetricTile(
                            label = "Phản hồi UAT",
                            value = "${feedbacks.size} ($avgScoreText)",
                            accent = Color(0xFF7C3AED),
                            modifier = Modifier.weight(1f)
                        )
                        MetricTile(
                            label = "Cổng giả gói Plus",
                            value = "${metrics.fakeDoorClicksCount} lượt",
                            accent = Color(0xFFD97706),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (feedbacks.size >= 3) SafeGreenBg else CautionAmberBg
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Quyết định vòng lặp: $decisionTitle",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextDark
                            )
                            Text(
                                text = decisionDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextDark
                            )
                        }
                    }
                }
            }
        }

        // 2. Kiem chung Mo hinh kinh doanh: Fake Door MVP
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "2. Cổng giả (Fake Door MVP) • Lương Ngày Plus",
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = "Bản Sinh viên: Miễn phí 0đ trọn đời cho 4 tính năng cốt lõi (giải quyết rào cản phí 79k/tháng của đối thủ).",
                        style = MaterialTheme.typography.bodySmall,
                        color = SafeGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Thử nghiệm mức độ sẵn sàng chi trả cho gói nâng cao:\n" +
                            "• Gửi tổng kết ẩn danh cuối tuần cho phụ huynh (không lộ chi tiết từng món)\n" +
                            "• Hũ tiết kiệm mục tiêu (về quê, mua giáo trình, đóng học phí)\n" +
                            "• Xuất báo cáo chi tiêu cuối tháng",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("15.000đ / tháng", "99.000đ / năm").forEach { plan ->
                            val isSelected = selectedPlan == plan
                            if (isSelected) {
                                Button(
                                    onClick = { selectedPlan = plan },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(plan, style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { selectedPlan = plan },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(plan, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                    Button(
                        onClick = { onRecordFakeDoorInterest(selectedPlan) },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tôi quan tâm / Đăng ký trải nghiệm sớm")
                    }
                    if (metrics.fakeDoorInterested) {
                        Text(
                            text = "Cảm ơn bạn! Hệ thống đã ghi nhận lượt quan tâm ($selectedPlan) để kiểm chứng dòng doanh thu BMC — hoàn toàn KHÔNG thu tiền thật.",
                            style = MaterialTheme.typography.bodySmall,
                            color = PrimaryBlue,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // 3. Khung Giai phap Gia tri (VPC), BMC 9 o & So sanh UVP
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "3. Khung Giá trị (VPC) & Mô hình Kinh doanh (BMC)",
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("VPC", "BMC 9 ô", "So sánh UVP").forEachIndexed { idx, label ->
                            if (selectedCanvasTab == idx) {
                                Button(
                                    onClick = { selectedCanvasTab = idx },
                                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                }
                            } else {
                                OutlinedButton(
                                    onClick = { selectedCanvasTab = idx },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(label, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }

                    when (selectedCanvasTab) {
                        0 -> {
                            CanvasBlock(
                                title = "Hồ sơ khách hàng (Tân sinh viên tự lập)",
                                body = "• Việc cần làm: Sống đủ tới cuối tháng, giữ hòa nhập bạn bè khi ăn nhóm.\n" +
                                    "• Nỗi đau: Ảo tưởng giàu đầu tháng, quét QR không xót tiền, ngại ghi tay & sợ app khóa ví.\n" +
                                    "• Lợi ích kỳ vọng: Biết ngay hôm nay tiêu được bao nhiêu, bảo mật cục bộ."
                            )
                            CanvasBlock(
                                title = "Bản đồ giá trị (Lương Ngày MVP)",
                                body = "• Sản phẩm: App Android + Widget Pin tài chính + Khoảng dừng trước QR.\n" +
                                    "• Thuốc giảm đau: Tự đọc thông báo cục bộ (Zero-friction), nút [Trả hộ], cân bằng 00:00 không phán xét.\n" +
                                    "• Yếu tố tạo lợi ích: Quy đổi ra suất cơm cuối tháng, miễn phí cho sinh viên."
                            )
                        }
                        1 -> {
                            CanvasBlock(
                                title = "Khách hàng & Giải pháp giá trị",
                                body = "• Phân khúc KH: Tân sinh viên ĐH tại Hà Nội (chính), phụ huynh hỗ trợ con (thứ cấp).\n" +
                                    "• Giải pháp giá trị: Trợ lý hành vi thời gian thực trước khi quét QR, offline-first.\n" +
                                    "• Kênh & Quan hệ: CLB sinh viên, ký túc xá, Google Play, tự phục vụ + cộng đồng thử nghiệm."
                            )
                            CanvasBlock(
                                title = "Hạ tầng & Năng lực tài chính",
                                body = "• Hoạt động & Nguồn lực: Tinh chỉnh Regex đa ngân hàng, UX nhẹ, xử lý cục bộ.\n" +
                                    "• Đối tác: Cộng tác viên CLB sinh viên, nhóm cố vấn khởi nghiệp.\n" +
                                    "• Chi phí & Doanh thu: Chi phí server ~0đ (xử lý trên máy); doanh thu Freemium gói Plus (15k/tháng) & tài trợ tài chính sinh viên minh bạch."
                            )
                        }
                        else -> {
                            CanvasBlock(
                                title = "Lợi thế cạnh tranh khác biệt (UVP)",
                                body = "• So với Money Lover / Payhay: Có lớp TIỀN KIỂM ngay khi mở app bank trước lúc quét QR và miễn phí 0đ.\n" +
                                    "• So với Safe to Spend 365: Tự động gom đa ngân hàng Việt Nam, không cần nhập tay.\n" +
                                    "• So với one sec: Kết nối trực tiếp số dư an toàn & quy đổi suất cơm thay vì chỉ đếm thở."
                            )
                        }
                    }

                    Button(
                        onClick = onShareReport,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Xuất số liệu MVP cho Báo cáo cuối kỳ")
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(text = value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = accent)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        }
    }
}

@Composable
private fun CanvasBlock(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC))
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodySmall, color = TextDark)
            Text(text = body, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
    }
}
