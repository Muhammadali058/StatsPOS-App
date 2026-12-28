package com.graphees.statspos.presentation.ui.screens.reports

import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.components.others.AppIconButton
import com.graphees.statspos.presentation.ui.components.others.AppSwitch
import com.graphees.statspos.presentation.ui.components.others.AppText
import com.graphees.statspos.presentation.ui.components.others.AutoCompleteItemsTextbox
import com.graphees.statspos.presentation.ui.components.others.DateTextbox
import com.graphees.statspos.presentation.ui.components.others.FilterIcon
import com.graphees.statspos.presentation.ui.components.others.PlaceHolder
import com.graphees.statspos.presentation.ui.components.others.ReportButton
import com.graphees.statspos.presentation.ui.components.others.SearchBox
import com.graphees.statspos.presentation.ui.components.others.ShowReportIcon
import java.time.LocalDate

@Composable
fun ReportButtons(
    onTotalBillsClick: () -> Unit,
    onTotalItemsClick: () -> Unit,
    onFilterReportClick: () -> Unit,
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ReportButton("Total Bills", Modifier.width(120.dp)) {
                onTotalBillsClick()
            }
            Spacer(Modifier.width(8.dp))
            ReportButton("Total Items", Modifier.width(120.dp)) {
                onTotalItemsClick()
            }
            Spacer(Modifier.width(8.dp))
            ReportButton("Filter Report", Modifier.width(120.dp)) {
                onFilterReportClick()
            }
        }
    }
}

@Composable
fun ReportsDateBox(
    fromDate: LocalDate,
    toDate: LocalDate,
    onFromDateChange: (LocalDate) -> Unit,
    onToDateChange: (LocalDate) -> Unit,
    onFilterClick: () -> Unit,
) {
    SearchBox{
        Column(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DateTextbox(
                    modifier = Modifier
                        .weight(1f),
                    date = fromDate,
                    onDateChange = onFromDateChange,
                    label = "From Date"
                )
                Spacer(Modifier.width(8.dp))
                DateTextbox(
                    modifier = Modifier
                        .weight(1f),
                    date = toDate,
                    onDateChange = onToDateChange,
                    label = "To Date"
                )
                Spacer(Modifier.width(8.dp))
                FilterIcon {
                    onFilterClick()
                }
            }
        }
    }
}

@Composable
fun ReportsItemnameBox(
    value: String,
    onValueChange: (String) -> Unit,
    onItemSelected: (String) -> Unit,
    onSearchClick: (String) -> Unit,
    onEndIconClick: (String) -> Unit,
    onBarcodeClick: () -> Unit,
    onSearchItemClick: () -> Unit,
    onItemClick: () -> Unit,
    sum: Boolean,
    onSumChange: (Boolean) -> Unit,
    summary: Boolean,
    onSummaryChange: (Boolean) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
        ) {
            AutoCompleteItemsTextbox(
                modifier = Modifier
                    .weight(1f),
                value = value,
                onValueChange = onValueChange,
                onItemSelected = onItemSelected,
                onGoClick = onSearchClick,
                placeholder = {
                    PlaceHolder("Select Item")
                },
                trailingIcon = {
                    ShowReportIcon {
                        onEndIconClick(value)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Go
                ),
                padding = PaddingValues(top = 4.dp),
            )
            Row {
                Spacer(Modifier.width(4.dp))
                AppIconButton(
                    modifier = Modifier
                        .padding(top = 8.dp),
                    onClick = {
                        onBarcodeClick()
                    },
                    icon = R.drawable.ic_barcode,
                    buttonSize = 32.dp,
                    size = 26.dp
                )
                Spacer(Modifier.width(4.dp))
                AppIconButton(
                    modifier = Modifier
                        .padding(top = 8.dp),
                    onClick = {
                        onSearchItemClick()
                    },
                    icon = Icons.Default.Search,
                    buttonSize = 32.dp,
                    size = 26.dp
                )
            }
        }

        Spacer(Modifier.height(16.dp))
        Row (
            modifier = Modifier
                .fillMaxWidth(),
        ){
            AppSwitch(
                modifier = Modifier
                    .weight(1f),
                checked = sum,
                onCheckedChange = onSumChange,
                label = "Sum Items"
            )
            AppSwitch(
                modifier = Modifier
                    .weight(1f),
                checked = summary,
                onCheckedChange = onSummaryChange,
                label = "Summary"
            )
        }
    }
}

@Composable
fun TodayBox(
    modifier: Modifier = Modifier,
    text: String,
    value: String,
) {
    Column(
        modifier = modifier
            .padding(4.dp)
            .border(
                1.dp,
                MaterialTheme.colorScheme.onPrimaryContainer,
                RoundedCornerShape(8.dp)
            )
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppText(
            text = text,
            style = TextStyle(
                fontSize = 12.sp,
            )
        )
        Spacer(Modifier.height(8.dp))
        AppText(
            text = value,
            style = TextStyle(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        )
    }
}
