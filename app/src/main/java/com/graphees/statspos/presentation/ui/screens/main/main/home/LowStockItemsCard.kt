package com.graphees.statspos.presentation.ui.screens.main.main.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.domain.models.items.Items

@Composable
fun LowStockItemsCard(
    items: List<Items>,
    modifier: Modifier = Modifier,
) {
    val headerColor = Color(0xFFFFE5E5)
    val primaryColor = Color(0xFFE53935)
    val textColor = Color(0xFF101828)
    val borderColor = Color(0xFFFFCACA)

    var isExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    val visibleItems = if (isExpanded) {
        items
    } else {
        items.take(3)
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerColor)
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Low Stock Items",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    modifier = Modifier.weight(1f)
                )

                // Expand / Collapse button
                if (items.size > 3) {
                    IconButton(
                        modifier = Modifier.size(30.dp),
                        onClick = {
                            isExpanded = !isExpanded
                        }
                    ) {
                        Icon(
                            imageVector = if (isExpanded)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded)
                                "Collapse"
                            else
                                "Expand",
                            tint = Color(0xFF0866D5),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Column headings
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFFFF5F5))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Item",
                    modifier = Modifier.weight(1.5f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )

                Text(
                    text = "Current Stock",
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = textColor
                )

                Text(
                    text = "Min Stock",
                    modifier = Modifier.weight(0.8f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = textColor
                )
            }

            // Items
            visibleItems.forEachIndexed { index, item ->

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .padding(
                            horizontal = 12.dp,
                            vertical = 7.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // Item name and icon
                    Row(
                        modifier = Modifier.weight(1.5f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Inventory2,
                            contentDescription = null,
                            tint = Color(0xFFE57373),
                            modifier = Modifier.size(25.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text(
                            text = item.itemname ?: "",
                            fontSize = 13.sp,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Current Stock
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFFDADA)
                        ) {
                            Text(
                                text = item.totalStock.toString(),
                                modifier = Modifier.padding(
                                    horizontal = 12.dp,
                                    vertical = 5.dp
                                ),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFC62828),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Minimum Stock
                    Text(
                        text = item.stockWarningMin.toString(),
                        modifier = Modifier.weight(0.8f),
                        fontSize = 13.sp,
                        color = textColor,
                        textAlign = TextAlign.Center
                    )
                }

                // Divider
                if (index != visibleItems.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(
                            horizontal = 12.dp
                        ),
                        thickness = 0.5.dp,
                        color = Color(0xFFEEEEEE)
                    )
                }
            }
        }
    }
}
