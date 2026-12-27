package com.graphees.statspos.presentation.ui.components.others

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import com.graphees.statspos.domain.models.DropdownItem
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_RADIUS
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_TEXTBOX_RADIUS
import com.graphees.statspos.presentation.ui.utils.ConstantSize

@Composable
private fun TextboxBasic(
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
fun Dropdown(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    items: List<DropdownItem>,
    onItemSelected: (DropdownItem) -> Unit,
    listSize: Dp = 200.dp,
    noneText: String = "None",
    addType: Boolean = false,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    textStyle: TextStyle = TextStyle(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    changeIdOnEmpty: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = {
        AppIconButton(
            icon = Icons.Default.Clear,
            size = 20.dp,
            onClick = {
                onValueChange("")
                onItemSelected(DropdownItem(0L, noneText))
            },
            enabled = enabled,
        )
    },
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    focusRequester: FocusRequester? = null,
    padding: PaddingValues = ConstantPaddings.CUSTOM_TEXTBOX_OUTSIDE,
    outlined: Boolean = false,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    // First time to add None in items list
    val itemsWithNone by remember(items) {
        derivedStateOf {
            if (items.any { it.id == 0L }) {
                items
            } else {
                listOf(DropdownItem(0L, noneText)) + items
            }
        }
    }

    val filteredItems by remember(itemsWithNone, value) {
        derivedStateOf {
            if (value == noneText)
                itemsWithNone
            else
                itemsWithNone.filter {
                    it.name.contains(value, ignoreCase = true)
                }
        }
    }

    var expanded by remember { mutableStateOf(false) }
    var textFieldSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
    ) {
        if(outlined){
            TextboxOutlined(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    expanded = it.isNotEmpty()

                    if (changeIdOnEmpty && it.isEmpty()) {
                        onItemSelected(DropdownItem(0L, noneText))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        textFieldSize = coordinates.size
                    },
                shape = shape,
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                label = label,
                textStyle = textStyle,
                placeholder = placeholder,
                leadingIcon = {
                    IconButton(
                        onClick = {
                            expanded = !expanded
                        },
                        enabled = enabled,
                    ) {
                        AppIcon(
                            icon = Icons.Default.ArrowDropDown
                        )
                    }
                },
                trailingIcon = trailingIcon,
                keyboardActions = keyboardActions,
                focusRequester = focusRequester,
                padding = padding,
            )
        }else {
            TextboxBasic(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    expanded = it.isNotEmpty()

                    if (changeIdOnEmpty && it.isEmpty()) {
                        onItemSelected(DropdownItem(0L, noneText))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        textFieldSize = coordinates.size
                    },
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                textStyle = textStyle,
                placeholder = placeholder,
                leadingIcon = {
                    AppIconButton(
                        icon = Icons.Default.ArrowDropDown,
                        buttonSize = 24.dp,
                        size = 20.dp,
                        onClick = {
                            expanded = !expanded
                        },
                        enabled = enabled,
                    )
                },
                trailingIcon = trailingIcon,
                keyboardActions = keyboardActions,
                focusRequester = focusRequester,
                padding = padding,
            )
        }

        if (expanded && filteredItems.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopStart,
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
                        modifier = Modifier.heightIn(max = listSize)
                    ) {
                        items(filteredItems) { item ->
                            Text(
                                text = if (addType) item.name + " -> " + item.type else item.name,
                                style = TextStyle(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onValueChange(item.name)
                                        expanded = false
                                        onItemSelected(item)
                                        keyboardController?.hide()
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
fun SubDropdown(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    items: List<DropdownItem>,
    onItemSelected: (DropdownItem) -> Unit,
    mainId: Long = 0L,
    listSize: Dp = 200.dp,
    noneText: String = "None",
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    textStyle: TextStyle = TextStyle(),
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = true,
    changeIdOnEmpty: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = {
        AppIconButton(
            icon = Icons.Default.Clear,
            size = 20.dp,
            onClick = {
                onValueChange("")
                onItemSelected(DropdownItem(0L, noneText))
            },
            enabled = enabled,
        )
    },
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    outlined: Boolean = false,
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    // First time to add None in items list
    val itemsWithNone by remember(items) {
        derivedStateOf {
            if (items.any { it.id == 0L }) {
                items
            } else {
                listOf(DropdownItem(0L, noneText)) + items
            }
        }
    }

    val filteredItems by remember(itemsWithNone, value, mainId) {
        derivedStateOf {
            if (mainId == 0L) {
                listOf(DropdownItem(0L, noneText))
            } else {
                if (value == noneText)
                    listOf(
                        DropdownItem(
                            0L,
                            noneText
                        )
                    ) + itemsWithNone.filter { it.mainId == mainId }
                else
                    listOf(DropdownItem(0L, noneText)) + itemsWithNone.filter {
                        it.mainId == mainId && it.name.contains(value, ignoreCase = true)
                    }
            }
        }
    }

    // when categoryId change also change subCategoryBox value
    var previousMainId by remember { mutableLongStateOf(mainId) }
    LaunchedEffect(mainId) {
        if(previousMainId != 0L) {
            if (previousMainId != mainId) {
                previousMainId = mainId

                onValueChange("")
                onItemSelected(DropdownItem(0L, noneText))
            }
        }else
            previousMainId = mainId
    }

    var expanded by remember { mutableStateOf(false) }
    var textFieldSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
    ) {
        if(outlined){
            TextboxOutlined(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    expanded = it.isNotEmpty()

                    if (changeIdOnEmpty && it.isEmpty()) {
                        onItemSelected(DropdownItem(0L, noneText))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        textFieldSize = coordinates.size
                    },
                shape = shape,
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                label = label,
                textStyle = textStyle,
                placeholder = placeholder,
                leadingIcon = {
                    IconButton(
                        onClick = {
                            expanded = !expanded
                        },
                        enabled = enabled,
                    ) {
                        AppIcon(
                            icon = Icons.Default.ArrowDropDown
                        )
                    }
                },
                trailingIcon = trailingIcon,
                keyboardActions = keyboardActions,
            )
        }else {
            TextboxBasic(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    expanded = it.isNotEmpty()

                    if (changeIdOnEmpty && it.isEmpty()) {
                        onItemSelected(DropdownItem(0L, noneText))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        textFieldSize = coordinates.size
                    },
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                textStyle = textStyle,
                placeholder = placeholder,
                leadingIcon = {
                    AppIconButton(
                        icon = Icons.Default.ArrowDropDown,
                        buttonSize = 24.dp,
                        size = 20.dp,
                        onClick = {
                            expanded = !expanded
                        },
                        enabled = enabled,
                    )
                },
                trailingIcon = trailingIcon,
                keyboardActions = keyboardActions,
            )
        }

        if (expanded && filteredItems.isNotEmpty()) {
            Popup(
                alignment = Alignment.TopStart,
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
                        modifier = Modifier.heightIn(max = listSize)
                    ) {
                        items(filteredItems) { item ->
                            Text(
                                text = item.name,
                                style = TextStyle(
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onValueChange(item.name)
                                        expanded = false
                                        onItemSelected(item)
                                        keyboardController?.hide()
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboBox(
    modifier: Modifier = Modifier,
    items: List<DropdownItem>,
    selectedItem: DropdownItem?,
    onItemSelected: (DropdownItem) -> Unit,
    listSize: Dp = 200.dp,
    addNone: Boolean = false,
    noneText: String = "None",
    enabled: Boolean = true,
    showEndIcon: Boolean = true,
    showBorder: Boolean = true,
    textStyle: TextStyle = TextStyle(
        fontSize = 15.sp,
    ),
    trailingIcon: @Composable (() -> Unit)? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    outlined: Boolean = false,
) {
    val itemsWithNone by remember(items) {
        derivedStateOf {
            if (addNone) {
                if (items.any { it.id == 0L }) {
                    items
                } else {
                    listOf(DropdownItem(0L, noneText)) + items
                }
            } else
                items
        }
    }
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled)
                expanded = !expanded
        }
    ) {
        if(outlined)
        {
            TextboxOutlined(
                value = selectedItem?.name ?: "",
                onValueChange = {},
                modifier = modifier
                    .menuAnchor(),
                shape = shape,
                readOnly = true,
                enabled = enabled,
                label = label,
                placeholder = placeholder,
                leadingIcon = {
                    IconButton(
                        onClick = {
                            if (enabled)
                                expanded = true
                        },
                        enabled = enabled,
                    ) {
                        AppIcon(
                            icon = Icons.Default.ArrowDropDown
                        )
                    }
                },
                trailingIcon = if (showEndIcon) {
                    {
                        IconButton(
                            onClick = {
                                if (enabled) {
                                    expanded = false

                                    if (onTrailingIconClick == null)
                                        onItemSelected(itemsWithNone[0])
                                    else
                                        onTrailingIconClick()
                                }
                            },
                            enabled = enabled,
                        ) {
                            if (trailingIcon != null) {
                                trailingIcon()
                            } else {
                                AppIcon(
                                    icon = Icons.Default.Clear,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else null,
                showBorder = showBorder,
                textStyle = textStyle,
            )
        }else {
            TextboxBasic(
                value = selectedItem?.name ?: "",
                onValueChange = {},
                modifier = modifier
                    .menuAnchor(),
                readOnly = true,
                enabled = enabled,
                placeholder = placeholder,
                leadingIcon = {
                    AppIconButton(
                        icon = Icons.Default.ArrowDropDown,
                        buttonSize = 24.dp,
                        size = 20.dp,
                        onClick = {
                            if (enabled) {
                                expanded = true
                            }
                        },
                        enabled = enabled,
                    )
                },
                trailingIcon = if (showEndIcon) {
                    {
                        IconButton(
                            modifier = Modifier
                                .size(30.dp),
                            onClick = {
                                if (enabled) {
                                    expanded = false

                                    if (onTrailingIconClick == null)
                                        onItemSelected(itemsWithNone[0])
                                    else
                                        onTrailingIconClick()
                                }
                            },
                            enabled = enabled,
                        ) {
                            if (trailingIcon != null) {
                                trailingIcon()
                            } else {
                                AppIcon(
                                    icon = Icons.Default.Clear,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else null,
                showBorder = showBorder,
                textStyle = textStyle,
            )
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .heightIn(max = listSize)
        ) {
            itemsWithNone.forEach { item ->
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
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SubComboBox(
    modifier: Modifier = Modifier,
    items: List<DropdownItem>,
    selectedItem: DropdownItem?,
    onItemSelected: (DropdownItem) -> Unit,
    mainId: Long = 0L,
    listSize: Dp = 200.dp,
    addNone: Boolean = false,
    noneText: String = "None",
    enabled: Boolean = true,
    showEndIcon: Boolean = true,
    showBorder: Boolean = true,
    trailingIcon: @Composable (() -> Unit)? = null,
    onTrailingIconClick: (() -> Unit)? = null,
    label: @Composable (() -> Unit)? = null,
    placeholder: @Composable (() -> Unit)? = null,
    shape: Shape = OutlinedTextFieldDefaults.shape,
    outlined: Boolean = false,
) {
    val itemsWithNone by remember(items) {
        derivedStateOf {
            if (addNone) {
                if (items.any { it.id == 0L }) {
                    items
                } else {
                    listOf(DropdownItem(0L, noneText)) + items
                }
            } else
                items
        }
    }

    val filteredItems by remember(itemsWithNone, mainId) {
        derivedStateOf {
            if (mainId == 0L) {
                listOf(DropdownItem(0L, noneText))
//                if (items.any { it.id == 0L }) {
//                    items
//                } else {
//                    listOf(DropdownItem(0L, noneText)) + items
//                }
            } else {
                listOf(DropdownItem(0L, noneText)) + items.filter { it.mainId == mainId }
            }
        }
    }

    var previousMainId by rememberSaveable { mutableLongStateOf(mainId) }
    LaunchedEffect(mainId) {
        if(previousMainId != 0L) {
            if (previousMainId != mainId) {
                previousMainId = mainId

                onItemSelected(DropdownItem(0L, noneText))
            }
        }else
            previousMainId = mainId
    }

    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled)
                expanded = !expanded
        }
    ) {
        if(outlined){
            TextboxOutlined(
                value = selectedItem?.name ?: "",
                onValueChange = {},
                modifier = modifier
                    .menuAnchor(),
                shape = shape,
                readOnly = true,
                enabled = enabled,
                label = label,
                placeholder = placeholder,
                leadingIcon = {
                    IconButton(
                        onClick = {
                            if (enabled)
                                expanded = true
                        },
                        enabled = enabled,
                    ) {
                        AppIcon(
                            icon = Icons.Default.ArrowDropDown
                        )
                    }
                },
                trailingIcon = if (showEndIcon) {
                    {
                        IconButton(
                            onClick = {
                                if (enabled) {
                                    expanded = false

                                    if (onTrailingIconClick == null)
                                        onItemSelected(itemsWithNone[0])
                                    else
                                        onTrailingIconClick()
                                }
                            },
                            enabled = enabled,
                        ) {
                            if (trailingIcon != null) {
                                trailingIcon()
                            } else {
                                AppIcon(
                                    icon = Icons.Default.Clear,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else null,
                showBorder = showBorder,
            )
        }else {
            TextboxBasic(
                value = selectedItem?.name ?: "",
                onValueChange = {},
                modifier = modifier
                    .menuAnchor(),
                readOnly = true,
                enabled = enabled,
                placeholder = placeholder,
                leadingIcon = {
                    AppIconButton(
                        icon = Icons.Default.ArrowDropDown,
                        buttonSize = 24.dp,
                        size = 20.dp,
                        onClick = {
                            if (enabled) {
                                expanded = true
                            }
                        },
                        enabled = enabled,
                    )
                },
                trailingIcon = if (showEndIcon) {
                    {
                        IconButton(
                            modifier = Modifier
                                .size(30.dp),
                            onClick = {
                                if (enabled) {
                                    expanded = false

                                    if (onTrailingIconClick == null)
                                        onItemSelected(itemsWithNone[0])
                                    else
                                        onTrailingIconClick()
                                }
                            },
                            enabled = enabled,
                        ) {
                            if (trailingIcon != null) {
                                trailingIcon()
                            } else {
                                AppIcon(
                                    icon = Icons.Default.Clear,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else null,
                showBorder = showBorder,
            )
        }

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .heightIn(max = listSize)
        ) {
            filteredItems.forEach { item ->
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
                        onItemSelected(item)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun ChipsRow(
    modifier: Modifier = Modifier,
    items: List<DropdownItem>,
    selectedItem: DropdownItem,
    onItemSelected: (DropdownItem) -> Unit,
    addNone: Boolean = true,
    noneText: String = "None",
) {
    val itemsWithNone by remember(items) {
        derivedStateOf {
            if (addNone) {
                if (items.any { it.id == 0L }) {
                    items
                } else {
                    listOf(DropdownItem(0L, noneText)) + items
                }
            } else
                items
        }
    }


    if (itemsWithNone.size > 1) {
        LazyRow(
            modifier = modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(itemsWithNone) { item ->
                FilterChip(
                    isSelected = item.id == selectedItem.id,
                    item = item,
                    onItemSelected = onItemSelected,
                )
            }
        }
    }
}

@Composable
fun SubChipsRow(
    modifier: Modifier = Modifier,
    items: List<DropdownItem>,
    selectedItem: DropdownItem,
    onItemSelected: (DropdownItem) -> Unit,
    mainId: Long = 0L,
    addNone: Boolean = true,
    noneText: String = "None",
) {
    val itemsWithNone by remember(items) {
        derivedStateOf {
            if (addNone) {
                if (items.any { it.id == 0L }) {
                    items
                } else {
                    listOf(DropdownItem(0L, noneText)) + items
                }
            } else
                items
        }
    }

    val filteredItems by remember(itemsWithNone, mainId) {
        derivedStateOf {
            if (mainId == 0L) {
                listOf(DropdownItem(0L, noneText))
            } else {
                listOf(DropdownItem(0L, noneText)) + items.filter { it.mainId == mainId }
            }
        }
    }

    var previousMainId by rememberSaveable { mutableLongStateOf(mainId) }
    LaunchedEffect(mainId) {
        if (previousMainId != mainId) {
            previousMainId = mainId
            onItemSelected(DropdownItem(0L, noneText))
        }
    }

    if (filteredItems.size > 1) {
        LazyRow(
            modifier = modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(filteredItems) { item ->
                FilterChip(
                    isSelected = item.id == selectedItem.id,
                    item = item,
                    onItemSelected = onItemSelected,
                )
            }
        }
    }
}

@Composable
private fun FilterChip(
    isSelected: Boolean,
    item: DropdownItem,
    onItemSelected: (DropdownItem) -> Unit,
) {
    FilterChip(
        modifier = Modifier
            .height(36.dp),
        selected = isSelected,
        onClick = {
            onItemSelected(item)
        },
        label = {
            Text(
                text = item.name,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onPrimaryContainer
            )
        },
        shape = RoundedCornerShape(DEFAULT_RADIUS),
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer.copy(.2f)
        ),
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        )
    )
}

@Composable
fun DropdownItem(
    modifier: Modifier = Modifier,
    text: String,
    icon: @Composable (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    DropdownMenuItem(
        modifier = modifier,
        text = {
            AppText(
                text = text,
                style = MaterialTheme.typography.labelMedium,
            )
        },
        leadingIcon = icon,
        onClick = onClick
    )
}