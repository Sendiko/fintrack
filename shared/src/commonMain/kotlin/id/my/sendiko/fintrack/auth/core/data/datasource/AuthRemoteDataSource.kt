package id.my.sendiko.fintrack.auth.core.data.datasource

import id.my.sendiko.fintrack.auth.changepassword.data.dto.ChangePasswordRequest
import id.my.sendiko.fintrack.auth.changepassword.data.dto.ChangePasswordResponse
import id.my.sendiko.fintrack.auth.changepassword.data.dto.SearchUserResponse
import id.my.sendiko.fintrack.auth.core.data.dto.FirebaseAuthRequest
import id.my.sendiko.fintrack.auth.core.data.dto.FirebaseAuthResponse
import id.my.sendiko.fintrack.auth.core.data.dto.FirebaseLinkResponse
import id.my.sendiko.fintrack.auth.login.data.dto.LoginRequest
import id.my.sendiko.fintrack.auth.login.data.dto.LoginResponse
import id.my.sendiko.fintrack.auth.register.data.dto.RegisterRequest
import id.my.sendiko.fintrack.auth.register.data.dto.RegisterResponse
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result

interface AuthRemoteDataSource {

    suspend fun register(request: RegisterRequest): Result<RegisterResponse, DataError.Remote>

    suspend fun login(request: LoginRequest): Result<LoginResponse, DataError.Remote>

    suspend fun firebaseAuth(request: FirebaseAuthRequest): Result<FirebaseAuthResponse, DataError.Remote>

    suspend fun linkFirebaseAccount(request: FirebaseAuthRequest): Result<FirebaseLinkResponse, DataError.Remote>

    suspend fun unlinkFirebaseAccount(): Result<FirebaseLinkResponse, DataError.Remote>

    suspend fun searchUser(email: String): Result<SearchUserResponse, DataError.Remote>

    suspend fun updatePassword(userId: String, request: ChangePasswordRequest): Result<ChangePasswordResponse, DataError.Remote>

}