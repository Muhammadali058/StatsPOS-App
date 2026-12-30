package com.graphees.statspos.presentation.ui.components.others

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.graphees.statspos.presentation.ui.theme.blue
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.utils.HP

// One heading and its value in the middle part of a BillCard
data class BillDetail(
    val heading: String,
    val value: String?,
)

/**
 * The card for one bill in the pending and posted lists of sales and purchase.
 * Change the design here and all four lists change.
 *
 * [billOn] is "Cash" or "Credit". [billType] is "Sales", "Purchase", "Return" or "Rejection".
 * A button shows only when its click is given.
 */
@Composable
fun BillCard(
    modifier: Modifier = Modifier,
    name: String,
    imageUrl: String?,
    date: String?,
    billOn: String?,
    billType: String?,
    details: List<BillDetail>,
    total: Double,
    onClick: () -> Unit,
    onPrintClick: (() -> Unit)? = null,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
) {
    ListCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = ConstantPaddings.LIST_PADDING_VERTICAL),
        onClick = onClick,
    ) {
        BillCardHeader(
            name = name,
            imageUrl = imageUrl,
            date = date,
            billOn = billOn,
            billType = billType,
        )
        Spacer(Modifier.height(10.dp))
        BillCardDetails(details)
        Spacer(Modifier.height(10.dp))
        BillCardFooter(
            total = total,
            onPrintClick = onPrintClick,
            onEditClick = onEditClick,
            onDeleteClick = onDeleteClick,
        )
    }
}

@Composable
private fun BillCardHeader(
    name: String,
    imageUrl: String?,
    date: String?,
    billOn: String?,
    billType: String?,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AccountAvatar(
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
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f),
                ) {
                    Text(
                        text = name,
                        color = textColor,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = formatBillDate(date),
                        color = textColor.copy(0.65f),
                        fontSize = 12.sp,
                    )
                }

                BillOnLabel(billOn.orEmpty())
                BillTypeLabel(billType.orEmpty())
            }
        }
    }
}

// Up to four details stay in one row, more than that go in rows of three
@Composable
private fun BillCardDetails(
    details: List<BillDetail>,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer
    val columns = if (details.size > 4) 3 else details.size.coerceAtLeast(1)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(textColor.copy(0.05f), RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        details.chunked(columns).forEach { rowDetails ->
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                rowDetails.forEach { detail ->
                    Column(
                        modifier = Modifier
                            .weight(1f),
                    ) {
                        Text(
                            text = detail.heading,
                            color = textColor.copy(0.65f),
                            fontSize = 12.sp,
                            maxLines = 1,
                        )
                        Text(
                            text = detail.value.orEmpty(),
                            color = textColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                // Keeps the last row in line with the rows above it
                repeat(columns - rowDetails.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun BillCardFooter(
    total: Double,
    onPrintClick: (() -> Unit)?,
    onEditClick: (() -> Unit)?,
    onDeleteClick: (() -> Unit)?,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f),
        ) {
            Text(
                text = "Total",
                color = textColor.copy(0.65f),
                fontSize = 12.sp,
            )
            Text(
                text = "Rs. ${HP.formatDecimal(total, addComma = true)}",
                color = textColor,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
        }

        if (onPrintClick != null) {
            PrintIconButton(onClick = onPrintClick)
        }
        if (onEditClick != null) {
            EditIconButton(onClick = onEditClick)
        }
        if (onDeleteClick != null) {
            DeleteIconButton(onClick = onDeleteClick)
        }
    }
}

// Photo of the customer or vendor
@Composable
fun AccountAvatar(
    name: String,
    imageUrl: String?,
    modifier: Modifier = Modifier,
) {
    PhotoOrLetter(
        name = name,
        imageUrl = imageUrl,
        size = 42.dp,
        shape = CircleShape,
        letterSize = 17.sp,
        contentScale = ContentScale.Crop,
        modifier = modifier,
    )
}

// Photo of the item, the whole photo stays visible
@Composable
fun ItemPhoto(
    name: String,
    imageUrl: String?,
    modifier: Modifier = Modifier,
) {
    PhotoOrLetter(
        name = name,
        imageUrl = imageUrl,
        size = 60.dp,
        shape = RoundedCornerShape(10.dp),
        letterSize = 22.sp,
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}

// The photo, or the first letter of the name when there is no photo
@Composable
private fun PhotoOrLetter(
    name: String,
    imageUrl: String?,
    size: Dp,
    shape: Shape,
    letterSize: TextUnit,
    contentScale: ContentScale,
    modifier: Modifier = Modifier,
) {
    var isPhotoLoaded by remember(imageUrl) { mutableStateOf(false) }
    val background = if (isPhotoLoaded)
        Color.Transparent
    else
        MaterialTheme.colorScheme.primary.copy(0.1f)

    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(background),
        contentAlignment = Alignment.Center,
    ) {
        if (!isPhotoLoaded) {
            Text(
                text = name.trim().take(1).uppercase(),
                color = MaterialTheme.colorScheme.primary,
                fontSize = letterSize,
                fontWeight = FontWeight.SemiBold,
            )
        }

        if (!imageUrl.isNullOrEmpty()) {
            AsyncImage(
                model = HP.getImageUrl(imageUrl),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize(),
                contentScale = contentScale,
                onSuccess = {
                    isPhotoLoaded = true
                },
            )
        }
    }
}

// Sales and purchase are blue, returns and rejections are red
@Composable
fun BillTypeLabel(
    billType: String,
    modifier: Modifier = Modifier,
) {
    val isReturn = billType == "Return" || billType == "Rejection"

    BillLabel(
        text = billType,
        color = Color.White,
        background = if (isReturn) red else blue,
        modifier = modifier,
    )
}

// Cash is green, credit is yellow
@Composable
fun BillOnLabel(
    billOn: String,
    modifier: Modifier = Modifier,
) {
    if (billOn == "Credit") {
        YellowLabel(billOn, modifier)
    } else {
        val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

        BillLabel(
            text = billOn,
            color = if (isDark) Color(0xFFA5E0B1) else green,
            background = if (isDark) Color(0xFF173A20) else Color(0xFFE4F4E7),
            modifier = modifier,
        )
    }
}

// Used for credit bills and for the discount of an item
@Composable
fun YellowLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    BillLabel(
        text = text,
        color = if (isDark) Color(0xFFFFD88F) else Color(0xFF7A4A00),
        background = if (isDark) Color(0xFF42300F) else Color(0xFFFDEFD3),
        modifier = modifier,
    )
}

// Used for low stock and expired items
@Composable
fun RedLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    BillLabel(
        text = text,
        color = if (isDark) Color(0xFFFFB4B4) else red,
        background = if (isDark) Color(0xFF4A1A1A) else Color(0xFFFAE5E5),
        modifier = modifier,
    )
}

// Used for the tax of an item
@Composable
fun GreyLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    val textColor = MaterialTheme.colorScheme.onPrimaryContainer

    BillLabel(
        text = text,
        color = textColor.copy(0.75f),
        background = textColor.copy(0.07f),
        modifier = modifier,
    )
}

@Composable
private fun BillLabel(
    text: String,
    color: Color,
    background: Color,
    modifier: Modifier = Modifier,
) {
    if (text.isBlank()) return

    Text(
        text = text,
        color = color,
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        softWrap = false,
        modifier = modifier
            .background(background, RoundedCornerShape(7.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    )
}

// "R" -> "Retail", "W" -> "Wholesale"
fun retailWholesaleName(type: String?): String =
    when (type) {
        "R" -> "Retail"
        "W" -> "Wholesale"
        else -> type.orEmpty()
    }

// "30/12/2026,9:58PM" -> "30/12/2026, 9:58 PM"
private fun formatBillDate(date: String?): String =
    date.orEmpty()
        .split(",")
        .joinToString(", ") { it.trim() }
        .replace("AM", " AM")
        .replace("PM", " PM")
