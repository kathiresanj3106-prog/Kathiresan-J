package com.example.ui

import android.app.Application
import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.runtime.mutableStateMapOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class LyricLine(val seconds: Int, val text: String)

data class UserProfile(
    val name: String,
    val email: String,
    val avatarUrl: String,
    val loginType: String // "Google" or "Email"
)

class MusicViewModel(
    application: Application,
    private val repository: MusicRepository
) : AndroidViewModel(application) {

    // Audio Playback
    private var mediaPlayer: MediaPlayer? = null
    private var positionJob: Job? = null

    // UI States
    private val _currentSong = MutableStateFlow<Song?>(null)
    val currentSong: StateFlow<Song?> = _currentSong.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackPosition = MutableStateFlow(0) // In seconds
    val playbackPosition: StateFlow<Int> = _playbackPosition.asStateFlow()

    private val _isBuffering = MutableStateFlow(false)
    val isBuffering: StateFlow<Boolean> = _isBuffering.asStateFlow()

    private val _shuffleMode = MutableStateFlow(false)
    val shuffleMode: StateFlow<Boolean> = _shuffleMode.asStateFlow()

    private val _repeatMode = MutableStateFlow(false)
    val repeatMode: StateFlow<Boolean> = _repeatMode.asStateFlow()

    // Playlist/Queue
    private val _playbackQueue = MutableStateFlow<List<Song>>(emptyList())
    val playbackQueue: StateFlow<List<Song>> = _playbackQueue.asStateFlow()

    private var currentQueueIndex = -1

    // Synced Lyrics
    val parsedLyrics = _currentSong.map { song ->
        song?.let { parseLyricsText(it.lyrics) } ?: emptyList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeLyricLineIndex = combine(_playbackPosition, parsedLyrics) { position, lines ->
        var activeIdx = -1
        for (i in lines.indices) {
            if (position >= lines[i].seconds) {
                activeIdx = i
            } else {
                break
            }
        }
        activeIdx
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), -1)

    // Catalogs & DB Observables
    val allSongs = repository.getAllSongs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val favoriteSongs = repository.getFavoriteSongs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val playlists = repository.getAllPlaylists().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val recentlyPlayed = repository.getRecentlyPlayed().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val downloadedSongs = repository.getDownloadedSongs().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active downloading tasks progress (songId -> Percentage)
    val downloadingProgress = mutableStateMapOf<String, Int>()

    // Current category filtering state
    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _selectedLanguage = MutableStateFlow("All") // "All", "Tamil", "Malayalam"
    val selectedLanguage: StateFlow<String> = _selectedLanguage.asStateFlow()

    // Search query
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults = _searchQuery
        .debounce(300)
        .flatMapLatest { query ->
            if (query.trim().isEmpty()) {
                allSongs
            } else {
                repository.searchSongs(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // User Session
    private val _userProfile = MutableStateFlow<UserProfile?>(
        UserProfile(
            name = "Kathiresh J",
            email = "kathiresanj3106@gmail.com",
            avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=500&auto=format&fit=crop",
            loginType = "Google"
        )
    )
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(true)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    init {
        // Enforce database initial seeds on launch
        viewModelScope.launch {
            repository.checkForSeedData()
        }
        setupMediaPlayer()
    }

    private fun setupMediaPlayer() {
        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setOnPreparedListener {
                _isBuffering.value = false
                startPlayback()
            }
            setOnCompletionListener {
                handlePlaybackCompletion()
            }
            setOnErrorListener { _, what, extra ->
                _isBuffering.value = false
                _isPlaying.value = false
                true
            }
        }
    }

    // Playback control
    fun playSong(song: Song, queue: List<Song> = emptyList()) {
        viewModelScope.launch {
            // Update queue context
            if (queue.isNotEmpty() && queue != _playbackQueue.value) {
                _playbackQueue.value = queue
            } else if (_playbackQueue.value.isEmpty()) {
                _playbackQueue.value = listOf(song)
            }
            
            currentQueueIndex = _playbackQueue.value.indexOfFirst { it.id == song.id }
            if (currentQueueIndex == -1) {
                _playbackQueue.value = _playbackQueue.value + song
                currentQueueIndex = _playbackQueue.value.size - 1
            }

            _currentSong.value = song
            _playbackPosition.value = 0
            _isBuffering.value = true
            _isPlaying.value = false

            // Store in recently played history
            repository.recordPlay(song.id)

            try {
                mediaPlayer?.apply {
                    reset()
                    setDataSource(song.audioUrl)
                    prepareAsync() // Network stream prepares in background
                }
            } catch (e: Exception) {
                _isBuffering.value = false
                e.printStackTrace()
            }
        }
    }

    private fun startPlayback() {
        mediaPlayer?.start()
        _isPlaying.value = true
        startPositionPolling()
    }

    fun pausePlayback() {
        mediaPlayer?.pause()
        _isPlaying.value = false
        stopPositionPolling()
    }

    fun resumePlayback() {
        if (_currentSong.value != null) {
            mediaPlayer?.start()
            _isPlaying.value = true
            startPositionPolling()
        } else {
            // Pick a seed song
            viewModelScope.launch {
                val songs = allSongs.first()
                if (songs.isNotEmpty()) {
                    playSong(songs.first(), songs)
                }
            }
        }
    }

    fun seekTo(seconds: Int) {
        mediaPlayer?.let {
            it.seekTo(seconds * 1000)
            _playbackPosition.value = seconds
        }
    }

    fun skipNext() {
        val queue = _playbackQueue.value
        if (queue.isEmpty()) return

        if (_shuffleMode.value) {
            val randomIndex = (queue.indices).random()
            if (randomIndex < queue.size) {
                playSong(queue[randomIndex])
            }
        } else {
            var nextIndex = currentQueueIndex + 1
            if (nextIndex >= queue.size) {
                nextIndex = if (_repeatMode.value) 0 else return
            }
            playSong(queue[nextIndex])
        }
    }

    fun skipPrevious() {
        val queue = _playbackQueue.value
        if (queue.isEmpty()) return

        var prevIndex = currentQueueIndex - 1
        if (prevIndex < 0) {
            prevIndex = if (_repeatMode.value) queue.size - 1 else 0
        }
        playSong(queue[prevIndex])
    }

    fun toggleShuffle() {
        _shuffleMode.value = !_shuffleMode.value
    }

    fun toggleRepeat() {
        _repeatMode.value = !_repeatMode.value
    }

    // Toggle Favorite
    fun toggleFavorite(song: Song) {
        viewModelScope.launch {
            repository.toggleFavorite(song.id)
        }
    }

    // Filter Categories
    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun selectLanguage(language: String) {
        _selectedLanguage.value = language
    }

    // Search
    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    // Create custom user playlist
    fun createPlaylist(name: String, description: String = "") {
        viewModelScope.launch {
            repository.createPlaylist(name, description)
        }
    }

    fun addSongToPlaylist(playlistId: Int, songId: String) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
        }
    }

    fun removeSongFromPlaylist(playlistId: Int, songId: String) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
        }
    }

    fun deletePlaylist(playlistId: Int) {
        viewModelScope.launch {
            repository.deletePlaylist(playlistId)
        }
    }

    // Mock downloads simulating high-fidelity interactive feedback
    fun downloadSong(song: Song) {
        if (downloadingProgress.containsKey(song.id)) return // Already downloading

        viewModelScope.launch {
            downloadingProgress[song.id] = 0
            for (progress in 10..100 step 15) {
                delay(300)
                downloadingProgress[song.id] = progress
            }
            repository.downloadSong(song.id)
            downloadingProgress.remove(song.id)
        }
    }

    fun removeDownload(song: Song) {
        viewModelScope.launch {
            repository.removeDownload(song.id)
        }
    }

    // Real Firebase / Client-side auth stub for smooth presentation
    fun loginUser(name: String, email: String, type: String) {
        val avatar = if (type == "Google") {
            "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=500&auto=format&fit=crop"
        } else {
            "https://images.unsplash.com/photo-1570295999919-56ceb5ecca61?w=500&auto=format&fit=crop"
        }
        _userProfile.value = UserProfile(name, email, avatar, type)
        _isLoggedIn.value = true
    }

    fun logoutUser() {
        _userProfile.value = null
        _isLoggedIn.value = false
    }

    private fun handlePlaybackCompletion() {
        if (_repeatMode.value) {
            mediaPlayer?.seekTo(0)
            mediaPlayer?.start()
            _playbackPosition.value = 0
        } else {
            skipNext()
        }
    }

    private fun startPositionPolling() {
        stopPositionPolling()
        positionJob = viewModelScope.launch {
            while (true) {
                mediaPlayer?.let {
                    if (it.isPlaying) {
                        _playbackPosition.value = it.currentPosition / 1000
                    }
                }
                delay(1000)
            }
        }
    }

    private fun stopPositionPolling() {
        positionJob?.cancel()
        positionJob = null
    }

    private fun parseLyricsText(lyrics: String): List<LyricLine> {
        val lines = mutableListOf<LyricLine>()
        val pattern = "\\[(\\d{2}):(\\d{2})\\](.*)".toRegex()
        lyrics.lines().forEach { line ->
            val match = pattern.find(line)
            if (match != null) {
                val min = match.groupValues[1].toInt()
                val sec = match.groupValues[2].toInt()
                val text = match.groupValues[3].trim()
                lines.add(LyricLine(min * 60 + sec, text))
            }
        }
        return lines.sortedBy { it.seconds }
    }

    override fun onCleared() {
        super.onCleared()
        stopPositionPolling()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}

// ViewModelFactory for injecting dependency context
class MusicViewModelFactory(
    private val application: Application,
    private val repository: MusicRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MusicViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MusicViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
