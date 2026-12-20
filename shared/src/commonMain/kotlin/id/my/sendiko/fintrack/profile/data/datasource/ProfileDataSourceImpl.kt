package id.my.sendiko.fintrack.profile.data.datasource

import id.my.sendiko.fintrack.core.media.PickedPhoto
import id.my.sendiko.fintrack.core.network.safeCall
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.profile.data.dto.GetUserResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders

class ProfileDataSourceImpl(
    private val httpClient: HttpClient
) : ProfileDataSource {

    override suspend fun getUser(id: String): Result<GetUserResponse, DataError.Remote> {
        return safeCall<GetUserResponse> {
            httpClient.get("users/$id")
        }
    }

    override suspend fun uploadProfilePhoto(
        id: String,
        photo: PickedPhoto,
    ): Result<GetUserResponse, DataError.Remote> {
        return safeCall<GetUserResponse> {
            httpClient.post("users/$id/photo") {
                // Remove default application/json Content-Type so Ktor generates the multipart boundary.
                headers.remove(HttpHeaders.ContentType)
                setBody(
                    MultiPartFormDataContent(
                        formData {
                            append(
                                key = "photo",
                                value = photo.bytes,
                                headers = Headers.build {
                                    append(HttpHeaders.ContentType, photo.mimeType)
                                    append(
                                        HttpHeaders.ContentDisposition,
                                        "filename=\"${photo.fileName}\"",
                                    )
                                },
                            )
                        }
                    )
                )
            }
        }
    }

    override suspend fun deleteProfilePhoto(id: String): Result<GetUserResponse, DataError.Remote> {
        return safeCall<GetUserResponse> {
            httpClient.delete("users/$id/photo")
        }
    }
}
