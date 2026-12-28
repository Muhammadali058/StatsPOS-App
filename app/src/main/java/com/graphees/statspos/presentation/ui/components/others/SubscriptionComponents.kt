package com.graphees.statspos.presentation.ui.components.others

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.layout
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.math.abs

/** Colored header with a card overlapping its bottom edge */
@Composable
internal fun SubscriptionHeader(
    card: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    val overlap = 48.dp

    Column {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(
                        bottomStart = 32.dp,
                        bottomEnd = 32.dp
                    )
                )
                .padding(horizontal = 16.dp)
                .padding(top = 12.dp, bottom = 28.dp + overlap),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )

        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                // Move the card up over the header
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    val offset = overlap.roundToPx()
                    layout(placeable.width, (placeable.height - offset).coerceAtLeast(0)) {
                        placeable.place(0, -offset)
                    }
                }
        ) {
            card()
        }
    }
}

/** Share of the paid period that is still left, from 0 to 1 */
internal fun remainingProgress(
    paymentDate: LocalDate?,
    expiryDate: LocalDate?,
    daysLeft: Int,
): Float {
    if (paymentDate == null || expiryDate == null) return 0f

    val totalDays = ChronoUnit.DAYS.between(paymentDate, expiryDate)
    if (totalDays <= 0) return 0f

    return (daysLeft.toFloat() / totalDays).coerceIn(0f, 1f)
}

@Composable
internal fun DaysLeftRing(
    daysLeft: Int,
    progress: Float,
    contentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
) {
    ProgressRing(
        progress = progress,
        color = contentColor,
    ) {
        Text(
            text = abs(daysLeft).toString(),
            color = contentColor,
            fontSize = 64.sp,
            lineHeight = 64.sp,
            letterSpacing = (-1).sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = when {
                daysLeft == -1 -> "day over"
                daysLeft < 0 -> "days over"
                daysLeft == 1 -> "day left"
                else -> "days left"
            },
            color = contentColor,
        )
    }
}

@Composable
internal fun ProgressRing(
    progress: Float,
    color: Color,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(
        modifier = Modifier.size(204.dp),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val strokeWidth = 14.dp.toPx()
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)
            val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)

            drawArc(
                color = color.copy(alpha = .22f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(strokeWidth),
            )

            if (progress > 0f) {
                drawArc(
                    color = color,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(strokeWidth, cap = StrokeCap.Round),
                )
            }
        }

        Column(
            // Screen readers read the lines as one text
            modifier = Modifier.semantics(mergeDescendants = true) {},
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
internal fun DatesCard(
    paymentDate: LocalDate?,
    expiryDate: LocalDate?,
    isExpired: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            DateItem(
                modifier = Modifier.weight(1f),
                icon = Icons.Outlined.CreditCard,
                title = "Last payment",
                date = paymentDate,
            )

            VerticalDivider(
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .1f)
            )

            DateItem(
                modifier = Modifier.weight(1f),
                icon = if (isExpired) Icons.Outlined.EventBusy else Icons.Outlined.CalendarMonth,
                title = if (isExpired) "Expired on" else "Expires on",
                date = expiryDate,
                isError = isExpired,
            )
        }
    }
}

@Composable
private fun DateItem(
    modifier: Modifier,
    icon: ImageVector,
    title: String,
    date: LocalDate?,
    isError: Boolean = false,
) {
    val errorColor = MaterialTheme.colorScheme.error

    Column(modifier.padding(20.dp)) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isError) errorColor else MaterialTheme.colorScheme.primary,
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = title,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .65f),
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )

        Spacer(Modifier.height(2.dp))

        Text(
            text = date?.format(DateTimeFormatter.ofPattern("dd MMM yyyy")) ?: "-",
            color = if (isError) errorColor else MaterialTheme.colorScheme.onPrimaryContainer,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
        )
    }
}

@Composable
internal fun SupportCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Default.SupportAgent,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = "Contact Support",
                modifier = Modifier.weight(1f),
                fontWeight = FontWeight.Medium,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .65f),
            )
        }
    }
}

@Composable
internal fun PayNowButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
    ) {
        Icon(Icons.Default.CreditCard, null)
        Spacer(Modifier.width(8.dp))
        Text("Pay Now")
    }
}
