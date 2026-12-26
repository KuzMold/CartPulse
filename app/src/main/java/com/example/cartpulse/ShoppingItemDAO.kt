package com.example.cartpulse

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update


@Dao
interface ShoppingItemDAO {
    @Update
    suspend fun updateItem(shopingItem: ShoppingItem)

    @Insert
    suspend fun addItem(shoppingItem: ShoppingItem)

    @Query("SELECT * FROM shopingItems ORDER BY id DESC")
    suspend fun getAll(): List<ShoppingItem>

    @Query("DELETE FROM shopingItems WHERE isBought = 1")
    suspend fun deleteBought()
    @Query("DELETE FROM shopingItems WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM shopingItems")
    suspend fun clearAll()

    @Query("DELETE FROM sqlite_sequence WHERE name = 'shopingItems'")
    suspend fun resetSequence()

}