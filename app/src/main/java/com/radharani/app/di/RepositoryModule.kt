package com.radharani.app.di

import android.content.Context
import com.radharani.app.data.local.FavoritesStore
import com.radharani.app.data.local.JaapStore
import com.radharani.app.data.local.RefreshLimiter
import com.radharani.app.data.local.VideoCache
import com.radharani.app.data.remote.ApiInterface
import com.radharani.app.data.repository.VideoRepositoryImpl
import com.radharani.app.domian.repository.VideoRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideVideoCache(@ApplicationContext context: Context): VideoCache = VideoCache(context)

    @Provides
    @Singleton
    fun provideRefreshLimiter(@ApplicationContext context: Context): RefreshLimiter = RefreshLimiter(context)

    @Provides
    @Singleton
    fun provideFavoritesStore(@ApplicationContext context: Context): FavoritesStore = FavoritesStore(context)

    @Provides
    @Singleton
    fun provideJaapStore(@ApplicationContext context: Context): JaapStore = JaapStore(context)

    @Provides
    @Singleton
    fun provideVideoRepository(
        api: ApiInterface,
        cache: VideoCache,
        limiter: RefreshLimiter,
        @ApplicationContext context: Context,
    ): VideoRepository = VideoRepositoryImpl(api, cache, limiter, context)
}
