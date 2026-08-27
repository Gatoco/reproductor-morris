package com.morris.player.ui.library

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.morris.player.domain.Track

@Composable
fun LibraryScreen(
    onTrackClick: (List<Track>, Int) -> Unit,
    viewModel: LibraryViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
        Manifest.permission.READ_MEDIA_AUDIO
    else
        Manifest.permission.READ_EXTERNAL_STORAGE

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.onPermissionResult(granted)
    }

    LaunchedEffect(Unit) {
        launcher.launch(permission)
    }

    if (!state.permissionGranted) {
        PermissionEmptyState(onRetry = { launcher.launch(permission) })
        return
    }

    val tabs = remember { listOf("Canciones", "Álbumes", "Artistas") }
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) })
            }
        }

        when (selectedTab) {
            0 -> TrackList(state.tracks, onTrackClick)
            1 -> GroupedList(state.tracks.groupBy { it.album }, "álbum")
            2 -> GroupedList(state.tracks.groupBy { it.artist }, "artista")
        }
    }
}

@Composable
private fun TrackList(tracks: List<Track>, onTrackClick: (List<Track>, Int) -> Unit) {
    if (tracks.isEmpty()) {
        EmptyState("No se encontraron canciones")
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(tracks) { track ->
            TrackRow(track = track, onClick = { onTrackClick(tracks, tracks.indexOf(track)) })
        }
    }
}

@Composable
private fun GroupedList(
    groups: Map<String, List<Track>>,
    label: String
) {
    if (groups.isEmpty()) {
        EmptyState("No se encontraron ${label}s")
        return
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(groups.entries.toList()) { (group, tracksInGroup) ->
            Column(Modifier.padding(16.dp)) {
                Text(group.ifBlank { "Desconocido" }, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${tracksInGroup.size} canciones", style = MaterialTheme.typography.bodySmall)
            }
        }
        // ponytail: taps en grupos no expande aún; YAGNI para primera versión. Add drill-down cuando se pida.
    }
}

@Composable
private fun TrackRow(track: Track, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(track.title, style = MaterialTheme.typography.bodyLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text("${track.artist} · ${track.album}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PermissionEmptyState(onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Se necesita permiso para acceder a tu música", style = MaterialTheme.typography.bodyLarge)
            Surface(
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.clickable(onClick = onRetry)
            ) {
                Text("Conceder permiso", Modifier.padding(12.dp), color = MaterialTheme.colorScheme.onPrimary)
            }
        }
    }
}

@Composable
private fun EmptyState(message: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}