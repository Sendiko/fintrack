package id.my.sendiko.fintrack.onboarding.domain

import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import id.my.sendiko.fintrack.wallet.core.domain.WalletType
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import kotlinx.datetime.minus
import kotlinx.datetime.plus

enum class OnboardingStep(val stepNumber: Int) {
    WALLET(1),
    CATEGORY(2),
    BUDGET(3);

    val previous: OnboardingStep?
        get() = when (this) {
            WALLET -> null
            CATEGORY -> WALLET
            BUDGET -> CATEGORY
        }

    val next: OnboardingStep?
        get() = when (this) {
            WALLET -> CATEGORY
            CATEGORY -> BUDGET
            BUDGET -> null
        }

    companion object {
        const val TOTAL_STEPS = 3
    }
}

data class WalletQuickPreset(
    val id: String,
    val label: String,
    val defaultName: String,
    val defaultPurpose: String,
    val type: WalletType,
)

data class CategoryPreset(
    val id: String,
    val name: String,
    val iconKey: String,
    val description: String = "",
    val defaultSelected: Boolean = false,
    val isCustom: Boolean = false,
)

data class BudgetDateRange(
    val startDate: String,
    val endDate: String,
    val durationDays: Int,
)

object OnboardingPresets {

    val walletQuickPresets: List<WalletQuickPreset> = listOf(
        WalletQuickPreset(
            id = "cash",
            label = "Tunai",
            defaultName = "Tunai",
            defaultPurpose = "Harian",
            type = WalletType.CASH,
        ),
        WalletQuickPreset(
            id = "bank",
            label = "Bank",
            defaultName = "BCA",
            defaultPurpose = "Tabungan",
            type = WalletType.CARD,
        ),
        WalletQuickPreset(
            id = "ewallet",
            label = "E-Wallet",
            defaultName = "GoPay",
            defaultPurpose = "Harian",
            type = WalletType.E_MONEY,
        ),
    )

    val starterCategories: List<CategoryPreset> = listOf(
        CategoryPreset(
            id = "food",
            name = "Makanan & Minuman",
            iconKey = "restaurant",
            description = "Makan harian, kopi, jajan",
            defaultSelected = true,
        ),
        CategoryPreset(
            id = "transport",
            name = "Transportasi",
            iconKey = "directions_car",
            description = "Bensin, ojek, parkir, tol",
            defaultSelected = true,
        ),
        CategoryPreset(
            id = "shopping",
            name = "Belanja",
            iconKey = "shopping_bag",
            description = "Kebutuhan harian & pakaian",
            defaultSelected = true,
        ),
        CategoryPreset(
            id = "bills",
            name = "Tagihan & Utilitas",
            iconKey = "bolt",
            description = "Listrik, air, internet, pulsa",
            defaultSelected = true,
        ),
        CategoryPreset(
            id = "salary",
            name = "Gaji & Pemasukan",
            iconKey = "payments",
            description = "Gaji bulanan, bonus, freelance",
            defaultSelected = true,
        ),
        CategoryPreset(
            id = "entertainment",
            name = "Hiburan",
            iconKey = "movie",
            description = "Nonton, langganan, hobi",
            defaultSelected = false,
        ),
        CategoryPreset(
            id = "health",
            name = "Kesehatan",
            iconKey = "medical_services",
            description = "Obat, dokter, olahraga",
            defaultSelected = false,
        ),
        CategoryPreset(
            id = "savings",
            name = "Tabungan",
            iconKey = "savings",
            description = "Dana darurat & investasi",
            defaultSelected = false,
        ),
    )

    val quickBudgetAmounts: List<Int> = listOf(
        500_000,
        1_000_000,
        2_000_000,
        3_000_000,
        5_000_000,
    )

    fun computeBudgetDateRange(
        preset: BudgetDurationPreset,
        today: LocalDate,
    ): BudgetDateRange {
        val (start, end) = when (preset) {
            BudgetDurationPreset.SEVEN_DAYS -> today to (today + DatePeriod(days = 6))
            BudgetDurationPreset.FOURTEEN_DAYS -> today to (today + DatePeriod(days = 13))
            BudgetDurationPreset.THIRTY_DAYS -> today to (today + DatePeriod(days = 29))
            BudgetDurationPreset.THIS_MONTH -> {
                val firstDay = LocalDate(today.year, today.month, 1)
                val lastDay = firstDay + DatePeriod(months = 1) - DatePeriod(days = 1)
                firstDay to lastDay
            }
        }
        val days = (start.daysUntil(end) + 1).coerceAtLeast(1)
        return BudgetDateRange(
            startDate = start.toString(),
            endDate = end.toString(),
            durationDays = days,
        )
    }

    fun calculateDailyAllowance(amount: Double, durationDays: Int): Double {
        if (amount <= 0.0 || durationDays <= 0) return 0.0
        return amount / durationDays
    }
}
