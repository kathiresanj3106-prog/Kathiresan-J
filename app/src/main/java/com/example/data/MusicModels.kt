package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "songs")
data class Song(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val duration: Int, // in seconds
    val audioUrl: String,
    val coverUrl: String, // Coil thumbnail URL or color overlay index
    val lyrics: String,
    val language: String, // "Tamil", "Malayalam"
    val category: String, // "Latest", "Trending", "Devotional", "Love", "Melody", "Folk", "Old Hits"...
    val isDownloaded: Boolean = false
)

@Entity(tableName = "playlists")
data class Playlist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "playlist_song_cross_ref", primaryKeys = ["playlistId", "songId"])
data class PlaylistSongCrossRef(
    val playlistId: Int,
    val songId: String
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey val songId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "recently_played")
data class RecentPlay(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val songId: String,
    val playedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "downloads")
data class DownloadedSong(
    @PrimaryKey val songId: String,
    val localPath: String,
    val downloadedAt: Long = System.currentTimeMillis()
)
