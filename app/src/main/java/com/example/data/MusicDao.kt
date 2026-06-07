package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface MusicDao {
    // Song queries
    @Query("SELECT * FROM songs")
    fun getAllSongs(): Flow<List<Song>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSongs(songs: List<Song>)

    @Query("SELECT * FROM songs WHERE id = :songId")
    suspend fun getSongById(songId: String): Song?

    @Query("SELECT * FROM songs WHERE category = :category")
    fun getSongsByCategory(category: String): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE language = :language")
    fun getSongsByLanguage(language: String): Flow<List<Song>>

    @Query("SELECT * FROM songs WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' OR album LIKE '%' || :query || '%'")
    fun searchSongs(query: String): Flow<List<Song>>

    // Favorites queries
    @Query("SELECT * FROM songs WHERE id IN (SELECT songId FROM favorites)")
    fun getFavoriteSongs(): Flow<List<Song>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE songId = :songId)")
    fun isFavorite(songId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE songId = :songId")
    suspend fun removeFavorite(songId: String)

    // Recently Played queries
    @Query("SELECT * FROM songs WHERE id IN (SELECT songId FROM recently_played) LIMIT 30")
    fun getRecentlyPlayedSongs(): Flow<List<Song>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecentPlay(recentPlay: RecentPlay)

    // Playlists queries
    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun getAllPlaylists(): Flow<List<Playlist>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun createPlaylist(playlist: Playlist): Long

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylist(playlistId: Int)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(crossRef: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_song_cross_ref WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Int, songId: String)

    @Query("SELECT * FROM songs WHERE id IN (SELECT songId FROM playlist_song_cross_ref WHERE playlistId = :playlistId)")
    fun getSongsInPlaylist(playlistId: Int): Flow<List<Song>>

    // Offline downloads queries
    @Query("SELECT * FROM songs WHERE id IN (SELECT songId FROM downloads) ORDER BY id DESC")
    fun getDownloadedSongs(): Flow<List<Song>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownloadedSong(download: DownloadedSong)

    @Query("DELETE FROM downloads WHERE songId = :songId")
    suspend fun deleteDownloadedSong(songId: String)

    @Query("SELECT EXISTS(SELECT 1 FROM downloads WHERE songId = :songId)")
    fun isDownloaded(songId: String): Flow<Boolean>

    @Query("UPDATE songs SET isDownloaded = :downloaded WHERE id = :songId")
    suspend fun updateSongDownloadStatus(songId: String, downloaded: Boolean)
}
