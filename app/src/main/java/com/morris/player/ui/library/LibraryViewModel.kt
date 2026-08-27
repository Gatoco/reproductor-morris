package com.morris.player.ui.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.morris.player.data.repository.MusicRepository
import com.morris.player.domain.Track
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LibraryUiState(
    val isLoading: Boolean = false,
    val tracks: List<Track> = emptyList(),
    val permissionGranted: Boolean = false
)

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: MusicRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LibraryUiState())
    val state: StateFlow<LibraryUiState> = _state.asStateFlow()

    fun onPermissionResult(granted: Boolean) {
        _state.update { it.copy(permissionGranted = granted) }
        if (granted) loadTracks()
    }

    fun loadTracks() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            val tracks = repository.getTracks()
            _state.update { it.copy(isLoading = false, tracks = tracks) }
        }
    }
}