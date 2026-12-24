package com.graphees.statspos.presentation.ui.screens.main.main.home.extras

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.domain.models.accounts.Accounts
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.utils.HP

@Composable
fun PaymentReminderCard(
    account: Accounts,
) {
    val mainColor = Color(0xFF000000)

    val pinkBackground = Color(0xFFFFF0F0)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = Color(0xFFE2E8F0),
                shape = RoundedCornerShape(26.dp)
            ),
        shape = RoundedCornerShape(26.dp),
        color = Color.White,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Payment Reminder Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = pinkBackground,
                        shape = CircleShape
                    )
                    .padding(
                        horizontal = 16.dp,
                        vertical = 15.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = null,
                    tint = red,
                    modifier = Modifier.size(34.dp)
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = "PAYMENT REMINDER",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = mainColor,
                    letterSpacing = 0.5.sp,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = Icons.Default.AccountBalanceWallet,
                    contentDescription = null,
                    tint = mainColor,
                    modifier = Modifier.size(30.dp)
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = "Due Balance",
                    fontSize = 19.sp,
                    color = mainColor,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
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

                Text(
                    text = "Rs. ${HP.formatDecimal(account.balance, addComma = true)}",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.error
                ) {
                    Text(
                        text = status,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onError,
                        modifier = Modifier.padding(
                            horizontal = 10.dp,
                            vertical = 6.dp
                        ),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Due Date
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = mainColor,
                    modifier = Modifier.size(24.dp)
                )

                Spacer(Modifier.width(7.dp))

                Text(
                    text = "Due Date: ",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = mainColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )

                Text(
                    text = account.dueDate.toString(),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = mainColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Greeting
            Text(
                modifier = Modifier
                    .fillMaxWidth(),
                text = "Dear ${account.accountName},",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = mainColor,
            )

            Text(
                modifier = Modifier
                    .fillMaxWidth(),
                text = "Please clear your pending payment. \nThank you!",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = mainColor,
            )

        }
    }
}
