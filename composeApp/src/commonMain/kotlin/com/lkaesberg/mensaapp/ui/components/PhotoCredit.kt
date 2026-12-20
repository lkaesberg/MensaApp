package com.lkaesberg.mensaapp.ui.components

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lkaesberg.mensaapp.community.PhotoInfo
import com.lkaesberg.mensaapp.data.PhotoLevel
import com.lkaesberg.mensaapp.data.PhotographerNames
import com.lkaesberg.mensaapp.i18n.LocalAppLocale
import com.lkaesberg.mensaapp.i18n.LocalStrings
import com.lkaesberg.mensaapp.ui.MensaTheme
import com.lkaesberg.mensaapp.ui.screens.PrimaryAction

/**
 * The line under a dish's picture: a generated picture says so; a guest
 * photo names its photographer ("Hungriger Knödel"), and one's own adds how
 * many people saw it (tap: the leaderboard) and the delete link. Others' get
 * the report link.
 */
@Composable
fun PhotoCredit(
    shown: GalleryImage,
    info: PhotoInfo?,
    mine: Boolean,
    onDelete: () -> Unit,
    onReport: () -> Unit,
    onOpenLeaderboard: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = MensaTheme.palette
    val s = LocalStrings.current
    val locale = LocalAppLocale.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // A guest photo with a known photographer shows their avatar, the
        // rest a small camera or sparkle.
        if (shown.byGuests && info != null) {
            PhotographerAvatar(
                seed = info.photographer,
                size = 20.dp,
                level = PhotoLevel.of(info.totalPhotos),
                crown = info.crown,
            )
        } else {
            Icon(
                imageVector = if (shown.byGuests) Icons.Filled.PhotoCamera else Icons.Filled.AutoAwesome,
                contentDescription = null,
                tint = palette.sub,
                modifier = Modifier.size(13.dp),
            )
        }
        val name = info?.let { PhotographerNames.name(it.photographer, locale) }
        Text(
            text = when {
                !shown.byGuests -> s.photoAiGenerated
                name != null && mine -> s.community.photoMine(name)
                name != null -> name
                mine -> s.photoYours
                else -> s.photoFromGuests
            },
            color = palette.sub,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        val views = info?.views
        if (mine && views != null && views > 0) {
            Text(
                text = "· " + s.community.photoSeenBy(views),
                color = palette.forestDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .clickable(onClick = onOpenLeaderboard),
            )
        }
        if (shown.path != null) {
            if (mine) DeletePhotoLink(onClick = onDelete) else ReportPhotoLink(onClick = onReport)
        }
    }
}

/**
 * Under a generated picture of something on today's plan: says it's made up
 * and asks for a real photo. Only where photos can be taken (the apps).
 */
@Composable
fun ReplaceGeneratedPhoto(onTakePhoto: () -> Unit, modifier: Modifier = Modifier) {
    val palette = MensaTheme.palette
    val s = LocalStrings.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(palette.surface)
            .border(1.dp, palette.hair, RoundedCornerShape(16.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = palette.amber, modifier = Modifier.size(15.dp))
            Text(s.community.photoAiReplaceTitle, color = palette.ink, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(4.dp))
        Text(s.community.photoAiReplaceText, color = palette.sub, fontSize = 13.sp, lineHeight = 18.sp)
        Spacer(Modifier.height(12.dp))
        PrimaryAction(
            label = s.community.photoAiReplaceAction,
            icon = Icons.Filled.PhotoCamera,
            onClick = onTakePhoto,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
