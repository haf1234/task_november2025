package com.o2.scratchcard.di

import com.o2.scratchcard.data.InMemoryScratchCardRepository
import com.o2.scratchcard.data.ScratchCardRepository
import com.o2.scratchcard.data.VersionService
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
	@Provides
	@Singleton
	fun provideWorkerDispatcher(): CoroutineDispatcher {
		return Dispatchers.Default
	}

	@Provides
	@Singleton
	fun provideScratchCardRepository(
		versionService: VersionService,
		workerDispatcher: CoroutineDispatcher
	): ScratchCardRepository {
		return InMemoryScratchCardRepository(versionService, workerDispatcher)
	}
}


