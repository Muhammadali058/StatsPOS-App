package com.graphees.statspos.presentation.ui.screens.main.main.premium

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.presentation.ui.components.others.BottomSheet
import com.graphees.statspos.presentation.ui.components.others.ProgressRing
import com.graphees.statspos.presentation.ui.components.others.SupportCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpgradeToPremiumBottomSheet(
    onDismiss: () -> Unit,
    onUpgradeClick: () -> Unit,
    onContactClick: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    BottomSheet(
        modifier = Modifier
            .fillMaxWidth(),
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

                ProgressRing(
                    progress = 1f,
                    color = MaterialTheme.colorScheme.primary,
                ) {
                    Text(
                        text = "Starting from",
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .65f),
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                    )
                    Text(
                        text = "Rs. 1,000",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 34.sp,
                        lineHeight = 42.sp,
                        letterSpacing = (-0.5).sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        text = "per month",
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "Upgrade to Premium",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Unlock all premium features and grow your business with a powerful POS solution.",
                    modifier = Modifier.padding(horizontal = 16.dp),
                    letterSpacing = 0.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(24.dp))

                PremiumFeaturesCard()

                Spacer(Modifier.height(12.dp))

                SupportCard(onClick = onContactClick)
            }

            Column(
                modifier = Modifier
                    .padding(top = 8.dp, bottom = 12.dp)
            ) {
                Button(
                    onClick = onUpgradeClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Icon(Icons.Default.Star, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Upgrade Now")
                }

                Spacer(Modifier.height(4.dp))

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                ) {
                    Text("Maybe Later")
                }
            }
        }
    }
}

@Composable
private fun PremiumFeaturesCard() {
    val dividerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .1f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            PremiumFeature(Modifier.weight(1f), Icons.Outlined.Inventory2, "Unlimited", "Items")
            VerticalDivider(color = dividerColor)
            PremiumFeature(Modifier.weight(1f), Icons.AutoMirrored.Outlined.ReceiptLong, "Unlimited", "Sales")
        }

        HorizontalDivider(color = dividerColor)

        Row(Modifier.height(IntrinsicSize.Min)) {
            PremiumFeature(Modifier.weight(1f), Icons.Outlined.Group, "Unlimited", "Accounts")
            VerticalDivider(color = dividerColor)
            PremiumFeature(Modifier.weight(1f), Icons.Outlined.Bolt, "Priority", "Support")
        }
    }
}

@Composable
private fun PremiumFeature(
    modifier: Modifier,
    icon: ImageVector,
    label: String,
    title: String,
) {
    Column(
        modifier = modifier
            .semantics(mergeDescendants = true) {}
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
        )

        Spacer(Modifier.height(10.dp))

        Text(
            text = label,
            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = .65f),
            fontSize = 14.sp,
            lineHeight = 20.sp,
        )

        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.sp,
        )
    }
}
