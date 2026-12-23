package com.example.game

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.FarmBorder
import com.example.ui.theme.FarmCream
import com.example.ui.theme.FarmGrass
import com.example.ui.theme.PixelSun
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary

@Composable
fun RpgShopMenu(
    world: RpgWorldSnapshot,
    onBuySeed: (CropKind) -> Unit,
    onBuyFeed: () -> Unit,
    onUpgradeTool: () -> Unit,
    onClose: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(0) } // 0: Seeds, 1: Feed & Animals, 2: Tools

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            color = FarmCream,
            border = BorderStroke(2.5.dp, FarmBorder),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .height(420.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Storefront, contentDescription = null, tint = FarmBorder, modifier = Modifier.size(24.dp))
                        Text(
                            text = "Oliver's Market (${world.coins} Coins)",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = FarmBorder
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = FarmBorder)
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Category Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ShopTabButton(title = "Seeds", selected = selectedCategory == 0) { selectedCategory = 0 }
                    ShopTabButton(title = "Feed & Animals", selected = selectedCategory == 1) { selectedCategory = 1 }
                    ShopTabButton(title = "Tools", selected = selectedCategory == 2) { selectedCategory = 2 }
                }

                Spacer(Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    if (selectedCategory == 0) {
                        items(CropKind.entries) { c ->
                            ShopItemRow(
                                title = "3x ${c.labelEn} Seeds",
                                subtitle = "Growth time: ${c.growSeconds}s • High Profit",
                                priceText = "${c.seedCost * 3} Coins",
                                onBuy = { onBuySeed(c) }
                            )
                        }
                    } else if (selectedCategory == 1) {
                        item {
                            ShopItemRow(
                                title = "4x Animal Feed Packs",
                                subtitle = "For Hens, Ducks, Pigs & Sheep",
                                priceText = "24 Coins",
                                onBuy = onBuyFeed
                            )
                        }
                    } else {
                        item {
                            ShopItemRow(
                                title = "Upgrade Tool (Lv.${world.toolLevel} → ${world.toolLevel + 1})",
                                subtitle = "Faster tilling & watering efficiency",
                                priceText = "${world.toolLevel * 120} Coins",
                                onBuy = onUpgradeTool
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShopTabButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (selected) FarmGrass else SurfaceWhite,
        border = BorderStroke(1.5.dp, FarmBorder),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier
            .height(36.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) Color.White else FarmBorder
            )
        }
    }
}

@Composable
private fun ShopItemRow(
    title: String,
    subtitle: String,
    priceText: String,
    onBuy: () -> Unit
) {
    Surface(
        color = SurfaceWhite,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, FarmBorder.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = FarmBorder)
                Spacer(Modifier.height(2.dp))
                Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onBuy,
                colors = ButtonDefaults.buttonColors(containerColor = FarmGrass),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(priceText, style = MaterialTheme.typography.labelMedium, color = Color.White)
            }
        }
    }
}
