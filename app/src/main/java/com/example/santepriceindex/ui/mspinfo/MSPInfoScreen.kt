package com.example.santepriceindex.ui.mspinfo

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.santepriceindex.viewmodel.CommodityViewModel

@Composable
fun MSPInfoScreen(viewModel: CommodityViewModel) {
    val commodities by viewModel.commodities.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "MSP Info",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Government Minimum Support Prices",
            fontSize = 13.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Info Banner
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4))
        ) {
            Text(
                text = "⚠️ If your selling price is below MSP, you may be selling at a loss. Always price above MSP.",
                modifier = Modifier.padding(12.dp),
                fontSize = 13.sp,
                color = Color(0xFF5D4037)
            )
        }

        if (commodities.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No data available", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(commodities) { commodity ->
                    val isBelowMSP = commodity.cityPrice < commodity.mspValue

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isBelowMSP)
                                Color(0xFFFFEBEE) else Color(0xFFF1F8E9)
                        ),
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
                                Text(
                                    text = commodity.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Mandi Price: ₹${commodity.cityPrice}/${commodity.unit}",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "MSP: ₹${commodity.mspValue}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (isBelowMSP)
                                        Color(0xFFE53935) else Color(0xFF2E7D32)
                                )
                                Text(
                                    text = if (isBelowMSP) "⚠️ Below MSP!" else "✓ Above MSP",
                                    fontSize = 12.sp,
                                    color = if (isBelowMSP)
                                        Color(0xFFE53935) else Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}