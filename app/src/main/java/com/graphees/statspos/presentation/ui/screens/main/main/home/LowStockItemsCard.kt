package com.graphees.statspos.presentation.ui.screens.main.main.home

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.graphees.statspos.domain.models.items.Items
import com.graphees.statspos.presentation.ui.components.others.RedLabel
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.utils.HP

@Composable
fun LowStockItemsCard(
    items: List<Items>,
    modifier: Modifier = Modifier,
) {
    HomeListCard(
        modifier = modifier,
        title = "Low Stock Items",
        icon = Icons.Default.WarningAmber,
        iconColor = red,
        items = items,
    ) { item ->
        val stock = item.totalStock ?: 0.0

        HomeItemRow(
            name = item.itemname.orEmpty(),
            note = "Min stock ${item.stockWarningMin ?: 0}",
        ) {
            RedLabel(
                if (stock == 0.0)
                    "Out of stock"
                else
                    "${HP.formatDecimal(stock, addComma = true)} left"
            )
        }
    }
}
