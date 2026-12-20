package id.my.sendiko.fintrack.analysis.data.datasource

import id.my.sendiko.fintrack.analysis.data.dto.SpendingAnalysisResponse
import id.my.sendiko.fintrack.core.network.safeCall
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class AnalysisDataSourceImpl(
    private val client: HttpClient,
) : AnalysisDataSource {

    override suspend fun getSpendingAnalysis(
        range: String,
        startDate: String?,
        endDate: String?,
    ): Result<SpendingAnalysisResponse, DataError.Remote> {
        return safeCall<SpendingAnalysisResponse> {
            client.get("analysis/spending") {
                parameter("range", range)
                if (range == "custom" && startDate != null && endDate != null) {
                    parameter("startDate", startDate)
                    parameter("endDate", endDate)
                }
            }
        }
    }
}
