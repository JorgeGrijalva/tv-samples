package com.google.jetstream.di

import com.google.jetstream.data.repositories.MovieRepository
import com.google.jetstream.data.repositories.impl.XtreamMovieRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    @Singleton
    abstract fun bindMovieRepository(
        xtreamMovieRepository: XtreamMovieRepository
    ): MovieRepository
}
