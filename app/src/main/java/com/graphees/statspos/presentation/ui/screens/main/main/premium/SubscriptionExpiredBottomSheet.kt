package com.graphees.statspos.presentation.ui.screens.main.main.premium

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.domain.models.main.AppSubscription
import com.graphees.statspos.presentation.ui.components.others.BottomSheet
import com.graphees.statspos.presentation.ui.components.others.DatesCard
import com.graphees.statspos.presentation.ui.components.others.DaysLeftRing
import com.graphees.statspos.presentation.ui.components.others.SupportCard
import com.graphees.statspos.utils.HP

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubscriptionExpiredBottomSheet(
    subscription: AppSubscription = HP.appSubscription,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val daysUntilLocked = subscription.daysUntilLocked()
    val timeLeft = when {
        daysUntilLocked <= 0 -> "Today is the last day you can use StatsPOS."
        daysUntilLocked == 1 -> "You can keep using StatsPOS for 1 more day."
        else -> "You can keep using StatsPOS for $daysUntilLocked more days."
    }

    BottomSheet(
        modifier = Modifier
            .fillMaxSize(),
        sheetState = sheetState,
        onDismissRequest = onDismiss,
        backgroundColor = MaterialTheme.colorScheme.background,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))

                DaysLeftRing(
                    daysLeft = subscription.expiryDays ?: 0,
                    progress = 0f,
                    contentColor = MaterialTheme.colorScheme.primary,
                )

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Your subscription has expired",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "$timeLeft To renew your subscription, contact us.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    letterSpacing = 0.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(24.dp))

                DatesCard(
                    paymentDate = subscription.paymentDate?.let { HP.toLocalDate(it) },
                    expiryDate = subscription.expiryDate?.let { HP.toLocalDate(it) },
                    isExpired = true,
                )

                Spacer(Modifier.height(12.dp))

                SupportCard()
            }

            Column(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 12.dp)
            ) {
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Continue")
                }
            }
        }
    }
}
