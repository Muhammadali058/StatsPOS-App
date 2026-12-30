package com.graphees.statspos.presentation.ui.screens.main.main.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.graphees.statspos.domain.models.items.Items
import com.graphees.statspos.presentation.ui.components.others.RedLabel
import com.graphees.statspos.presentation.ui.components.others.YellowLabel

@Composable
fun ItemsToExpireCard(
    items: List<Items>,
    modifier: Modifier = Modifier,
) {
    HomeListCard(
        modifier = modifier,
        title = "Items To Expire",
        icon = Icons.Default.CalendarMonth,
        iconColor = Color(0xFFB36B00),
        items = items,
    ) { item ->
        val daysLeft = item.daysLeft ?: 0

        HomeItemRow(
            name = item.itemname.orEmpty(),
            note = "Expiry ${item.expiry.orEmpty()}",
        ) {
            when {
                daysLeft <= 0 -> RedLabel("Expired")
                daysLeft == 1 -> YellowLabel("1 day left")
                else -> YellowLabel("$daysLeft days left")
            }
        }
    }
}
