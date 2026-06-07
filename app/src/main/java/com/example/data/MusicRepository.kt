package com.example.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class MusicRepository(private val musicDao: MusicDao) {

    // Audio stream URLs (public domain, archive.org, or standard robust royalty-free mp3 files for instant playback)
    companion object {
        val SEED_SONGS = listOf(
            Song(
                id = "tamil_melody_1",
                title = "Kadhale Kadhale",
                artist = "Sid Sriram & Chinmayi",
                album = "Kadhale Anthology",
                duration = 245,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                coverUrl = "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Kadhale Kadhale Thanipperum Thunaiye...\n[00:15] Oru Murai Nee Sirithal En Nenjam Niraiyum...\n[00:30] Kaatru Un Pechai Kettu Parakkum...\n[00:45] En Thanimaiye Thavirka Nee Vandhayo...\n[01:00] Kadhale Kadhale Neeye En Kanneriyel...\n[01:20] En Paadal Kettu Nee Thondrineney Adho...\n[01:40] Swasame Swasame En Anbe Neeye.",
                language = "Tamil",
                category = "Melody"
            ),
            Song(
                id = "tamil_love_1",
                title = "Vizhiyil Vizhundhu",
                artist = "Haricharan",
                album = "Kannil Kannila",
                duration = 210,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                coverUrl = "https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Vizhiyil Vizhundhu Nenjil Nuzhaindhu...\n[00:12] Vizhighal Irandum Unnai Thedudhe...\n[00:25] En Jeevan Unodu Kalakindradhu...\n[00:38] Nenjukulle Kaatru Suzhalkindradhe...\n[00:52] Sollaamal Kadhali Solvaayo En Anbe?\n[01:10] En Vaaname Un Mugham Thandhaye.",
                language = "Tamil",
                category = "Love Songs"
            ),
            Song(
                id = "tamil_trending_1",
                title = "Rowdy Ride",
                artist = "Anirudh Ravichander",
                album = "Trending Thara",
                duration = 188,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3",
                coverUrl = "https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Rowdy Ride! Gang Ready-ah Maams!\n[00:10] Machan Valaithu Adi! Beat Erangu Chella!\n[00:22] Speed Eruthu Paru, Local-ah Gethu Kaatu!\n[00:35] Nenjukul Rowdyism Thoonthum Nerathula...\n[00:50] Yaarukkum Anjada Singam Da Naanga!\n[01:10] Whistle Adi Thala, Area Namadhu Thaan!",
                language = "Tamil",
                category = "Trending"
            ),
            Song(
                id = "tamil_latest_1",
                title = "Oru Naaliley",
                artist = "Pradeep Kumar",
                album = "Puthiyam Mugam",
                duration = 230,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-4.mp3",
                coverUrl = "https://images.unsplash.com/photo-1493225457124-a3eb161ffa5f?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Oru Naaliley En Sarisayindhu...\n[00:15] Nizhalaai Vazhindhadho Neram...\n[00:30] Kaalai Paniyil En Padhathaadi...\n[00:45] Alaigal Thodum Thooram Varai Nadandhen...\n[01:05] Pudhiya Uravugal Varum Varai Nenjey Kaathiru.",
                language = "Tamil",
                category = "Latest Songs"
            ),
            Song(
                id = "tamil_devotional_1",
                title = "Vathapi Ganapathim",
                artist = "K.J. Yesudas",
                album = "Carnatic Classics",
                duration = 310,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-5.mp3",
                coverUrl = "https://images.unsplash.com/photo-1506157786151-b8491531f063?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Vathapi Ganapatim Bhajeham...\n[00:25] Sri Vighnarajam Bhajeham...\n[00:50] Pranava Swaroopa Ganesha...\n[01:15] Vigna Harana Dhuritha Harana...\n[01:40] Ganapathy Ganesha Sharanam Potri.",
                language = "Tamil",
                category = "Devotional"
            ),
            Song(
                id = "tamil_folk_1",
                title = "Karuppusamy Kovilile",
                artist = "Puthiyavan Folk Band",
                album = "Mann Vaasanai",
                duration = 195,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-6.mp3",
                coverUrl = "https://images.unsplash.com/photo-1459749411175-04bf5292ceea?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Karuppusamy Kovilile Aatukada Vetti...\n[00:12] Melam Adida Thaalam Poduda Gethu Singam...\n[00:25] Urumi Melam Satham Poduda Machan...\n[00:38] Thaarai Thappattai Kilara Seiyuda Marudha...\n[00:55] Aada Aadave Muniyamma Thullura Vaadi!",
                language = "Tamil",
                category = "Folk Songs"
            ),
            Song(
                id = "tamil_old_1",
                title = "Rajaavin Sangeetham",
                artist = "S.P. Balasubrahmanyam & S. Janaki",
                album = "80s Gold Hits",
                duration = 264,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-7.mp3",
                coverUrl = "https://images.unsplash.com/photo-1510915361894-db8b60106cb1?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Rajaavin Sangeetham Puthu Sugam Thandhathaandi...\n[00:15] Ilaya Nilave Nee Paadu En Paadalai...\n[00:30] Kaalai Iniya Kaatrey Vanakkam Solvayo...\n[00:45] Sangeetha Alaiyil Nenjam Mithakudhu Indru.\n[01:10] Anbe Aaruyire Raja Sangeetham Unadhu Vaasame.",
                language = "Tamil",
                category = "Old Hits"
            ),
            Song(
                id = "malayalam_melody_1",
                title = "Malare Azhage",
                artist = "Vineeth Sreenivasan",
                album = "Premam Vibe",
                duration = 220,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-8.mp3",
                coverUrl = "https://images.unsplash.com/photo-1487180142328-054b783fc471?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Malare Ninne Kaanathirunnal...\n[00:15] Nenjil Thalukkiya Mohangal Poyal...\n[00:28] En Jeevante Koode Nee Irikkane...\n[00:42] Azhakulla Nin Kaal Thala Sangeetham...\n[01:00] En Jeevane Malare Puthu Sugam Nee Thiyayo...\n[01:25] Karalile Paatinu Madhuramekum Malare.",
                language = "Malayalam",
                category = "Melody"
            ),
            Song(
                id = "malayalam_love_1",
                title = "Aromal Hridhayam",
                artist = "K.S. Harisankar",
                album = "Aromal Love",
                duration = 240,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-9.mp3",
                coverUrl = "https://images.unsplash.com/photo-1518609878373-06d740f60d8b?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Aromal Hridhyathil Nirayunnu Moham...\n[00:14] Oru Paadin Viralil Swarameki Nee...\n[00:28] Mazha Peytha Sandhyayil En Nizhalayi Varumo...\n[00:42] Parayathe Ariyathe Ninne Njan Snehichu...\n[01:00] Kaatril Un Melam Pranayathinte Varave.",
                language = "Malayalam",
                category = "Love Songs"
            ),
            Song(
                id = "malayalam_trending_1",
                title = "Thallumaala Beat",
                artist = "Hridayam Band & Jakes Bejoy",
                album = "Malabar Vibe",
                duration = 180,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-10.mp3",
                coverUrl = "https://images.unsplash.com/photo-1501386761578-eac5c94b800a?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Thallumaala Adi Varum Maams Nokki Nilkada!\n[00:12] Malabar Kettu Murukana Chunkinte Paattida!\n[00:25] Sound Kettu Karal Thulli Odu Thullura Gethila...\n[00:38] Speed Kootada Bass Thakarada Chella...\n[00:55] Beat Erangi Thulli Kalikku Kootukaara!",
                language = "Malayalam",
                category = "Trending"
            ),
            Song(
                id = "malayalam_devotional_1",
                title = "Guruvayurappa Sharanam",
                artist = "Madhu Balakrishnan",
                album = "Krishna Bhajans",
                duration = 280,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3",
                coverUrl = "https://images.unsplash.com/photo-1490730141103-6cac27aaab94?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Guruvayurappa Hari Narayana Swamy...\n[00:20] Thulasi Thara Chuttum Unni Kannante...\n[00:40] Mayilpeedi Choodiya Muralika Lolane...\n[01:00] Guruvayur Kshetram Kani Kaanenam Krishna...\n[01:20] Sharanam Sharanam Guruvayoor Krishna.",
                language = "Malayalam",
                category = "Devotional"
            ),
            Song(
                id = "malayalam_old_1",
                title = "Vaathilkkil Melle",
                artist = "K.S. Chithra",
                album = "Evergreen Malayalam Classics",
                duration = 250,
                audioUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3",
                coverUrl = "https://images.unsplash.com/photo-1465847899084-d164df4dedc6?w=500&auto=format&fit=crop",
                lyrics = "[00:00] Vaathilkkil Melle Chariya Sandhyayil...\n[00:15] Oru Thari Thumbappoo Peithidum Neram...\n[00:30] Kaatru Nammil Chollum Pranayakathakal...\n[00:45] En Swasa Manjariyil Nee Kootayi Nilkuval...\n[01:10] Evergreen Smaranakal Nin Mukham Chithriykkunu.",
                language = "Malayalam",
                category = "Old Hits"
            )
        )
    }

    // Song details operations
    fun getAllSongs(): Flow<List<Song>> = musicDao.getAllSongs()
    fun getSongsByCategory(category: String): Flow<List<Song>> = musicDao.getSongsByCategory(category)
    fun getSongsByLanguage(language: String): Flow<List<Song>> = musicDao.getSongsByLanguage(language)
    fun searchSongs(query: String): Flow<List<Song>> = musicDao.searchSongs(query)
    
    // Favorites
    fun getFavoriteSongs(): Flow<List<Song>> = musicDao.getFavoriteSongs()
    fun isFavorite(songId: String): Flow<Boolean> = musicDao.isFavorite(songId)
    suspend fun toggleFavorite(songId: String) {
        val faves = musicDao.getFavoriteSongs().first()
        val isFav = faves.any { it.id == songId }
        if (isFav) {
            musicDao.removeFavorite(songId)
        } else {
            musicDao.addFavorite(Favorite(songId))
        }
    }

    // Recently Played
    fun getRecentlyPlayed(): Flow<List<Song>> = musicDao.getRecentlyPlayedSongs()
    suspend fun recordPlay(songId: String) {
        musicDao.insertRecentPlay(RecentPlay(songId = songId, playedAt = System.currentTimeMillis()))
    }

    // Playlists
    fun getAllPlaylists(): Flow<List<Playlist>> = musicDao.getAllPlaylists()
    suspend fun createPlaylist(name: String, description: String = ""): Long {
        return musicDao.createPlaylist(Playlist(name = name, description = description))
    }
    suspend fun deletePlaylist(playlistId: Int) = musicDao.deletePlaylist(playlistId)
    suspend fun addSongToPlaylist(playlistId: Int, songId: String) {
        musicDao.addSongToPlaylist(PlaylistSongCrossRef(playlistId, songId))
    }
    suspend fun removeSongFromPlaylist(playlistId: Int, songId: String) {
        musicDao.removeSongFromPlaylist(playlistId, songId)
    }
    fun getSongsInPlaylist(playlistId: Int): Flow<List<Song>> = musicDao.getSongsInPlaylist(playlistId)

    // Downloads list
    fun getDownloadedSongs(): Flow<List<Song>> = musicDao.getDownloadedSongs()
    fun isDownloaded(songId: String): Flow<Boolean> = musicDao.isDownloaded(songId)
    suspend fun downloadSong(songId: String) {
        musicDao.insertDownloadedSong(DownloadedSong(songId = songId, localPath = "/cached/songs/$songId.mp3"))
        musicDao.updateSongDownloadStatus(songId, true)
    }
    suspend fun removeDownload(songId: String) {
        musicDao.deleteDownloadedSong(songId)
        musicDao.updateSongDownloadStatus(songId, false)
    }

    // Seed the database with our preset royalty free tracks
    suspend fun checkForSeedData() {
        // Collect first item to check if empty
        val currentSongsList = musicDao.getAllSongs().first()
        if (currentSongsList.isEmpty()) {
            musicDao.insertSongs(SEED_SONGS)
            // Create a couple default playlists
            val playlist1Id = createPlaylist("✨ Tamil Melody Hits", "Beautiful Tamil acoustic strings")
            val playlist2Id = createPlaylist("🌴 Malayalam Pranayakaalam", "Evergreen romantic Malayalam songs")
            
            // Add initial matching songs
            addSongToPlaylist(playlist1Id.toInt(), "tamil_melody_1")
            addSongToPlaylist(playlist1Id.toInt(), "tamil_love_1")
            addSongToPlaylist(playlist1Id.toInt(), "tamil_latest_1")
            
            addSongToPlaylist(playlist2Id.toInt(), "malayalam_melody_1")
            addSongToPlaylist(playlist2Id.toInt(), "malayalam_love_1")
            addSongToPlaylist(playlist2Id.toInt(), "malayalam_old_1")
        }
    }
}
