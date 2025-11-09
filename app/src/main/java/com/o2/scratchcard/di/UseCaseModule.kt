package com.o2.scratchcard.di

import com.o2.scratchcard.data.ScratchCardRepository
import com.o2.scratchcard.domain.ActivateCardUseCase
import com.o2.scratchcard.domain.ObserveScratchCardStateUseCase
import com.o2.scratchcard.domain.ScratchCardUseCase
import com.o2.scratchcard.domain.ResetCardUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
	@Provides
	@Singleton
	fun provideScratchCardUseCase(repository: ScratchCardRepository): ScratchCardUseCase {
		return ScratchCardUseCase(repository)
	}

	@Provides
	@Singleton
	fun provideActivateCardUseCase(repository: ScratchCardRepository): ActivateCardUseCase {
		return ActivateCardUseCase(repository)
	}

	@Provides
	@Singleton
	fun provideObserveScratchCardStateUseCase(repository: ScratchCardRepository): ObserveScratchCardStateUseCase {
		return ObserveScratchCardStateUseCase(repository)
	}

	@Provides
	@Singleton
	fun provideResetCardUseCase(repository: ScratchCardRepository): ResetCardUseCase {
		return ResetCardUseCase(repository)
	}
}


