package id.my.sendiko.fintrack.analysis.data.datasource

import id.my.sendiko.fintrack.analysis.data.dto.SpendingAnalysisResponse
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result

interface AnalysisDataSource {

    suspend fun getSpendingAnalysis(
        range: String,
        startDate: String? = null,
        endDate: String? = null,
    ): Result<SpendingAnalysisResponse, DataError.Remote>
}
