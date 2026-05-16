package com.example.santepriceindex.repository

import com.example.santepriceindex.data.local.CalculationHistoryDao
import com.example.santepriceindex.data.local.CommodityDao
import com.example.santepriceindex.model.CalculationHistory
import com.example.santepriceindex.model.Commodity
import kotlinx.coroutines.flow.Flow

class CommodityRepository(
    private val commodityDao: CommodityDao,
    private val calculationHistoryDao: CalculationHistoryDao
) {

    fun getAllCommodities(): Flow<List<Commodity>> =
        commodityDao.getAllCommodities()

    fun searchCommodities(query: String): Flow<List<Commodity>> =
        commodityDao.searchCommodities(query)

    suspend fun insertCommodity(commodity: Commodity) =
        commodityDao.insert(commodity)

    suspend fun insertAllCommodities(commodities: List<Commodity>) =
        commodityDao.insertAll(commodities)

    suspend fun deleteAllCommodities() =
        commodityDao.deleteAll()

    fun getAllHistory(): Flow<List<CalculationHistory>> =
        calculationHistoryDao.getAllHistory()

    suspend fun insertCalculation(calculation: CalculationHistory) =
        calculationHistoryDao.insert(calculation)

    suspend fun deleteCalculation(calculation: CalculationHistory) =
        calculationHistoryDao.delete(calculation)

    suspend fun deleteAllHistory() =
        calculationHistoryDao.deleteAll()

    fun calculateRRP(
        cityPrice: Double,
        quantityKg: Double,
        transportCost: Double,
        overheadCost: Double,
        profitPercent: Double
    ): Map<String, Double> {
        val transportPerKg = if (quantityKg > 0) transportCost / quantityKg else 0.0
        val overheadPerKg = if (quantityKg > 0) overheadCost / quantityKg else 0.0
        val costPricePerKg = cityPrice + transportPerKg + overheadPerKg
        val rrp = costPricePerKg * (1 + profitPercent / 100)
        val netProfitPerKg = rrp - costPricePerKg
        val totalProfit = netProfitPerKg * quantityKg

        return mapOf(
            "costPricePerKg" to costPricePerKg,
            "rrp" to rrp,
            "netProfitPerKg" to netProfitPerKg,
            "totalProfit" to totalProfit
        )
    }
}