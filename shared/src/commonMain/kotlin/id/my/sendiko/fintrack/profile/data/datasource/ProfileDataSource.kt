package id.my.sendiko.fintrack.profile.data.datasource

import id.my.sendiko.fintrack.core.media.PickedPhoto
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.profile.data.dto.GetUserResponse

interface ProfileDataSource {

    suspend fun getUser(id: String): Result<GetUserResponse, DataError.Remote>

    suspend fun uploadProfilePhoto(
        id: String,
        photo: PickedPhoto,
    ): Result<GetUserResponse, DataError.Remote>

    suspend fun deleteProfilePhoto(id: String): Result<GetUserResponse, DataError.Remote>

}
