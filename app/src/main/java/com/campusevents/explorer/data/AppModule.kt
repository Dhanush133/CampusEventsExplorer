package com.campusevents.explorer.data

import android.content.Context
import androidx.room.Room
import com.campusevents.explorer.data.ai.ClaudeAiService
import com.campusevents.explorer.data.database.*
import com.campusevents.explorer.data.teamfinder.TeamFinderRepository
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext context: Context): CampusEventsDatabase =
        Room.databaseBuilder(
            context,
            CampusEventsDatabase::class.java,
            CampusEventsDatabase.DATABASE_NAME
        ).fallbackToDestructiveMigration().build()

    @Provides @Singleton
    fun provideBookmarkDao(db: CampusEventsDatabase): BookmarkDao = db.bookmarkDao()

    @Provides @Singleton
    fun provideUserEventDao(db: CampusEventsDatabase): UserEventDao = db.userEventDao()

    @Provides @Singleton
    fun provideTeamPostDao(db: CampusEventsDatabase): TeamPostDao = db.teamPostDao()

    @Provides @Singleton
    fun provideGson(): Gson = Gson()

    @Provides @Singleton
    fun provideOkHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    // Fix: @ApplicationContext is injected by Hilt automatically via constructor injection
    // We don't manually pass context here — Hilt handles it
    @Provides @Singleton
    fun provideClaudeAiService(
        @ApplicationContext context: Context,
        okHttpClient: OkHttpClient,
        gson: Gson
    ): ClaudeAiService = ClaudeAiService(context, okHttpClient, gson)

    @Provides @Singleton
    fun provideTeamFinderRepository(dao: TeamPostDao): TeamFinderRepository =
        TeamFinderRepository(dao)
}
