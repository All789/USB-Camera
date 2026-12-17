package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.ScreenRotation
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.localization.getStrings
import com.example.model.AspectRatioMode
import com.example.model.MonitorDisplaySettings
import com.example.model.ScreenOrientationMode
import com.example.ui.theme.MonitorSurfaceElevated
import com.example.ui.theme.OverlayBackground
import com.example.ui.theme.SignalCyan

@Composable
fun MonitorBottomBar(
    settings: MonitorDisplaySettings,
    onSelectAspectRatio: (AspectRatioMode) -> Unit,
    onCycleZoom: () -> Unit,
    onSelectOrientation: (ScreenOrientationMode) -> Unit,
    onToggleGrid: () -> Unit,
    onOpenPictureTuning: () -> Unit,
    onCaptureSnapshot: () -> Unit,
    applyNavBarPadding: Boolean = true,
    modifier: Modifier = Modifier
) {
    val strings = getStrings(settings.language)

    AnimatedVisibility(
        visible = settings.showOsd,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(OverlayBackground)
                .then(if (applyNavBarPadding) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Scrollable controls strip so portrait devices never overlap or clip buttons
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AspectRatioPill(
                        label = strings.ratio169,
                        isSelected = settings.aspectRatio == AspectRatioMode.RATIO_16_9,
                        onClick = { onSelectAspectRatio(AspectRatioMode.RATIO_16_9) }
                    )
                    AspectRatioPill(
                        label = strings.ratio43,
                        isSelected = settings.aspectRatio == AspectRatioMode.RATIO_4_3,
                        onClick = { onSelectAspectRatio(AspectRatioMode.RATIO_4_3) }
                    )
                    AspectRatioPill(
                        label = strings.ratioFit,
                        isSelected = settings.aspectRatio == AspectRatioMode.FIT,
                        onClick = { onSelectAspectRatio(AspectRatioMode.FIT) }
                    )
                    AspectRatioPill(
                        label = strings.ratioFill,
                        isSelected = settings.aspectRatio == AspectRatioMode.FILL,
                        onClick = { onSelectAspectRatio(AspectRatioMode.FILL) }
                    )

                    // Zoom quick cycler
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (settings.zoomLevel > 1.0f) SignalCyan.copy(alpha = 0.25f) else MonitorSurfaceElevated)
                            .clickable(onClick = onCycleZoom)
                            .padding(horizontal = 10.dp, vertical = 7.dp)
                            .testTag("zoom_cycle_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ZoomIn,
                                contentDescription = strings.zoom,
                                tint = if (settings.zoomLevel > 1.0f) SignalCyan else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${settings.zoomLevel}x",
                                color = if (settings.zoomLevel > 1.0f) SignalCyan else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    }

                    // Rotation switcher
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MonitorSurfaceElevated)
                            .clickable {
                                val nextMode = when (settings.orientationMode) {
                                    ScreenOrientationMode.SENSOR -> ScreenOrientationMode.LANDSCAPE
                                    ScreenOrientationMode.LANDSCAPE -> ScreenOrientationMode.PORTRAIT
                                    ScreenOrientationMode.PORTRAIT -> ScreenOrientationMode.SENSOR
                                }
                                onSelectOrientation(nextMode)
                            }
                            .padding(horizontal = 8.dp, vertical = 7.dp)
                            .testTag("rotation_mode_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ScreenRotation,
                                contentDescription = "Screen Rotation",
                                tint = SignalCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when (settings.orientationMode) {
                                    ScreenOrientationMode.SENSOR -> strings.rotationAuto
                                    ScreenOrientationMode.LANDSCAPE -> strings.rotationLand
                                    ScreenOrientationMode.PORTRAIT -> strings.rotationPort
                                },
                                color = Color.White,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1
                            )
                        }
                    }

                    // Safe Area Grid Toggle
                    IconButton(
                        onClick = onToggleGrid,
                        modifier = Modifier.testTag("safe_grid_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (settings.showSafeGrid) SignalCyan.copy(alpha = 0.25f) else MonitorSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GridOn,
                                contentDescription = strings.safeGrid,
                                tint = if (settings.showSafeGrid) SignalCyan else Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Picture Tuning (Brightness / Contrast / Saturation)
                    IconButton(
                        onClick = onOpenPictureTuning,
                        modifier = Modifier.testTag("picture_tuning_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MonitorSurfaceElevated),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = strings.pictureTuning,
                                tint = SignalCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Pinned Snapshot Shutter Button (48dp touch target, never clipped)
                IconButton(
                    onClick = onCaptureSnapshot,
                    modifier = Modifier.testTag("snapshot_shutter_button"),
                    colors = IconButtonDefaults.iconButtonColors(contentColor = Color.Black)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(SignalCyan),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = strings.takeSnapshot,
                            tint = Color.Black,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AspectRatioPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(6.dp))
            .background(if (isSelected) SignalCyan else MonitorSurfaceElevated)
            .clickable(onClick = onClick)
            .padding(horizontal = 9.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.9f),
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontFamily = FontFamily.Monospace,
            maxLines = 1
        )
    }
}
