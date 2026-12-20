package id.my.sendiko.fintrack.analysis.presentation

import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import kotlinx.datetime.LocalDate

sealed interface AnalysisEvent {
    data object OnLoad : AnalysisEvent
    data object OnRefresh : AnalysisEvent
    data class OnSelectRange(val rangeType: AnalysisRangeType) : AnalysisEvent
    data class OnApplyCustomRange(val startDate: LocalDate, val endDate: LocalDate) : AnalysisEvent
    data object OnDismissCustomRangePicker : AnalysisEvent
    data object OnToggleIncludeTransfers : AnalysisEvent
    data object OnToggleUnusedCategories : AnalysisEvent
}
