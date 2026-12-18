package com.graphees.statspos.presentation.ui.screens.main.main.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.graphees.statspos.domain.models.reports.sales.SalesItemsReport
import com.graphees.statspos.utils.HP

@Composable
fun MostSellingItemsCard(
    items: List<SalesItemsReport>,
    modifier: Modifier = Modifier,
) {
    val headerColor = Color(0xFFDDF5E8)
    val primaryColor = Color(0xFF159447)
    val textColor = Color(0xFF101828)
    val borderColor = Color(0xFFA8DEC0)
    val progressColor = Color(0xFF2196F3)

    var isExpanded by rememberSaveable {
        mutableStateOf(false)
    }

    val visibleItems = if (isExpanded) {
        items
    } else {
        items.take(3)
    }

    val maxQty = items.maxOfOrNull { it.totalQty!! } ?: 0.0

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
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(32.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Most Selling Items",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                    modifier = Modifier.weight(1f)
                )

                // Expand / Collapse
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
                    .background(Color(0xFFF3F8F5))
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
                    text = "Qty",
                    modifier = Modifier.weight(1f),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    color = textColor
                )

                if (HP.settings.saleCartons == true) {
                    Text(
                        text = "Crtn",
                        modifier = Modifier.weight(1f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center,
                        color = textColor
                    )
                }
            }

            // Items
            visibleItems.forEachIndexed { index, item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .padding(
                            horizontal = 12.dp,
                            vertical = 7.dp
                        ),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.itemname ?: "",
                            modifier = Modifier.weight(1.5f),
                            fontSize = 13.sp,
                            color = textColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Text(
                            text = item.qty.toString(),
                            modifier = Modifier.weight(1f),
                            fontSize = 13.sp,
                            color = textColor,
                            textAlign = TextAlign.Center
                        )

                        if (HP.settings.saleCartons == true) {
                            Text(
                                text = item.crtn.toString(),
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp,
                                color = textColor,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = {
                        if (maxQty > 0) {
                            (item.totalQty!! / maxQty)
                                .toFloat()
                                .coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .padding(horizontal = 12.dp),
                    color = primaryColor,
                    trackColor = Color(0xFFE9EDF3),
                    strokeCap = androidx.compose.ui.graphics.StrokeCap.Round,
                    gapSize = 0.dp,
                    drawStopIndicator = {}
                )

                Spacer(Modifier.height(8.dp))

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
