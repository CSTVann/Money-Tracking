package com.example.moneytracking

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Category(
    val category_id: Int,
    val user_id: Int,
    val icon: String?,
    val category_name: String,
    val category_type: String,
    val created_at: String
) : Parcelable