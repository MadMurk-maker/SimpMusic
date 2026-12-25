package com.maxrave.simpmusic.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

object CustomModPrefs {
    var gradientTopColor by mutableStateOf(Color(0xFF4A148C))
    var gradientBottomColor by mutableStateOf(Color(0xFF000000))
    var gradientHeightDp by mutableStateOf(360f)
    var hiddenGenres by mutableStateOf(setOf<String>())
}

private fun parseHexOrNull(input: String): Color? {
    val clean = input.trim().removePrefix("#")
    val argb = when (clean.length) {
        6 -> "FF$clean"
        8 -> clean
        else -> return null
    }
    return argb.toLongOrNull(16)?.let { Color(it) }
}

private fun Color.toHex6(): String {
    val r = (red * 255).toInt().coerceIn(0, 255)
    val g = (green * 255).toInt().coerceIn(0, 255)
    val b = (blue * 255).toInt().coerceIn(0, 255)
    return "#" +
        r.toString(16).padStart(2, '0').uppercase() +
        g.toString(16).padStart(2, '0').uppercase() +
        b.toString(16).padStart(2, '0').uppercase()
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomModSettingsSection() {
    var topHex by remember { mutableStateOf(CustomModPrefs.gradientTopColor.toHex6()) }
    var bottomHex by remember { mutableStateOf(CustomModPrefs.gradientBottomColor.toHex6()) }
    val allGenres = listOf("Поп / Pop", "Шансон", "Детское / Kids", "Рэп / Hip-Hop", "Рок / Rock", "Фонк / Phonk", "Электроника / EDM")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.6f))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Настройки градиента и жанров",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val presets = listOf(
                Pair(Color(0xFF4A148C), Color(0xFF000000)),
                Pair(Color(0xFF7B2CBF), Color(0xFF0D001A)),
                Pair(Color(0xFF0D47A1), Color(0xFF000000)),
                Pair(Color(0xFF880E4F), Color(0xFF000000)),
                Pair(Color(0xFF1B5E20), Color(0xFF000000)),
            )
            presets.forEach { (top, bottom) ->
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(top)
                        .border(
                            width = if (CustomModPrefs.gradientTopColor == top) 2.5.dp else 1.dp,
                            color = if (CustomModPrefs.gradientTopColor == top) Color.White else Color.Gray,
                            shape = CircleShape
                        )
                        .clickable {
                            CustomModPrefs.gradientTopColor = top
                            CustomModPrefs.gradientBottomColor = bottom
                            topHex = top.toHex6()
                            bottomHex = bottom.toHex6()
                        }
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = topHex,
                onValueChange = {
                    topHex = it
                    parseHexOrNull(it)?.let { c -> CustomModPrefs.gradientTopColor = c }
                },
                label = { Text("Верх (HEX)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = bottomHex,
                onValueChange = {
                    bottomHex = it
                    parseHexOrNull(it)?.let { c -> CustomModPrefs.gradientBottomColor = c }
                },
                label = { Text("Низ (HEX)") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Text(
            text = "Размер градиента: ${CustomModPrefs.gradientHeightDp.toInt()} dp",
            style = MaterialTheme.typography.bodyMedium
        )
        Slider(
            value = CustomModPrefs.gradientHeightDp,
            onValueChange = { CustomModPrefs.gradientHeightDp = it },
            valueRange = 160f..640f
        )

        Text(
            text = "Скрыть жанры:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            allGenres.forEach { genre ->
                val isHidden = genre in CustomModPrefs.hiddenGenres
                FilterChip(
                    selected = isHidden,
                    onClick = {
                        CustomModPrefs.hiddenGenres =
                            if (isHidden) CustomModPrefs.hiddenGenres - genre
                            else CustomModPrefs.hiddenGenres + genre
                    },
                    label = { Text(if (isHidden) "✕ $genre" else genre) }
                )
            }
        }
    }
}
