package id.my.sendiko.fintrack.core.notification.data.datasource

import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.core.notification.data.dto.GetNotificationPreferencesResponse
import id.my.sendiko.fintrack.core.notification.data.dto.PostFcmTokenRequest
import id.my.sendiko.fintrack.core.notification.data.dto.PostFcmTokenResponse
import id.my.sendiko.fintrack.core.notification.data.dto.PutNotificationPreferencesRequest
import id.my.sendiko.fintrack.core.notification.data.dto.PutNotificationPreferencesResponse
import id.my.sendiko.fintrack.core.notification.data.dto.UnregisterFcmTokenRequest
import id.my.sendiko.fintrack.core.notification.data.dto.UnregisterFcmTokenResponse

interface NotificationDataSource {

    suspend fun postFcmToken(request: PostFcmTokenRequest): Result<PostFcmTokenResponse, DataError.Remote>

    suspend fun unregisterFcmToken(request: UnregisterFcmTokenRequest): Result<UnregisterFcmTokenResponse, DataError.Remote>

    suspend fun getNotificationPreferences(): Result<GetNotificationPreferencesResponse, DataError.Remote>

    suspend fun putNotificationPreferences(request: PutNotificationPreferencesRequest): Result<PutNotificationPreferencesResponse, DataError.Remote>

}