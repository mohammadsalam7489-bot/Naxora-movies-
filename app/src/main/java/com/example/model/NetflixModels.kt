package com.example.model

enum class NetflixTab(
    val route: String,
    val label: String
) {
    HOME("home", "Home"),
    NEW_AND_HOT("new_and_hot", "New & Hot"),
    SEARCH("search", "Search"),
    MY_NETFLIX("my_netflix", "My Netflix")
}

enum class TitleRating(val id: String, val label: String) {
    NONE("none", "Rate"),
    THUMBS_DOWN("down", "Not for me"),
    THUMBS_UP("up", "I like this"),
    DOUBLE_THUMBS_UP("love", "Love this!")
}

data class NetflixProfile(
    val id: String,
    val name: String,
    val avatarColorHex: Long,
    val isKidsMode: Boolean = false
)

enum class DownloadStatus {
    PENDING,
    RUNNING,
    PAUSED,
    SUCCESSFUL,
    FAILED
}

data class DownloadedMovieRecord(
    val movieId: String,
    val downloadId: Long,
    val title: String,
    val subtitle: String,
    val posterUrl: String?,
    val remoteUrl: String,
    val localUri: String? = null,
    val status: DownloadStatus = DownloadStatus.PENDING,
    val progressPercent: Int = 0,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val createdAtMs: Long = 0L
)
