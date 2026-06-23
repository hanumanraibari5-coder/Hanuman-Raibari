package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorite_items")
data class FavoriteItem(
    @PrimaryKey val productId: Int,
    val name: String,
    val price: Double,
    val category: String,
    val image: String
)
