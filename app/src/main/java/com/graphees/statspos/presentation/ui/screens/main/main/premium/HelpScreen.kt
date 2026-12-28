package com.graphees.statspos.presentation.ui.screens.main.main.premium

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.ProgressRing
import com.graphees.statspos.presentation.ui.components.others.SubscriptionHeader
import com.graphees.statspos.presentation.ui.components.others.TopAppBar
import com.graphees.statspos.presentation.ui.theme.StatsPOSTheme
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.greenWhatsapp
import com.graphees.statspos.presentation.ui.utils.openCall
import com.graphees.statspos.presentation.ui.utils.openWhatsapp
import com.graphees.statspos.presentation.ui.utils.sendEmail
import com.graphees.statspos.utils.HP

@Composable
fun HelpScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current

    HelpContent(
        contact = HP.graphees.contact!!,
        email = HP.graphees.email!!,
        onBack = onBack,
        onCallClick = {
            openCall(context, HP.graphees.contact!!)
        },
        onWhatsappClick = {
            openWhatsapp(
                context = context,
                contact = HP.graphees.contact!!,
                addClient = true,
            )
        },
        onEmailClick = {
            sendEmail(context)
        },
    )
}

@Composable
private fun HelpContent(
    contact: String,
    email: String,
    onBack: () -> Unit,
    onCallClick: () -> Unit,
    onWhatsappClick: () -> Unit,
    onEmailClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                onNavigationClick = {
                    onBack()
                },
                title = "Help & Support",
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp)
        ) {
            SubscriptionHeader(
                card = {
                    ContactsCard(
                        contact = contact,
                        email = email,
                        onCallClick = onCallClick,
                        onWhatsappClick = onWhatsappClick,
                        onEmailClick = onEmailClick,
                    )
                }
            ) {
                val contentColor = MaterialTheme.colorScheme.onSurfaceVariant

                ProgressRing(
                    progress = 0f,
                    color = contentColor,
                ) {
                    Icon(
                        imageVector = Icons.Default.SupportAgent,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(100.dp),
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "We're here to help",
                    color = contentColor,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Need assistance with your subscription, payments, or the app? Our support team is ready to help you.",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    color = contentColor,
                    letterSpacing = 0.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
    }
}

@Composable
private fun ContactsCard(
    contact: String,
    email: String,
    onCallClick: () -> Unit,
    onWhatsappClick: () -> Unit,
    onEmailClick: () -> Unit,
) {
    // The darker green is hard to read on the dark card
    val isDark = MaterialTheme.colorScheme.primaryContainer.luminance() < .5f
    val whatsappColor = if (isDark) greenWhatsapp else green

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
    ) {
        ContactItem(
            icon = rememberVectorPainter(Icons.Outlined.Phone),
            title = "Call Support",
            value = contact,
            onClick = onCallClick,
        )

        ContactDivider()

        ContactItem(
            icon = painterResource(R.drawable.whatsapp_outlined),
            title = "Chat on WhatsApp",
            value = contact,
            color = whatsappColor,
            onClick = onWhatsappClick,
        )

        ContactDivider()

        ContactItem(
            icon = rememberVectorPainter(Icons.Outlined.Email),
            title = "Send Email",
            value = email,
            onClick = onEmailClick,
        )
    }
}

@Composable
private fun ContactDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 84.dp),
        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .1f),
    )
}

@Composable
private fun ContactItem(
    icon: Painter,
    title: String,
    value: String,
    color: Color = MaterialTheme.colorScheme.primary,
    onClick: () -> Unit,
) {
    val secondaryColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .65f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .background(color.copy(alpha = .1f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(24.dp),
            )
        }

        Spacer(Modifier.width(16.dp))

        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp,
            )

            Spacer(Modifier.height(2.dp))

            Text(
                text = value,
                color = secondaryColor,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = secondaryColor,
        )
    }
}

// region Previews
@Composable
private fun HelpPreviewContent(darkTheme: Boolean = false) {
    StatsPOSTheme(darkTheme = darkTheme) {
        HelpContent(
            contact = "0300-1234567",
            email = "support@example.com",
            onBack = {},
            onCallClick = {},
            onWhatsappClick = {},
            onEmailClick = {},
        )
    }
}

@Preview(name = "Light")
@Composable
private fun HelpPreview() = HelpPreviewContent()

@Preview(name = "Dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HelpDarkPreview() = HelpPreviewContent(darkTheme = true)
// endregion
