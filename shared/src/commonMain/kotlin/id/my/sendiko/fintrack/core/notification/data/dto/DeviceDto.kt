package id.my.sendiko.fintrack.core.notification.data.dto

import id.my.sendiko.fintrack.core.notification.domain.model.Device
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DeviceDto(

    @SerialName("createdAt")
    val createdAt: String,

    @SerialName("id")
    val id: String,

    @SerialName("userId")
    val userId: String,

    @SerialName("deviceName")
    val deviceName: String,

    @SerialName("platform")
    val platform: String,

    @SerialName("token")
    val token: String,

    @SerialName("updatedAt")
    val updatedAt: String
) {
    fun toDomain() = Device(
        id = id,
        userId = userId,
        deviceName = deviceName,
        platform = platform,
        token = token,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}