// SPDX-License-Identifier: Apache-2.0
package com.colkidd.trix

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object TrixColors {
    val bg = Color(0xFF0A0E14)
    val bg2 = Color(0xFF0D1420)
    val surface = Color(0xFF1A1F2B)
    val surface2 = Color(0xFF232A3A)
    val blue = Color(0xFF1565C0)
    val blueHi = Color(0xFF2E86FF)
    val cyan = Color(0xFF00E5FF)
    val violet = Color(0xFF7C4DFF)
    val magenta = Color(0xFFFF3D81)
    val amber = Color(0xFFFFB300)
    val green = Color(0xFF3DDC84)
    val red = Color(0xFFFF5252)
    val text = Color(0xFFF2F6FF)
    val text2 = Color(0xFF8A93A6)
    val line = Color(0xFF2A3348)
}

object TrixType {
    val display = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
    val title = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold)
    val body = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal)
    val caption = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal)
}

val TrixRadius = 14.dp
val TrixRadiusSmall = 10.dp
val TrixRadiusBubble = 12.dp

data class TrixColorToken(val name: String, val hex: String, val color: Color)

val trixPalette = listOf(
    TrixColorToken("Фон", "#0A0E14", TrixColors.bg),
    TrixColorToken("Фон 2", "#0D1420", TrixColors.bg2),
    TrixColorToken("Поверхность", "#1A1F2B", TrixColors.surface),
    TrixColorToken("Поверхность 2", "#232A3A", TrixColors.surface2),
    TrixColorToken("Синий", "#1565C0", TrixColors.blue),
    TrixColorToken("Синий яркий", "#2E86FF", TrixColors.blueHi),
    TrixColorToken("Циан", "#00E5FF", TrixColors.cyan),
    TrixColorToken("Фиолетовый", "#7C4DFF", TrixColors.violet),
    TrixColorToken("Маджента", "#FF3D81", TrixColors.magenta),
    TrixColorToken("Янтарный", "#FFB300", TrixColors.amber),
    TrixColorToken("Зелёный", "#3DDC84", TrixColors.green),
    TrixColorToken("Красный", "#FF5252", TrixColors.red),
    TrixColorToken("Текст", "#F2F6FF", TrixColors.text),
    TrixColorToken("Текст 2", "#8A93A6", TrixColors.text2),
    TrixColorToken("Линия", "#2A3348", TrixColors.line),
)

@Composable
fun TrixTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = TrixColors.blueHi,
            onPrimary = TrixColors.text,
            primaryContainer = TrixColors.blue,
            onPrimaryContainer = TrixColors.text,
            secondary = TrixColors.cyan,
            onSecondary = TrixColors.bg,
            tertiary = TrixColors.violet,
            onTertiary = TrixColors.text,
            background = TrixColors.bg,
            onBackground = TrixColors.text,
            surface = TrixColors.surface,
            onSurface = TrixColors.text,
            surfaceVariant = TrixColors.surface2,
            onSurfaceVariant = TrixColors.text2,
            outline = TrixColors.line,
            outlineVariant = TrixColors.line,
            error = TrixColors.red,
            onError = TrixColors.text,
        ),
        typography = Typography(
            displayLarge = TrixType.display,
            titleLarge = TrixType.title,
            bodyLarge = TrixType.body,
            labelSmall = TrixType.caption,
        ),
        content = content,
    )
}

@Composable
fun Logo(modifier: Modifier = Modifier, size: Dp = 64.dp) {
    Canvas(modifier = modifier.size(size)) {
        val width = this.size.width
        val height = this.size.height
        val triangle = Path().apply {
            moveTo(width * 0.5f, height * 0.94f)
            lineTo(width * 0.06f, height * 0.10f)
            lineTo(width * 0.94f, height * 0.10f)
            close()
        }
        drawPath(triangle, TrixColors.blue)
        val bolt = Path().apply {
            moveTo(width * 0.56f, height * 0.18f)
            lineTo(width * 0.34f, height * 0.56f)
            lineTo(width * 0.49f, height * 0.56f)
            lineTo(width * 0.41f, height * 0.84f)
            lineTo(width * 0.67f, height * 0.44f)
            lineTo(width * 0.52f, height * 0.44f)
            close()
        }
        drawPath(bolt, Color.White)
    }
}

@Composable
fun trixFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = TrixColors.text,
    unfocusedTextColor = TrixColors.text,
    cursorColor = TrixColors.cyan,
    focusedBorderColor = TrixColors.blueHi,
    unfocusedBorderColor = TrixColors.line,
    errorBorderColor = TrixColors.red,
    focusedLabelColor = TrixColors.cyan,
    unfocusedLabelColor = TrixColors.text2,
    errorLabelColor = TrixColors.red,
    focusedSupportingTextColor = TrixColors.text2,
    unfocusedSupportingTextColor = TrixColors.text2,
    errorSupportingTextColor = TrixColors.red,
)
