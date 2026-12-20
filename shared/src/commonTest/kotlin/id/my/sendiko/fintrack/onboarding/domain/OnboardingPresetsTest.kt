package id.my.sendiko.fintrack.onboarding.domain

import id.my.sendiko.fintrack.budget.form.presentation.components.BudgetDurationPreset
import kotlinx.datetime.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class OnboardingPresetsTest {

    @Test
    fun onboardingStepNavigationTransitionsAreConsistent() {
        assertEquals(3, OnboardingStep.TOTAL_STEPS)
        assertNull(OnboardingStep.WALLET.previous)
        assertEquals(OnboardingStep.CATEGORY, OnboardingStep.WALLET.next)
        assertEquals(OnboardingStep.WALLET, OnboardingStep.CATEGORY.previous)
        assertEquals(OnboardingStep.BUDGET, OnboardingStep.CATEGORY.next)
        assertEquals(OnboardingStep.CATEGORY, OnboardingStep.BUDGET.previous)
        assertNull(OnboardingStep.BUDGET.next)
    }

    @Test
    fun computeBudgetDateRangeHandlesFixedDayPresets() {
        val today = LocalDate(2026, 4, 10)

        val sevenDays = OnboardingPresets.computeBudgetDateRange(
            preset = BudgetDurationPreset.SEVEN_DAYS,
            today = today,
        )
        assertEquals("2026-04-10", sevenDays.startDate)
        assertEquals("2026-04-16", sevenDays.endDate)
        assertEquals(7, sevenDays.durationDays)

        val fourteenDays = OnboardingPresets.computeBudgetDateRange(
            preset = BudgetDurationPreset.FOURTEEN_DAYS,
            today = today,
        )
        assertEquals("2026-04-10", fourteenDays.startDate)
        assertEquals("2026-04-23", fourteenDays.endDate)
        assertEquals(14, fourteenDays.durationDays)

        val thirtyDays = OnboardingPresets.computeBudgetDateRange(
            preset = BudgetDurationPreset.THIRTY_DAYS,
            today = today,
        )
        assertEquals("2026-04-10", thirtyDays.startDate)
        assertEquals("2026-05-09", thirtyDays.endDate)
        assertEquals(30, thirtyDays.durationDays)
    }

    @Test
    fun computeBudgetDateRangeHandlesThisMonthIncludingLeapYears() {
        val leapFeb = OnboardingPresets.computeBudgetDateRange(
            preset = BudgetDurationPreset.THIS_MONTH,
            today = LocalDate(2024, 2, 15),
        )
        assertEquals("2024-02-01", leapFeb.startDate)
        assertEquals("2024-02-29", leapFeb.endDate)
        assertEquals(29, leapFeb.durationDays)

        val nonLeapFeb = OnboardingPresets.computeBudgetDateRange(
            preset = BudgetDurationPreset.THIS_MONTH,
            today = LocalDate(2026, 2, 10),
        )
        assertEquals("2026-02-01", nonLeapFeb.startDate)
        assertEquals("2026-02-28", nonLeapFeb.endDate)
        assertEquals(28, nonLeapFeb.durationDays)

        val december = OnboardingPresets.computeBudgetDateRange(
            preset = BudgetDurationPreset.THIS_MONTH,
            today = LocalDate(2026, 12, 20),
        )
        assertEquals("2026-12-01", december.startDate)
        assertEquals("2026-12-31", december.endDate)
        assertEquals(31, december.durationDays)
    }

    @Test
    fun calculateDailyAllowanceHandlesValidAndEdgeCases() {
        assertEquals(100_000.0, OnboardingPresets.calculateDailyAllowance(3_000_000.0, 30))
        assertEquals(0.0, OnboardingPresets.calculateDailyAllowance(0.0, 30))
        assertEquals(0.0, OnboardingPresets.calculateDailyAllowance(-50_000.0, 30))
        assertEquals(0.0, OnboardingPresets.calculateDailyAllowance(1_000_000.0, 0))
        assertEquals(0.0, OnboardingPresets.calculateDailyAllowance(1_000_000.0, -5))
    }

    @Test
    fun starterPresetsHaveUniqueIdsAndValidDefaults() {
        val categoryIds = OnboardingPresets.starterCategories.map { it.id }
        assertEquals(categoryIds.size, categoryIds.toSet().size)
        assertTrue(OnboardingPresets.starterCategories.all { it.name.isNotBlank() && it.iconKey.isNotBlank() })
        assertTrue(OnboardingPresets.starterCategories.any { it.defaultSelected })

        val walletIds = OnboardingPresets.walletQuickPresets.map { it.id }
        assertEquals(walletIds.size, walletIds.toSet().size)
        assertTrue(OnboardingPresets.walletQuickPresets.all { it.label.isNotBlank() && it.defaultName.isNotBlank() })

        assertTrue(OnboardingPresets.quickBudgetAmounts.all { it > 0 })
    }
}
