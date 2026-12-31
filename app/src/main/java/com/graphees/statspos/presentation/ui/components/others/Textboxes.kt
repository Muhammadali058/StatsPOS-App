@file:OptIn(ExperimentalMaterial3Api::class)

package com.graphees.statspos.presentation.ui.components.others

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.graphees.statspos.R
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.presentation.ui.theme.text2Light
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_TEXTBOX_RADIUS
import com.graphees.statspos.presentation.ui.utils.ConstantSize
import com.graphees.statspos.utils.HP
import java.time.LocalDate

@Composable
private fun TextboxHelper(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: @Composable (() -> Unit)? = {
        PlaceHolder("Search")
    },
    height: Dp = ConstantSize.DEFAULT_TEXTBOX_HEIGHT,
    shape: Shape = RoundedCornerShape(DEFAULT_TEXTBOX_RADIUS),
    textStyle: TextStyle = TextStyle(fontSize = 15.sp),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    showBorder: Boolean = true,
    focusRequester: FocusRequester? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentPadding: PaddingValues = PaddingValues(
        start = 15.dp,
        top = 10.dp,
        bottom = 10.dp,
        end = 15.dp,
    ),
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val internalFocusRequester = focusRequester ?: remember { FocusRequester() }

    val isFocused by interactionSource.collectIsFocusedAsState()

    val containerColor =
        if (isFocused)
            Color.Transparent
        else
            Color.Transparent

    val borderColor =
        if (isFocused)
            MaterialTheme.colorScheme.outlineVariant
        else
            MaterialTheme.colorScheme.outlineVariant

    Column(
        modifier = modifier.padding(padding)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .background(containerColor, shape)
                .then(
                    if (showBorder)
                        Modifier.border(1.dp, borderColor, shape)
                    else
                        Modifier
                )
                .focusRequester(internalFocusRequester)
                .padding(contentPadding)
            ,
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leadingIcon?.invoke()

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (value.isEmpty()) {
                        CompositionLocalProvider(
                            LocalContentColor provides MaterialTheme.colorScheme.onPrimaryContainer
                        ) {
                            placeholder?.invoke()
                        }
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = enabled,
                        readOnly = readOnly,
                        singleLine = singleLine,
                        textStyle = textStyle.copy(
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        interactionSource = interactionSource,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        visualTransformation = visualTransformation
                    )
                }

                trailingIcon?.invoke()
            }
        }
    }
}

@Composable
fun TextboxOutlined(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    height: Dp = ConstantSize.DEFAULT_TEXTBOX_HEIGHT,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    colors: TextFieldColors = TextFieldDefaults.colors(
        focusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
//        unfocusedIndicatorColor = MaterialTheme.colorScheme.outline.copy(0.2f),
        unfocusedIndicatorColor = MaterialTheme.colorScheme.outlineVariant,
        focusedLabelColor = MaterialTheme.colorScheme.outlineVariant,
        unfocusedLabelColor = MaterialTheme.colorScheme.outline,
        focusedContainerColor = Color.Transparent,
        unfocusedContainerColor = Color.Transparent,
        focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
        unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
        focusedPlaceholderColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(.5f),
        unfocusedPlaceholderColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(.5f),
        disabledContainerColor = Color.Transparent,
    ),
    textStyle: TextStyle = TextStyle(
        fontSize = 15.sp,
    ),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    showBorder: Boolean = true,
    focusRequester: FocusRequester? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentPadding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_INSIDE,
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val internalFocusRequester = focusRequester ?: remember { FocusRequester() }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .focusRequester(internalFocusRequester)
//            .focusable()
//            .clickable(
//                interactionSource = interactionSource,
//                indication = null
//            ) {
//                internalFocusRequester.requestFocus()
//            }
            .padding(padding)
            .height(height),
        singleLine = singleLine,
        readOnly = readOnly,
        enabled = enabled,
        interactionSource = interactionSource,
        textStyle = textStyle.copy(
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.onPrimaryContainer),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        visualTransformation = visualTransformation,
        decorationBox = { innerTextField ->
            OutlinedTextFieldDefaults.DecorationBox(
                value = value,
                innerTextField = innerTextField,
                enabled = enabled,
                singleLine = singleLine,
                leadingIcon = leadingIcon,
                trailingIcon = trailingIcon,
                interactionSource = interactionSource,
                visualTransformation = visualTransformation,
                label = label,
                placeholder = placeholder,
                contentPadding = contentPadding,
                colors = colors,
                container = if (showBorder) {
                    {
                        OutlinedTextFieldDefaults.Container(
                            enabled = enabled,
                            isError = false,
                            interactionSource = interactionSource,
                            colors = colors,
                            shape = shape,
                        )
                    }
                } else {
                    {
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color.Transparent,
                                    shape = shape,
                                )
                        )
                    }
                }
            )
        }
    )
}

@Composable
fun Textbox2(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Search",
    textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    backgroundColor: Color = MaterialTheme.colorScheme.secondaryContainer,
    placeholderColor: Color = text2Light,
    leadingIcon: (@Composable (() -> Unit))? = null,
    trailingIcon: (@Composable (() -> Unit))? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isPassword: Boolean = false,
    shape: Shape = RoundedCornerShape(8.dp),
    textStyle: TextStyle = TextStyle(fontSize = 14.sp),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val interactionSource = remember { MutableInteractionSource() }

    var visible by rememberSaveable { mutableStateOf(false) }
    val icon = if (visible)
        R.drawable.hidden
    else
        R.drawable.eye

    Box(
        modifier = modifier
            .height(42.dp)
            .clip(shape)
            .background(backgroundColor)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            leadingIcon?.let {
                it()
                Spacer(modifier = Modifier.width(8.dp))
            }

            Box(modifier = Modifier.weight(1f)) {

                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        color = placeholderColor,
                        style = textStyle
                    )
                }

                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = singleLine,
                    enabled = enabled,
                    readOnly = readOnly,
                    textStyle = textStyle.copy(color = textColor),
                    cursorBrush = SolidColor(textColor),
                    keyboardOptions = keyboardOptions,
                    keyboardActions = keyboardActions,
                    interactionSource = interactionSource,
                    visualTransformation = if (isPassword && !visible)
                        PasswordVisualTransformation()
                    else
                        VisualTransformation.None,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                )
            }

            when {
                isPassword -> {
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            tint = placeholderColor,
                            modifier = Modifier
                                .size(22.dp)
                        )
//                        AppIcon(
//                            icon = icon,
//                            modifier = Modifier.size(24.dp)
//                        )
                    }
                }

                trailingIcon != null -> {
                    Spacer(modifier = Modifier.width(8.dp))
                    trailingIcon()
                }
            }
        }
    }
}

@Composable
fun TextboxBasic(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "Search",
    textColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    backgroundColor: Color = MaterialTheme.colorScheme.onPrimary,
    placeholderColor: Color = text2Light,
    leadingIcon: (@Composable (() -> Unit))? = null,
    trailingIcon: (@Composable (() -> Unit))? = null,
    height: Dp = ConstantSize.DEFAULT_TEXTBOX_HEIGHT,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    shape: Shape = CircleShape,
    textStyle: TextStyle = TextStyle(fontSize = 14.sp),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = shape,
        color = backgroundColor,
        shadowElevation = 4.dp,
        tonalElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 12.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (leadingIcon != null) {
                    leadingIcon()
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            color = placeholderColor,
                            style = textStyle
                        )
                    }

                    BasicTextField(
                        value = value,
                        onValueChange = onValueChange,
                        singleLine = singleLine,
                        enabled = enabled,
                        readOnly = readOnly,
                        textStyle = textStyle.copy(color = textColor),
                        cursorBrush = SolidColor(textColor),
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        interactionSource = interactionSource,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester)
                    )
                }

                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    trailingIcon()
                }
            }
        }
    }
}

@Composable
fun PasswordTextbox(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    height: Dp = ConstantSize.DEFAULT_TEXTBOX_HEIGHT,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    textStyle: TextStyle = TextStyle(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    leadingIcon: @Composable (() -> Unit)? = null,
    imeAction: ImeAction = ImeAction.Done,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentPadding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_INSIDE,
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val icon = if (visible)
        R.drawable.hidden
    else
        R.drawable.eye

    TextboxOutlined(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = label,
        height = height,
        placeholder = placeholder,
        shape = shape,
        textStyle = textStyle,
        enabled = enabled,
        readOnly = readOnly,
        singleLine = singleLine,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        leadingIcon = leadingIcon,
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                AppIcon(
                    icon = icon,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Password,
            imeAction = imeAction
        ),
        keyboardActions = keyboardActions,
        contentPadding = contentPadding,
        padding = padding,
    )
}

@Composable
fun AutoCompleteItemsTextbox(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    onItemSelected: (String) -> Unit,
    onGoClick: (String) -> Unit,
    suggestions: Boolean = true,
    placeholder: @Composable (() -> Unit)? = {
        PlaceHolder("Search")
    },
    trailingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        imeAction = ImeAction.Go
    ),
    height: Dp = ConstantSize.DEFAULT_TEXTBOX_HEIGHT,
    textStyle: TextStyle = TextStyle(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    focusRequester: FocusRequester? = null,
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
) {
    var items by remember { mutableStateOf(if (HP.appSettings.itemSuggestions == true) HP.autoCompleteItems else emptyList()) }
    var expanded by remember { mutableStateOf(false) }

    val filteredItems = remember(value) {
        // All items that have the searched text anywhere in the name
        val matchingItems = items.filter { itemName ->
            itemName.contains(value, ignoreCase = true)
        }

        // Split them: names that start with the text, and names that have it in the middle or end
        val (startingItems, otherItems) = matchingItems.partition { itemName ->
            itemName.startsWith(value, ignoreCase = true)
        }

        // Show the names that start with the text first
        startingItems + otherItems
    }

    var textFieldSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
    ) {
        TextboxHelper(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldSize = coordinates.size
                },
            value = value,
            onValueChange = {
                onValueChange(it)
                if (suggestions)
                    expanded = it.isNotEmpty()
            },
            height = height,
            placeholder = placeholder,
            textStyle = textStyle,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            leadingIcon = if (suggestions) {
                {
                    AppIconButton(
                        icon = Icons.Default.ArrowDropDown,
                        buttonSize = 24.dp,
                        size = 20.dp,
                        onClick = {
                            expanded = !expanded
                        }
                    )
                }
            } else null,
            trailingIcon = trailingIcon,
            keyboardOptions = keyboardOptions,
            keyboardActions = KeyboardActions(
                onSearch = {
                    onGoClick(value)
                    expanded = false
                },
                onGo = {
                    onGoClick(value)
                    expanded = false

                }
            ),
            focusRequester = focusRequester,
            padding = padding,
        )

        if (expanded && filteredItems.isNotEmpty()) {
            Popup(
                offset = IntOffset(
                    x = 0,
                    y = textFieldSize.height - 6
                ),
                onDismissRequest = { expanded = false }
            ) {
                Card(
                    modifier = Modifier
                        .width(with(LocalDensity.current) {
                            textFieldSize.width.toDp()
                        }),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RectangleShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 200.dp)
                    ) {
                        items(filteredItems) { item ->
                            Text(
                                text = item,
                                style = TextStyle(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onValueChange(item)
                                        expanded = false
                                        onItemSelected(item)
                                    }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DiscountTextbox(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    isDiscRsPer: Boolean,
    onIsDiscRsPerChange: (Boolean) -> Unit,
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
) {
    Box(
        modifier = modifier,
    ) {
        val items = remember {
            listOf(
                DropdownItem(0L, "Rs."),
                DropdownItem(1L, "%"),
            )
        }
        var selectedItem by remember { mutableStateOf(if (isDiscRsPer) items[0] else items[1]) }
        var expanded by remember { mutableStateOf(false) }

        LaunchedEffect(isDiscRsPer) {
            selectedItem = if (isDiscRsPer)
                items[0]
            else
                items[1]
        }

        TextboxOutlined(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth(),
            label = {
                Text("Discount")
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
            ),
            padding = padding,
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier
                .width(85.dp)
                .align(Alignment.CenterEnd)
        ) {
            TextboxOutlined(
                value = selectedItem.name,
                onValueChange = {},
                modifier = Modifier
                    .menuAnchor()
                    .border(0.dp, Color.Transparent),
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedLabelColor = MaterialTheme.colorScheme.outlineVariant,
                    unfocusedLabelColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    focusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unfocusedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    focusedPlaceholderColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    unfocusedPlaceholderColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                readOnly = true,
                trailingIcon = {
                    IconButton(
                        onClick = {
                            expanded = true
                        }
                    ) {
                        AppIcon(
                            icon = Icons.Default.ArrowDropDown
                        )
                    }
                },
                padding = padding,
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .heightIn(max = 100.dp)
            ) {
                items.forEach { item ->
                    DropdownMenuItem(
                        modifier = Modifier.height(34.dp),
                        text = {
                            Text(
                                text = item.name,
                                style = TextStyle(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontSize = 14.sp,
                                ),
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                            )
                        },
                        onClick = {
                            selectedItem = item
                            onIsDiscRsPerChange(item.id == 0L)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun DateTextbox(
    modifier: Modifier = Modifier,
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    label: String = "Date",
) {
    var showDateDialog by remember { mutableStateOf(false) }
    if (showDateDialog) {
        CustomDatePickerDialog(
            initialValue = date,
            onDismiss = {
                showDateDialog = false
            },
            onSelected = {
                onDateChange(it)
            }
        )
    }

    TextboxOutlined(
        value = HP.getFormatedDate(date),
        onValueChange = { },
        modifier = modifier,
        readOnly = true,
        trailingIcon = {
            AppIconButton(
                icon = Icons.Default.CalendarMonth,
                onClick = {
                    showDateDialog = true
                }
            )
        },
        label = {
            Text(label)
        },
    )
}

@Composable
fun DateTextboxNew(
    modifier: Modifier = Modifier,
    date: LocalDate,
    onDateChange: (LocalDate) -> Unit,
    label: String = "Date",
) {
    var showDateDialog by remember { mutableStateOf(false) }
    if (showDateDialog) {
        CustomDatePickerDialog(
            initialValue = date,
            onDismiss = {
                showDateDialog = false
            },
            onSelected = {
                onDateChange(it)
            }
        )
    }

    val textColor = MaterialTheme.colorScheme.onPrimaryContainer
    val shape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.primaryContainer)
            .border(1.dp, textColor.copy(0.12f), shape)
            .clickable {
                showDateDialog = true
            }
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = label,
            color = textColor.copy(0.65f),
            fontSize = 12.sp,
            lineHeight = 16.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = HP.getFormatedDate(date),
            color = textColor,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
fun TextboxCB(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    items: List<String>,
    onItemSelected: (String) -> Unit = {},
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    height: Dp = ConstantSize.DEFAULT_TEXTBOX_HEIGHT,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    textStyle: TextStyle = TextStyle(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    contentPadding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_INSIDE,
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
) {
    var expanded by remember { mutableStateOf(false) }
    var textFieldSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
    ) {
        TextboxOutlined(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coordinates ->
                    textFieldSize = coordinates.size
                },
            value = value,
            onValueChange = onValueChange,
            height = height,
            label = label,
            placeholder = placeholder,
            shape = shape,
            textStyle = textStyle,
            enabled = enabled,
            readOnly = readOnly,
            singleLine = singleLine,
            trailingIcon = {
                IconButton(
                    onClick = {
                        if (enabled)
                            expanded = !expanded
                    }
                ) {
                    AppIcon(
                        icon = Icons.Default.ArrowDropDown
                    )
                }
            },
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            contentPadding = contentPadding,
            padding = padding,
        )

        if (expanded && items.isNotEmpty()) {
            Popup(
                offset = IntOffset(
                    x = 0,
                    y = textFieldSize.height - 6
                ),
                onDismissRequest = { expanded = false }
            ) {
                Card(
                    modifier = Modifier
                        .width(with(LocalDensity.current) {
                            textFieldSize.width.toDp()
                        }),
                    elevation = CardDefaults.cardElevation(2.dp),
                    shape = RectangleShape,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 200.dp)
                    ) {
                        items(items) { item ->
                            Text(
                                text = item,
                                style = TextStyle(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onValueChange(item)
                                        expanded = false
                                        onItemSelected(item)
                                    }
                                    .padding(8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SearchTextbox(
    modifier: Modifier = Modifier,
    value: String,
    label: String = "Search",
    onValueChange: (String) -> Unit,
    onSearchClick: (String) -> Unit,
    onEndIconClick: (String) -> Unit = {
        onValueChange("")
    },
) {
    TextboxHelper(
        modifier = modifier
            .fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            PlaceHolder(label)
        },
        leadingIcon = {
            AppIcon(
                icon = Icons.Default.Search,
                modifier = Modifier.size(22.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        },
        trailingIcon = if (value.isNotEmpty()) {
            {
                AppIconButton(
                    icon = Icons.Default.Clear,
                    size = 20.dp,
                    onClick = {
                        onEndIconClick(value)
                    }
                )
            }
        } else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearchClick(value)
            }
        ),
    )
}

@Composable
fun SearchTextboxNew(
    modifier: Modifier = Modifier,
    value: String,
    label: String = "Search...",
    onValueChange: (String) -> Unit,
    onSearchClick: (String) -> Unit,
    onEndIconClick: (String) -> Unit = {
        onValueChange("")
    },
    leadingIcon: (@Composable (() -> Unit))? = {
        AppIcon(
            icon = Icons.Default.Search,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    },
    trailingIcon: (@Composable (() -> Unit))? = if (value.isNotEmpty()) {
        {
            AppIconButton(
                icon = Icons.Default.Clear,
                size = 20.dp,
                onClick = {
                    onEndIconClick(value)
                }
            )
        }
    } else null,
) {
    TextboxBasic(
        modifier = modifier
            .fillMaxWidth(),
        value = value,
        onValueChange = onValueChange,
        placeholder = label,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
//        leadingIcon = {
//            AppIcon(
//                icon = Icons.Default.Search,
//                modifier = Modifier.size(22.dp),
//                tint = MaterialTheme.colorScheme.onPrimaryContainer
//            )
//        },
//        trailingIcon = if (value.isNotEmpty()) {
//            {
//                AppIconButton(
//                    icon = Icons.Default.Clear,
//                    size = 20.dp,
//                    onClick = {
//                        onEndIconClick(value)
//                    }
//                )
//            }
//        } else null,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = {
                onSearchClick(value)
            }
        ),
    )
}

@Composable
fun SearchBoxNew(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    onSearchClick: (String) -> Unit,
    showFilterIcon: Boolean = false,
    onFilterClick: () -> Unit = {},
    leadingIcon: (@Composable (() -> Unit))? = {
        AppIcon(
            icon = Icons.Default.Search,
            modifier = Modifier.size(22.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer
        )
    },
) {
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(ConstantPaddings.BODY_HORIZONTAL)
            .padding(vertical = 10.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchTextboxNew(
            modifier = Modifier
                .weight(1f),
            value = value,
            onValueChange = onValueChange,
            onSearchClick = onSearchClick,
            leadingIcon = leadingIcon,
        )
        if (showFilterIcon) {
            Spacer(Modifier.width(8.dp))
            FilterIcon {
                onFilterClick()
            }
        }
    }
}

@Composable
fun SearchBox(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    onSearchClick: (String) -> Unit,
    showFilterIcon: Boolean = false,
    onFilterClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
//            .background(MaterialTheme.colorScheme.background)
            .padding(ConstantPaddings.BODY_HORIZONTAL)
            .padding(vertical = 8.dp)
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SearchTextbox(
            modifier = Modifier
                .weight(1f),
            value = value,
            onValueChange = onValueChange,
            onSearchClick = onSearchClick,
        )
        if (showFilterIcon) {
            Spacer(Modifier.width(8.dp))
            FilterIcon {
                onFilterClick()
            }
        }
    }
}

@Composable
fun SearchBox(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface)
            .padding(ConstantPaddings.BODY_HORIZONTAL)
            .padding(vertical = 8.dp)
    ) {
        content()
    }
}


@Composable
fun SearchItemBox(
    modifier: Modifier = Modifier,
    itemFocusRequester: FocusRequester? = null,
    value: String,
    onValueChange: (String) -> Unit,
    onItemSelected: (String) -> Unit,
    onSearchClick: (String) -> Unit,
    onEndIconClick: (String) -> Unit,
    onBarcodeClick: () -> Unit,
    onSearchItemClick: () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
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
                AppIconButton(
                    icon = Icons.Default.Clear,
                    size = 20.dp,
                    onClick = {
                        onEndIconClick(value)
                    }
                )
            },
            keyboardOptions = KeyboardOptions(
                imeAction = ImeAction.Go
            ),
            focusRequester = itemFocusRequester,
        )
        Spacer(Modifier.width(4.dp))
        AppIconButton(
            onClick = {
                onBarcodeClick()
            },
            icon = R.drawable.ic_barcode,
            buttonSize = 32.dp,
            size = 26.dp
        )
        Spacer(Modifier.width(4.dp))
        AppIconButton(
            onClick = {
                onSearchItemClick()
            },
            icon = Icons.Default.Search,
            buttonSize = 32.dp,
            size = 26.dp
        )
    }
}

@Composable
fun CalculatorTB(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    showBorder: Boolean = true,
    focusRequester: FocusRequester? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions(
        keyboardType = KeyboardType.Decimal
    ),
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    contentPadding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_INSIDE,
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
) {
    var showCalculator by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("0") }

    TextboxOutlined(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = label,
        placeholder = placeholder,
        shape = OutlinedTextFieldDefaults.shape,
        enabled = enabled,
        readOnly = readOnly,
        singleLine = singleLine,
        showBorder = showBorder,
        focusRequester = focusRequester,
        visualTransformation = visualTransformation,
        leadingIcon = leadingIcon,
        trailingIcon = {
            AppIconButton(
                icon = R.drawable.calculate,
                onClick = {
                    showCalculator = true
                },
                size = 20.dp,
            )
        },
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        contentPadding = contentPadding,
        padding = padding,
    )

    if (showCalculator) {
        AlertDialog(
            onDismissRequest = {
                showCalculator = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onValueChange(result)
                        result = "0"
                        showCalculator = false
                    }
                ) {
                    Text("OK")
                }
            },
            title = { },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    AppText(
                        text = "Calculator",
                        style = TextStyle(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                        modifier = Modifier,
                    )
                    CalculatorScreen(
                        result = result,
                        onResultChange = {
                            result = it
                        }
                    )
                }
            },
            dismissButton = {

            },
            containerColor = MaterialTheme.colorScheme.background,
            titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            textContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun CalculatorScreen(
    result: String,
    onResultChange: (String) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Display
        Text(
            text = result,
            fontSize = 36.sp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            textAlign = TextAlign.End,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )

        // Buttons
        val buttons = listOf(
            listOf("7", "8", "9", "/"),
            listOf("4", "5", "6", "*"),
            listOf("1", "2", "3", "-"),
            listOf("C", "0", ".", "+"),
        )

        Column {
            buttons.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    row.forEach { label ->
                        CalculatorButton(label) {
                            onResultChange(handleInput(result, label))
                        }
                    }
                }
            }
            CalculatorButton("=", fillMaxWidth = true) {
                onResultChange(handleInput(result, "="))
            }
        }
    }
}

@Composable
fun PlaceHolder(
    text:String,
    modifier: Modifier = Modifier,
) {
    Text(
        modifier = modifier,
        text = text,
        fontSize = 14.sp,
    )
}

@Composable
private fun CalculatorButton(
    text: String,
    fillMaxWidth: Boolean = false,
    onClick: () -> Unit,
) {
    val modifier = if (fillMaxWidth) Modifier
        .fillMaxWidth()
        .height(70.dp)
        .padding(8.dp)
    else Modifier
        .size(70.dp)
        .padding(8.dp)

    Card(
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        modifier = modifier,
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = TextStyle(
                    fontSize = 20.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                maxLines = 1,
                modifier = Modifier
            )
        }
    }
}

private fun handleInput(current: String, input: String): String {
    return when (input) {
        "C" -> "0"
        "=" -> calculateResult(current)
        "." -> {
            if (current.isEmpty() || current.last() in listOf('+', '-', '*', '/')) {
                current + "0."
            } else {
                val lastNumber = current.split("+", "-", "*", "/").last()
                if (lastNumber.contains(".")) current else "$current."
            }
        }

        else -> {
            if (current == "0")
                input
            else
                current + input
        }
    }
}

private fun calculateResult(expression: String): String {
    return try {
        val temp = HP.evaluateExpression(expression)
        return HP.formatDecimal(HP.getDoubleValue(temp), 4)
    } catch (e: Exception) {
        "Error"
    }
}

@Composable
fun NumericUpDown(
    modifier: Modifier = Modifier,
    value: Int,
    onValueChange: (Int) -> Unit,
    minValue: Int = 1,
    maxValue: Int = 999999,
    label: @Composable (() -> Unit)? = null,
    height: Dp = ConstantSize.DEFAULT_TEXTBOX_HEIGHT,
) {
    TextboxOutlined(
        modifier = modifier,
        value = value.toString(),
        onValueChange = { input ->
            val number = input.filter { it.isDigit() }.toIntOrNull()
            if (number != null && number in minValue..maxValue) {
                onValueChange(number)
            }
        },
        label = label,
        height = height,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number
        ),
        trailingIcon = {
            Column(
                modifier = Modifier.width(36.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowDropUp,
                    contentDescription = "Increase",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(width = 34.dp, height = 18.dp)
                        .clickable {
                            if (value < maxValue) {
                                onValueChange(value + 1)
                            }
                        }
                )

                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = "Decrease",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier
                        .size(width = 34.dp, height = 18.dp)
                        .clickable {
                            if (value > minValue) {
                                onValueChange(value - 1)
                            }
                        }
                )
            }
        }
    )
}
