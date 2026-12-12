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
        @Query("user_id") userIdFilter: String, // format: "eq.<userId>"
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
        @Query("user_id") userIdFilter: String, // format: "eq.<userId>"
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

    @GET("rest/v1/budgets")
    suspend fun getBudgets(
        @Query("user_id") userIdFilter: String,
        @Query("period") periodFilter: String,
        @Query("select") select: String = "*"
    ): List<BudgetDto>

    @retrofit2.http.Headers("Prefer: resolution=merge-duplicates,return=minimal")
    @retrofit2.http.POST("rest/v1/budgets")
    suspend fun upsertBudgets(
        @retrofit2.http.Body body: List<BudgetUpsert>,
        @Query("on_conflict") onConflict: String = "user_id,period,category_id"
    ): retrofit2.Response<Unit>

    @GET("rest/v1/transactions")
    suspend fun getUserTransactionsInRange(
        @Query("user_id") userIdFilter: String,
        @Query("transaction_date") dateFilters: List<String>,
        @Query("select") select: String = "*"
    ): List<TransactionDto>

    @retrofit2.http.Headers("Prefer: return=minimal")
    @retrofit2.http.POST("rest/v1/transactions")
    suspend fun insertTransaction(
        @retrofit2.http.Body body: NewTransactionDto
    ): retrofit2.Response<Unit>
}
