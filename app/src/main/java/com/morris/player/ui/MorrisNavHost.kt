package com.morris.player.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.QueueMusic
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.morris.player.domain.Track
import com.morris.player.ui.library.LibraryScreen
import com.morris.player.ui.player.PlayerScreen
import com.morris.player.ui.playlists.PlaylistDetailScreen
import com.morris.player.ui.playlists.PlaylistsScreen
import com.morris.player.ui.search.SearchScreen
import com.morris.player.ui.settings.SettingsScreen

object Routes {
    const val LIBRARY = "library"
    const val PLAYER = "player"
    const val PLAYLISTS = "playlists"
    const val PLAYLIST_DETAIL = "playlist/{playlistId}"
    const val SEARCH = "search"
    const val SETTINGS = "settings"

    fun playlistDetail(id: Long) = "playlist/$id"
}

@Composable
fun MorrisNavHost() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val current = backStack?.destination?.route

    Scaffold(
        bottomBar = {
            // ponytail: oculto bottom bar en player/playlist-detail para foco
            if (current in listOf(Routes.LIBRARY, Routes.SEARCH, Routes.PLAYLISTS, Routes.SETTINGS)) {
                NavigationBar {
                    NavigationBarItem(
                        selected = current == Routes.LIBRARY,
                        onClick = { navController.navigate(Routes.LIBRARY) { popUpTo(Routes.LIBRARY) { inclusive = false }; launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.LibraryMusic, contentDescription = "Biblioteca") },
                        label = { Text("Biblioteca") }
                    )
                    NavigationBarItem(
                        selected = current == Routes.SEARCH,
                        onClick = { navController.navigate(Routes.SEARCH) { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.Search, contentDescription = "Buscar") },
                        label = { Text("Buscar") }
                    )
                    NavigationBarItem(
                        selected = current == Routes.PLAYLISTS,
                        onClick = { navController.navigate(Routes.PLAYLISTS) { launchSingleTop = true } },
                        icon = { Icon(Icons.AutoMirrored.Filled.QueueMusic, contentDescription = "Playlists") },
                        label = { Text("Playlists") }
                    )
                    NavigationBarItem(
                        selected = current == Routes.SETTINGS,
                        onClick = { navController.navigate(Routes.SETTINGS) { launchSingleTop = true } },
                        icon = { Icon(Icons.Filled.Settings, contentDescription = "Ajustes") },
                        label = { Text("Ajustes") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Routes.LIBRARY,
            modifier = Modifier.fillMaxSize().padding(padding)
        ) {
            composable(Routes.LIBRARY) {
                LibraryScreen(
                    onTrackClick = { tracks, index ->
                        // ponytail: pasar tracks por savedStateHandle sería ideal; por tamaño de cola uso un holder en memoria
                        PlaybackQueueHolder.set(tracks)
                        navController.navigate("${Routes.PLAYER}/${index}")
                    }
                )
            }
            composable(
                route = "${Routes.PLAYER}/{index}",
                arguments = listOf(navArgument("index") { type = NavType.IntType })
            ) { backStackEntry ->
                val index = backStackEntry.arguments?.getInt("index") ?: 0
                val tracks = PlaybackQueueHolder.get()
                PlayerScreen(initialTracks = tracks, initialIndex = index)
            }
            composable(Routes.SEARCH) {
                SearchScreen(
                    onTrackClick = { tracks, index ->
                        PlaybackQueueHolder.set(tracks)
                        navController.navigate("${Routes.PLAYER}/${index}")
                    }
                )
            }
            composable(Routes.PLAYLISTS) {
                PlaylistsScreen(
                    onPlaylistClick = { id -> navController.navigate(Routes.playlistDetail(id)) }
                )
            }
            composable(
                route = Routes.PLAYLIST_DETAIL,
                arguments = listOf(navArgument("playlistId") { type = NavType.LongType })
            ) {
                PlaylistDetailScreen()
            }
            composable(Routes.SETTINGS) {
                SettingsScreen()
            }
        }
    }
}

// ponytail: holder en memoria para pasar la cola al PlayerScreen sin serializar
// toda la lista por arguments (Track tiene data path, no es serializable trivialmente).
// Ceiling: se pierde al rotar proceso. Upgrade path: shared ViewModel scoping o repositorio de cola.
object PlaybackQueueHolder {
    @Volatile private var queue: List<Track> = emptyList()
    fun set(tracks: List<Track>) { queue = tracks }
    fun get(): List<Track> = queue
}