package com.forma.app.core.designsystem.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.motion.formaPressEffect

@Composable
fun FormaCard(
    modifier: Modifier = Modifier,
    shape: Shape = FormaTheme.shapes.medium,
    backgroundColor: Color = FormaTheme.colors.surface,
    borderColor: Color = FormaTheme.colors.border,
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    Surface(
        modifier = modifier.then(
            if (onClick != null) Modifier.formaPressEffect(targetScale = 0.98f, onClick = onClick) else Modifier
        ),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(
            if (FormaTheme.colors.isDark) 0.9.dp else borderWidth,
            if (FormaTheme.colors.isDark && borderColor == FormaTheme.colors.border) {
                FormaTheme.colors.border.copy(alpha = 0.92f)
            } else borderColor
        ),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
fun NotionCard(
    modifier: Modifier = Modifier,
    shape: Shape = FormaTheme.shapes.medium,
    backgroundColor: Color = FormaTheme.colors.surface,
    borderColor: Color = FormaTheme.colors.border,
    borderWidth: Dp = 1.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    FormaCard(
        modifier = modifier,
        shape = shape,
        backgroundColor = backgroundColor,
        borderColor = borderColor,
        borderWidth = borderWidth,
        onClick = onClick,
        content = content
    )
}
