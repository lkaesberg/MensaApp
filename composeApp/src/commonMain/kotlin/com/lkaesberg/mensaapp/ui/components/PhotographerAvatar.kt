package com.lkaesberg.mensaapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.Dp
import com.lkaesberg.mensaapp.data.PhotographerNames

/** Soft backgrounds, light enough for the emoji to read on, in light and dark mode. */
private val AvatarColors = listOf(
    Color(0xFFE2ECDD), // sage
    Color(0xFFF6E6C4), // butter
    Color(0xFFF4D9CC), // peach
    Color(0xFFDCE6F1), // sky
    Color(0xFFE8DFF1), // lilac
    Color(0xFFF2DDE2), // rose
    Color(0xFFD9ECE7), // mint
    Color(0xFFECE5D8), // oat
)

/**
 * The photographer's picture: the emoji of their name's noun ("Kecker Uhu"
 * → 🦉) on a colour from their number. Nothing to choose or upload, so
 * nothing gives anyone away.
 */
@Composable
fun PhotographerAvatar(seed: Int, size: Dp, modifier: Modifier = Modifier) {
    val fontSize = with(LocalDensity.current) { (size * 0.56f).toSp() }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(AvatarColors[PhotographerNames.avatarColor(seed) % AvatarColors.size]),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = PhotographerNames.emoji(seed),
            style = TextStyle(
                fontSize = fontSize,
                lineHeight = fontSize,
                lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
            ),
        )
    }
}

