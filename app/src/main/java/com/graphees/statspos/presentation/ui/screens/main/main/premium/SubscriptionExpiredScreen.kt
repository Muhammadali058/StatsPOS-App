package com.graphees.statspos.presentation.ui.screens.main.main.premium

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.domain.models.main.AppSubscription
import com.graphees.statspos.presentation.ui.components.others.DatesCard
import com.graphees.statspos.presentation.ui.components.others.DaysLeftRing
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.SubscriptionHeader
import com.graphees.statspos.presentation.ui.components.others.SupportCard
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.theme.StatsPOSTheme
import com.graphees.statspos.presentation.viewmodels.main.PaymentViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast

@Composable
fun SubscriptionExpiredScreen(
    onRenewed: () -> Unit,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel = hiltViewModel<PaymentViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }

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

    SubscriptionExpiredContent(
        subscription = HP.appSubscription,
        isLoading = state.isLoading,
        snackbarHostState = snackbarHostState,
        onCheckAgain = {
            viewModel.refreshSubscription {
                if (HP.appSubscription.isLocked()) {
                    context.showToast("Your subscription is not renewed yet")
                } else {
                    onRenewed()
                }
            }
        },
        onBack = onBack,
    )
}

@Composable
private fun SubscriptionExpiredContent(
    subscription: AppSubscription,
    isLoading: Boolean,
    snackbarHostState: SnackbarHostState,
    onCheckAgain: () -> Unit,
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
        },
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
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
                        text = "Your subscription has expired",
                        color = contentColor,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(Modifier.height(8.dp))

                    Text(
                        text = "To renew it, contact us.",
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = contentColor,
                        letterSpacing = 0.sp,
                        textAlign = TextAlign.Center,
                    )
                }

                Spacer(Modifier.height(12.dp))

                SupportCard(Modifier.padding(horizontal = 16.dp))
            }

            Button(
                onClick = onCheckAgain,
                enabled = !isLoading,
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .padding(top = 8.dp, bottom = 16.dp)
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Icon(Icons.Default.Refresh, null)
                Spacer(Modifier.width(8.dp))
                Text(if (isLoading) "Checking..." else "Check Again")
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
            isLoading = false,
            snackbarHostState = remember { SnackbarHostState() },
            onCheckAgain = {},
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
