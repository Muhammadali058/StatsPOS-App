package com.graphees.statspos.presentation.ui.screens.main.main.premium

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.main.AppSubscription
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.DatesCard
import com.graphees.statspos.presentation.ui.components.others.DaysLeftRing
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.PayNowButton
import com.graphees.statspos.presentation.ui.components.others.SubscriptionHeader
import com.graphees.statspos.presentation.ui.components.others.SupportCard
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.components.others.remainingProgress
import com.graphees.statspos.presentation.ui.theme.StatsPOSTheme
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.viewmodels.main.PaymentViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast

@Composable
fun SubscriptionsScreen(
    onBack: () -> Unit,
    onHelpClick: () -> Unit,
    onPayNowClick: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel = hiltViewModel<PaymentViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(event) {
        checkEvent(
            event = event,
            snackbarHostState = snackbarHostState,
            viewModelIdleEvent = viewModel::onEvent,
            onError = {
                showErrorDialog = true
            }
        )
    }

    if (showErrorDialog) {
        ErrorDialog(
            error = state.error,
            onDismiss = {
                showErrorDialog = false
            },
        )
    }

    if (showConfirmDialog) {
        ConfirmDialog(
            text = "Are you sure to cancel subscription",
            onDismiss = {
                showConfirmDialog = false
            },
            onConfirm = {
                showConfirmDialog = false
                viewModel.updateAppSubscription {
                    context.showToast("Subscription cancelled")
                    onBack()
                }
            }
        )
    }

    SubscriptionsContent(
        subscription = HP.appSubscription,
        onBack = onBack,
        onHelpClick = onHelpClick,
        onPayNowClick = onPayNowClick,
        onCancelClick = {
            showConfirmDialog = true
        },
    )
}

@Composable
private fun SubscriptionsContent(
    subscription: AppSubscription,
    onBack: () -> Unit,
    onHelpClick: () -> Unit,
    onPayNowClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    val paymentDate = subscription.paymentDate?.let { HP.toLocalDate(it) }
    val expiryDate = subscription.expiryDate?.let { HP.toLocalDate(it) }
    val daysLeft = subscription.expiryDays ?: 0
    val status = SubscriptionStatus.of(daysLeft)

    Scaffold(
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = "Subscriptions",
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
                            paymentDate = paymentDate,
                            expiryDate = expiryDate,
                            isExpired = status == SubscriptionStatus.EXPIRED,
                        )
                    }
                ) {
                    DaysLeftRing(
                        daysLeft = daysLeft,
                        progress = remainingProgress(paymentDate, expiryDate, daysLeft),
                    )

                    Spacer(Modifier.height(20.dp))

                    StatusPill(status)
                }

                Spacer(Modifier.height(12.dp))

                SupportCard(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    onClick = onHelpClick,
                )
            }

            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 12.dp)
            ) {
                PayNowButton(onClick = onPayNowClick)

                Spacer(Modifier.height(4.dp))

                TextButton(
                    onClick = onCancelClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error,
                    )
                ) {
                    Text("Cancel Subscription")
                }
            }
        }
    }
}

private enum class SubscriptionStatus(
    val title: String,
    val icon: ImageVector,
    val color: Color,
) {
    ACTIVE("Active", Icons.Outlined.CheckCircle, green),
    EXPIRING_SOON("Expiring soon", Icons.Outlined.Schedule, Color(0xFF8A4B00)),
    EXPIRED("Expired", Icons.Outlined.ErrorOutline, red);

    companion object {
        fun of(daysLeft: Int) = when {
            daysLeft <= 0 -> EXPIRED
            daysLeft <= 7 -> EXPIRING_SOON
            else -> ACTIVE
        }
    }
}

@Composable
private fun StatusPill(status: SubscriptionStatus) {
    Row(
        modifier = Modifier
            .background(Color.White, CircleShape)
            .padding(start = 10.dp, end = 14.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = status.icon,
            contentDescription = null,
            tint = status.color,
            modifier = Modifier.size(18.dp),
        )
        Text(
            text = status.title,
            color = status.color,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

// region Previews
@Composable
private fun PreviewContent(daysLeft: Int, darkTheme: Boolean = false) {
    StatsPOSTheme(darkTheme = darkTheme) {
        SubscriptionsContent(
            subscription = AppSubscription(
                isActive = true,
                paymentDate = "2026-11-01T00:00:00.000Z",
                expiryDate = "2027-12-04T00:00:00.000Z",
                expiryDays = daysLeft,
            ),
            onBack = {},
            onHelpClick = {},
            onPayNowClick = {},
            onCancelClick = {},
        )
    }
}

@Preview(name = "Active")
@Composable
private fun ActivePreview() = PreviewContent(daysLeft = 341)

@Preview(name = "Active dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ActiveDarkPreview() = PreviewContent(daysLeft = 341, darkTheme = true)

@Preview(name = "Expiring soon")
@Composable
private fun ExpiringSoonPreview() = PreviewContent(daysLeft = 5)

@Preview(name = "Expired")
@Composable
private fun ExpiredPreview() = PreviewContent(daysLeft = -3)
// endregion
