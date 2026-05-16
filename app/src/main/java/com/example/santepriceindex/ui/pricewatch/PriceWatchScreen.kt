package com.example.santepriceindex.ui.pricewatch

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.santepriceindex.model.Commodity
import com.example.santepriceindex.viewmodel.CommodityViewModel

@Composable
fun PriceWatchScreen(viewModel: CommodityViewModel) {
    val commodities by viewModel.commodities.collectAsState()
    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Price Watch",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 12.dp)
        )
        OutlinedTextField(
            value = searchText,
            onValueChange = {
                searchText = it
                viewModel.searchCommodities(it)
            },
            placeholder = { Text("Search commodity...") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp)
        )
        if (commodities.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No commodities found", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(commodities) { commodity ->
                    CommodityCard(commodity)
                }
            }
        }
    }
}

@Composable
fun CommodityCard(commodity: Commodity) {
    val isBelowMSP = commodity.cityPrice < commodity.mspValue
    val statusColor = if (isBelowMSP) Color(0xFFE53935) else Color(0xFF4CAF50)
    val statusText = if (isBelowMSP) "Below MSP ⚠️" else "Fair Price ✓"

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = commodity.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(text = "Unit: ${commodity.unit}", color = Color.Gray, fontSize = 12.sp)
                Text(text = "MSP: ₹${commodity.mspValue}", color = Color.Gray, fontSize = 12.sp)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "₹${commodity.cityPrice}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFFE65100)
                )
                Text(
                    text = statusText,
                    color = statusColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}


