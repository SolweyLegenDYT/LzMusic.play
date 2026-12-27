package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        SongStatsEntity::class,
        PlaylistEntity::class,
        PlaylistSongCrossRef::class,
        PlayHistoryEntity::class,
        FavoriteArtistEntity::class,
        SavedAlbumEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LzDatabase : RoomDatabase() {
    abstract fun lzDao(): LzDao

    companion object {
        @Volatile
        private var INSTANCE: LzDatabase? = null

        fun getInstance(context: Context): LzDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    LzDatabase::class.java,
                    "lz_music_db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
