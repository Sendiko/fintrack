package id.my.sendiko.fintrack.core.notification.domain.model

data class Device(
    val id: String,
    val userId: String,
    val deviceName: String,
    val platform: String,
    val token: String,
    val createdAt: String,
    val updatedAt: String
)
