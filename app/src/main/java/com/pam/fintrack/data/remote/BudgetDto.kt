package com.pam.fintrack.data.remote

import com.google.gson.annotations.SerializedName

data class BudgetDto(
    @SerializedName("id") val id: Long? = null,
    @SerializedName("user_id") val userId: String,
    @SerializedName("period") val period: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("amount") val amount: Long
)

data class BudgetUpsert(
    @SerializedName("user_id") val userId: String,
    @SerializedName("period") val period: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("amount") val amount: Long
)

data class NewTransactionDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("title") val title: String,
    @SerializedName("type") val type: String,
    @SerializedName("amount") val amount: Long,
    @SerializedName("transaction_date") val transactionDate: String,
    @SerializedName("has_receipt") val hasReceipt: Boolean = false
)
