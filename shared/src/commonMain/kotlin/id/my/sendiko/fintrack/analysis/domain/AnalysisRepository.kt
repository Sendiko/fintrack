package id.my.sendiko.fintrack.analysis.domain

import id.my.sendiko.fintrack.analysis.domain.model.AnalysisBundle
import id.my.sendiko.fintrack.analysis.domain.model.AnalysisRangeType
import kotlinx.datetime.LocalDate

interface AnalysisRepository {

    suspend fun fetchAnalysis(
        rangeType: AnalysisRangeType,
        customStart: LocalDate? = null,
        customEnd: LocalDate? = null,
    ): AnalysisBundle
}
