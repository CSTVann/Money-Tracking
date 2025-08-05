package com.example.moneytracking

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.DELETE
import retrofit2.http.Query
import retrofit2.Response
import retrofit2.http.PUT
import retrofit2.http.Body
import retrofit2.http.Path
import retrofit2.http.POST


interface TransactionService {
    @GET("transactions.php")
    fun gettransaction(): Call<List<Transaction>>

    @DELETE("transactions.php")
    suspend fun deleteTransaction(
        @Query("id") id: Int // Pass the transaction ID as a query parameter
    ): Response<Unit>

    @POST("transactions.php")
    fun postTransaction(@Body transaction: Transaction): Call<Unit>

    @PUT("transactions.php")
    suspend fun updateTransaction(
        @Query("id") transactionId: Int,
        @Body updatedTransaction: Map<String, String>
    ): Response<Void>
}