package com.example.santepriceindex.ui.priceboard

import androidx.compose.foundation.background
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
fun PriceBoardScreen(viewModel: CommodityViewModel) {
    val commodities by viewModel.commodities.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp)
    ) {
        Text(
            text = "📋 PRICE BOARD",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFFEB3B),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
        )

        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("ITEM", color = Color(0xFFFFEB3B),
                fontWeight = FontWeight.Bold, fontSize = 14.sp,
                modifier = Modifier.weight(2f))
            Text("UNIT", color = Color(0xFFFFEB3B),
                fontWeight = FontWeight.Bold, fontSize = 14.sp,
                modifier = Modifier.weight(1f))
            Text("MANDI ₹", color = Color(0xFFFFEB3B),
                fontWeight = FontWeight.Bold, fontSize = 14.sp,
                modifier = Modifier.weight(1.5f))
            Text("MSP ₹", color = Color(0xFFFFEB3B),
                fontWeight = FontWeight.Bold, fontSize = 14.sp,
                modifier = Modifier.weight(1.5f))
        }

        HorizontalDivider(color = Color(0xFFFFEB3B), thickness = 1.dp)
        Spacer(modifier = Modifier.height(8.dp))

        if (commodities.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No data available", color = Color.Gray)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(commodities) { commodity ->
                    val isBelowMSP = commodity.cityPrice < commodity.mspValue
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = commodity.name,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(2f)
                        )
                        Text(
                            text = commodity.unit,
                            color = Color.White,
                            fontSize = 16.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "₹${commodity.cityPrice}",
                            color = Color(0xFFFFEB3B),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1.5f)
                        )
                        Text(
                            text = "₹${commodity.mspValue}",
                            color = if (isBelowMSP) Color(0xFFE53935) else Color(0xFF4CAF50),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.weight(1.5f)
                        )
                    }
                    HorizontalDivider(color = Color(0xFF333333), thickness = 0.5.dp)
                }
            }
        }
    }
}