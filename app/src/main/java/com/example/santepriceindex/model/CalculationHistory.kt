package com.example.santepriceindex.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey

@Entity(
    tableName = "calculation_history",
    foreignKeys = [ForeignKey(
        entity = Commodity::class,
        parentColumns = ["id"],
        childColumns = ["commodityId"],
        onDelete = ForeignKey.CASCADE
    )]
)
data class CalculationHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val commodityId: Int,
    val commodityName: String,
    val quantityKg: Double,
    val transportCost: Double,
    val overheadCost: Double,
    val profitPercent: Double,
    val rrp: Double,
    val netProfitPerKg: Double,
    val totalProfit: Double,
    val createdAt: Long = System.currentTimeMillis()
)