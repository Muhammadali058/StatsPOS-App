package com.graphees.statspos.presentation.ui.screens.main.main.premium

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.ErrorDialog
import com.graphees.statspos.presentation.ui.components.others.ProgressRing
import com.graphees.statspos.presentation.ui.components.others.SubscriptionHeader
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.greenWhatsapp
import com.graphees.statspos.presentation.ui.utils.openWhatsapp
import com.graphees.statspos.presentation.viewmodels.main.PaymentViewModel
import com.graphees.statspos.utils.HP
import com.graphees.statspos.utils.UiEvent
import com.graphees.statspos.utils.checkEvent
import com.graphees.statspos.utils.showToast

@Composable
fun PaymentScreen(
    onBack: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val viewModel = hiltViewModel<PaymentViewModel>()
    val state by viewModel.state.collectAsStateWithLifecycle()
    val event by viewModel.event.collectAsState(UiEvent.Idle)
    val snackbarHostState = remember { SnackbarHostState() }
    var showErrorDialog by remember { mutableStateOf(false) }
    var isUrdu by remember { mutableStateOf(true) }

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

    val texts = if (isUrdu) urduPaymentTexts else englishPaymentTexts

    PaymentContent(
        isUrdu = isUrdu,
        isRequestSent = HP.appSubscription.paymentRequest == true,
        onBack = onBack,
        onLanguageClick = {
            isUrdu = !isUrdu
        },
        onCopyClick = {
            clipboardManager.setText(AnnotatedString(ACCOUNT_NUMBER))
            context.showToast(texts.numberCopied)
        },
        onWhatsappClick = {
            openWhatsapp(
                context = context,
                contact = HP.graphees.contact!!,
                addClient = true,
            )
        },
        onPaymentSentClick = {
            viewModel.paymentRequest {
                context.showToast(texts.requestSent)
                onBack()
            }
        },
    )
}

private const val ACCOUNT_TITLE = "JazzCash"
private const val ACCOUNT_NAME = "Muhammad Ali"
private const val ACCOUNT_NUMBER = "03030454625"

/** Easier to read on screen: 0303 0454625 */
private val accountNumberText = "${ACCOUNT_NUMBER.take(4)} ${ACCOUNT_NUMBER.drop(4)}"

private val urduFont = FontFamily(Font(R.font.jameel))

/** Nastaliq letters are smaller and need taller lines than English ones */
@Composable
private fun urduTypography(): Typography {
    val typography = MaterialTheme.typography

    fun TextStyle.urdu(fontSize: Int, lineHeight: Int) = copy(
        fontFamily = urduFont,
        fontSize = fontSize.sp,
        lineHeight = lineHeight.sp,
        letterSpacing = 0.sp,
    )

    return typography.copy(
        titleLarge = typography.titleLarge.urdu(fontSize = 26, lineHeight = 44),
        titleMedium = typography.titleMedium.urdu(fontSize = 22, lineHeight = 40),
        bodyLarge = typography.bodyLarge.urdu(fontSize = 20, lineHeight = 36),
        labelLarge = typography.labelLarge.urdu(fontSize = 20, lineHeight = 36),
    )
}

/** For numbers and English names, which stay left to right in Urdu */
@Composable
private fun englishTextStyle() = LocalTextStyle.current.copy(
    fontFamily = FontFamily.Default,
    textDirection = TextDirection.Ltr,
)

@Composable
private fun PaymentContent(
    isUrdu: Boolean,
    isRequestSent: Boolean,
    onBack: () -> Unit,
    onLanguageClick: () -> Unit,
    onCopyClick: () -> Unit,
    onWhatsappClick: () -> Unit,
    onPaymentSentClick: () -> Unit,
) {
    CompositionLocalProvider(
        LocalLayoutDirection provides if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr
    ) {
        MaterialTheme(
            typography = if (isUrdu) urduTypography() else MaterialTheme.typography
        ) {
            PaymentBody(
                texts = if (isUrdu) urduPaymentTexts else englishPaymentTexts,
                isUrdu = isUrdu,
                isRequestSent = isRequestSent,
                onBack = onBack,
                onLanguageClick = onLanguageClick,
                onCopyClick = onCopyClick,
                onWhatsappClick = onWhatsappClick,
                onPaymentSentClick = onPaymentSentClick,
            )
        }
    }
}

@Composable
private fun PaymentBody(
    texts: PaymentTexts,
    isUrdu: Boolean,
    isRequestSent: Boolean,
    onBack: () -> Unit,
    onLanguageClick: () -> Unit,
    onCopyClick: () -> Unit,
    onWhatsappClick: () -> Unit,
    onPaymentSentClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = texts.title,
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                actions = {
                    LanguageButton(isUrdu, onLanguageClick)
                },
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
                if (isRequestSent) {
                    SubscriptionHeader(
                        card = { AccountCard(texts, onCopyClick) },
                        content = { RequestSentInfo(texts) },
                    )
                } else {
                    SubscriptionHeader(
                        card = { PaymentStepsCard(texts, isUrdu, onWhatsappClick) },
                        content = { AccountInfo(texts, onCopyClick) },
                    )
                }
            }

            if (!isRequestSent) {
                Button(
                    onClick = onPaymentSentClick,
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .padding(top = 8.dp, bottom = 16.dp)
                        .fillMaxWidth()
                        .height(56.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                ) {
                    Icon(Icons.Outlined.CheckCircle, null)
                    Spacer(Modifier.width(8.dp))
                    Text(texts.paymentSent)
                }
            }
        }
    }
}

/** Shows the name of the other language */
@Composable
private fun LanguageButton(isUrdu: Boolean, onClick: () -> Unit) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.height(48.dp),
        contentPadding = PaddingValues(horizontal = 16.dp),
        colors = ButtonDefaults.textButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    ) {
        if (isUrdu) {
            Text(
                text = "English",
                style = englishTextStyle(),
                fontSize = 16.sp,
                lineHeight = 24.sp,
            )
        } else {
            Text(
                text = "اردو",
                fontFamily = urduFont,
                fontSize = 22.sp,
                lineHeight = 40.sp,
            )
        }
    }
}

@Composable
private fun AccountInfo(texts: PaymentTexts, onCopyClick: () -> Unit) {
    val contentColor = MaterialTheme.colorScheme.onSurfaceVariant

    Spacer(Modifier.height(4.dp))

    Text(
        text = ACCOUNT_TITLE,
        modifier = Modifier
            .background(contentColor, CircleShape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        style = englishTextStyle(),
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Bold,
    )

    Spacer(Modifier.height(14.dp))

    Text(
        text = accountNumberText,
        color = contentColor,
        style = englishTextStyle(),
        fontSize = 40.sp,
        lineHeight = 48.sp,
        letterSpacing = (-0.5).sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )

    Text(
        text = ACCOUNT_NAME,
        color = contentColor,
        style = englishTextStyle(),
        fontSize = 16.sp,
        lineHeight = 24.sp,
    )

    Spacer(Modifier.height(16.dp))

    OutlinedButton(
        onClick = onCopyClick,
        modifier = Modifier.height(48.dp),
        border = BorderStroke(1.5.dp, contentColor),
        contentPadding = PaddingValues(horizontal = 24.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor,
        ),
    ) {
        Icon(Icons.Default.ContentCopy, null, Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(texts.copyNumber)
    }
}

@Composable
private fun PaymentStepsCard(
    texts: PaymentTexts,
    isUrdu: Boolean,
    onWhatsappClick: () -> Unit,
) {
    // The darker green is hard to read on the dark card
    val isDark = MaterialTheme.colorScheme.primaryContainer.luminance() < .5f
    val whatsappColor = if (isDark) greenWhatsapp else green

    PaymentCard {
        Column(Modifier.padding(20.dp)) {
            Text(
                text = texts.howToPay,
                style = if (isUrdu) MaterialTheme.typography.titleMedium else LocalTextStyle.current,
                fontSize = if (isUrdu) 22.sp else 18.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            )

            Spacer(Modifier.height(if (isUrdu) 8.dp else 16.dp))

            PaymentStep(1, texts.sendPaymentStep, isUrdu)
            PaymentStep(2, texts.screenshotStep, isUrdu)
            PaymentStep(3, texts.whatsappStep, isUrdu) {
                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onWhatsappClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    border = BorderStroke(1.5.dp, whatsappColor),
                    contentPadding = PaddingValues(horizontal = 24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = whatsappColor,
                    ),
                ) {
                    Icon(painterResource(R.drawable.whatsapp_outlined), null, Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(texts.sendOnWhatsapp)
                }
            }
            PaymentStep(4, texts.paymentSentStep, isUrdu, isLast = true)
        }
    }
}

@Composable
private fun PaymentStep(
    number: Int,
    text: String,
    isUrdu: Boolean,
    isLast: Boolean = false,
    action: @Composable ColumnScope.() -> Unit = {},
) {
    val color = MaterialTheme.colorScheme.primary

    Row(Modifier.height(IntrinsicSize.Min)) {
        Column(
            // Centers the number on the first line of the text
            modifier = Modifier.padding(top = if (isUrdu) 4.dp else 0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(color.copy(alpha = .1f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    color = color,
                    style = englishTextStyle(),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    letterSpacing = 0.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            // Line to the next step
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .weight(1f)
                        .background(color.copy(alpha = .15f))
                )
            }
        }

        Spacer(Modifier.width(16.dp))

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(
                    top = if (isUrdu) 0.dp else 2.dp,
                    bottom = when {
                        isLast -> 0.dp
                        isUrdu -> 10.dp
                        else -> 16.dp
                    },
                )
        ) {
            Text(
                text = text,
                letterSpacing = 0.sp,
            )
            action()
        }
    }
}

@Composable
private fun RequestSentInfo(texts: PaymentTexts) {
    val contentColor = MaterialTheme.colorScheme.onSurfaceVariant

    ProgressRing(
        progress = 0f,
        color = contentColor,
    ) {
        // Clock hands
        Canvas(Modifier.size(100.dp)) {
            val strokeWidth = 12.dp.toPx()

            drawLine(
                color = contentColor,
                start = center,
                end = center + Offset(0f, -44.dp.toPx()),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = contentColor,
                start = center,
                end = center + Offset(30.dp.toPx(), 18.dp.toPx()),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round,
            )
        }
    }

    Spacer(Modifier.height(20.dp))

    Text(
        text = texts.requestSent,
        color = contentColor,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center,
    )

    Spacer(Modifier.height(8.dp))

    Text(
        text = texts.pleaseWait,
        color = contentColor,
        letterSpacing = 0.sp,
        textAlign = TextAlign.Center,
    )
}

@Composable
private fun AccountCard(texts: PaymentTexts, onCopyClick: () -> Unit) {
    PaymentCard {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = "$ACCOUNT_TITLE, $ACCOUNT_NAME",
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .65f),
                    style = englishTextStyle(),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = accountNumberText,
                    style = englishTextStyle(),
                    fontSize = 18.sp,
                    lineHeight = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.sp,
                )
            }

            IconButton(
                onClick = onCopyClick,
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.primary.copy(alpha = .1f),
                        CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.ContentCopy,
                    contentDescription = texts.copyNumber,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun PaymentCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        content = content,
    )
}

/** Texts of the payment screen in one language */
internal class PaymentTexts(
    val title: String,
    val copyNumber: String,
    val numberCopied: String,
    val howToPay: String,
    val sendPaymentStep: String,
    val screenshotStep: String,
    val whatsappStep: String,
    val sendOnWhatsapp: String,
    val paymentSentStep: String,
    val paymentSent: String,
    val requestSent: String,
    val pleaseWait: String,
)

internal val englishPaymentTexts = PaymentTexts(
    title = "Send Payment",
    copyNumber = "Copy Number",
    numberCopied = "JazzCash number copied",
    howToPay = "How to pay",
    sendPaymentStep = "Send your monthly subscription payment to the account above.",
    screenshotStep = "Take a screenshot of the payment receipt.",
    whatsappStep = "Send the screenshot on our WhatsApp.",
    sendOnWhatsapp = "Send on WhatsApp",
    paymentSentStep = "Tap Payment Sent below.",
    paymentSent = "Payment Sent",
    requestSent = "Payment request sent",
    pleaseWait = "Please wait while we process your payment.",
)

internal val urduPaymentTexts = PaymentTexts(
    title = "ادائیگی مکمل کریں",
    copyNumber = "نمبر کاپی کریں",
    numberCopied = "نمبر کاپی ہو گیا ہے",
    howToPay = "ادائیگی کا طریقہ",
    sendPaymentStep = "ماہانہ سبسکرپشن کی رقم اوپر والے اکاؤنٹ پر بھیجیں۔",
    screenshotStep = "ادائیگی کی رسید کا اسکرین شاٹ لیں۔",
    whatsappStep = "اسکرین شاٹ ہمارے واٹس ایپ پر بھیجیں۔",
    sendOnWhatsapp = "واٹس ایپ پر بھیجیں",
    paymentSentStep = "نیچے ”رقم بھیج دی ہے“ کا بٹن دبائیں۔",
    paymentSent = "رقم بھیج دی ہے",
    requestSent = "ادائیگی کی اطلاع بھیج دی گئی ہے",
    pleaseWait = "براہِ کرم انتظار کریں، آپ کی ادائیگی پر کارروائی جاری ہے۔",
)
