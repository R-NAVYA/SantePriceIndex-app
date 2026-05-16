package com.example.santepriceindex.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "commodities")
data class Commodity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val unit: String,
    val cityPrice: Double,
    val mspValue: Double,
    val updatedAt: Long = System.currentTimeMillis(),
    val isCached: Boolean = false
)