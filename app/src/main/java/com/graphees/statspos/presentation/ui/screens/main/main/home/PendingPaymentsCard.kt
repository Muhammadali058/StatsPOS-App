package com.graphees.statspos.presentation.ui.screens.main.main.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.presentation.ui.components.ListCallIcon
import com.graphees.statspos.presentation.ui.components.ListWhatsappIcon
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.openCall
import com.graphees.statspos.utils.HP
import java.time.format.DateTimeFormatter

@Composable
fun PendingPaymentsCard(
    items: List<Accounts>,
    grandTotal: Double,
    modifier: Modifier = Modifier,
    onCustomerClick: (Accounts) -> Unit,
    onWhatsappClick: (Accounts) -> Unit,
) {
    val primaryColor = Color(0xFF0554F2)
    val textColor = Color(0xFF101828)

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
            .fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            // region Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
//                    .background(headerColor.copy(0.1f))
//                    .padding(horizontal = 14.dp, vertical = 6.dp)
                ,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.AccountBalanceWallet,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Pending Payments",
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
            // endregion

            // region Total pending amount
            Column(
                modifier = Modifier,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "Rs. ${HP.formatDecimal(grandTotal, addComma = true)}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.error
                    )
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.error
                    ) {
                        Text(
                            text = "${items.size} Customers",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onError,
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 6.dp
                            )
                        )
                    }
                }
                Text(
                    text = "Total receivable balance",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            // endregion


            // Items
            visibleItems.forEachIndexed { index, item ->
                PendingCustomerItem(
                    account = item,
                    onWhatsappClick = onWhatsappClick,
                    onClick = {
                        onCustomerClick(item)
                    }
                )

                if (index != visibleItems.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )
                }
            }
        }
    }
}


@Composable
private fun PendingCustomerItem(
    account: Accounts,
    onWhatsappClick: (Accounts) -> Unit,
    onClick: () -> Unit
) {
    val context = LocalContext.current

    val daysLeft = account.days!!

    val (status, statusColor, statusBackground) = when {
        daysLeft < 0 -> Triple(
            "${-daysLeft} days over",
            red,
            red.copy(0.1f)
        )

        daysLeft == 0 -> Triple(
            "Today",
            MaterialTheme.colorScheme.primary,
            MaterialTheme.colorScheme.primary.copy(0.1f)
        )

        else -> Triple(
            "$daysLeft days left",
            green,
            green.copy(0.1f)
        )
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Customer initials
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier.size(42.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = account.accountName!!
                        .split(" ")
                        .filter { it.isNotBlank() }
                        .take(2)
                        .joinToString("") { it.first().uppercase() },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }

        Spacer(Modifier.width(10.dp))

        // Customer details
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = account.accountName!!,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                style = TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Text(
                    text = "Due Date: ",
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                )
                Text(
                    text = account.dueDate.toString(),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    style = TextStyle(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                    )
                )
            }

            if (account.contact!!.isNotEmpty()) {
                Spacer(Modifier.height(4.dp))
                Row {
                    ListWhatsappIcon(
                        buttonSize = 24.dp,
                        size = 16.dp,
                    ) {
                        onWhatsappClick(account)
                    }
                    Spacer(Modifier.width(8.dp))
                    ListCallIcon(
                        buttonSize = 24.dp,
                        size = 14.dp,
                    )  {
                        openCall(context, account.contact!!)
                    }
                }
            }

        }

        Spacer(Modifier.width(6.dp))

        // Pending amount and due status
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Rs. ${HP.formatDecimal(account.balance, addComma = true)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1
            )

            Surface(
                shape = RoundedCornerShape(6.dp),
                color = statusBackground
            ) {
                Text(
                    text = status,
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    modifier = Modifier.padding(
                        horizontal = 7.dp,
                        vertical = 4.dp
                    ),
                    maxLines = 1
                )
            }
        }
    }
}
