package com.avatarmix.client.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

val McGreen = Color(0xFF5DD65D)
val RbBlue = Color(0xFF00A2FF)
val BgDark = Color(0xFF0B0F14)

private val scheme = darkColorScheme(
    primary = McGreen,
    onPrimary = Color(0xFF062006),
    secondary = RbBlue,
    onSecondary = Color(0xFF00121F),
    background = BgDark,
    onBackground = Color(0xFFE8EEF2),
    surface = Color(0xFF141B22),
    onSurface = Color(0xFFE8EEF2),
    surfaceVariant = Color(0xFF1C2630),
    onSurfaceVariant = Color(0xFFB4C0C9),
    outline = Color(0xFF33414D)
)

@Composable
fun AvatarMixTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0B0F14), Color(0xFF0F2119), Color(0xFF0B1620))
                )
            ),
        content = content
    )
}

@Composable
fun GlassCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0x26FFFFFF), Color(0x0DFFFFFF))))
            .border(
                BorderStroke(1.dp, Brush.linearGradient(listOf(Color(0x55FFFFFF), Color(0x11FFFFFF)))),
                shape
            )
            .padding(16.dp),
        content = content
    )
}
