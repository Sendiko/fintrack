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
import id.my.sendiko.fintrack.core.network.safeCall
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

class AuthRemoteDataSourceImpl(
    private val client: HttpClient
) : AuthRemoteDataSource {
    override suspend fun register(request: RegisterRequest): Result<RegisterResponse, DataError.Remote> {
        return safeCall<RegisterResponse> {
            client.post("register") {
                setBody(request)
            }
        }
    }

    override suspend fun login(request: LoginRequest): Result<LoginResponse, DataError.Remote> {
        return safeCall<LoginResponse> {
            client.post("login") {
                setBody(request)
            }
        }
    }

    override suspend fun firebaseAuth(
        request: FirebaseAuthRequest,
    ): Result<FirebaseAuthResponse, DataError.Remote> {
        return safeCall<FirebaseAuthResponse> {
            client.post("auth/firebase") {
                setBody(request)
            }
        }
    }

    override suspend fun linkFirebaseAccount(
        request: FirebaseAuthRequest,
    ): Result<FirebaseLinkResponse, DataError.Remote> {
        return safeCall<FirebaseLinkResponse> {
            client.post("auth/firebase/link") {
                setBody(request)
            }
        }
    }

    override suspend fun unlinkFirebaseAccount(): Result<FirebaseLinkResponse, DataError.Remote> {
        return safeCall<FirebaseLinkResponse> {
            client.delete("auth/firebase/link")
        }
    }

    override suspend fun searchUser(email: String): Result<SearchUserResponse, DataError.Remote> {
        return safeCall<SearchUserResponse> {
            client.get("users") {
                parameter("email", email)
            }
        }
    }

    override suspend fun updatePassword(
        userId: String,
        request: ChangePasswordRequest
    ): Result<ChangePasswordResponse, DataError.Remote> {
        return safeCall<ChangePasswordResponse> {
            client.put("user/change-password/$userId") {
                setBody(request)
            }
        }
    }
}