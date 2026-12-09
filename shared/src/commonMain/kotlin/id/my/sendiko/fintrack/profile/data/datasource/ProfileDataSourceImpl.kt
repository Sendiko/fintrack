package id.my.sendiko.fintrack.profile.data.datasource

import id.my.sendiko.fintrack.core.network.safeCall
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.profile.data.dto.GetUserResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.get

class ProfileDataSourceImpl(
    private val httpClient: HttpClient
) : ProfileDataSource {
    override suspend fun getUser(id: String): Result<GetUserResponse, DataError.Remote> {
        return safeCall<GetUserResponse> {
            httpClient.get("users/$id")
        }
    }
}