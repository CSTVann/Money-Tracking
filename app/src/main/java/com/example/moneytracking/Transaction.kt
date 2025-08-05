package com.example.moneytracking

import android.R
import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Transaction(
    val transaction_id: Int,
    val user_id: Int,
    val category_id: Int,
    val category_name: String,
    val amount: Double,
    val icon: String,
    val transaction_date: String,
    val transaction_type: String,
    val description: String,
    val created_at: String
) : Parcelable