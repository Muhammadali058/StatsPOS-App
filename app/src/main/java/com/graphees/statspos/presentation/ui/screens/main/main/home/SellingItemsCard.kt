package com.graphees.statspos.presentation.ui.screens.main.main.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.domain.models.reports.sales.SalesItemsReport
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.utils.HP

// Most selling and less selling items in one card, with a tab for each
@Composable
fun SellingItemsCard(
    modifier: Modifier = Modifier,
    mostSellingItems: List<SalesItemsReport>,
    lessSellingItems: List<SalesItemsReport>,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val items = if (selectedTab == 0) mostSellingItems else lessSellingItems
    val maxQty = items.maxOfOrNull { it.totalQty ?: 0.0 } ?: 0.0

    HomeListCard(
        modifier = modifier,
        title = "Selling Items",
        icon = Icons.Default.BarChart,
        iconColor = green,
        items = items,
        belowHeader = {
            SellingTabs(
                tabs = listOf("Most selling", "Less selling"),
                selectedTab = selectedTab,
                onTabClick = {
                    selectedTab = it
                },
            )
        },
    ) { item ->
        SellingItemRow(
            item = item,
            maxQty = maxQty,
        )
    }
}

@Composable
private fun SellingTabs(
    tabs: List<String>,
    selectedTab: Int,
    onTabClick: (Int) -> Unit,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp, bottom = 4.dp)
            .background(textColor.copy(0.06f), RoundedCornerShape(9.dp))
            .padding(3.dp),
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = index == selectedTab

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(7.dp))
                    .background(
                        if (isSelected)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            Color.Transparent
                    )
                    .clickable {
                        onTabClick(index)
                    }
                    .padding(vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = tab,
                    color = if (isSelected) textColor else textColor.copy(0.65f),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

@Composable
private fun SellingItemRow(
    item: SalesItemsReport,
    maxQty: Double,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer
    val progress = if (maxQty > 0)
        ((item.totalQty ?: 0.0) / maxQty).toFloat().coerceIn(0f, 1f)
    else
        0f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f),
        ) {
            Text(
                text = item.itemname.orEmpty(),
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
                color = green,
                trackColor = green.copy(0.12f),
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {},
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(
            horizontalAlignment = Alignment.End,
        ) {
            Text(
                text = "${HP.formatDecimal(item.qty ?: 0.0, addComma = true)} Qty",
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
            if (HP.settings.saleCartons == true) {
                Text(
                    text = "${item.crtn ?: 0} Crtn",
                    color = textColor.copy(0.65f),
                    fontSize = 12.sp,
                    maxLines = 1,
                )
            }
        }
    }
}
