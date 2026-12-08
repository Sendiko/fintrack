package id.my.sendiko.fintrack.core.notification.data.datasource

import id.my.sendiko.fintrack.core.network.safeCall
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.notification.data.dto.GetNotificationPreferencesResponse
import id.my.sendiko.fintrack.core.notification.data.dto.PostFcmTokenRequest
import id.my.sendiko.fintrack.core.notification.data.dto.PostFcmTokenResponse
import id.my.sendiko.fintrack.core.notification.data.dto.PutNotificationPreferencesRequest
import id.my.sendiko.fintrack.core.notification.data.dto.PutNotificationPreferencesResponse
import id.my.sendiko.fintrack.core.notification.data.dto.UnregisterFcmTokenRequest
import id.my.sendiko.fintrack.core.notification.data.dto.UnregisterFcmTokenResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

class NotificationDataSourceImpl(
    private val httpClient: HttpClient
) : NotificationDataSource {
    override suspend fun postFcmToken(request: PostFcmTokenRequest): Result<PostFcmTokenResponse, DataError.Remote> {
        return safeCall<PostFcmTokenResponse> {
            httpClient.post("notifications/devices") {
                setBody(request)
            }
        }
    }

    override suspend fun unregisterFcmToken(request: UnregisterFcmTokenRequest): Result<UnregisterFcmTokenResponse, DataError.Remote> {
        return safeCall<UnregisterFcmTokenResponse> {
            httpClient.delete("notifications/devices") {
                setBody(request)
            }
        }
    }

    override suspend fun getNotificationPreferences(): Result<GetNotificationPreferencesResponse, DataError.Remote> {
        return safeCall<GetNotificationPreferencesResponse> {
            httpClient.get("notifications/preferences")
        }
    }

    override suspend fun putNotificationPreferences(request: PutNotificationPreferencesRequest): Result<PutNotificationPreferencesResponse, DataError.Remote> {
        return safeCall<PutNotificationPreferencesResponse> {
            httpClient.put("notifications/preferences") {
                setBody(request)
            }
        }
    }
}