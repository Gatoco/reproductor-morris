package com.morris.player.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.morris.player.data.local.dao.FavoriteDao
import com.morris.player.data.local.dao.HistoryDao
import com.morris.player.data.local.dao.PlaylistDao
import com.morris.player.data.local.entities.FavoriteEntity
import com.morris.player.data.local.entities.HistoryEntity
import com.morris.player.data.local.entities.PlaylistEntity
import com.morris.player.data.local.entities.PlaylistTrackEntity

@Database(
    entities = [
        PlaylistEntity::class,
        PlaylistTrackEntity::class,
        FavoriteEntity::class,
        HistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MorrisDatabase : RoomDatabase() {
    abstract fun playlistDao(): PlaylistDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun historyDao(): HistoryDao
}