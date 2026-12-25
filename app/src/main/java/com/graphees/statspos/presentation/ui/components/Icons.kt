package com.graphees.statspos.presentation.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Print
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.graphees.statspos.R
import com.graphees.statspos.presentation.ui.theme.blue
import com.graphees.statspos.presentation.ui.theme.green
import com.graphees.statspos.presentation.ui.theme.greenWhatsapp
import com.graphees.statspos.presentation.ui.theme.red
import com.graphees.statspos.presentation.ui.utils.ConstantPaddings.DEFAULT_RADIUS
import com.graphees.statspos.presentation.ui.utils.ConstantSize

@Composable
fun AppIconBox(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    size: Dp = ConstantSize.DEFAULT_ICON,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.primary,
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(tint.copy(.1f))
            .padding(10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painterResource(icon),
            contentDescription = contentDescription,
            tint = tint,
            modifier = modifier
                .size(size),
        )
    }
}

@Composable
fun AppIconButtonBox(
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = 42.dp,
    size: Dp = ConstantSize.DEFAULT_ICON,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.primary,
    cornerRadius:Dp = DEFAULT_RADIUS,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
) {
    IconButton(
        modifier = modifier
            .size(buttonSize),
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
        shape = RectangleShape,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(cornerRadius))
                .background(tint.copy(.1f))
            ,
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painterResource(icon),
                contentDescription = null,
                tint = tint,
                modifier = modifier
                    .size(size),
            )
        }
    }
}

@Composable
fun AppIcon(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    size: Dp = ConstantSize.DEFAULT_ICON,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Icon(
        painterResource(icon),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
            .size(size),
    )
}


@Composable
fun AppIcon(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = ConstantSize.DEFAULT_ICON,
    contentDescription: String? = null,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Icon(
        icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
            .size(size),
    )
}

@Composable
fun AppIconButton(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = ConstantSize.DEFAULT_ICON_BUTTON,
    size: Dp = ConstantSize.DEFAULT_ICON,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    enabled: Boolean = true,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = IconButtonDefaults.standardShape,
) {
    IconButton(
        modifier = modifier
            .size(buttonSize),
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
        shape = shape,
    ) {
        AppIcon(
            icon = icon,
            size = size,
            tint = tint,
            modifier = Modifier
        )
    }
}


@Composable
fun AppIconButton(
    @DrawableRes icon: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    buttonSize: Dp = ConstantSize.DEFAULT_ICON_BUTTON,
    size: Dp = ConstantSize.DEFAULT_ICON,
    enabled: Boolean = true,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    colors: IconButtonColors = IconButtonDefaults.iconButtonColors(),
    interactionSource: MutableInteractionSource? = null,
    shape: Shape = IconButtonDefaults.standardShape,
) {
    IconButton(
        modifier = modifier
            .size(buttonSize),
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        interactionSource = interactionSource,
        shape = shape,
    ) {
        AppIcon(
            icon = icon,
            size = size,
            tint = tint,
            modifier = Modifier
        )
    }
}

@Composable
fun ShowReportIcon(
    modifier: Modifier = Modifier,
) {
    AppIcon(
        icon = Icons.Default.Download,
        modifier = modifier.size(20.dp)
    )
}

@Composable
fun ShowReportIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AppIconButton(
        modifier = modifier,
        icon = Icons.Default.Download,
        onClick = onClick,
    )
//    IconButton(
//        modifier = modifier,
//        onClick = onClick,
//    ) {
//        ShowReportIcon()
//    }
}

@Composable
fun DeleteIconButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ListColorIcon(
        modifier = modifier,
        icon = R.drawable.ic_delete,
        color = Color(0xFFCC0101),
        buttonSize = 28.dp,
        size = 22.dp,
        onClick = onClick
    )
//    AppIconButton(
//        modifier = modifier,
//        icon = Icons.Default.Delete,
////        icon = R.drawable.delete,
//        onClick = onClick,
//        buttonSize = 26.dp,
////        size = 18.dp,
//        size = 22.dp,
//    )
}

@Composable
fun EditIconButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ListColorIcon(
        modifier = modifier,
        icon = R.drawable.ic_edit,
        color = blue,
        buttonSize = 28.dp,
        size = 22.dp,
        onClick = onClick
    )
//    AppIconButton(
//        modifier = modifier,
//        icon = Icons.Default.Edit,
////        icon = R.drawable.edit,
//        onClick = onClick,
//        buttonSize = 26.dp,
////        size = 18.dp,
//        size = 20.dp,
//    )
}

@Composable
fun ArrowIconButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ListColorIcon(
        modifier = modifier,
        icon = R.drawable.arrow_forward,
        color = green,
        buttonSize = 24.dp,
        size = 16.dp,
        onClick = onClick
    )
//    AppIconButton(
//        modifier = modifier,
//        icon = Icons.Default.ArrowForwardIos,
//        onClick = onClick,
//        buttonSize = 26.dp,
//        size = 16.dp,
//    )
}

@Composable
fun PrintIconButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    ListColorIcon(
        modifier = modifier,
        icon = R.drawable.ic_print,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        buttonSize = 30.dp,
        size = 22.dp,
        onClick = onClick
    )
//    AppIconButton(
//        icon = Icons.Default.Print,
//        onClick = onClick,
//        modifier = modifier,
//        size = 22.dp
//    )
}

@Composable
fun WhatsappIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AppIconButton(
        icon = R.drawable.whatsapp,
        onClick = onClick,
        modifier = modifier,
        size = 19.dp
    )
}

@Composable
fun FilterIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AppIconButtonBox(
        modifier = modifier,
        icon = R.drawable.filter,
        size = 18.dp,
        onClick = {
            onClick()
        }
    )
}

@Composable
fun AddIcon(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AppIconButtonBox(
        modifier = modifier,
        icon = R.drawable.plus,
        size = 22.dp,
        onClick = {
            onClick()
        }
    )
}

@Composable
fun ListColorIcon(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    buttonSize: Dp = 30.dp,
    size: Dp = 18.dp,
    cornerRadius: Dp = 5.dp,
    color: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    onClick: () -> Unit,
){
    AppIconButtonBox(
        modifier = modifier,
        icon = icon,
        size = size,
        buttonSize = buttonSize,
        cornerRadius = cornerRadius,
        tint = color,
        onClick = onClick,
    )
}

@Composable
fun ListWhatsappIcon(
    modifier: Modifier = Modifier,
    buttonSize: Dp = 30.dp,
    size: Dp = 18.dp,
    onClick: () -> Unit,
) {
    ListColorIcon(
        modifier = modifier,
        icon = R.drawable.whatsapp_outlined,
        color = greenWhatsapp,
        buttonSize = buttonSize,
        size = size,
        onClick = onClick
    )
}

@Composable
fun ListReportIcon(
    modifier: Modifier = Modifier,
    buttonSize: Dp = 30.dp,
    size: Dp = 18.dp,
    onClick: () -> Unit,
) {
    ListColorIcon(
        modifier = modifier,
        icon = R.drawable.report,
        color = blue,
        buttonSize = buttonSize,
        size = size,
        onClick = onClick
    )
}

@Composable
fun ListCallIcon(
    modifier: Modifier = Modifier,
    buttonSize: Dp = 30.dp,
    size: Dp = 16.dp,
    onClick: () -> Unit,
) {
    ListColorIcon(
        modifier = modifier,
        icon = R.drawable.call,
        color = blue,
        buttonSize = buttonSize,
        size = size,
        onClick = onClick
    )
}
