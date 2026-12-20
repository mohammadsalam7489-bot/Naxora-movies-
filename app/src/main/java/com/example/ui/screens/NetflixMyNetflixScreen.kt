package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.BuildConfig
import com.example.data.network.AppReleaseUpdateInfo
import com.example.data.network.AppUpdateCheckState
import com.example.model.DownloadStatus
import com.example.model.DownloadedMovieRecord
import com.example.model.NetflixProfile
import com.example.model.PremiumMovieEntry
import com.example.model.TitleRating
import com.example.ui.components.NetflixAddProfileDialog
import com.example.ui.components.NetflixProfileAvatarBadge
import com.example.ui.components.NetflixShelfSection
import com.example.ui.theme.CinemaCardSurface
import com.example.ui.theme.MidnightSurfaceHigh
import com.example.ui.theme.NetflixRed
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VerifiedGreen
import com.example.util.DataSaverMode

@Composable
fun NetflixMyNetflixScreen(
    profiles: List<NetflixProfile>,
    activeProfile: NetflixProfile,
    allCatalogMovies: List<PremiumMovieEntry>,
    customLinks: List<PremiumMovieEntry>,
    resolvedPosterUrls: Map<String, String>,
    myListIds: Set<String>,
    ratings: Map<String, TitleRating>,
    reminderIds: Set<String>,
    downloads: List<DownloadedMovieRecord>,
    highQualityDownloads: Boolean,
    dataSaverMode: DataSaverMode,
    effectiveGitHubRepo: String,
    appUpdateState: AppUpdateCheckState,
    onSaveGitHubRepo: (String) -> Unit,
    onCheckForAppUpdate: () -> Unit,
    onInstallAppUpdate: (AppReleaseUpdateInfo) -> Unit,
    onSelectProfile: (NetflixProfile) -> Unit,
    onCreateProfile: (name: String, colorHex: Long, isKidsMode: Boolean) -> Unit,
    onDeleteProfile: (NetflixProfile) -> Unit,
    onToggleHighQualityDownloads: (Boolean) -> Unit,
    onSelectDataSaverMode: (DataSaverMode) -> Unit,
    onPlayOfflineDownload: (DownloadedMovieRecord) -> Unit,
    onRemoveDownload: (String) -> Unit,
    onPickDeviceVideoFile: () -> Unit,
    onOpenMovieDetails: (PremiumMovieEntry) -> Unit,
    onOpenAddLinkDialog: () -> Unit,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBackToHome)

    var showCreateProfileDialog by remember { mutableStateOf(false) }

    val myListMovies = remember(allCatalogMovies, myListIds) {
        allCatalogMovies.filter { it.id in myListIds }
    }
    val likedMovies = remember(allCatalogMovies, ratings) {
        allCatalogMovies.filter {
            val r = ratings[it.id]
            r == TitleRating.THUMBS_UP || r == TitleRating.DOUBLE_THUMBS_UP
        }
    }
    val reminderMovies = remember(allCatalogMovies, reminderIds) {
        allCatalogMovies.filter { it.id in reminderIds }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 920.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // 1. Header & Profile Switcher Row
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "My Netflix",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                            color = TextPrimary
                        )
                        OutlinedButton(
                            onClick = onOpenAddLinkDialog,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.AddLink, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Link", color = Color.White)
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        items(profiles, key = { it.id }) { profile ->
                            val selected = profile.id == activeProfile.id
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectProfile(profile) }
                                    .padding(4.dp)
                                    .testTag("profile_switch_${profile.id}")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color.Transparent,
                                    border = if (selected) BorderStroke(2.dp, Color.White) else null,
                                    modifier = Modifier.padding(2.dp)
                                ) {
                                    NetflixProfileAvatarBadge(
                                        profile = profile,
                                        size = if (selected) 56.dp else 48.dp
                                    )
                                }
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Normal
                                    ),
                                    color = if (selected) Color.White else TextMuted
                                )
                                if (selected && profile.id != "main") {
                                    Text(
                                        text = "Remove",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NetflixRed,
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clickable { onDeleteProfile(profile) }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }

                        item {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showCreateProfileDialog = true }
                                    .padding(4.dp)
                                    .testTag("add_profile_btn")
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MidnightSurfaceHigh,
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Add, contentDescription = "Add Profile", tint = Color.White)
                                    }
                                }
                                Text("Add", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            // 2. Real Downloads Hub (Android DownloadManager)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White)
                            Text(
                                text = "Downloads (${downloads.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (highQualityDownloads) "HD" else "SD",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Switch(
                                checked = highQualityDownloads,
                                onCheckedChange = onToggleHighQualityDownloads,
                                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NetflixRed)
                            )
                        }
                    }

                    val is4kMode = dataSaverMode == DataSaverMode.UNLIMITED_4K
                    val cardAccent = if (is4kMode) com.example.ui.theme.ElectricCyan else VerifiedGreen
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CinemaCardSurface,
                        border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.36f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.DataSaverOn,
                                    contentDescription = null,
                                    tint = cardAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Net Quality: Saver ↔ Unlimited 5G 4K UHD",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = "Choose 360p Ultra Saver (~200 MB/hr) for slow net, or 4K UHD (5G Unlimited) to unlock uncapped 2160p streams, highest bitrate & 4K HDR+ clarity.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(DataSaverMode.entries) { mode ->
                                    val active = dataSaverMode == mode
                                    val chipTint = if (mode == DataSaverMode.UNLIMITED_4K) com.example.ui.theme.ElectricCyan else VerifiedGreen
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = if (active) chipTint.copy(alpha = 0.20f) else MidnightSurfaceHigh,
                                        border = BorderStroke(
                                            1.dp,
                                            if (active) chipTint else Color.White.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { onSelectDataSaverMode(mode) }
                                            .testTag("my_netflix_saver_${mode.id}")
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 12.dp)
                                        ) {
                                            Text(
                                                text = mode.label,
                                                style = MaterialTheme.typography.labelMedium.copy(
                                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                                                ),
                                                color = if (active) chipTint else TextPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onPickDeviceVideoFile,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pick_device_video_btn")
                    ) {
                        Icon(Icons.Rounded.FolderOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Play Device Video with AI HD Enhancer", fontWeight = FontWeight.Bold)
                    }

                    if (downloads.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CinemaCardSurface,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Movies & shows you download appear here",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Tap any movie to stream directly in Enhanced HD, or pick a downloaded file above to upscale & watch.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    } else {
                        downloads.forEach { rec ->
                            DownloadedMovieCard(
                                record = rec,
                                onPlayOffline = { onPlayOfflineDownload(rec) },
                                onDelete = { onRemoveDownload(rec.movieId) }
                            )
                        }
                    }
                }
            }

            // 2b. GitHub Push Auto-Updater Card
            item {
                var repoDraft by remember(effectiveGitHubRepo) { mutableStateOf(effectiveGitHubRepo) }
                var editingRepo by remember(effectiveGitHubRepo) { mutableStateOf(effectiveGitHubRepo.isBlank()) }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CinemaCardSurface,
                    border = BorderStroke(
                        1.dp,
                        if (appUpdateState is AppUpdateCheckState.UpdateAvailable) {
                            VerifiedGreen.copy(alpha = 0.7f)
                        } else {
                            Color.White.copy(alpha = 0.14f)
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp)
                        .testTag("app_update_card")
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
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = if (appUpdateState is AppUpdateCheckState.UpdateAvailable) VerifiedGreen else Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Column {
                                    Text(
                                        text = "App Updates (GitHub Push)",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextPrimary
                                    )
                                    val buildSuffix = if (BuildConfig.CI_BUILD_NUMBER > 0) {
                                        " • Build #${BuildConfig.CI_BUILD_NUMBER}"
                                    } else {
                                        ""
                                    }
                                    Text(
                                        text = "Installed: v${BuildConfig.VERSION_NAME}$buildSuffix",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            if (!editingRepo) {
                                OutlinedButton(
                                    onClick = { editingRepo = true },
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text(
                                        text = if (effectiveGitHubRepo.isBlank()) "Link Repo" else "Edit Repo",
                                        color = Color.White,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }

                        if (effectiveGitHubRepo.isNotBlank() && !editingRepo) {
                            Text(
                                text = "Connected Repo: $effectiveGitHubRepo",
                                style = MaterialTheme.typography.labelSmall,
                                color = com.example.ui.theme.ElectricCyan
                            )
                        }

                        if (editingRepo) {
                            OutlinedTextField(
                                value = repoDraft,
                                onValueChange = { repoDraft = it },
                                singleLine = true,
                                label = { Text("GitHub Repo (owner/repo or URL)") },
                                placeholder = { Text("e.g. mdsalam769692/naxora-movies") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedBorderColor = VerifiedGreen,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.25f),
                                    focusedLabelColor = VerifiedGreen,
                                    unfocusedLabelColor = TextSecondary
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("github_repo_input")
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        onSaveGitHubRepo(repoDraft)
                                        editingRepo = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.White,
                                        contentColor = Color.Black
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("save_github_repo_btn")
                                ) {
                                    Text("Save & Check Updates", fontWeight = FontWeight.Bold)
                                }
                                if (effectiveGitHubRepo.isNotBlank()) {
                                    OutlinedButton(
                                        onClick = {
                                            repoDraft = effectiveGitHubRepo
                                            editingRepo = false
                                        },
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Cancel", color = TextSecondary)
                                    }
                                }
                            }
                        } else {
                            when (val st = appUpdateState) {
                                is AppUpdateCheckState.Checking -> {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            color = VerifiedGreen,
                                            strokeWidth = 2.dp,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Checking GitHub Releases for new APK...",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = TextSecondary
                                        )
                                    }
                                }
                                is AppUpdateCheckState.UpdateAvailable -> {
                                    Text(
                                        text = "New Version Ready: ${st.release.displayVersion}" +
                                            (st.release.apkSizeLabel?.let { " ($it)" } ?: ""),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = VerifiedGreen
                                    )
                                    Button(
                                        onClick = { onInstallAppUpdate(st.release) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = VerifiedGreen,
                                            contentColor = Color.Black
                                        ),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("my_netflix_install_update_btn")
                                    ) {
                                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Download & Install ${st.release.displayVersion}", fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                is AppUpdateCheckState.UpToDate -> {
                                    Text(
                                        text = "App is up to date (${st.currentVersion})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = VerifiedGreen
                                    )
                                }
                                is AppUpdateCheckState.NeedsRepoConfig -> {
                                    Text(
                                        text = "Apne GitHub repo link ko upar save karein — uske baad har git push release automatic app me notify hogi.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                is AppUpdateCheckState.Error -> {
                                    Text(
                                        text = st.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = com.example.ui.theme.OfficialGold
                                    )
                                }
                                AppUpdateCheckState.Idle -> {
                                    Text(
                                        text = "Tap Check Updates to see if a newer APK build was pushed on GitHub.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }

                            OutlinedButton(
                                onClick = onCheckForAppUpdate,
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("check_app_update_btn")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Check for GitHub Updates", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 3. Notifications / Upcoming Reminders
            if (reminderMovies.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = NetflixRed)
                            Text(
                                text = "Notifications (${reminderMovies.size})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                        reminderMovies.forEach { upcoming ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = CinemaCardSurface,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onOpenMovieDetails(upcoming) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Reminder: ${upcoming.title}",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = TextPrimary
                                        )
                                        Text(
                                            text = "Arriving ${upcoming.upcomingReleaseDate}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary
                                        )
                                    }
                                    Icon(Icons.Rounded.NotificationsActive, contentDescription = null, tint = NetflixRed)
                                }
                            }
                        }
                    }
                }
            }

            // 4. Movies You've Liked
            if (likedMovies.isNotEmpty()) {
                item {
                    NetflixShelfSection(
                        title = "Titles You've Liked",
                        movies = likedMovies,
                        resolvedPosterUrls = resolvedPosterUrls,
                        onMovieClick = onOpenMovieDetails
                    )
                }
            }

            // 5. My List
            if (myListMovies.isNotEmpty()) {
                item {
                    NetflixShelfSection(
                        title = "My List",
                        movies = myListMovies,
                        resolvedPosterUrls = resolvedPosterUrls,
                        onMovieClick = onOpenMovieDetails
                    )
                }
            }

            // 6. My Saved Custom Links
            if (customLinks.isNotEmpty()) {
                item {
                    NetflixShelfSection(
                        title = "My Saved Stream Links",
                        movies = customLinks,
                        resolvedPosterUrls = resolvedPosterUrls,
                        onMovieClick = onOpenMovieDetails
                    )
                }
            }
        }
    }

    if (showCreateProfileDialog) {
        NetflixAddProfileDialog(
            onDismiss = { showCreateProfileDialog = false },
            onCreate = { name, colorHex, kids ->
                onCreateProfile(name, colorHex, kids)
                showCreateProfileDialog = false
            }
        )
    }
}

@Composable
private fun DownloadedMovieCard(
    record: DownloadedMovieRecord,
    onPlayOffline: () -> Unit,
    onDelete: () -> Unit
) {
    val downloadedMb = record.bytesDownloaded / (1024f * 1024f)
    val totalMb = record.totalBytes / (1024f * 1024f)
    val sizeInfo = if (record.totalBytes > 0L) {
        String.format("%.1f / %.1f MB", downloadedMb, totalMb)
    } else if (record.bytesDownloaded > 0L) {
        String.format("%.1f MB", downloadedMb)
    } else {
        record.status.name
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CinemaCardSurface,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("download_record_${record.movieId}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (record.status == DownloadStatus.SUCCESSFUL) {
                        Icons.Rounded.DownloadDone
                    } else {
                        Icons.Rounded.Download
                    },
                    contentDescription = null,
                    tint = if (record.status == DownloadStatus.SUCCESSFUL) VerifiedGreen else NetflixRed
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = record.title,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${record.status.name} • $sizeInfo",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (record.status == DownloadStatus.SUCCESSFUL) VerifiedGreen else TextSecondary
                    )
                }

                if (record.status == DownloadStatus.SUCCESSFUL) {
                    Button(
                        onClick = onPlayOffline,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Play", fontWeight = FontWeight.Bold)
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete download", tint = TextMuted)
                }
            }

            if (record.status == DownloadStatus.RUNNING || record.status == DownloadStatus.PENDING) {
                LinearProgressIndicator(
                    progress = { (record.progressPercent / 100f).coerceIn(0f, 1f) },
                    color = NetflixRed,
                    trackColor = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(CircleShape)
                )
            }
        }
    }
}
