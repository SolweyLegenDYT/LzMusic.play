package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LzDao {
    @Query("SELECT * FROM song_stats")
    fun observeAllSongStats(): Flow<List<SongStatsEntity>>

    @Query("SELECT * FROM song_stats WHERE songId = :songId LIMIT 1")
    suspend fun getSongStats(songId: String): SongStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSongStats(entity: SongStatsEntity)

    @Query("SELECT * FROM playlists ORDER BY createdAt DESC")
    fun observeAllPlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Long)

    @Query("SELECT * FROM playlist_songs ORDER BY addedAt ASC")
    fun observeAllPlaylistSongs(): Flow<List<PlaylistSongCrossRef>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSongToPlaylist(crossRef: PlaylistSongCrossRef)

    @Query("DELETE FROM playlist_songs WHERE playlistId = :playlistId AND songId = :songId")
    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String)

    @Query("SELECT * FROM play_history ORDER BY playedAt DESC LIMIT 50")
    fun observeRecentHistory(): Flow<List<PlayHistoryEntity>>

    @Insert
    suspend fun insertPlayHistory(entry: PlayHistoryEntity)

    @Query("DELETE FROM play_history")
    suspend fun clearHistory()

    @Query("SELECT artistName FROM favorite_artists")
    fun observeFavoriteArtists(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavoriteArtist(entity: FavoriteArtistEntity)

    @Query("DELETE FROM favorite_artists WHERE artistName = :artistName")
    suspend fun removeFavoriteArtist(artistName: String)

    @Query("SELECT albumName FROM saved_albums")
    fun observeSavedAlbums(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSavedAlbum(entity: SavedAlbumEntity)

    @Query("DELETE FROM saved_albums WHERE albumName = :albumName")
    suspend fun removeSavedAlbum(albumName: String)

    @Query("SELECT * FROM local_tracks ORDER BY addedAt DESC")
    fun observeLocalTracks(): Flow<List<LocalTrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalTrack(entity: LocalTrackEntity)

    @Query("DELETE FROM local_tracks WHERE id = :id")
    suspend fun deleteLocalTrackById(id: String)
}
