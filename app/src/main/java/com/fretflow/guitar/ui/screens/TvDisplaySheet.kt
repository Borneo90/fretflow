package com.fretflow.guitar.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.CastConnected
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.fretflow.guitar.cast.TvPresentationState
import com.fretflow.guitar.ui.theme.FretFlowColors

/**
 * Dual-Screen TV Setup & Connection Hub tailored for:
 * 1. LG OLED65C8PUA webOS Browser (Local Wi-Fi TV Mode — zero fees, wireless)
 * 2. LG Screen Share / HDMI / Chromecast (Native Android Secondary Display / Cast Settings)
 */
@Composable
fun TvDisplayDialog(
    tvState: TvPresentationState,
    onToggleWifiTvServer: (Boolean) -> Unit,
    onToggleRouteAudioToTv: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding(),
            shape = RoundedCornerShape(24.dp),
            color = FretFlowColors.Surface,
            border = BorderStroke(1.2.dp, FretFlowColors.BorderSubtle)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (tvState.isConnectedToTv) FretFlowColors.AccentEmeraldContainer
                                    else FretFlowColors.AccentSkyContainer
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (tvState.isConnectedToTv) Icons.Rounded.CastConnected else Icons.Rounded.Tv,
                                contentDescription = null,
                                tint = if (tvState.isConnectedToTv) FretFlowColors.AccentEmerald else FretFlowColors.AccentSky
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "TV Display & Remote",
                                style = MaterialTheme.typography.titleLarge,
                                color = FretFlowColors.TextPrimary
                            )
                            Text(
                                text = if (tvState.isConnectedToTv) "TV Connected — Phone is Remote" else "LG OLED webOS • Screen Share • HDMI",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (tvState.isConnectedToTv) FretFlowColors.AccentEmerald else FretFlowColors.TextSecondary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Close",
                            tint = FretFlowColors.TextSecondary
                        )
                    }
                }

                // Option 1: Built-in Local Wi-Fi Smart TV Mode (LG OLED webOS Browser)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = FretFlowColors.SurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (tvState.wifiServerRunning) FretFlowColors.AccentEmerald else FretFlowColors.BorderSubtle
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    tint = if (tvState.wifiServerRunning) FretFlowColors.AccentEmerald else FretFlowColors.AccentAmber
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Wi-Fi Smart TV Mode (LG webOS)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = FretFlowColors.TextPrimary
                                    )
                                    Text(
                                        text = "Wireless OLED big-screen display • Zero fees",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = FretFlowColors.TextSecondary
                                    )
                                }
                            }
                            Switch(
                                checked = tvState.wifiServerRunning,
                                onCheckedChange = onToggleWifiTvServer,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = FretFlowColors.Background,
                                    checkedTrackColor = FretFlowColors.AccentEmerald
                                )
                            )
                        }

                        if (tvState.wifiServerRunning && tvState.wifiServerUrl != null) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = FretFlowColors.Background,
                                border = BorderStroke(1.dp, FretFlowColors.AccentAmber.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Open this address in your LG TV Web Browser:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = FretFlowColors.TextSecondary
                                    )
                                    Text(
                                        text = tvState.wifiServerUrl,
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = FretFlowColors.AccentAmber
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (tvState.hasActiveWifiViewer) FretFlowColors.AccentEmerald
                                                    else FretFlowColors.AccentSky
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (tvState.hasActiveWifiViewer) {
                                                "TV Viewer Connected & Syncing Live!"
                                            } else {
                                                "Waiting for TV browser to open link..."
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (tvState.hasActiveWifiViewer) FretFlowColors.AccentEmerald else FretFlowColors.AccentSky
                                        )
                                    }
                                }
                            }
                            Text(
                                text = "Tip: Click 'Enable TV Audio' on your LG TV screen with your Magic Remote to send guitar & drum sound through your TV speakers!",
                                style = MaterialTheme.typography.labelMedium,
                                color = FretFlowColors.TextMuted
                            )

                            // Audio Output Routing Toggle (TV Speakers vs. Phone Speakers)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Play Audio on TV Speakers",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = FretFlowColors.TextPrimary
                                    )
                                    Text(
                                        text = when {
                                            tvState.shouldMutePhoneSpeakers -> "TV Audio Active (Phone speakers muted)"
                                            tvState.routeAudioToTv -> "Waiting for 'Enable TV Audio' click on TV"
                                            else -> "Audio playing through phone speakers"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (tvState.shouldMutePhoneSpeakers) FretFlowColors.AccentEmerald else FretFlowColors.TextSecondary
                                    )
                                }
                                Switch(
                                    checked = tvState.routeAudioToTv,
                                    onCheckedChange = onToggleRouteAudioToTv,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = FretFlowColors.Background,
                                        checkedTrackColor = FretFlowColors.AccentSky
                                    )
                                )
                            }
                        }
                    }
                }

                // Option 2: Native Secondary Display (LG Screen Share / HDMI / Chromecast)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = FretFlowColors.SurfaceElevated,
                    border = BorderStroke(
                        1.dp,
                        if (tvState.hasSecondaryDisplay) FretFlowColors.AccentEmerald else FretFlowColors.BorderSubtle
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (tvState.hasSecondaryDisplay) Icons.Rounded.CheckCircle else Icons.Rounded.Cast,
                                contentDescription = null,
                                tint = if (tvState.hasSecondaryDisplay) FretFlowColors.AccentEmerald else FretFlowColors.AccentSky
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "LG Screen Share / HDMI Dual-Screen",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = FretFlowColors.TextPrimary
                                )
                                Text(
                                    text = if (tvState.hasSecondaryDisplay) {
                                        "External TV detected — showing Performance View!"
                                    } else {
                                        "Connect via HDMI or Wireless Display for automatic dual-screen"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = FretFlowColors.TextSecondary
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                val castIntent = Intent(Settings.ACTION_CAST_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching { context.startActivity(castIntent) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cast,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Open Android Cast / Wireless Display",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = FretFlowColors.AccentAmber,
                        contentColor = Color(0xFF141004)
                    )
                ) {
                    Text(
                        text = "Done",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
