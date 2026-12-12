package com.tdcn.luongngay.model

enum class TransactionType {
    INCOME,
    EXPENSE
}

enum class TransactionStatus {
    PERSONAL,
    PENDING_SPLIT,
    SETTLED_SPLIT
}

enum class BatteryLevel {
    SAFE,       // > 50%
    CAUTION,    // 20% - 50%
    OVER_LIMIT  // < 20% hoac am
}

data class BankAppConfig(
    val packageName: String,
    val displayName: String,
    val enabled: Boolean = true
)

data class TransactionRecord(
    val id: String,
    val bankName: String,
    val packageName: String,
    val type: TransactionType,
    val amountVnd: Long,
    val note: String,
    val status: TransactionStatus = TransactionStatus.PERSONAL,
    val timestampMillis: Long = System.currentTimeMillis(),
    val splitExpiresAtMillis: Long? = null
)

data class UatFeedbackEntry(
    val id: String,
    val testerName: String,
    val usefulnessScore: Int,
    val easeOfUseScore: Int,
    val emotionScore: Int,
    val suggestion: String,
    val keepDoing: String = "",
    val stopDoing: String = "",
    val tryNext: String = "",
    val wouldRecommend: Boolean = true,
    val timestampMillis: Long = System.currentTimeMillis()
)

data class MvpValidationMetrics(
    val pauseTriggeredCount: Int = 0,
    val impulseAvoidedCount: Int = 0,
    val splitBillUsedCount: Int = 0,
    val checkOnlyUsedCount: Int = 0,
    val fakeDoorClicksCount: Int = 0,
    val fakeDoorInterested: Boolean = false,
    val fakeDoorSelectedPlan: String = "",
    val storyboardStepsCompleted: Int = 0
)

data class MonthBudgetState(
    val monthlyAllowanceVnd: Long = 4_500_000L,
    val fixedRentVnd: Long = 1_500_000L,
    val fixedUtilitiesVnd: Long = 350_000L,
    val fixedOtherVnd: Long = 150_000L,
    val mealUnitPriceVnd: Long = 30_000L,
    val priorDaysPersonalSpentVnd: Long = 420_000L,
    val todayPersonalSpentVnd: Long = 0L,
    val currentDayOfMonth: Int = 8,
    val totalDaysInMonth: Int = 30,
    val safeStreakDays: Int = 3,
    val lastRecalibrationDeltaVnd: Long = 0L,
    val lastRecalibrationPerDayVnd: Long = 0L,
    val needsAllowanceSetupPrompt: Boolean = false,
    val cooldownUntilMillis: Long = 0L,
    val nextExpenseIsSplitBill: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val monitorEnabled: Boolean = true
) {
    val totalFixedVnd: Long
        get() = fixedRentVnd + fixedUtilitiesVnd + fixedOtherVnd
}

data class BudgetSnapshot(
    val disposableMonthPoolVnd: Long,
    val remainingMonthPoolVnd: Long,
    val remainingDaysInMonth: Int,
    val standardDailyAllowanceVnd: Long,
    val todayDailyAllowanceVnd: Long,
    val todayRemainingVnd: Long,
    val batteryPercent: Int,
    val batteryLevel: BatteryLevel,
    val mealEquivalent: Double,
    val timeElapsedPercent: Int,
    val budgetSpentPercent: Int,
    val burnRateWarning: Boolean
)
