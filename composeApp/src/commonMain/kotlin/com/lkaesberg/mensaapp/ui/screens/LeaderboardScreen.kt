package com.lkaesberg.mensaapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lkaesberg.mensaapp.MealsAppState
import com.lkaesberg.mensaapp.community.LeaderboardRow
import com.lkaesberg.mensaapp.data.PhotoLevel
import com.lkaesberg.mensaapp.data.PhotographerNames
import com.lkaesberg.mensaapp.ui.components.PhotographerAvatar
import com.lkaesberg.mensaapp.i18n.LocalAppLocale
import com.lkaesberg.mensaapp.i18n.LocalStrings
import com.lkaesberg.mensaapp.ui.MensaTheme
import com.lkaesberg.mensaapp.ui.MonoNumericStyle
import com.lkaesberg.mensaapp.ui.components.Eyebrow
import com.lkaesberg.mensaapp.ui.components.MTopBar

/** Days of the "this week" tab; null is all time. */
private const val WEEK = 7

/**
 * The photographers' leaderboard: one's own numbers on top (photos, how many
 * people saw them, this week), then the top 20 by people reached, this week
 * or all time, under their random names.
 */
@Composable
fun LeaderboardScreen(state: MealsAppState, onBack: () -> Unit) {
    val palette = MensaTheme.palette
    val s = LocalStrings.current
    val locale = LocalAppLocale.current
    var allTime by rememberSaveable { mutableStateOf(false) }
    val days: Int? = if (allTime) null else WEEK
    val boards by state.leaderboard.collectAsState()
    val stats by state.myPhotoStats.collectAsState()
    var failed by remember(days) { mutableStateOf(false) }
    LaunchedEffect(days) { failed = !state.loadLeaderboard(days) }
    val rows = boards[days]

    Column(modifier = Modifier.fillMaxSize().background(palette.paper)) {
        MTopBar(title = s.community.leaderboardTitle, onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxSize().navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "mine") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(palette.surface)
                        .border(1.dp, palette.hair, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Eyebrow(s.community.leaderboardYours)
                    Spacer(Modifier.height(6.dp))
                    val mine = stats
                    if (mine == null || mine.photos == 0) {
                        Text(s.community.leaderboardNoPhotos, color = palette.ink, fontSize = 14.sp, lineHeight = 19.sp)
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            PhotographerAvatar(
                                seed = mine.photographer,
                                size = 44.dp,
                                level = if (mine.hidden) PhotoLevel.None else PhotoLevel.of(mine.photos),
                                crown = mine.crown,
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                s.community.leaderboardYourName(PhotographerNames.name(mine.photographer, locale)),
                                color = palette.ink,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            Stat(mine.photos, s.community.leaderboardPhotos, Modifier.weight(1f))
                            Stat(mine.views, s.community.leaderboardReached, Modifier.weight(1f))
                            Stat(mine.viewsWeek, s.community.leaderboardThisWeek, Modifier.weight(1f))
                        }
                        if (mine.hidden) {
                            Spacer(Modifier.height(10.dp))
                            Text(s.community.leaderboardHidden, color = palette.sub, fontSize = 12.sp, lineHeight = 16.sp)
                        } else {
                            Spacer(Modifier.height(12.dp))
                            LevelProgress(mine.photos)
                            if (mine.crown) {
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "👑  " + s.community.crownYou,
                                    color = palette.forestDark,
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                }
            }
            item(key = "period") {
                Row(
                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(false to s.community.leaderboardWeek, true to s.community.leaderboardAllTime).forEach { (option, label) ->
                        val active = allTime == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(100.dp))
                                .background(if (active) palette.forest else palette.paper)
                                .border(1.dp, if (active) Color.Transparent else palette.hair, RoundedCornerShape(100.dp))
                                .clickable { allTime = option }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                color = if (active) palette.onAccent else palette.ink,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            when {
                rows == null && failed -> item(key = "failed") { Note(s.community.leaderboardFailed) }
                rows == null -> item(key = "loading") {
                    Box(Modifier.fillMaxWidth().padding(top = 24.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = palette.forest, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                    }
                }
                rows.isEmpty() -> item(key = "empty") { Note(s.community.leaderboardEmpty) }
                else -> {
                    // The caller's row comes last when they're below the top 20: a gap shows it.
                    val top = rows.filter { it.rank <= 20 }
                    val below = rows.filter { it.rank > 20 }
                    items(top, key = { "r-${it.rank}-${it.photographer}" }) { LeaderRow(it) }
                    if (below.isNotEmpty()) {
                        item(key = "gap") {
                            Text("⋮", color = palette.sub, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        }
                        items(below, key = { "b-${it.rank}-${it.photographer}" }) { LeaderRow(it) }
                    }
                }
            }
            item(key = "how") {
                Text(
                    s.community.leaderboardHow + "\n\n" + s.community.leaderboardRewardsHow,
                    color = palette.sub,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(top = 12.dp),
                )
            }
        }
    }
}

/**
 * The way to the next ring: a bar in the next level's colour and how many
 * photos are left. At gold, just says so.
 */
@Composable
private fun LevelProgress(photos: Int) {
    val palette = MensaTheme.palette
    val s = LocalStrings.current
    val level = PhotoLevel.of(photos)
    val next = level.next
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            s.community.levelName(level),
            color = palette.ink,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.width(8.dp))
        Text(
            if (next == null) s.community.levelTop
            else s.community.levelToNext(next.from - photos, s.community.levelName(next)),
            color = palette.sub,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
    if (next != null) {
        Spacer(Modifier.height(6.dp))
        val done = ((photos - level.from).toFloat() / (next.from - level.from)).coerceIn(0f, 1f)
        Box(
            Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(palette.hair),
        ) {
            Box(
                Modifier
                    .fillMaxWidth(done)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(palette.forest),
            )
        }
    }
}

@Composable
private fun Stat(value: Int, label: String, modifier: Modifier = Modifier) {
    val palette = MensaTheme.palette
    Column(modifier) {
        Text(value.toString(), color = palette.forestDark, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, style = MonoNumericStyle)
        Text(label, color = palette.sub, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun LeaderRow(row: LeaderboardRow) {
    val palette = MensaTheme.palette
    val s = LocalStrings.current
    val name = PhotographerNames.name(row.photographer, LocalAppLocale.current)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (row.mine) palette.moss else palette.surface)
            .border(1.dp, if (row.mine) palette.forest.copy(alpha = 0.35f) else palette.hair, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = row.rank.toString(),
            color = if (row.rank <= 3) palette.forest else palette.sub,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            style = MonoNumericStyle,
            textAlign = TextAlign.End,
            modifier = Modifier.width(28.dp),
        )
        Spacer(Modifier.width(12.dp))
        PhotographerAvatar(
            seed = row.photographer,
            size = 36.dp,
            level = PhotoLevel.of(row.totalPhotos),
            crown = row.crown,
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = if (row.mine) s.community.photoMine(name) else name,
                color = palette.ink,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(s.community.leaderboardRow(row.photos, row.views), color = palette.sub, fontSize = 12.sp)
        }
    }
}

@Composable
private fun Note(text: String) {
    val palette = MensaTheme.palette
    Text(
        text,
        color = palette.sub,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp, horizontal = 12.dp),
    )
}
