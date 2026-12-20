package com.example.data.local

import android.app.DownloadManager
import android.content.Context
import android.database.Cursor
import android.net.Uri
import android.os.Environment
import com.example.model.DownloadStatus
import com.example.model.DownloadedMovieRecord
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

sealed interface DownloadEnqueueResult {
    data class Started(val record: DownloadedMovieRecord) : DownloadEnqueueResult
    data class AlreadyDownloaded(val record: DownloadedMovieRecord) : DownloadEnqueueResult
    data class ExternalLinkOnly(val url: String) : DownloadEnqueueResult
    data class Failed(val reason: String) : DownloadEnqueueResult
}

/**
 * Real Android DownloadManager wrapper for offline movie storage.
 * Saves direct video files (.mp4, .mkv, .webm, Archive/R2 streams) inside app-private external
 * Movies/NaxoraDownloads directory (zero runtime storage permissions needed).
 */
class CinemaDownloadManager(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val systemDownloadManager =
        appContext.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var monitorJob: Job? = null

    private val _downloads = MutableStateFlow<List<DownloadedMovieRecord>>(emptyList())
    val downloads: StateFlow<List<DownloadedMovieRecord>> = _downloads.asStateFlow()

    init {
        refreshDownloads()
    }

    fun isDirectDownloadableVideoUrl(url: String): Boolean {
        val clean = url.trim().lowercase()
        if (!clean.startsWith("https://") && !clean.startsWith("http://")) return false
        return clean.endsWith(".mp4") ||
            clean.endsWith(".mkv") ||
            clean.endsWith(".webm") ||
            ".mp4?" in clean ||
            ".mkv?" in clean ||
            "archive.org/download/" in clean ||
            "r2.dev/" in clean ||
            "video-downloads.googleusercontent.com/" in clean
    }

    fun startDownload(
        movieId: String,
        title: String,
        subtitle: String,
        remoteUrl: String,
        posterUrl: String?
    ): DownloadEnqueueResult {
        val cleanUrl = remoteUrl.trim()
        if (!isDirectDownloadableVideoUrl(cleanUrl)) {
            return DownloadEnqueueResult.ExternalLinkOnly(cleanUrl)
        }

        val existing = _downloads.value.firstOrNull { it.movieId == movieId }
        if (existing != null && existing.status == DownloadStatus.SUCCESSFUL && !existing.localUri.isNullOrBlank()) {
            return DownloadEnqueueResult.AlreadyDownloaded(existing)
        }
        if (existing != null && (existing.status == DownloadStatus.RUNNING || existing.status == DownloadStatus.PENDING)) {
            return DownloadEnqueueResult.Started(existing)
        }

        val dm = systemDownloadManager
            ?: return DownloadEnqueueResult.Failed("Android DownloadManager is unavailable on this device.")

        return try {
            val safeName = title.replace(Regex("[^A-Za-z0-9._-]"), "_").take(42).ifBlank { "movie" }
            val ext = when {
                cleanUrl.contains(".mkv", ignoreCase = true) -> "mkv"
                cleanUrl.contains(".webm", ignoreCase = true) -> "webm"
                else -> "mp4"
            }
            val fileName = "${safeName}_${movieId.takeLast(6)}.$ext"
            val request = DownloadManager.Request(Uri.parse(cleanUrl)).apply {
                setTitle(title)
                setDescription("Downloading for offline playback • Naxora Movies")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(true)
                setDestinationInExternalFilesDir(
                    appContext,
                    Environment.DIRECTORY_MOVIES,
                    "NaxoraDownloads/$fileName"
                )
            }

            val downloadId = dm.enqueue(request)
            val record = DownloadedMovieRecord(
                movieId = movieId,
                downloadId = downloadId,
                title = title,
                subtitle = subtitle,
                posterUrl = posterUrl,
                remoteUrl = cleanUrl,
                status = DownloadStatus.PENDING,
                progressPercent = 0,
                createdAtMs = System.currentTimeMillis()
            )
            saveRecord(record)
            refreshDownloads()
            ensureMonitoring()
            DownloadEnqueueResult.Started(record)
        } catch (e: Exception) {
            DownloadEnqueueResult.Failed(e.localizedMessage ?: "Failed to queue download.")
        }
    }

    fun removeDownload(movieId: String) {
        val current = loadStoredRecords().toMutableList()
        val target = current.firstOrNull { it.movieId == movieId }
        if (target != null) {
            try {
                systemDownloadManager?.remove(target.downloadId)
            } catch (_: Exception) {
            }
            target.localUri?.let { uriStr ->
                runCatching {
                    val uri = Uri.parse(uriStr)
                    if (uri.scheme == "file" && uri.path != null) {
                        File(uri.path!!).delete()
                    }
                }
            }
            current.removeAll { it.movieId == movieId }
            persistRecords(current)
            refreshDownloads()
        }
    }

    fun getCompletedLocalUri(movieId: String): String? {
        val rec = _downloads.value.firstOrNull { it.movieId == movieId } ?: return null
        if (rec.status != DownloadStatus.SUCCESSFUL || rec.localUri.isNullOrBlank()) return null
        val uri = Uri.parse(rec.localUri)
        if (uri.scheme == "file" && uri.path != null && !File(uri.path!!).exists()) {
            return null
        }
        return rec.localUri
    }

    fun refreshDownloads() {
        val stored = loadStoredRecords()
        if (stored.isEmpty()) {
            _downloads.value = scanUnrecordedLocalFiles(emptyList()).sortedByDescending { it.createdAtMs }
            return
        }
        val dm = systemDownloadManager
        var changed = false
        val updated = stored.map { rec ->
            if (dm == null) return@map rec
            val query = DownloadManager.Query().setFilterById(rec.downloadId)
            var cursor: Cursor? = null
            try {
                cursor = dm.query(query)
                if (cursor != null && cursor.moveToFirst()) {
                    val statusVal = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
                    val downloaded = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR))
                    val total = cursor.getLong(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TOTAL_SIZE_BYTES))
                    val localUri = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_LOCAL_URI))

                    val mappedStatus = when (statusVal) {
                        DownloadManager.STATUS_RUNNING -> DownloadStatus.RUNNING
                        DownloadManager.STATUS_PAUSED -> DownloadStatus.PAUSED
                        DownloadManager.STATUS_SUCCESSFUL -> DownloadStatus.SUCCESSFUL
                        DownloadManager.STATUS_FAILED -> DownloadStatus.FAILED
                        else -> DownloadStatus.PENDING
                    }
                    val pct = if (total > 0L) ((downloaded * 100L) / total).toInt().coerceIn(0, 100) else if (mappedStatus == DownloadStatus.SUCCESSFUL) 100 else 0
                    val nextRec = rec.copy(
                        status = mappedStatus,
                        progressPercent = pct,
                        bytesDownloaded = downloaded.coerceAtLeast(0L),
                        totalBytes = total.coerceAtLeast(0L),
                        localUri = localUri ?: rec.localUri
                    )
                    if (nextRec != rec) changed = true
                    nextRec
                } else {
                    rec
                }
            } catch (_: Exception) {
                rec
            } finally {
                cursor?.close()
            }
        }
        val combined = (updated + scanUnrecordedLocalFiles(updated)).sortedByDescending { it.createdAtMs }
        if (changed) persistRecords(updated)
        _downloads.value = combined
        if (updated.any { it.status == DownloadStatus.PENDING || it.status == DownloadStatus.RUNNING || it.status == DownloadStatus.PAUSED }) {
            ensureMonitoring()
        }
    }

    private fun scanUnrecordedLocalFiles(existing: List<DownloadedMovieRecord>): List<DownloadedMovieRecord> {
        val dir = appContext.getExternalFilesDir(Environment.DIRECTORY_MOVIES)
            ?.let { File(it, "NaxoraDownloads") }
            ?: return emptyList()
        if (!dir.exists() || !dir.isDirectory) return emptyList()
        val trackedPaths = existing.mapNotNull { uriStr ->
            uriStr.localUri?.let { runCatching { Uri.parse(it).path }.getOrNull() }
        }.toSet()

        return dir.listFiles().orEmpty()
            .filter { file ->
                file.isFile &&
                    file.length() > 1024L &&
                    file.extension.lowercase() in setOf("mp4", "mkv", "webm") &&
                    file.absolutePath !in trackedPaths
            }
            .map { file ->
                val cleanTitle = file.nameWithoutExtension.replace('_', ' ').trim()
                DownloadedMovieRecord(
                    movieId = "local_${file.name.hashCode()}",
                    downloadId = -1L,
                    title = cleanTitle.ifBlank { "Offline Movie" },
                    subtitle = "Saved on Device",
                    posterUrl = null,
                    remoteUrl = "",
                    localUri = Uri.fromFile(file).toString(),
                    status = DownloadStatus.SUCCESSFUL,
                    progressPercent = 100,
                    bytesDownloaded = file.length(),
                    totalBytes = file.length(),
                    createdAtMs = file.lastModified()
                )
            }
    }

    private fun ensureMonitoring() {
        if (monitorJob?.isActive == true) return
        monitorJob = scope.launch {
            while (true) {
                delay(1_200L)
                refreshDownloads()
                val hasActive = _downloads.value.any {
                    it.status == DownloadStatus.PENDING ||
                        it.status == DownloadStatus.RUNNING ||
                        it.status == DownloadStatus.PAUSED
                }
                if (!hasActive) break
            }
        }
    }

    private fun saveRecord(record: DownloadedMovieRecord) {
        val list = loadStoredRecords().filterNot { it.movieId == record.movieId } + record
        persistRecords(list)
    }

    private fun loadStoredRecords(): List<DownloadedMovieRecord> {
        val raw = prefs.getString(KEY_DOWNLOADS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val movieId = obj.optString("movieId")
                    val downloadId = obj.optLong("downloadId", -1L)
                    val title = obj.optString("title")
                    if (movieId.isBlank() || downloadId < 0L || title.isBlank()) continue
                    val statusName = obj.optString("status", DownloadStatus.PENDING.name)
                    val status = DownloadStatus.entries.firstOrNull { it.name == statusName } ?: DownloadStatus.PENDING
                    add(
                        DownloadedMovieRecord(
                            movieId = movieId,
                            downloadId = downloadId,
                            title = title,
                            subtitle = obj.optString("subtitle"),
                            posterUrl = obj.optString("posterUrl").takeIf { it.isNotBlank() },
                            remoteUrl = obj.optString("remoteUrl"),
                            localUri = obj.optString("localUri").takeIf { it.isNotBlank() },
                            status = status,
                            progressPercent = obj.optInt("progress", 0),
                            bytesDownloaded = obj.optLong("bytesDown", 0L),
                            totalBytes = obj.optLong("totalBytes", 0L),
                            createdAtMs = obj.optLong("ts", 0L)
                        )
                    )
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun persistRecords(records: List<DownloadedMovieRecord>) {
        val arr = JSONArray()
        records.forEach { rec ->
            arr.put(
                JSONObject().apply {
                    put("movieId", rec.movieId)
                    put("downloadId", rec.downloadId)
                    put("title", rec.title)
                    put("subtitle", rec.subtitle)
                    put("posterUrl", rec.posterUrl.orEmpty())
                    put("remoteUrl", rec.remoteUrl)
                    put("localUri", rec.localUri.orEmpty())
                    put("status", rec.status.name)
                    put("progress", rec.progressPercent)
                    put("bytesDown", rec.bytesDownloaded)
                    put("totalBytes", rec.totalBytes)
                    put("ts", rec.createdAtMs)
                }
            )
        }
        prefs.edit().putString(KEY_DOWNLOADS, arr.toString()).apply()
    }

    companion object {
        private const val PREFS_NAME = "naxora_movies_downloads_prefs"
        private const val KEY_DOWNLOADS = "downloads_json"
    }
}
