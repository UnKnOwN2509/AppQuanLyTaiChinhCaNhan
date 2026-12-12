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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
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
    onAvoidImpulseAction: () -> Unit,
    onPauseSplitAction: () -> Unit,
    onPauseCheckOnlyAction: () -> Unit,
    onSimulateOverspend: (Int) -> Unit,
    onSimulateMidnightRollover: () -> Unit,
    onRecordStoryboardStep: (Int) -> Unit,
    onResetDemo: () -> Unit,
    onSubmitFeedback: (String, Int, Int, Int, String, String, String, String, Boolean) -> Unit,
    onShareReport: () -> Unit
) {
    var test1Summary by remember { mutableStateOf<String?>(null) }
    var test1Details by remember { mutableStateOf<List<String>>(emptyList()) }
    var inAppHeadsUpBank by remember { mutableStateOf<String?>(null) }
    var activeSceneNote by remember { mutableStateOf<String?>(null) }

    var testerName by remember { mutableStateOf("") }
    var usefulness by remember { mutableFloatStateOf(5f) }
    var easeOfUse by remember { mutableFloatStateOf(5f) }
    var emotion by remember { mutableFloatStateOf(4f) }
    var wouldRecommend by remember { mutableStateOf(true) }
    var keepDoing by remember { mutableStateOf("") }
    var stopDoing by remember { mutableStateOf("") }
    var tryNext by remember { mutableStateOf("") }
    var feedbackSavedMsg by remember { mutableStateOf<String?>(null) }

    fun runTwentySampleTest() {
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
    }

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
                        text = "Tạo mẫu & Kiểm thử (Tư duy Thiết kế • EDP)",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "Nhập vai Bảng phân cảnh (4. PROTOTYPE), kiểm chứng 4 khối EDP và thu thập Lưới phản hồi 4 ô (5. TEST).",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCBD5E1)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onResetDemo()
                                test1Summary = null
                                test1Details = emptyList()
                                inAppHeadsUpBank = null
                                activeSceneNote = null
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Khôi phục mẫu", color = Color.White, style = MaterialTheme.typography.labelSmall)
                        }
                        Button(
                            onClick = onShareReport,
                            colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Xuất báo cáo Test", style = MaterialTheme.typography.labelSmall)
                        }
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
                            text = BudgetCalculator.buildCognitivePauseMessage(uiState.snapshot),
                            color = TextDark,
                            fontWeight = FontWeight.Medium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(
                                onClick = {
                                    onAvoidImpulseAction()
                                    inAppHeadsUpBank = null
                                    activeSceneNote = "Đã ghi nhận 1 lần [Giữ lại tiền] thành công!"
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Giữ lại tiền", style = MaterialTheme.typography.labelSmall)
                            }
                            Button(
                                onClick = {
                                    onPauseSplitAction()
                                    inAppHeadsUpBank = null
                                    activeSceneNote = "Đã bật chế độ [Trả hộ / Chia tiền] treo 24h."
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Trả hộ", style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(
                                onClick = {
                                    onPauseCheckOnlyAction()
                                    inAppHeadsUpBank = null
                                    activeSceneNote = "Đã bật Cooldown 10 phút [Chỉ xem số dư]."
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Xem số dư", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Pha 4 PROTOTYPE: Bang phan canh nhap vai 4 canh (Storyboard)
        item {
            TestSectionCard(
                title = "Bảng phân cảnh nhập vai (4. PROTOTYPE)",
                description = "Tiến độ kịch bản: ${uiState.metrics.storyboardStepsCompleted}/4 cảnh. Bấm từng cảnh để đóng vai tân sinh viên trải nghiệm:"
            ) {
                StoryboardRow(
                    step = 1,
                    title = "Cảnh 1: Đầu tháng nhận trợ cấp 4,5tr",
                    dialogue = "\"Bố mẹ vừa gửi 4,5tr, trừ trọ 2tr còn bao nhiêu tiêu mỗi ngày?\"",
                    buttonLabel = "Chạy Cảnh 1",
                    completed = uiState.metrics.storyboardStepsCompleted >= 1,
                    onClick = {
                        onResetDemo()
                        onSimulateNotification(
                            "com.mbmobile",
                            "MB Bank",
                            "TK 0987****12 GD: +4.500.000 VND Bo me chuyen tro cap dau thang"
                        )
                        onRecordStoryboardStep(1)
                        activeSceneNote = "Cảnh 1: Đã nhận +4,5tr và bật thẻ tách chi cố định ở tab Pin ngày."
                    }
                )
                StoryboardRow(
                    step = 2,
                    title = "Cảnh 2: Mở MB Bank chuẩn bị quét QR trà sữa",
                    dialogue = "\"Còn 3 ngày cuối tháng, uống ly 55k có lố cơm không?\"",
                    buttonLabel = "Chạy Cảnh 2",
                    completed = uiState.metrics.storyboardStepsCompleted >= 2,
                    onClick = {
                        onTriggerCognitivePause("MB Bank")
                        inAppHeadsUpBank = "MB Bank"
                        onRecordStoryboardStep(2)
                        activeSceneNote = "Cảnh 2: Đã bật Khoảng dừng nhận thức ở mép trên! Chọn [Giữ lại tiền] hoặc [Trả hộ]."
                    }
                )
                StoryboardRow(
                    step = 3,
                    title = "Cảnh 3: Lỡ tiêu vượt 150% cùng CLB -> Qua 00:00",
                    dialogue = "\"Hôm qua lỡ tiêu lố, sáng nay app có báo đỏ mắng mình không?\"",
                    buttonLabel = "Chạy Cảnh 3",
                    completed = uiState.metrics.storyboardStepsCompleted >= 3,
                    onClick = {
                        onSimulateOverspend(150)
                        onSimulateMidnightRollover()
                        onRecordStoryboardStep(3)
                        activeSceneNote = "Cảnh 3: Đã vượt 150% & qua 00:00 — hệ thống tự san đều nhẹ, định mức hôm nay vẫn > 0."
                    }
                )
                StoryboardRow(
                    step = 4,
                    title = "Cảnh 4: Kiểm chứng bộ lọc 20 mẫu (10 GD + 10 rác)",
                    dialogue = "\"App có bắt nhầm tin nhắn OTP hay quảng cáo Shopee không?\"",
                    buttonLabel = "Chạy Cảnh 4",
                    completed = uiState.metrics.storyboardStepsCompleted >= 4,
                    onClick = {
                        runTwentySampleTest()
                        onRecordStoryboardStep(4)
                        activeSceneNote = "Cảnh 4: Đã chạy kiểm chứng 20 mẫu thông báo tự động."
                    }
                )
                if (!activeSceneNote.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = activeSceneNote!!,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }
            }
        }

        // Kiem thu ky thuat EDP (4 Khoi)
        item {
            TestSectionCard(
                title = "Kiểm thử chức năng EDP (4 khối kỹ thuật)",
                description = "Chạy nhanh từng phép thử đơn lẻ cho Khối 1 (Regex lọc nhiễu), Khối 2 (Pin), Khối 3 (Điểm chạm) và Khối 4 (Cân bằng 00:00)."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { runTwentySampleTest() },
                        colors = ButtonDefaults.buttonColors(containerColor = SafeGreen),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Test 20 mẫu Regex", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = {
                            onTriggerCognitivePause("MoMo")
                            inAppHeadsUpBank = "MoMo"
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFAE2070)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Thử mở MoMo", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            onSimulateNotification("com.VCB", "Vietcombank", "SD TK 1029**** -35.000 VND Com trua")
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("-35k (Vàng)", color = CautionAmber, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = { onSimulateOverspend(150) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Vượt 150%", color = SoftAlertOrange, style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = onSimulateMidnightRollover,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Qua 00:00", color = SafeGreen, style = MaterialTheme.typography.labelSmall)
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

        // Pha 5 TEST: Luoi chup phan hoi 4 o & Danh gia nguyen mau
        item {
            TestSectionCard(
                title = "Lưới chụp phản hồi & Đánh giá (5. TEST)",
                description = "Ghi nhận phản hồi từ 5–10 tân sinh viên dùng thử theo tiêu chí đánh giá nguyên mẫu (Chức năng, Sử dụng, Thẩm mỹ) và Lưới phản hồi 4 ô."
            ) {
                OutlinedTextField(
                    value = testerName,
                    onValueChange = { testerName = it },
                    label = { Text("Tên / Hồ sơ người thử (VD: An - SV năm nhất)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                ScoreSlider("Chức năng & Hữu ích (1–5)", usefulness) { usefulness = it }
                ScoreSlider("Khả năng sử dụng / Dễ hiểu (1–5)", easeOfUse) { easeOfUse = it }
                ScoreSlider("Thẩm mỹ & Cảm xúc thoải mái (1–5)", emotion) { emotion = it }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Sẵn sàng giới thiệu cho bạn cùng phòng?",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = TextDark
                    )
                    Switch(
                        checked = wouldRecommend,
                        onCheckedChange = { wouldRecommend = it }
                    )
                }

                OutlinedTextField(
                    value = keepDoing,
                    onValueChange = { keepDoing = it },
                    label = { Text("Điểm thích / Tiếp tục làm (Keep)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = stopDoing,
                    onValueChange = { stopDoing = it },
                    label = { Text("Điểm chưa ổn / Cần bỏ (Stop)") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = tryNext,
                    onValueChange = { tryNext = it },
                    label = { Text("Đề xuất tinh chỉnh / Muốn thử (Try)") },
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
                            tryNext,
                            keepDoing,
                            stopDoing,
                            tryNext,
                            wouldRecommend
                        )
                        testerName = ""
                        keepDoing = ""
                        stopDoing = ""
                        tryNext = ""
                        wouldRecommend = true
                        feedbackSavedMsg = "Đã lưu vào Lưới phản hồi (${uiState.feedbackList.size + 1} lượt đánh giá)!"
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
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "${fb.testerName} • Chức năng ${fb.usefulnessScore}/5 • Dễ dùng ${fb.easeOfUseScore}/5 • Thẩm mỹ ${fb.emotionScore}/5" +
                            if (fb.wouldRecommend) " • Giới thiệu: Có" else " • Giới thiệu: Chưa",
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextDark
                    )
                    if (fb.keepDoing.isNotBlank()) {
                        Text(text = "+ Tiếp tục: ${fb.keepDoing}", style = MaterialTheme.typography.bodySmall, color = SafeGreen)
                    }
                    if (fb.stopDoing.isNotBlank()) {
                        Text(text = "- Cần sửa: ${fb.stopDoing}", style = MaterialTheme.typography.bodySmall, color = SoftAlertOrange)
                    }
                    val tryText = fb.tryNext.ifBlank { fb.suggestion }
                    if (tryText.isNotBlank()) {
                        Text(text = "💡 Muốn thử: $tryText", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun StoryboardRow(
    step: Int,
    title: String,
    dialogue: String,
    buttonLabel: String,
    completed: Boolean,
    onClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (completed) Color(0xFFF0FDF4) else Color(0xFFF8FAFC)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                Text(
                    text = if (completed) "✓ $title" else "$step. $title",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (completed) SafeGreen else TextDark
                )
                Text(
                    text = dialogue,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            OutlinedButton(onClick = onClick, shape = RoundedCornerShape(10.dp)) {
                Text(buttonLabel, style = MaterialTheme.typography.labelSmall)
            }
        }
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
