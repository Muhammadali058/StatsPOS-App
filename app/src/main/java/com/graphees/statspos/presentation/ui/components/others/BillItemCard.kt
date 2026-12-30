package com.graphees.statspos.presentation.ui.components.others

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.domain.models.purchase.PurchaseBillItems
import com.graphees.statspos.domain.models.sales.SalesBillItems
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.utils.HP
import kotlin.math.abs

/**
 * The card for one item inside a bill.
 *
 * Every list in [detailLines] is one line, such as Qty and Rate, then Crtn and Crtn Rate.
 * The discount and the tax show only when they are not zero.
 * The delete icon shows only when [onDeleteClick] is given.
 * When [profit] is given it is highlighted, and the total moves to the left.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BillItemCard(
    modifier: Modifier = Modifier,
    name: String,
    imageUrl: String?,
    detailLines: List<List<BillDetail>>,
    disc: Double?,
    tax: Double? = null,
    total: Double?,
    profit: Double? = null,
    onClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null,
) {
    val hasDisc = disc != null && disc != 0.0
    val hasTax = tax != null && tax != 0.0

    ListCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ConstantPaddings.LIST_PADDING_VERTICAL),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            ItemPhoto(
                name = name,
                imageUrl = imageUrl,
            )
            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth(),
                ) {
                    Text(
                        text = name,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f),
                    )
                    if (onDeleteClick != null) {
                        Spacer(Modifier.width(8.dp))
                        DeleteIconButton(onClick = onDeleteClick)
                    }
                }

                Spacer(Modifier.height(4.dp))

                if (detailLines.size == 1 && !hasDisc && !hasTax && profit == null) {
                    // Short card, the total stays beside the details
                    ItemTotalRow(total, profit) {
                        ItemDetailsLine(detailLines.first())
                    }
                } else {
                    detailLines.forEach { details ->
                        ItemDetailsLine(details)
                        Spacer(Modifier.height(2.dp))
                    }
                    Spacer(Modifier.height(2.dp))
                    ItemTotalRow(total, profit) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            if (profit != null) {
                                ItemDetailsLine(
                                    details = listOf(
                                        BillDetail("Total", HP.formatDecimal(total, addComma = true)),
                                    ),
                                    modifier = Modifier
                                        .align(Alignment.CenterVertically),
                                )
                            }
                            if (hasDisc) {
                                YellowLabel("Disc ${HP.formatDecimal(disc, addComma = true)}")
                            }
                            if (hasTax) {
                                GreyLabel("Tax ${HP.formatDecimal(tax, addComma = true)}")
                            }
                        }
                    }
                }
            }
        }
    }
}

// Item of a sales bill, used where the bill is made and where it is viewed
@Composable
fun SalesBillItemCard(
    modifier: Modifier = Modifier,
    item: SalesBillItems,
    onClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null,
) {
    BillItemCard(
        modifier = modifier,
        name = item.itemname.orEmpty(),
        imageUrl = item.imageUrl,
        detailLines = salesDetailLines(item),
        disc = item.disc,
        total = item.total,
        onClick = onClick,
        onDeleteClick = onDeleteClick,
    )
}

// Item of a purchase bill, used where the bill is made and where it is viewed
@Composable
fun PurchaseBillItemCard(
    modifier: Modifier = Modifier,
    item: PurchaseBillItems,
    onClick: () -> Unit,
    onDeleteClick: (() -> Unit)? = null,
) {
    val disc = item.calculatedDisc ?: 0.0
    val tax = item.tax ?: 0.0
    val crtnCost = if ((item.crtn ?: 0) != 0)
        (item.finalCost ?: 0.0) * (item.crtnSize ?: 0)
    else
        0.0

    BillItemCard(
        modifier = modifier,
        name = item.itemname.orEmpty(),
        imageUrl = item.imageUrl,
        detailLines = buildList {
            add(
                listOf(
                    BillDetail("Qty", HP.formatDecimal(item.qty)),
                    BillDetail("Cost", HP.formatDecimal(item.finalCost, addComma = true)),
                )
            )
            if (HP.settings.saleCartons == true) {
                add(
                    listOf(
                        BillDetail("Crtn", item.crtn?.toString()),
                        BillDetail("Cost Crtn", HP.formatDecimal(crtnCost, addComma = true)),
                    )
                )
            }
            // Without a discount or tax the gross cost is the same as the cost
            if (disc != 0.0 || tax != 0.0) {
                add(
                    listOf(
                        BillDetail("Gross Cost", HP.formatDecimal(item.cost, addComma = true)),
                    )
                )
            }
        },
        disc = disc,
        tax = tax,
        total = item.total,
        onClick = onClick,
        onDeleteClick = onDeleteClick,
    )
}

// Item of a sales bill with its cost and profit
@Composable
fun SalesProfitItemCard(
    modifier: Modifier = Modifier,
    item: SalesBillItems,
    onClick: () -> Unit,
) {
    val cost = item.cost ?: 0.0
    val totalQty = (item.qty ?: 0.0) + ((item.crtn ?: 0) * (item.crtnSize ?: 0))

    BillItemCard(
        modifier = modifier,
        name = item.itemname.orEmpty(),
        imageUrl = item.imageUrl,
        detailLines = salesDetailLines(item) + listOf(
            listOf(
                BillDetail("Cost", HP.formatDecimal(cost, addComma = true)),
                BillDetail("Total Cost", HP.formatDecimal(cost * totalQty, addComma = true)),
            )
        ),
        disc = item.disc,
        total = item.total,
        profit = item.profit ?: 0.0,
        onClick = onClick,
    )
}

// Qty and Rate, then Crtn and Crtn Rate when cartons are used
private fun salesDetailLines(item: SalesBillItems): List<List<BillDetail>> = buildList {
    add(
        listOf(
            BillDetail("Qty", HP.formatDecimal(item.qty)),
            BillDetail("Rate", HP.formatDecimal(item.rate, addComma = true)),
        )
    )
    if (HP.settings.saleCartons == true) {
        add(
            listOf(
                BillDetail("Crtn", item.crtn?.toString()),
                BillDetail("Crtn Rate", HP.formatDecimal(item.crtnRate, addComma = true)),
            )
        )
    }
}

// Qty 3   Rate 111
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ItemDetailsLine(
    details: List<BillDetail>,
    modifier: Modifier = Modifier,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        details.forEach { detail ->
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = textColor.copy(0.65f))) {
                        append("${detail.heading} ")
                    }
                    withStyle(SpanStyle(color = textColor, fontWeight = FontWeight.SemiBold)) {
                        append(detail.value.orEmpty())
                    }
                },
                fontSize = 13.sp,
            )
        }
    }
}

// The highlighted total or profit on the right, with [content] on the left of it
@Composable
private fun ItemTotalRow(
    total: Double?,
    profit: Double?,
    content: @Composable () -> Unit,
) {
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .weight(1f),
        ) {
            content()
        }

        Spacer(Modifier.width(8.dp))
        Text(
            text = if (profit != null)
                "${profitHeading(profit)} ${HP.formatDecimal(abs(profit), addComma = true)}"
            else
                "Rs. ${HP.formatDecimal(total ?: 0.0, addComma = true)}",
            color = if (profit != null) profitTextColor(profit) else primary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier
                .background(
                    if (profit != null) profitBackground(profit) else primary.copy(0.1f),
                    RoundedCornerShape(8.dp)
                )
                .padding(horizontal = 10.dp, vertical = 3.dp),
        )
    }
}

// A minus profit is a loss
fun profitHeading(profit: Double): String = if (profit < 0) "Loss" else "Profit"

// Profit is green, loss is red
@Composable
fun profitTextColor(profit: Double): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    return if (profit < 0) {
        if (isDark) Color(0xFFFFB4B4) else red
    } else {
        if (isDark) Color(0xFFA5E0B1) else green
    }
}

@Composable
fun profitBackground(profit: Double): Color {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    return if (profit < 0) {
        if (isDark) Color(0xFF4A1A1A) else Color(0xFFFAE5E5)
    } else {
        if (isDark) Color(0xFF173A20) else Color(0xFFE4F4E7)
    }
}
