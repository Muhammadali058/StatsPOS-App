package com.graphees.statspos.presentation.ui.screens.main.main.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// How many entries show before the card is expanded
private const val COLLAPSED_ITEMS = 3

/**
 * The card for one list on the home screen.
 *
 * It shows the first 3 [items]. When there are more, an arrow in the header shows all of them.
 * [belowHeader] is optional, such as the tabs of the selling items.
 */
@Composable
fun <T> HomeListCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: ImageVector,
    iconColor: Color,
    items: List<T>,
    belowHeader: @Composable () -> Unit = {},
    itemContent: @Composable (T) -> Unit,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    val visibleItems = if (isExpanded) items else items.take(COLLAPSED_ITEMS)

    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        border = BorderStroke(1.dp, textColor.copy(0.08f)),
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 12.dp)
                .padding(top = 12.dp, bottom = 4.dp),
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(iconColor.copy(0.12f), RoundedCornerShape(9.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = title,
                    color = textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .weight(1f),
                )

                // Expand / Collapse
                if (items.size > COLLAPSED_ITEMS) {
                    IconButton(
                        modifier = Modifier.size(30.dp),
                        onClick = {
                            isExpanded = !isExpanded
                        },
                    ) {
                        Icon(
                            imageVector = if (isExpanded)
                                Icons.Default.ExpandLess
                            else
                                Icons.Default.ExpandMore,
                            contentDescription = if (isExpanded) "Collapse" else "Expand",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                }
            }

            belowHeader()

            if (items.isEmpty()) {
                Text(
                    text = "No items",
                    color = textColor.copy(0.65f),
                    fontSize = 13.sp,
                    modifier = Modifier
                        .padding(vertical = 10.dp),
                )
            }

            visibleItems.forEachIndexed { index, item ->
                itemContent(item)

                if (index != visibleItems.lastIndex) {
                    HorizontalDivider(
                        thickness = 1.dp,
                        color = textColor.copy(0.06f),
                    )
                }
            }
        }
    }
}

// Name with a small note below it, and a label on the right
@Composable
fun HomeItemRow(
    name: String,
    note: String,
    label: @Composable () -> Unit,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = name,
                color = textColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = note,
                color = textColor.copy(0.65f),
                fontSize = 12.sp,
                maxLines = 1,
            )
        }
        Spacer(Modifier.width(8.dp))
        label()
    }
}
