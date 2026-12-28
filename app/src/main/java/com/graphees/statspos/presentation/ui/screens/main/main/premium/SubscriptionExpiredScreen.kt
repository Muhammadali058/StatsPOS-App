package com.graphees.statspos.presentation.ui.screens.main.main.premium

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.domain.models.main.AppSubscription
import com.graphees.statspos.presentation.ui.components.others.DatesCard
import com.graphees.statspos.presentation.ui.components.others.DaysLeftRing
import com.graphees.statspos.presentation.ui.components.others.PayNowButton
import com.graphees.statspos.presentation.ui.components.others.SubscriptionHeader
import com.graphees.statspos.presentation.ui.components.others.SupportCard
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.theme.StatsPOSTheme
import com.graphees.statspos.utils.HP

@Composable
fun SubscriptionExpiredScreen(
    onPayNow: () -> Unit,
    onContactSupport: () -> Unit,
    onBack: () -> Unit,
) {
    SubscriptionExpiredContent(
        subscription = HP.appSubscription,
        onPayNow = onPayNow,
        onContactSupport = onContactSupport,
        onBack = onBack,
    )
}

@Composable
private fun SubscriptionExpiredContent(
    subscription: AppSubscription,
    onPayNow: () -> Unit,
    onContactSupport: () -> Unit,
    onBack: () -> Unit,
) {
    val contentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Scaffold(
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = "Subscription Expired",
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 16.dp)
            ) {
                SubscriptionHeader(
                    card = {
                        DatesCard(
                            paymentDate = subscription.paymentDate?.let { HP.toLocalDate(it) },
                            expiryDate = subscription.expiryDate?.let { HP.toLocalDate(it) },
                            isExpired = true,
                        )
                    }
                ) {
                    DaysLeftRing(
                        daysLeft = subscription.expiryDays ?: 0,
                        progress = 0f,
                    )

                    Spacer(Modifier.height(20.dp))

                    Text(
                        text = "Renew to keep using StatsPOS",
                        color = contentColor,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "Your monthly subscription has expired. Pay now to use all features of the app again.",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = contentColor,
                        letterSpacing = 0.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(Modifier.height(12.dp))

                SupportCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = onContactSupport,
                )
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 16.dp)
            ) {
                PayNowButton(onClick = onPayNow)
            }
        }
    }
}

// region Previews
@Composable
private fun ExpiredScreenPreviewContent(darkTheme: Boolean = false) {
    StatsPOSTheme(darkTheme = darkTheme) {
        SubscriptionExpiredContent(
            subscription = AppSubscription(
                isActive = true,
                paymentDate = "2026-11-16T00:00:00.000Z",
                expiryDate = "2026-12-16T00:00:00.000Z",
                expiryDays = -12,
            ),
            onPayNow = {},
            onContactSupport = {},
            onBack = {},
        )
    }
}

@Preview(name = "Light")
@Composable
private fun ExpiredScreenPreview() = ExpiredScreenPreviewContent()

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ExpiredScreenDarkPreview() = ExpiredScreenPreviewContent(darkTheme = true)
// endregion
