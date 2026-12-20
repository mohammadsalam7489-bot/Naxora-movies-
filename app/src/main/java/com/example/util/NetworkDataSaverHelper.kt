package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.model.StreamQualityVariant

enum class DataSaverMode(val id: String, val label: String, val shortTag: String) {
    AUTO("auto", "Auto (Smart Net)", "Auto Net"),
    ALWAYS_SAVER("saver", "360p Ultra Saver", "Saver"),
    ALWAYS_HD("hd", "1080p HD (Wi-Fi)", "HD"),
    UNLIMITED_4K("4k", "4K UHD (5G Unlimited)", "4K UHD")
}

data class NetworkStatusInfo(
    val isConnected: Boolean,
    val isMeteredCellular: Boolean,
    val estimatedDownstreamKbps: Int,
    val isSlowNetwork: Boolean,
    val label: String,
    val isUltraFast5gOrWifi: Boolean = false
)

object NetworkDataSaverHelper {

    private const val SLOW_NETWORK_THRESHOLD_KBPS = 3200
    private const val FAST_5G_THRESHOLD_KBPS = 22_000

    fun readNetworkStatus(context: Context): NetworkStatusInfo {
        return runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return@runCatching defaultUnknown()
            val network = cm.activeNetwork ?: return@runCatching NetworkStatusInfo(
                isConnected = false,
                isMeteredCellular = false,
                estimatedDownstreamKbps = 0,
                isSlowNetwork = true,
                label = "Offline",
                isUltraFast5gOrWifi = false
            )
            val caps = cm.getNetworkCapabilities(network) ?: return@runCatching defaultUnknown()
            val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            val isUnmetered = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
            val isWifi = caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)
            val isCellular = caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
            val downKbps = caps.linkDownstreamBandwidthKbps.coerceAtLeast(0)
            val isSlow = !hasInternet || (downKbps in 1 until SLOW_NETWORK_THRESHOLD_KBPS)
            val isFast5gOrWifi = hasInternet && !isSlow && (isUnmetered || downKbps >= FAST_5G_THRESHOLD_KBPS)
            val label = when {
                !hasInternet -> "No Internet"
                isWifi && !isSlow -> "Wi-Fi Fast"
                isWifi && isSlow -> "Slow Wi-Fi"
                isCellular && downKbps >= FAST_5G_THRESHOLD_KBPS -> "5G Fast Net"
                isCellular && isSlow -> "Slow Mobile Data"
                isCellular -> "Mobile Data"
                else -> if (isUnmetered) "Fast Net" else "Metered Net"
            }
            NetworkStatusInfo(
                isConnected = hasInternet,
                isMeteredCellular = !isUnmetered,
                estimatedDownstreamKbps = downKbps,
                isSlowNetwork = isSlow,
                label = label,
                isUltraFast5gOrWifi = isFast5gOrWifi
            )
        }.getOrElse { defaultUnknown() }
    }

    private fun defaultUnknown() = NetworkStatusInfo(
        isConnected = true,
        isMeteredCellular = true,
        estimatedDownstreamKbps = 2500,
        isSlowNetwork = false,
        label = "Mobile Net",
        isUltraFast5gOrWifi = false
    )

    fun shouldUseLowDataCap(mode: DataSaverMode, net: NetworkStatusInfo): Boolean = when (mode) {
        DataSaverMode.ALWAYS_SAVER -> true
        DataSaverMode.ALWAYS_HD, DataSaverMode.UNLIMITED_4K -> false
        DataSaverMode.AUTO -> net.isSlowNetwork || (net.isMeteredCellular && !net.isUltraFast5gOrWifi)
    }

    /**
     * Picks the best playable stream variant:
     * - When preferDataSaver is true: prioritizes 360p/480p low-data prints.
     * - When preferUhd4k is true: unlocks 4K/2160p -> 1080p -> largest bitrate print.
     * Always honors Hindi audio variants when available.
     */
    fun selectOptimalVariantIndex(
        variants: List<StreamQualityVariant>,
        preferDataSaver: Boolean,
        preferHindi: Boolean = true,
        preferUhd4k: Boolean = false
    ): Int {
        if (variants.size <= 1) return 0
        val indexed = variants.mapIndexed { index, v -> index to v }

        if (!preferDataSaver) {
            if (preferUhd4k) {
                val best4k = indexed.sortedWith(
                    compareByDescending<Pair<Int, StreamQualityVariant>> { (_, v) ->
                        val txt = "${v.label} ${v.languageLabel.orEmpty()}".lowercase()
                        if (preferHindi && ("hindi" in txt || "hin" in txt)) 1 else 0
                    }.thenByDescending { (_, v) ->
                        resolutionScore(v)
                    }.thenByDescending { (_, v) ->
                        parseSizeMb(v.sizeLabel)
                    }
                )
                return best4k.firstOrNull()?.first ?: 0
            }

            if (preferHindi) {
                val hiIdx = variants.indexOfFirst { v ->
                    val txt = "${v.label} ${v.languageLabel.orEmpty()}".lowercase()
                    "hindi" in txt || "hin" in txt
                }
                if (hiIdx >= 0) return hiIdx
            }
            return 0
        }

        val scored = indexed.sortedWith(
            compareByDescending<Pair<Int, StreamQualityVariant>> { (_, v) ->
                val txt = "${v.label} ${v.languageLabel.orEmpty()}".lowercase()
                if (preferHindi && ("hindi" in txt || "hin" in txt)) 1 else 0
            }.thenBy { (_, v) ->
                val h = v.heightPx
                val lbl = v.label.lowercase()
                when {
                    h in 240..480 -> 0
                    "360" in lbl || "480" in lbl || "512kb" in lbl || "saver" in lbl || "low" in lbl -> 1
                    h in 481..720 || "720" in lbl -> 2
                    h > 720 || "1080" in lbl || "2160" in lbl || "4k" in lbl -> 4
                    else -> 3
                }
            }.thenBy { (_, v) ->
                parseSizeMb(v.sizeLabel)
            }
        )
        return scored.firstOrNull()?.first ?: 0
    }

    private fun resolutionScore(v: StreamQualityVariant): Int {
        val lbl = v.label.lowercase()
        val h = v.heightPx
        return when {
            h >= 2000 || "2160" in lbl || "4k" in lbl || "uhd" in lbl -> 4000
            h >= 1400 || "1440" in lbl || "2k" in lbl -> 2500
            h >= 1000 || "1080" in lbl || "full hd" in lbl -> 1500
            h >= 700 || "720" in lbl -> 900
            h >= 460 || "480" in lbl -> 450
            h > 0 -> h
            else -> 600
        }
    }

    fun estimateHourlyDataLabel(bitrateBps: Int, is4kMode: Boolean = false): String {
        if (is4kMode || bitrateBps == Int.MAX_VALUE) {
            return if (is4kMode) "4K UHD Uncapped (~3.5–7 GB/hr)" else "Uncapped HD (~1.8–4 GB/hr)"
        }
        if (bitrateBps <= 0) return "Uncapped (~1.8 GB/hr)"
        val mbPerHour = ((bitrateBps.toLong() * 3600L / 8L) / (1024L * 1024L)).coerceAtLeast(45L)
        return if (mbPerHour >= 1024L) {
            String.format(java.util.Locale.US, "~%.1f GB/hr", mbPerHour / 1024.0)
        } else {
            "~$mbPerHour MB/hr"
        }
    }

    private fun parseSizeMb(sizeLabel: String?): Double {
        if (sizeLabel.isNullOrBlank()) return 9999.0
        val lower = sizeLabel.lowercase().trim()
        val num = Regex("([0-9]+(?:\\.[0-9]+)?)").find(lower)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
            ?: return 9999.0
        return if ("gb" in lower) num * 1024.0 else num
    }
}
