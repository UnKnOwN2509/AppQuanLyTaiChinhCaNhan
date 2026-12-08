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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.tdcn.luongngay.data.AppUiState
import com.tdcn.luongngay.domain.BudgetCalculator
import com.tdcn.luongngay.domain.NotificationParser
import com.tdcn.luongngay.domain.ParseResult
import com.tdcn.luongngay.ui.theme.CautionAmber
import com.tdcn.luongngay.ui.theme.PrimaryBlue
import com.tdcn.luongngay.ui.theme.SafeGreen
import com.tdcn.luongngay.ui.theme.SafeGreenBg
import com.tdcn.luongngay.ui.theme.SoftAlertOrange
import com.tdcn.luongngay.ui.theme.TextDark
import com.tdcn.luongngay.ui.theme.TextMuted
import kotlin.math.roundToInt

@Composable
fun MvpLabScreen(
    uiState: AppUiState,
    onSimulateNotification: (String, String, String) -> ParseResult,
    onTriggerCognitivePause: (String) -> Unit,
    onPauseSplitAction: () -> Unit,
    onPauseCheckOnlyAction: () -> Unit,
    onSimulateOverspend: (Int) -> Unit,
    onSimulateMidnightRollover: () -> Unit,
    onResetDemo: () -> Unit,
    onSubmitFeedback: (String, Int, Int, Int, String) -> Unit
) {
    var test1Summary by remember { mutableStateOf<String?>(null) }
    var test1Details by remember { mutableStateOf<List<String>>(emptyList()) }
    var inAppHeadsUpBank by remember { mutableStateOf<String?>(null) }

    var testerName by remember { mutableStateOf("") }
    var usefulness by remember { mutableFloatStateOf(5f) }
    var easeOfUse by remember { mutableFloatStateOf(5f) }
    var emotion by remember { mutableFloatStateOf(4f) }
    var suggestion by remember { mutableStateOf("") }
    var feedbackSavedMsg by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8FAFC))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A))
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Phòng Lab MVP & Kiểm thử (Design Thinking / EDP)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Chạy trực tiếp 4 kịch bản kiểm thử chức năng & thu thập phản hồi UAT theo vòng lặp Xây dựng – Đo lường – Học hỏi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                    OutlinedButton(
                        onClick = {
                            onResetDemo()
                            test1Summary = null
                            test1Details = emptyList()
                            inAppHeadsUpBank = null
                        }
                    ) {
                        Text("Khôi phục dữ liệu mẫu ban đầu", color = Color.White)
                    }
                }
            }
        }

        // Mo phong Heads-up ngay trong app de demo duoc ca tren may ao khong bat thong bao
        if (inAppHeadsUpBank != null) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SafeGreenBg)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Khoảng dừng nhận thức • $inAppHeadsUpBank",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF14532D)
                        )
                        Text(
                            text = "Hôm nay bạn còn ${BudgetCalculator.formatVnd(uiState.snapshot.todayRemainingVnd)} an toàn " +
                                "(~ ${BudgetCalculator.formatMeals(uiState.snapshot.mealEquivalent)} suất cơm cuối tháng)",
                            color = TextDark,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    onPauseSplitAction()
                                    inAppHeadsUpBank = null
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Trả hộ / Chia tiền", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    onPauseCheckOnlyAction()
                                    inAppHeadsUpBank = null
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Chỉ xem số dư", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Test 1: 20 thong bao (10 giao dich + 10 nhieu)
        item {
            TestSectionCard(
                title = "Test 1: Bộ lọc Regex & Chặn nhiễu (20 mẫu)",
                description = "Gửi 10 thông báo biến động số dư (MB, VCB, BIDV, Techcombank, ACB, MoMo, ZaloPay) + 10 tin nhiễu (OTP, quảng cáo, chat)."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            val samples = NotificationParser.buildTwentyTestNotifications()
                            var validMatched = 0
                            var noiseBlocked = 0
                            val logs = mutableListOf<String>()
                            samples.forEach { sample ->
                                val res = onSimulateNotification(sample.packageName, sample.title, sample.text)
                                val ok = when (res) {
                                    is ParseResult.ValidTransaction -> {
                                        if (sample.expectedValid) validMatched++
                                        "[NHẬN] ${res.record.bankName}: ${BudgetCalculator.formatVnd(res.record.amountVnd)}"
                                    }
                                    is ParseResult.FilteredNoise -> {
                                        if (!sample.expectedValid) noiseBlocked++
                                        "[CHẶN] ${sample.title}: ${res.reason}"
                                    }
                                }
                                logs.add(ok)
                            }
                            test1Summary = "Kết quả: Nhận diện đúng $validMatched/10 giao dịch thật • Chặn $noiseBlocked/10 tin nhiễu"
                            test1Details = logs
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Chạy 20 mẫu tự động")
                    }
                    OutlinedButton(
                        onClick = {
                            onSimulateNotification(
                                "com.mbmobile",
                                "MB Bank",
                                "TK 0987****12 GD: +4.500.000 VND Tro cap dau thang tu gia dinh"
                            )
                        }
                    ) {
                        Text("+4.5tr Đầu tháng")
                    }
                }
                if (test1Summary != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = test1Summary!!,
                        fontWeight = FontWeight.Bold,
                        color = SafeGreen,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (test1Details.isNotEmpty()) {
            items(test1Details.take(6)) { line ->
                Text(
                    text = line,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (line.startsWith("[NHẬN]")) SafeGreen else TextMuted,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )
            }
        }

        // Test 2 & 3: Diem cham & Pin tai chinh
        item {
            TestSectionCard(
                title = "Test 2 & 3: Pin tài chính & Mở App Ngân hàng",
                description = "Kích hoạt thông báo Heads-up thực tế (< 1.5s) và kiểm tra đổi màu Pin trên App + Widget màn hình chính."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onTriggerCognitivePause("MB Bank")
                            inAppHeadsUpBank = "MB Bank"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Giả lập mở MB Bank", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = {
                            onTriggerCognitivePause("MoMo")
                            inAppHeadsUpBank = "MoMo"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFAE2070)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Giả lập mở MoMo", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSimulateNotification("com.VCB", "Vietcombank", "SD TK 1029**** -35.000 VND Com trua")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("-35k (Vàng)", color = CautionAmber)
                    }
                    OutlinedButton(
                        onClick = {
                            onSimulateNotification("com.mservice.momotransfer", "MoMo", "Thanh toán -45.000đ Tra sua")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("-45k (Cam/Đỏ)", color = SoftAlertOrange)
                    }
                }
            }
        }

        // Test 4: Vuot chi 150% & Tu dong can bang luc 00:00
        item {
            TestSectionCard(
                title = "Test 4: Chi vượt 150% & Cân bằng lúc 00:00",
                description = "Kiểm chứng cơ chế 'Không phán xét': chia đều khoản vượt chi Delta cho các ngày còn lại, giữ định mức mới > 0."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSimulateOverspend(150) },
                        colors = ButtonDefaults.buttonColors(containerColor = SoftAlertOrange),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("1. Chi vượt 150%", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = onSimulateMidnightRollover,
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("2. Qua 00:00 hôm sau", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Vong lap MVP: Thu thap phan hoi UAT (Evaluation Map)
        item {
            TestSectionCard(
                title = "Vòng lặp MVP: Lưới thu thập phản hồi (UAT)",
                description = "Ghi nhận đánh giá từ 5–10 tân sinh viên dùng thử theo 3 tiêu chí: Hữu ích, Dễ dùng, Cảm xúc."
            ) {
                OutlinedTextField(
                    value = testerName,
                    onValueChange = { testerName = it },
                    label = { Text("Tên bạn sinh viên thử nghiệm") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(6.dp))
                ScoreSlider("Tính hữu ích (1–5)", usefulness) { usefulness = it }
                ScoreSlider("Tính dễ sử dụng (1–5)", easeOfUse) { easeOfUse = it }
                ScoreSlider("Cảm xúc thoải mái (1–5)", emotion) { emotion = it }
                OutlinedTextField(
                    value = suggestion,
                    onValueChange = { suggestion = it },
                    label = { Text("Đề xuất tinh chỉnh cho vòng lặp sau") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = {
                        onSubmitFeedback(
                            testerName,
                            usefulness.roundToInt(),
                            easeOfUse.roundToInt(),
                            emotion.roundToInt(),
                            suggestion
                        )
                        testerName = ""
                        suggestion = ""
                        feedbackSavedMsg = "Đã lưu phản hồi UAT (${uiState.feedbackList.size + 1} lượt đánh giá)!"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Lưu phản hồi Evaluation Map")
                }
                if (feedbackSavedMsg != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = feedbackSavedMsg!!, style = MaterialTheme.typography.bodySmall, color = SafeGreen)
                }
            }
        }

        items(uiState.feedbackList, key = { it.id }) { fb ->
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "${fb.testerName} • Hữu ích ${fb.usefulnessScore}/5 • Dễ dùng ${fb.easeOfUseScore}/5 • Cảm xúc ${fb.emotionScore}/5",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDark
                    )
                    if (fb.suggestion.isNotBlank()) {
                        Text(text = "Góp ý: ${fb.suggestion}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun TestSectionCard(
    title: String,
    description: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = TextDark)
            Text(text = description, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Spacer(modifier = Modifier.height(4.dp))
            content()
        }
    }
}

@Composable
private fun ScoreSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Text(
            text = "$label: ${value.roundToInt()}/5",
            style = MaterialTheme.typography.labelMedium,
            color = TextDark
        )
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 1f..5f,
            steps = 3
        )
    }
}
