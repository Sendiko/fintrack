package id.my.sendiko.fintrack.transaction.core.data.datasource

import id.my.sendiko.fintrack.core.network.safeCall
import id.my.sendiko.fintrack.core.network.utils.DataError
import id.my.sendiko.fintrack.core.network.utils.Result
import id.my.sendiko.fintrack.transaction.core.data.dto.DeleteTransactionResponse
import id.my.sendiko.fintrack.transaction.core.data.dto.GetTransactionResponse
import id.my.sendiko.fintrack.transaction.core.data.dto.GetTransactionsResponse
import id.my.sendiko.fintrack.transaction.core.data.dto.PostTransactionRequest
import id.my.sendiko.fintrack.transaction.core.data.dto.PostTransactionResponse
import id.my.sendiko.fintrack.transaction.core.data.dto.PutTransactionResponse
import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody

class TransactionDataSourceImpl(
    private val client: HttpClient
) : TransactionDataSource {
    override suspend fun getTransactions(
        startDate: String?,
        endDate: String?,
        type: List<String>?,
    ): Result<GetTransactionsResponse, DataError.Remote> {
        return safeCall<GetTransactionsResponse> {
            client.get("transactions") {
                startDate?.let { parameter("startDate", it) }
                endDate?.let { parameter("endDate", it) }
                if (!type.isNullOrEmpty()) {
                    parameter("type", type.joinToString(","))
                }
            }
        }
    }

    override suspend fun getTransaction(id: String): Result<GetTransactionResponse, DataError.Remote> {
        return safeCall<GetTransactionResponse> {
            client.get("transactions/$id")
        }
    }

    override suspend fun postTransaction(request: PostTransactionRequest): Result<PostTransactionResponse, DataError.Remote> {
        return safeCall<PostTransactionResponse> {
            client.post("transactions") {
                setBody(request)
            }
        }
    }

    override suspend fun putTransaction(
        id: String,
        request: PostTransactionRequest
    ): Result<PutTransactionResponse, DataError.Remote> {
        return safeCall<PutTransactionResponse> {
            client.put("transactions/$id") {
                setBody(request)
            }
        }
    }

    override suspend fun deleteTransaction(id: String): Result<DeleteTransactionResponse, DataError.Remote> {
        return safeCall<DeleteTransactionResponse> {
            client.delete("transactions/$id")
        }
    }
}