package com.fretflow.guitar.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.fretflow.guitar.ui.theme.FretFlowColors

enum class StrumStroke(val symbol: String, val label: String, val code: String) {
    DOWN("↓", "Down", "D"),
    UP("↑", "Up", "U"),
    REST("·", "Rest", "R"),
    MUTE("×", "Mute", "M")
}

data class StrumPattern(
    val name: String,
    val steps: List<StrumStroke> // 8 eighth-note subdivisions: 1 & 2 & 3 & 4 &
) {
    companion object {
        val quarterDowns = StrumPattern(
            name = "Steady 4/4 Down-Strums",
            steps = listOf(
                StrumStroke.DOWN, StrumStroke.REST,
                StrumStroke.DOWN, StrumStroke.REST,
                StrumStroke.DOWN, StrumStroke.REST,
                StrumStroke.DOWN, StrumStroke.REST
            )
        )

        val folkGroove = StrumPattern(
            name = "Classic Folk Groove",
            steps = listOf(
                StrumStroke.DOWN, StrumStroke.REST,
                StrumStroke.DOWN, StrumStroke.UP,
                StrumStroke.REST, StrumStroke.UP,
                StrumStroke.DOWN, StrumStroke.REST
            )
        )

        val popStrum = StrumPattern(
            name = "Pop Acoustic Pattern",
            steps = listOf(
                StrumStroke.DOWN, StrumStroke.REST,
                StrumStroke.DOWN, StrumStroke.UP,
                StrumStroke.REST, StrumStroke.UP,
                StrumStroke.DOWN, StrumStroke.UP
            )
        )
    }
}

private val subdivisionLabels = listOf("1", "&", "2", "&", "3", "&", "4", "&")

/**
 * Compact visual strumming strip synced to the exact 8th-note subdivision (0..7)
 * so players see every Down, Up, and Mute stroke light up in real time with the audio.
 */
@Composable
fun StrummingPatternStrip(
    pattern: StrumPattern,
    activeSubdivision: Int, // 0..7 when playing
    isPlaying: Boolean,
    onHearPattern: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = FretFlowColors.Surface,
        border = BorderStroke(1.dp, FretFlowColors.BorderSubtle)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "STRUM GUIDE",
                        style = MaterialTheme.typography.labelMedium,
                        color = FretFlowColors.AccentAmber
                    )
                    Text(
                        text = pattern.name,
                        style = MaterialTheme.typography.labelMedium,
                        color = FretFlowColors.TextSecondary
                    )
                }

                if (onHearPattern != null) {
                    Surface(
                        onClick = onHearPattern,
                        shape = RoundedCornerShape(999.dp),
                        color = FretFlowColors.AccentAmberContainer,
                        border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.6f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Hear strumming pattern",
                                tint = FretFlowColors.AccentAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = "Hear",
                                style = MaterialTheme.typography.labelMedium,
                                color = FretFlowColors.AccentAmber
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                pattern.steps.take(8).forEachIndexed { idx, stroke ->
                    val isDownbeat = idx % 2 == 0
                    val isCurrent = isPlaying && idx == activeSubdivision
                    val cellBg = when {
                        isCurrent && stroke == StrumStroke.MUTE -> FretFlowColors.AccentCoral
                        isCurrent -> FretFlowColors.AccentAmber
                        else -> FretFlowColors.SurfaceElevated
                    }
                    val arrowColor = when {
                        isCurrent && stroke == StrumStroke.MUTE -> Color.White
                        isCurrent -> Color(0xFF141004)
                        stroke == StrumStroke.DOWN -> FretFlowColors.TextPrimary
                        stroke == StrumStroke.UP -> FretFlowColors.AccentSky
                        stroke == StrumStroke.MUTE -> FretFlowColors.AccentCoral
                        else -> FretFlowColors.TextMuted.copy(alpha = 0.45f)
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(cellBg)
                            .padding(vertical = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stroke.symbol,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = arrowColor
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = subdivisionLabels[idx],
                            fontSize = 10.sp,
                            fontWeight = if (isDownbeat) FontWeight.Bold else FontWeight.Normal,
                            color = if (isCurrent) {
                                if (stroke == StrumStroke.MUTE) Color.White else Color(0xFF141004)
                            } else {
                                FretFlowColors.TextSecondary
                            }
                        )
                    }
                }
            }
        }
    }
}
