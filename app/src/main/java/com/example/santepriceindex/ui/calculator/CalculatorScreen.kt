package com.example.santepriceindex.ui.calculator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.santepriceindex.model.Commodity
import com.example.santepriceindex.viewmodel.CommodityViewModel
@OptIn(ExperimentalMaterial3Api::class)

@Composable
fun CalculatorScreen(viewModel: CommodityViewModel) {
    val commodities by viewModel.commodities.collectAsState()
    val calcResult by viewModel.calcResult.collectAsState()

    var selectedCommodity by remember { mutableStateOf<Commodity?>(null) }
    var quantity by remember { mutableStateOf("") }
    var transport by remember { mutableStateOf("") }
    var overhead by remember { mutableStateOf("") }
    var profit by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Profit Calculator", fontSize = 24.sp, fontWeight = FontWeight.Bold)

        // Commodity Dropdown
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = selectedCommodity?.name ?: "Select Commodity",
                onValueChange = {},
                readOnly = true,
                label = { Text("Commodity") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.fillMaxWidth().menuAnchor()
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                commodities.forEach { commodity ->
                    DropdownMenuItem(
                        text = { Text("${commodity.name} — ₹${commodity.cityPrice}/${commodity.unit}") },
                        onClick = {
                            selectedCommodity = commodity
                            expanded = false
                        }
                    )
                }
            }
        }

        OutlinedTextField(
            value = quantity,
            onValueChange = { quantity = it },
            label = { Text("Quantity (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = transport,
            onValueChange = { transport = it },
            label = { Text("Transport Cost (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = overhead,
            onValueChange = { overhead = it },
            label = { Text("Overhead Cost (₹)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = profit,
            onValueChange = { profit = it },
            label = { Text("Desired Profit (%)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // GenAI Suggestion Chip
        SuggestionChip(
            onClick = { profit = "20" },
            label = { Text("💡 Suggested: 20%") }
        )

        Button(
            onClick = {
                val commodity = selectedCommodity ?: return@Button
                val qty = quantity.toDoubleOrNull() ?: return@Button
                val trans = transport.toDoubleOrNull() ?: 0.0
                val over = overhead.toDoubleOrNull() ?: 0.0
                val prof = profit.toDoubleOrNull() ?: return@Button
                viewModel.calculateRRP(commodity, qty, trans, over, prof)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100))
        ) {
            Text("Calculate RRP", color = Color.White, fontWeight = FontWeight.Bold)
        }

        // Result Card
        if (calcResult.isNotEmpty()) {
            val rrp = calcResult["rrp"] ?: 0.0
            val msp = selectedCommodity?.mspValue ?: 0.0
            val isBelowMSP = rrp < msp

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isBelowMSP) Color(0xFFFFEBEE) else Color(0xFFF1F8E9)
                ),
                elevation = CardDefaults.cardElevation(6.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Result", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    ResultRow("Cost Price/kg", "₹%.2f".format(calcResult["costPricePerKg"]))
                    ResultRow("Recommended Price (RRP)", "₹%.2f".format(rrp), highlight = true)
                    ResultRow("Net Profit/kg", "₹%.2f".format(calcResult["netProfitPerKg"]))
                    ResultRow("Total Profit", "₹%.2f".format(calcResult["totalProfit"]))
                    if (isBelowMSP) {
                        Text(
                            "⚠️ MSP Alert: RRP ₹%.2f is below MSP ₹%.2f".format(rrp, msp),
                            color = Color(0xFFE53935),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ResultRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 14.sp, color = Color.Gray)
        Text(
            value,
            fontSize = 14.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            color = if (highlight) Color(0xFFE65100) else Color.Black
        )
    }
}