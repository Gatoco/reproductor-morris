package com.morris.player.di

import android.content.Context
import androidx.room.Room
import com.morris.player.data.local.MorrisDatabase
import com.morris.player.data.local.dao.FavoriteDao
import com.morris.player.data.local.dao.HistoryDao
import com.morris.player.data.local.dao.PlaylistDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAppContext(@ApplicationContext context: Context): Context = context

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MorrisDatabase =
        // ponytail: fallbackToDestructiveMigration — pierde playlists/favoritos en schema change.
        // Ceiling: data loss on version bump. Upgrade: escribir Migration objects cuando haya usuarios reales.
        Room.databaseBuilder(context, MorrisDatabase::class.java, "morris.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides
    fun providePlaylistDao(db: MorrisDatabase): PlaylistDao = db.playlistDao()

    @Provides
    fun provideFavoriteDao(db: MorrisDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun provideHistoryDao(db: MorrisDatabase): HistoryDao = db.historyDao()
}