package com.example.santepriceindex.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.santepriceindex.data.local.AppDatabase
import com.example.santepriceindex.model.CalculationHistory
import com.example.santepriceindex.model.Commodity
import com.example.santepriceindex.repository.CommodityRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CommodityViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: CommodityRepository

    private val _commodities = MutableStateFlow<List<Commodity>>(emptyList())
    val commodities: StateFlow<List<Commodity>> = _commodities.asStateFlow()

    private val _history = MutableStateFlow<List<CalculationHistory>>(emptyList())
    val history: StateFlow<List<CalculationHistory>> = _history.asStateFlow()

    private val _calcResult = MutableStateFlow<Map<String, Double>>(emptyMap())
    val calcResult: StateFlow<Map<String, Double>> = _calcResult.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = CommodityRepository(
            db.commodityDao(),
            db.calculationHistoryDao()
        )
        loadCommodities()
        loadHistory()
        seedDefaultCommodities()
    }

    private fun loadCommodities() {
        viewModelScope.launch {
            repository.getAllCommodities().collect {
                _commodities.value = it
            }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            repository.getAllHistory().collect {
                _history.value = it
            }
        }
    }

    fun searchCommodities(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            repository.searchCommodities(query).collect {
                _commodities.value = it
            }
        }
    }

    fun calculateRRP(
        commodity: Commodity,
        quantityKg: Double,
        transportCost: Double,
        overheadCost: Double,
        profitPercent: Double
    ) {
        val result = repository.calculateRRP(
            cityPrice = commodity.cityPrice,
            quantityKg = quantityKg,
            transportCost = transportCost,
            overheadCost = overheadCost,
            profitPercent = profitPercent
        )
        _calcResult.value = result

        viewModelScope.launch {
            repository.insertCalculation(
                CalculationHistory(
                    commodityId = commodity.id,
                    commodityName = commodity.name,
                    quantityKg = quantityKg,
                    transportCost = transportCost,
                    overheadCost = overheadCost,
                    profitPercent = profitPercent,
                    rrp = result["rrp"] ?: 0.0,
                    netProfitPerKg = result["netProfitPerKg"] ?: 0.0,
                    totalProfit = result["totalProfit"] ?: 0.0
                )
            )
        }
    }

    private fun seedDefaultCommodities() {
        viewModelScope.launch {
            if (_commodities.value.isEmpty()) {
                val defaults = listOf(
                    Commodity(name = "Onion",   unit = "kg", cityPrice = 18.0, mspValue = 8.0),
                    Commodity(name = "Tomato",  unit = "kg", cityPrice = 22.0, mspValue = 10.0),
                    Commodity(name = "Potato",  unit = "kg", cityPrice = 15.0, mspValue = 7.0),
                    Commodity(name = "Garlic",  unit = "kg", cityPrice = 80.0, mspValue = 30.0),
                    Commodity(name = "Chilli",  unit = "kg", cityPrice = 60.0, mspValue = 25.0),
                    Commodity(name = "Brinjal", unit = "kg", cityPrice = 20.0, mspValue = 9.0)
                )
                repository.insertAllCommodities(defaults)
            }
        }
    }
}