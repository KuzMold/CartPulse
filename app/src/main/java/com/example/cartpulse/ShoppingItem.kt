package com.example.cartpulse

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity (tableName = "shopingItems")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val isBought: Boolean = false
)
