package com.graphees.statspos.presentation.ui.screens.accounts.entries

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.domain.models.accounts.EntryVoucher
import com.graphees.statspos.domain.models.reports.accounts.AccountReport
import com.graphees.statspos.presentation.ui.components.others.AppHorizontalDivider
import com.graphees.statspos.presentation.ui.components.others.AppIcon
import com.graphees.statspos.presentation.ui.components.others.AppSnackbarHost
import com.graphees.statspos.presentation.ui.components.others.ConfirmDialog
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ListColorIcon
import com.graphees.statspos.presentation.ui.components.others.ListHeading
import com.graphees.statspos.presentation.ui.components.others.ListHorizontalDivider
import com.graphees.statspos.presentation.ui.components.others.ListLabel
import com.graphees.statspos.presentation.ui.components.others.ListMainHeading
import com.graphees.statspos.presentation.ui.components.others.ListWhatsappIcon
import com.graphees.statspos.presentation.ui.components.others.PasswordDialog
import com.graphees.statspos.presentation.ui.components.others.ProgressBarLayout
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.theme.blue
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.shareFileToWhatsApp
import com.graphees.statspos.presentation.viewmodels.SharedViewModel
import com.graphees.statspos.presentation.viewmodels.accounts.entries.LedgerViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.PasswordFor
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.Locale.getDefault
import kotlin.math.abs

@Composable
fun EntryVoucherScreen(
    sharedViewModel: SharedViewModel,
    entryId: Long,
    onBack: () -> Unit
) {
    fun goBackWithResult() {
        sharedViewModel.notifyDataChanged()
        onBack()
    }

    // Layer used to capture the complete voucher
    val graphicsLayer = rememberGraphicsLayer()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val viewModel = hiltViewModel<LedgerViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    var showErrorDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }

    var entry by remember { mutableStateOf<EntryVoucher?>(null) }
    var ledger by remember {mutableStateOf<List<AccountReport>?>(null)}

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

    // Edit data when update
    LaunchedEffect(Unit) {
        if (!state.hasLoadedOnce) {
            viewModel.getEntry(
                entryId = entryId,
                onSuccess = { entryVoucher, ledger1 ->
                    entry = entryVoucher
                    ledger = ledger1
                }
            )

            viewModel.setHasLoadedOnce(true)
        }
    }

    if (showErrorDialog) {
        ErrorDialog(
            error = state.error,
            onDismiss = {
                showErrorDialog = false
            },
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            text = "Are you sure to delete this Entry",
            onDismiss = {
                showDeleteDialog = false
            },
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteEntry(entryId) {
                    context.showToast("Entry deleted successfully")
                    goBackWithResult()
                }
            }
        )
    }

    if (showPasswordDialog) {
        PasswordDialog(
            passwordFor = PasswordFor.DELETE_ENTRY,
            onDismiss = {
                showPasswordDialog = false
            },
            onConfirm = {
                showPasswordDialog = false
                viewModel.deleteEntry(entryId) {
                    context.showToast("Entry deleted successfully")
                    goBackWithResult()
                }
            }
        )
    }

    Scaffold(
        snackbarHost = {
            AppSnackbarHost(
                snackbarHostState = snackbarHostState,
            )
        },
        topBar = {
            TopAppBar(
                onNavigationClick = onBack,
                title = "Voucher",
                actions = {
                    Row {
                        if (HP.userRights.deleteAnything == true) {
                            IconButton(onClick = {
                                if (HP.passwords.useDeleteEntry == true) {
                                    showPasswordDialog = true
                                } else {
                                    showDeleteDialog = true
                                }
                            }) {
                                AppIcon(
                                    icon = Icons.Default.Delete,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            entry?.let {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    // region body
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .drawWithContent {
                                    graphicsLayer.record {
                                        this@drawWithContent.drawContent()
                                    }
                                    drawLayer(graphicsLayer)
                                }
                                .background(MaterialTheme.colorScheme.background)
                                .padding(horizontal = 24.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // Store name
                            Text(
                                text = HP.printSettings.shopName.toString(),
                                fontSize = 25.sp,
                                lineHeight = 31.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )

                            // region Receipt Voucher heading
                            Spacer(Modifier.height(16.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50.dp))
                                    .background(MaterialTheme.colorScheme.primary)
                                    .padding(horizontal = 25.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${entry!!.entryType!!.uppercase(getDefault())} VOUCHER",
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // endregion

                            // region Transaction details card
                            Spacer(Modifier.height(20.dp))
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 3.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 6.dp
                                    )
                                ) {
                                    ReceiptDetailRow(
                                        icon = {
                                            Icon(
                                                Icons.Outlined.PersonOutline,
                                                contentDescription = "Customer",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(27.dp)
                                            )
                                        },
                                        label = if (it.entryType.equals(
                                                "Receipt",
                                                ignoreCase = true
                                            )
                                        ) "Received From" else "Paid To ",
                                        value = it.accountName.toString()
                                    )

                                    ReceiptDivider()

                                    ReceiptDetailRow(
                                        icon = {
                                            Icon(
                                                Icons.Outlined.Payments,
                                                contentDescription = "Payment method",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(27.dp)
                                            )
                                        },
                                        label = "Mode of Payment",
                                        value = it.mop.toString()
                                    )

                                    ReceiptDivider()

                                    ReceiptDetailRow(
                                        icon = {
                                            Icon(
                                                Icons.Outlined.CalendarMonth,
                                                contentDescription = "Date and time",
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(27.dp)
                                            )
                                        },
                                        label = "Date & Time",
                                        value = it.date.toString()
                                    )
                                }
                            }
                            // endregion

                            // region Balance summary card
                            Spacer(Modifier.height(24.dp))
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        width = 2.dp,
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(22.dp)
                                    ),
                                shape = RoundedCornerShape(22.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 3.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 16.dp
                                    )
                                ) {
                                    Text(
                                        text = "Balance Summary",
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )

                                    Spacer(Modifier.height(12.dp))

                                    BalanceRow(
                                        label = "Old Balance",
                                        amount = "${HP.formatDecimal(abs(it.oldBalance!!))} (${if (it.oldBalance!! >= 0) "R" else "P"})"
                                    )

                                    Spacer(Modifier.height(12.dp))

                                    BalanceRow(
                                        label = if (it.entryType.equals(
                                                "Receipt",
                                                ignoreCase = true
                                            )
                                        ) "Received" else "Paid",
                                        amount = HP.formatDecimal(it.amount),
                                        labelColor = MaterialTheme.colorScheme.primary,
                                        amountColor = MaterialTheme.colorScheme.primary,
                                        bold = true
                                    )

                                    Spacer(Modifier.height(12.dp))
                                    ReceiptDivider()
                                    Spacer(Modifier.height(12.dp))

                                    // New balance highlight
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.primary.copy(.1f))
                                            .padding(vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "NEW BALANCE",
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Medium
                                        )

                                        Spacer(Modifier.height(3.dp))

                                        Text(
                                            text = "Rs.${
                                                HP.formatDecimal(
                                                    abs(it.newBalance!!),
                                                    addComma = true
                                                )
                                            } (${if (it.newBalance!! >= 0) "R" else "P"})",
                                            color = MaterialTheme.colorScheme.primary,
                                            fontSize = 30.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                            // endregion

                            // region Narration heading
                            Spacer(Modifier.height(20.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Description,
                                    contentDescription = "Narration",
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(25.dp)
                                )

                                Spacer(Modifier.width(8.dp))
                                Text(
                                    modifier = Modifier
                                        .fillMaxWidth(),
                                    text = "Narration:",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )

                            }
                            Spacer(Modifier.height(8.dp))
                            Text(
                                modifier = Modifier
                                    .fillMaxWidth(),
                                text = it.naration.toString(),
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            // endregion

                            // region Ledger
                            if (HP.settings.showLedgerInVoucher == true) {
                                ledger?.let {
                                    Spacer(Modifier.height(20.dp))
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = Color.White
                                        ),
                                        elevation = CardDefaults.cardElevation(
                                            defaultElevation = 3.dp
                                        )
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            Text(
                                                text = "Last five entries",
                                                fontSize = 20.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                            Spacer(Modifier.height(8.dp))

                                            // region In/Out
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(vertical = 8.dp),
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f),
                                                ) {

                                                }

                                                Row(
                                                    modifier = Modifier
                                                        .weight(1f),
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                    ) {
                                                        ListMainHeading("Out")
                                                    }
                                                    Column(
                                                        modifier = Modifier
                                                            .weight(1f),
                                                        horizontalAlignment = Alignment.CenterHorizontally,
                                                    ) {
                                                        ListMainHeading("In")
                                                    }
                                                }
                                            }
                                            // endregion

                                            BodyList(
                                                modifier = Modifier
                                                    .fillMaxWidth(),
                                                items = ledger,
                                            )
                                        }
                                    }
                                }
                            }
                            // endregion
                        }
                    }
                    // endregion

                    // region Share Buttons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(ConstantPaddings.BODY_HORIZONTAL)
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.End,
                    ) {
                        ListWhatsappIcon(
                            buttonSize = 44.dp,
                            size = 28.dp,
                        ) {
                            scope.launch {
                                try {
                                    val imageBitmap =
                                        graphicsLayer.toImageBitmap()

                                    val bitmap = imageBitmap.asAndroidBitmap()
                                    val file = withContext(Dispatchers.IO) {
                                        saveVoucherImageFile(context, bitmap)
                                    }
                                    shareFileToWhatsApp(
                                        context = context,
                                        file = file,
                                        contact = it.contact.toString()
                                    )
                                } catch (e: Exception) {
                                    e.printStackTrace()

                                    Toast.makeText(
                                        context,
                                        "Unable to share voucher",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }

                        Spacer(Modifier.width(12.dp))

                        ListColorIcon(
                            icon = R.drawable.ic_share,
                            color = blue,
                            buttonSize = 44.dp,
                            size = 28.dp,
                            onClick = {
                                scope.launch {
                                    try {
                                        // Capture complete voucher
                                        val imageBitmap =
                                            graphicsLayer.toImageBitmap()

                                        val bitmap = imageBitmap.asAndroidBitmap()

                                        // Save image in cache
                                        val uri = withContext(Dispatchers.IO) {
                                            saveVoucherImageUri(
                                                context = context,
                                                bitmap = bitmap
                                            )
                                        }

                                        // Open Android share menu
                                        val shareIntent = Intent(
                                            Intent.ACTION_SEND
                                        ).apply {
                                            type = "image/png"
                                            putExtra(Intent.EXTRA_STREAM, uri)

                                            clipData = ClipData.newUri(
                                                context.contentResolver,
                                                "Receipt Voucher",
                                                uri
                                            )

                                            addFlags(
                                                Intent.FLAG_GRANT_READ_URI_PERMISSION
                                            )
                                        }

                                        context.startActivity(
                                            Intent.createChooser(
                                                shareIntent,
                                                "Share Receipt Voucher"
                                            )
                                        )

                                    } catch (e: Exception) {
                                        e.printStackTrace()

                                        Toast.makeText(
                                            context,
                                            "Unable to share voucher",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        )
                    }
                    // endregion
                }

            }

            if (state.isLoading) {
                ProgressBarLayout()
            }
        }

    }
}

@Composable
private fun BodyList(
    modifier: Modifier = Modifier,
    items: List<AccountReport>?,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.background)
    ) {
        items?.let {
            items.reversed().take(5).forEach { item ->
                ListCard(item = item)
            }
        }
    }
}

@Composable
private fun ListCard(
    modifier: Modifier = Modifier,
    item: AccountReport,
) {
    val primaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.7f)
    val secondaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(0.6f)

    Card(
        modifier = modifier,
        shape = RectangleShape,
        onClick = {

        },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    )
    {
        Column(
            modifier = Modifier,
        ) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f),
                ) {
                    ListHeading(item.naration.toString())
                    Spacer(Modifier.height(8.dp))
                    Row {
                        ListHeading("Date: ", color = primaryColor)
                        ListLabel(item.date.toString(), color = secondaryColor)
                    }
                }

                Row(
                    modifier = Modifier
                        .weight(1f),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ListHeading(
                            text = HP.formatDecimal(item.debit, 1),
                            color = red,
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ListHeading(
                            text = HP.formatDecimal(item.credit, 1),
                            color = green,
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            ListHorizontalDivider()
        }
    }
}

@Composable
private fun ReceiptDetailRow(
    icon: @Composable () -> Unit,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.width(32.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            icon()
        }

        Spacer(Modifier.width(8.dp))

        Text(
            text = label,
//            modifier = Modifier.weight(1f),
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            lineHeight = 19.sp
        )

        Spacer(Modifier.width(8.dp))

        Text(
            text = value,
            modifier = Modifier.weight(1.05f),
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
            textAlign = TextAlign.End,
            lineHeight = 20.sp
        )
    }
}

@Composable
private fun ReceiptDivider() {
    AppHorizontalDivider()
//    HorizontalDivider(
//        thickness = 1.dp,
//        color = Color(0xFFDCE2E8)
//    )
}

@Composable
private fun BalanceRow(
    label: String,
    amount: String,
    labelColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    amountColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            fontSize = 17.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
            color = labelColor
        )

        Text(
            text = amount,
            fontSize = 18.sp,
            fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
            color = amountColor,
            textAlign = TextAlign.End
        )
    }
}

private fun saveVoucherImageUri(
    context: Context,
    bitmap: Bitmap
): Uri {

    val directory = File(
        context.cacheDir,
        "receipt_images"
    )

    if (!directory.exists()) {
        directory.mkdirs()
    }

    val file = File(
        directory,
        "voucher_${System.currentTimeMillis()}.png"
    )

    FileOutputStream(file).use { output ->
        bitmap.compress(
            Bitmap.CompressFormat.PNG,
            100,
            output
        )
    }

    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.provider",
        file
    )
}

private fun saveVoucherImageFile(
    context: Context,
    bitmap: Bitmap
): File {

    val directory = File(
        context.cacheDir,
        "receipt_images"
    )

    if (!directory.exists()) {
        directory.mkdirs()
    }

    val file = File(
        directory,
        "voucher_${System.currentTimeMillis()}.png"
    )

    FileOutputStream(file).use { output ->
        bitmap.compress(
            Bitmap.CompressFormat.PNG,
            100,
            output
        )
    }

    return file
}