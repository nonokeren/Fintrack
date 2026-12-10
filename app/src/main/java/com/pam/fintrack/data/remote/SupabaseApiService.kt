package com.pam.fintrack.data.remote

import retrofit2.http.GET
import retrofit2.http.Query

interface SupabaseApiService {

    // Mengambil semua daftar kategori dari tabel categories
    @GET("rest/v1/categories")
    suspend fun getCategories(
        @Query("select") select: String = "*"
    ): List<CategoryDto>

    // Mengambil transaksi pengeluaran (expense) dari tabel transactions
    @GET("rest/v1/transactions")
    suspend fun getExpenseTransactions(
        @Query("type") typeFilter: String = "eq.expense",
        @Query("select") select: String = "*",
        @Query("order") order: String = "transaction_date.desc"
    ): List<TransactionDto>

    // Register dengan Email & Password
    @retrofit2.http.POST("auth/v1/signup")
    suspend fun signUp(
        @retrofit2.http.Body request: AuthRequest
    ): AuthResponse

    // Login dengan Email & Password
    @retrofit2.http.POST("auth/v1/token?grant_type=password")
    suspend fun signInWithEmail(
        @retrofit2.http.Body request: AuthRequest
    ): AuthResponse

    // Login / Register dengan Google ID Token
    @retrofit2.http.POST("auth/v1/token?grant_type=id_token")
    suspend fun signInWithGoogle(
        @retrofit2.http.Body request: GoogleIdTokenRequest
    ): AuthResponse


    // Mengambil semua transaksi (income & expense) urut terbaru
    @GET("rest/v1/transactions")
    suspend fun getAllTransactions(
        @Query("select") select: String = "*",
        @Query("order") order: String = "transaction_date.desc"
    ): List<TransactionDto>

    // Mengubah data transaksi berdasarkan ID
    @retrofit2.http.PATCH("rest/v1/transactions")
    suspend fun updateTransaction(
        @Query("id") idFilter: String, // format: "eq.<id>"
        @retrofit2.http.Body body: Map<String, @JvmSuppressWildcards Any>
    )

    // Menghapus transaksi berdasarkan ID
    @retrofit2.http.DELETE("rest/v1/transactions")
    suspend fun deleteTransaction(
        @Query("id") idFilter: String // format: "eq.<id>"
    )
}

