package com.pam.fintrack.data.remote

import com.google.gson.annotations.SerializedName

data class CategoryDto(
    @SerializedName("id") val id: String,
    @SerializedName("name") val name: String,
    @SerializedName("color_hex") val colorHex: String,
    @SerializedName("budget_limit") val budgetLimit: Long
)

data class TransactionDto(
    @SerializedName("id") val id: String,
    @SerializedName("user_id") val userId: String? = null,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("title") val title: String,
    @SerializedName("type") val type: String,
    @SerializedName("amount") val amount: Long,
    @SerializedName("transaction_date") val transactionDate: String,
    @SerializedName("has_receipt") val hasReceipt: Boolean = false
)

data class AuthRequest(
    @SerializedName("email") val email: String,
    @SerializedName("password") val password: String,
    @SerializedName("data") val data: Map<String, String>? = null
)

data class GoogleIdTokenRequest(
    @SerializedName("provider") val provider: String = "google",
    @SerializedName("id_token") val idToken: String
)

data class AuthResponse(
    @SerializedName("access_token") val accessToken: String?,
    @SerializedName("user") val user: AuthUserDto?
)

data class AuthUserDto(
    @SerializedName("id") val id: String,
    @SerializedName("email") val email: String?,
    @SerializedName("user_metadata") val userMetadata: Map<String, Any>? = null
)