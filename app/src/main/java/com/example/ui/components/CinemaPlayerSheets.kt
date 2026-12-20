package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.ui.AspectRatioFrameLayout
import com.example.model.CinemaPlayerLaunchData
import com.example.model.OnlineMovieSearchResult
import com.example.model.StreamQualityVariant
import com.example.ui.player.PictureEnhancePreset
import com.example.ui.player.PictureEnhanceSettings
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ElectricCyanContainer
import com.example.ui.theme.MidnightBorder
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.NetflixRedBg
import com.example.ui.theme.OfficialGold
import com.example.ui.theme.OfficialGoldBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.util.DataSaverMode
import com.example.util.DubCharacterVoice
import com.example.util.DubLanguageStyle
import com.example.util.DubSyncPacing
import com.example.util.HindiTranslatorState
import com.example.util.NetworkDataSaverHelper
import com.example.util.NetworkStatusInfo
import kotlin.math.abs
import kotlin.math.roundToInt

internal enum class MxAspectMode(val label: String, val resizeMode: Int) {
    FIT("Fit", AspectRatioFrameLayout.RESIZE_MODE_FIT),
    ZOOM("Zoom Crop", AspectRatioFrameLayout.RESIZE_MODE_ZOOM),
    FILL("Stretch", AspectRatioFrameLayout.RESIZE_MODE_FILL),
    WIDE("Wide 16:9", AspectRatioFrameLayout.RESIZE_MODE_FIXED_WIDTH)
}

internal enum class MxAdaptiveQualityCap(val label: String, val maxHeight: Int, val maxBitrateBps: Int) {
    DATA_SAVER("360p Data Saver", 360, 450_000),
    CAP_480P("480p Eco", 480, 950_000),
    CAP_720P("720p HD", 720, 2_800_000),
    CAP_1080P("1080p Full HD", 1080, 8_000_000),
    UHD_4K("4K UHD (Uncapped 5G)", 2160, Int.MAX_VALUE)
}

internal data class DetectedAudioTrackUi(
    val id: String,
    val label: String,
    val detail: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

internal data class DetectedVideoTrackUi(
    val id: String,
    val label: String,
    val detail: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

internal data class DetectedTextTrackUi(
    val id: String,
    val label: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun QualityAndGraphicsSheetContent(
    variants: List<StreamQualityVariant>,
    activeVariantIndex: Int,
    embeddedVideoTracks: List<DetectedVideoTrackUi>,
    detectedSourceResolution: String?,
    adaptiveCap: MxAdaptiveQualityCap,
    dataSaverMode: DataSaverMode,
    networkStatus: NetworkStatusInfo,
    enhanceSettings: PictureEnhanceSettings,
    gpuEnhancerAvailable: Boolean,
    aspectMode: MxAspectMode,
    hdAlternativeResults: List<OnlineMovieSearchResult>,
    isSearchingHdAlternatives: Boolean,
    onSelectVariant: (Int) -> Unit,
    onSelectEmbeddedVideoTrack: (DetectedVideoTrackUi) -> Unit,
    onSelectAdaptiveCap: (MxAdaptiveQualityCap) -> Unit,
    onSelectDataSaverMode: (DataSaverMode) -> Unit,
    onUpdateEnhanceSettings: (PictureEnhanceSettings) -> Unit,
    onSelectAspect: (MxAspectMode) -> Unit,
    onSearchBetterHdPrint: () -> Unit,
    onSwitchToAlternativeResult: (OnlineMovieSearchResult) -> Unit,
    onDownloadActiveVariant: () -> Unit
) {
    val is4kUnlimited = dataSaverMode == DataSaverMode.UNLIMITED_4K || adaptiveCap == MxAdaptiveQualityCap.UHD_4K
    val cardAccentColor = when {
        adaptiveCap == MxAdaptiveQualityCap.DATA_SAVER || adaptiveCap == MxAdaptiveQualityCap.CAP_480P -> VerifiedGreen
        is4kUnlimited -> ElectricCyan
        else -> OfficialGold
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Quality, 4K UHD & AI Picture",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (!detectedSourceResolution.isNullOrBlank()) {
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = ElectricCyanContainer,
                border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
            ) {
                Text(
                    text = "Source: $detectedSourceResolution",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = ElectricCyan,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }

    // Network Mode Card (Data Saver <-> Unlimited 5G 4K UHD)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaCardSurface,
        border = BorderStroke(1.dp, cardAccentColor.copy(alpha = 0.65f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("data_saver_control_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = if (is4kUnlimited) Icons.Rounded.HighQuality else Icons.Rounded.DataSaverOn,
                        contentDescription = null,
                        tint = cardAccentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (is4kUnlimited) {
                                "Unlimited 5G / 4K UHD • ${networkStatus.label}"
                            } else {
                                "Net Speed Mode • ${networkStatus.label}"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = cardAccentColor
                        )
                        val usageEstimate = NetworkDataSaverHelper.estimateHourlyDataLabel(
                            bitrateBps = adaptiveCap.maxBitrateBps,
                            is4kMode = is4kUnlimited
                        )
                        Text(
                            text = if (is4kUnlimited) {
                                "Uncapped 2160p max bitrate + 60s buffer ($usageEstimate)"
                            } else {
                                "Est. usage: $usageEstimate • AI HDR+ keeps stream sharp"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DataSaverMode.entries.forEach { mode ->
                    val selected = dataSaverMode == mode
                    val modeColor = if (mode == DataSaverMode.UNLIMITED_4K) ElectricCyan else VerifiedGreen
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) modeColor.copy(alpha = 0.18f) else MidnightSurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) modeColor else MidnightBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectDataSaverMode(mode) }
                            .testTag("data_saver_mode_${mode.id}")
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) modeColor else TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }
    }

    // Real-time GPU Video Picture Quality Enhancer Card
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.dp,
            if (enhanceSettings.isEnhanced && gpuEnhancerAvailable) {
                OfficialGold.copy(alpha = 0.65f)
            } else {
                MidnightBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("gpu_picture_enhancer_card")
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = OfficialGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Column {
                        Text(
                            text = if (gpuEnhancerAvailable) "GPU Picture Quality Engine" else "GPU Shader Unavailable on Device",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = OfficialGold
                        )
                        val activePreset = PictureEnhancePreset.entries.firstOrNull {
                            it.label == enhanceSettings.presetName
                        }
                        Text(
                            text = activePreset?.description ?: "Custom sharpness, HDR contrast & color clarity",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PictureEnhancePreset.entries.forEach { preset ->
                    val selected = enhanceSettings.presetName == preset.label
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(enabled = gpuEnhancerAvailable) {
                                onUpdateEnhanceSettings(
                                    PictureEnhanceSettings(
                                        presetName = preset.label,
                                        sharpness = preset.sharpness,
                                        contrast = preset.contrast,
                                        vibrance = preset.vibrance,
                                        shadowLift = preset.shadowLift,
                                        warmth = preset.warmth,
                                        splitCompare = enhanceSettings.splitCompare
                                    )
                                )
                            }
                            .testTag("enhance_preset_${preset.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = preset.label,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                ),
                                color = if (selected) OfficialGold else TextPrimary
                            )
                        }
                    }
                }
            }

            if (gpuEnhancerAvailable) {
                EnhanceSliderRow(
                    label = "Edge Sharpness (HD Clarity)",
                    valueText = "${(enhanceSettings.sharpness * 100f).roundToInt()}%",
                    value = enhanceSettings.sharpness,
                    valueRange = 0f..1.2f,
                    accentColor = OfficialGold,
                    onValueChange = { next ->
                        onUpdateEnhanceSettings(
                            enhanceSettings.copy(presetName = "Custom", sharpness = next)
                        )
                    }
                )

                EnhanceSliderRow(
                    label = "HDR Shadow Detail",
                    valueText = "${(enhanceSettings.shadowLift * 100f).roundToInt()}%",
                    value = enhanceSettings.shadowLift,
                    valueRange = 0f..0.75f,
                    accentColor = ElectricCyan,
                    onValueChange = { next ->
                        onUpdateEnhanceSettings(
                            enhanceSettings.copy(presetName = "Custom", shadowLift = next)
                        )
                    }
                )

                EnhanceSliderRow(
                    label = "Dynamic Contrast",
                    valueText = "${(enhanceSettings.contrast * 100f).roundToInt()}%",
                    value = enhanceSettings.contrast,
                    valueRange = -0.25f..0.5f,
                    accentColor = NetflixRed,
                    onValueChange = { next ->
                        onUpdateEnhanceSettings(
                            enhanceSettings.copy(presetName = "Custom", contrast = next)
                        )
                    }
                )

                EnhanceSliderRow(
                    label = "Color Vibrance",
                    valueText = "${(enhanceSettings.vibrance * 100f).roundToInt()}%",
                    value = enhanceSettings.vibrance,
                    valueRange = -0.25f..0.65f,
                    accentColor = VerifiedGreen,
                    onValueChange = { next ->
                        onUpdateEnhanceSettings(
                            enhanceSettings.copy(presetName = "Custom", vibrance = next)
                        )
                    }
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Compare,
                            contentDescription = null,
                            tint = if (enhanceSettings.splitCompare) OfficialGold else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "A/B Split Compare",
                                style = MaterialTheme.typography.labelLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Left: Original • Right: Enhanced",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Switch(
                        checked = enhanceSettings.splitCompare,
                        onCheckedChange = { checked ->
                            onUpdateEnhanceSettings(enhanceSettings.copy(splitCompare = checked))
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = OfficialGold
                        ),
                        modifier = Modifier.testTag("enhance_split_compare_switch")
                    )
                }
            }
        }
    }

    if (variants.isNotEmpty()) {
        Text("Stream Resolution", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            variants.forEachIndexed { idx, variant ->
                val selected = idx == activeVariantIndex
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectVariant(idx) }
                        .testTag("quality_variant_$idx")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = NetflixRed, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = listOfNotNull(variant.label, variant.sizeLabel).joinToString(" • "),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) Color.White else TextSecondary
                        )
                    }
                }
            }
        }
    }

    if (embeddedVideoTracks.size > 1) {
        Text("Embedded Video Tracks", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            embeddedVideoTracks.forEach { track ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (track.isSelected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (track.isSelected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectEmbeddedVideoTrack(track) }
                ) {
                    Text(
                        text = "${track.label} (${track.detail})",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (track.isSelected) Color.White else TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    } else {
        Text("Bitrate Preference", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MxAdaptiveQualityCap.entries.forEach { cap ->
                val selected = adaptiveCap == cap
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectAdaptiveCap(cap) }
                ) {
                    Text(
                        text = cap.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) Color.White else TextSecondary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

    // Find 4K UHD / 1080p Print when current link only hosts lower resolution
    OutlinedButton(
        onClick = onSearchBetterHdPrint,
        enabled = !isSearchingHdAlternatives,
        border = BorderStroke(1.dp, OfficialGold.copy(alpha = 0.6f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("find_better_hd_print_btn")
    ) {
        if (isSearchingHdAlternatives) {
            CircularProgressIndicator(color = OfficialGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Searching 4K UHD / 1080p Prints…", color = OfficialGold)
        } else {
            Icon(Icons.Rounded.HighQuality, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Find 4K UHD / 1080p Print Online", color = OfficialGold)
        }
    }

    if (hdAlternativeResults.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Available Online Prints", style = MaterialTheme.typography.labelMedium, color = VerifiedGreen)
            hdAlternativeResults.take(3).forEach { alt ->
                AlternativeStreamSwitchRow(alt = alt, onSelect = { onSwitchToAlternativeResult(alt) })
            }
        }
    }

    Text("Aspect Ratio", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MxAspectMode.entries.forEach { mode ->
            val selected = aspectMode == mode
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) ElectricCyanContainer else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) ElectricCyan else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectAspect(mode) }
            ) {
                Text(
                    text = mode.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) ElectricCyan else TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                )
            }
        }
    }

    OutlinedButton(
        onClick = onDownloadActiveVariant,
        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.55f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
    ) {
        Icon(Icons.Rounded.Download, contentDescription = null, tint = VerifiedGreen, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text("Download Video File", color = VerifiedGreen)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun AudioLanguageSheetContent(
    audioTracks: List<DetectedAudioTrackUi>,
    variantsWithLanguage: List<Pair<Int, StreamQualityVariant>>,
    activeVariantIndex: Int,
    isMuted: Boolean,
    hindiSubtitlesEnabled: Boolean,
    hindiVoiceDubEnabled: Boolean,
    dubLanguageStyle: DubLanguageStyle,
    dubCharacterVoice: DubCharacterVoice,
    dubSyncPacing: DubSyncPacing,
    activeDetectedVoice: DubCharacterVoice,
    hindiTranslatorState: HindiTranslatorState,
    hasAnySubtitleSource: Boolean,
    isSearchingOnlineSubtitles: Boolean,
    hindiAlternativeResults: List<OnlineMovieSearchResult>,
    isSearchingHindi: Boolean,
    hindiSearchAttempted: Boolean,
    onToggleMute: () -> Unit,
    onToggleHindiSubtitles: (Boolean) -> Unit,
    onToggleHindiVoiceDub: (Boolean) -> Unit,
    onSelectDubLanguageStyle: (DubLanguageStyle) -> Unit,
    onSelectDubCharacterVoice: (DubCharacterVoice) -> Unit,
    onSelectDubSyncPacing: (DubSyncPacing) -> Unit,
    onSearchOnlineSubtitles: () -> Unit,
    onSelectVariantIndex: (Int) -> Unit,
    onSelectAudioTrack: (DetectedAudioTrackUi) -> Unit,
    onSearchHindiAudioStream: () -> Unit,
    onSwitchToHindiResult: (OnlineMovieSearchResult) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Audio, Hinglish Voice & Character Dub",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextPrimary
        )
        OutlinedButton(onClick = onToggleMute, modifier = Modifier.height(48.dp)) {
            Text(if (isMuted) "Unmute" else "Mute", color = Color.White)
        }
    }

    // Live Hinglish Translation & Multi-Character Voice Dub Card
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaCardSurface,
        border = BorderStroke(
            1.dp,
            if (hindiSubtitlesEnabled || hindiVoiceDubEnabled) OfficialGold.copy(alpha = 0.7f) else MidnightBorder
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hindi_assist_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Translate, contentDescription = null, tint = OfficialGold, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Live Hinglish Subtitles & Character Voice",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = OfficialGold
                    )
                    Text(
                        text = "Natural daily Hinglish, multi-character Boy/Girl/Kid/Elder tone & lip-sync breath pauses.",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }

            if (hindiTranslatorState is HindiTranslatorState.DownloadingModel) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(color = OfficialGold, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                    Text(
                        text = "Downloading offline Hindi pack (~30 MB) once…",
                        style = MaterialTheme.typography.labelSmall,
                        color = OfficialGold
                    )
                }
            } else if (hindiTranslatorState is HindiTranslatorState.Error) {
                Text(
                    text = hindiTranslatorState.message,
                    style = MaterialTheme.typography.labelSmall,
                    color = NetflixRed
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live Hinglish / Hindi Subtitles", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                    Text("Auto-translate English CC -> ${dubLanguageStyle.label}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
                Switch(
                    checked = hindiSubtitlesEnabled,
                    onCheckedChange = onToggleHindiSubtitles,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OfficialGold),
                    modifier = Modifier.testTag("toggle_live_hindi_subs")
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.RecordVoiceOver, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                    Column {
                        Text("Character Voice Dub (Spoken)", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        val activeLbl = if (dubCharacterVoice == DubCharacterVoice.AUTO_DETECT) {
                            "Auto: ${activeDetectedVoice.label} • lowers English audio"
                        } else {
                            "Locked: ${dubCharacterVoice.label} • lowers English audio"
                        }
                        Text(activeLbl, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                }
                Switch(
                    checked = hindiVoiceDubEnabled,
                    onCheckedChange = onToggleHindiVoiceDub,
                    colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = ElectricCyan),
                    modifier = Modifier.testTag("toggle_hindi_voice_dub")
                )
            }

            // Language Tone: Hinglish (Natural) vs Shuddh Hindi
            Text("Dialogue Language Style", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DubLanguageStyle.entries.forEach { style ->
                    val selected = dubLanguageStyle == style
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectDubLanguageStyle(style) }
                            .testTag("dub_style_${style.id}")
                    ) {
                        Text(
                            text = style.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) OfficialGold else TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            // Character Voice Profile: Auto Detect / Boy / Girl / Kid Boy / Kid Girl / Elder Man / Elder Woman
            Text("Character Voice (Boy / Girl / Kid / Elder)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DubCharacterVoice.entries.forEach { voice ->
                    val selected = dubCharacterVoice == voice
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) ElectricCyanContainer else MidnightSurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) ElectricCyan else MidnightBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectDubCharacterVoice(voice) }
                            .testTag("dub_voice_${voice.id}")
                    ) {
                        Text(
                            text = voice.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) ElectricCyan else TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                        )
                    }
                }
            }
            Text(
                text = "Auto Detect switches Male/Female/Kid/Elder from speaker labels, grammar & dialogue turns; tap any profile to lock manually.",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted
            )

            // Lip-Sync & Breath Gap Pacing
            Text("Lip-Sync & Pause Timing", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DubSyncPacing.entries.forEach { pacing ->
                    val selected = dubSyncPacing == pacing
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) VerifiedGreen.copy(alpha = 0.18f) else MidnightSurfaceHigh,
                        border = BorderStroke(1.dp, if (selected) VerifiedGreen else MidnightBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectDubSyncPacing(pacing) }
                            .testTag("dub_sync_${pacing.id}")
                    ) {
                        Text(
                            text = pacing.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = if (selected) VerifiedGreen else TextPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                        )
                    }
                }
            }

            if (!hasAnySubtitleSource) {
                OutlinedButton(
                    onClick = onSearchOnlineSubtitles,
                    enabled = !isSearchingOnlineSubtitles,
                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("auto_find_subtitles_audio_btn")
                ) {
                    if (isSearchingOnlineSubtitles) {
                        CircularProgressIndicator(color = ElectricCyan, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Searching Subtitles Online…", color = ElectricCyan)
                    } else {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Auto-Fetch Hindi / English Subtitles Online", color = ElectricCyan)
                    }
                }
            }
        }
    }

    if (variantsWithLanguage.size > 1) {
        Text(
            text = "Language Versions Available",
            style = MaterialTheme.typography.labelMedium,
            color = NetflixRed
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            variantsWithLanguage.forEach { (idx, variant) ->
                val selected = idx == activeVariantIndex
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectVariantIndex(idx) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (selected) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = NetflixRed, modifier = Modifier.size(16.dp))
                        }
                        Text(
                            text = variant.languageLabel ?: variant.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }

    if (audioTracks.isEmpty()) {
        Text(
            text = "Standard audio track active.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            audioTracks.forEach { track ->
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (track.isSelected) ElectricCyanContainer else MidnightSurfaceHigh,
                    border = BorderStroke(1.dp, if (track.isSelected) ElectricCyan else MidnightBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectAudioTrack(track) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (track.isSelected) ElectricCyan else TextPrimary
                            )
                            Text(
                                text = track.detail,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        if (track.isSelected) {
                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = ElectricCyan)
                        }
                    }
                }
            }
        }
    }

    if (audioTracks.size <= 1 && variantsWithLanguage.size <= 1) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = CinemaCardSurface,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.1f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "This video URL only embeds 1 audio track (so a native Hindi audio track cannot be extracted from the file itself). Search for a Hindi-dubbed print or use Live Hindi Subtitles + Voice Assist above.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Button(
                    onClick = onSearchHindiAudioStream,
                    enabled = !isSearchingHindi,
                    colors = ButtonDefaults.buttonColors(containerColor = NetflixRed, contentColor = Color.White),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("find_hindi_audio_btn")
                ) {
                    if (isSearchingHindi) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Searching Hindi Version…")
                    } else {
                        Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Find Hindi Audio Stream")
                    }
                }
            }
        }
    }

    if (hindiSearchAttempted && !isSearchingHindi && hindiAlternativeResults.isEmpty()) {
        Text(
            text = "No Hindi-dubbed online print found for this title. Tap Auto-Fetch Subtitles above or add .SRT under CC for Live Hindi Subtitles.",
            style = MaterialTheme.typography.bodySmall,
            color = OfficialGold
        )
    } else if (hindiAlternativeResults.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Hindi / Alternative Streams", style = MaterialTheme.typography.labelMedium, color = VerifiedGreen)
            hindiAlternativeResults.take(4).forEach { alt ->
                AlternativeStreamSwitchRow(alt = alt, onSelect = { onSwitchToHindiResult(alt) })
            }
        }
    }
}

@Composable
internal fun SubtitlesSheetContent(
    textTracks: List<DetectedTextTrackUi>,
    isSubtitlesDisabled: Boolean,
    hindiSubtitlesEnabled: Boolean,
    dubLanguageStyle: DubLanguageStyle,
    isSearchingOnlineSubtitles: Boolean,
    onDisableSubtitles: () -> Unit,
    onSelectSubtitleTrack: (DetectedTextTrackUi) -> Unit,
    onToggleHindiSubtitles: (Boolean) -> Unit,
    onSelectDubLanguageStyle: (DubLanguageStyle) -> Unit,
    onSearchOnlineSubtitles: () -> Unit,
    onPickSubtitleFile: () -> Unit,
    onAddSubtitleUrl: (String) -> Unit
) {
    var showUrlInput by remember { mutableStateOf(false) }
    var subtitleUrlInput by remember { mutableStateOf("") }

    Text(
        text = "Subtitles / CC (Hinglish & Hindi)",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )

    OutlinedButton(
        onClick = onSearchOnlineSubtitles,
        enabled = !isSearchingOnlineSubtitles,
        border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.65f)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .testTag("search_online_subtitles_btn")
    ) {
        if (isSearchingOnlineSubtitles) {
            CircularProgressIndicator(color = ElectricCyan, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Searching Subtitles Online…", color = ElectricCyan)
        } else {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Auto-Find Hindi / English Subtitles Online", color = ElectricCyan)
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("Auto-Translate Captions", style = MaterialTheme.typography.labelLarge, color = OfficialGold)
            Text(dubLanguageStyle.label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
        Switch(
            checked = hindiSubtitlesEnabled,
            onCheckedChange = onToggleHindiSubtitles,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = OfficialGold)
        )
    }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        DubLanguageStyle.entries.forEach { style ->
            val selected = dubLanguageStyle == style
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) OfficialGoldBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) OfficialGold else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectDubLanguageStyle(style) }
            ) {
                Text(
                    text = style.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (selected) OfficialGold else TextPrimary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)
                )
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onPickSubtitleFile,
            colors = ButtonDefaults.buttonColors(containerColor = NetflixRed, contentColor = Color.White),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("add_local_subtitle_btn")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add .SRT / .VTT")
        }

        OutlinedButton(
            onClick = { showUrlInput = !showUrlInput },
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("toggle_subtitle_url_btn")
        ) {
            Icon(Icons.Rounded.Link, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Paste URL", color = Color.White)
        }
    }

    if (showUrlInput) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = subtitleUrlInput,
                onValueChange = { subtitleUrlInput = it },
                label = { Text("Subtitle .srt / .vtt URL") },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NetflixRed,
                    unfocusedBorderColor = MidnightBorder,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedLabelColor = NetflixRed,
                    unfocusedLabelColor = TextMuted
                ),
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val clean = subtitleUrlInput.trim()
                    if (clean.startsWith("http://") || clean.startsWith("https://")) {
                        onAddSubtitleUrl(clean)
                        subtitleUrlInput = ""
                        showUrlInput = false
                    }
                },
                enabled = subtitleUrlInput.trim().startsWith("http"),
                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                modifier = Modifier.height(48.dp)
            ) {
                Text("Load")
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSubtitlesDisabled) OfficialGoldBg else MidnightSurfaceHigh,
        border = BorderStroke(1.dp, if (isSubtitlesDisabled) OfficialGold else MidnightBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onDisableSubtitles)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Off", color = if (isSubtitlesDisabled) OfficialGold else TextPrimary)
            if (isSubtitlesDisabled) Icon(Icons.Rounded.Check, contentDescription = null, tint = OfficialGold)
        }
    }

    if (textTracks.isEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Rounded.Subtitles, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
            Text(
                text = "No embedded subtitle track yet — tap Add .SRT / .VTT above to load one from your phone.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    } else {
        textTracks.forEach { track ->
            val selected = !isSubtitlesDisabled && track.isSelected
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) ElectricCyanContainer else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) ElectricCyan else MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectSubtitleTrack(track) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(track.label, color = if (selected) ElectricCyan else TextPrimary)
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = null, tint = ElectricCyan)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SpeedSheetContent(
    currentSpeed: Float,
    onSelectSpeed: (Float) -> Unit
) {
    Text(
        text = "Playback Speed",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )
    val speeds = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f)
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        speeds.forEach { speed ->
            val selected = abs(currentSpeed - speed) < 0.01f
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectSpeed(speed) }
            ) {
                Text(
                    text = if (speed == 1.0f) "1.0x (Normal)" else "${speed}x",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
internal fun EpisodesSheetContent(
    launchData: CinemaPlayerLaunchData,
    currentEpisodeIndex: Int,
    onSelectEpisode: (Int) -> Unit
) {
    Text(
        text = "${launchData.title} • Episodes (${launchData.episodes.size})",
        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
        color = TextPrimary
    )
    LazyColumn(
        modifier = Modifier.height(260.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        itemsIndexed(launchData.episodes) { idx, ep ->
            val selected = idx == currentEpisodeIndex
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = if (selected) NetflixRedBg else MidnightSurfaceHigh,
                border = BorderStroke(1.dp, if (selected) NetflixRed else MidnightBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onSelectEpisode(idx) }
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ep ${idx + 1}: ${ep.title}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        ep.durationLabel?.let { dur ->
                            Text(text = dur, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "Playing", tint = NetflixRed)
                    }
                }
            }
        }
    }
}

@Composable
private fun AlternativeStreamSwitchRow(
    alt: OnlineMovieSearchResult,
    onSelect: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = CinemaCardSurface,
        border = BorderStroke(1.dp, VerifiedGreen.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onSelect)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = alt.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = listOfNotNull(alt.qualityLabel, alt.languageTag.takeIf { it.isNotBlank() }, alt.fileSizeLabel).joinToString(" • "),
                    style = MaterialTheme.typography.labelSmall,
                    color = VerifiedGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.PlayArrow, contentDescription = "Play", tint = VerifiedGreen)
        }
    }
}

@Composable
private fun EnhanceSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    accentColor: Color,
    onValueChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.labelMedium, color = TextPrimary)
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
