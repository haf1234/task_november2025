package com.o2.scratchcard.di

import com.o2.scratchcard.BuildConfig
import com.o2.scratchcard.data.NetworkVersionService
import com.o2.scratchcard.data.VersionService
import com.squareup.moshi.Moshi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
	@Provides
	@Singleton
	fun provideMoshi(): Moshi {
		return Moshi.Builder().build()
	}

	@Provides
	@Singleton
	fun provideRetrofit(moshi: Moshi): Retrofit {
		return Retrofit.Builder()
			.baseUrl(BuildConfig.BASE_URL)
			.addConverterFactory(MoshiConverterFactory.create(moshi))
			.build()
	}

	@Provides
	@Singleton
	fun provideVersionService(retrofit: Retrofit): VersionService {
		return NetworkVersionService(retrofit)
	}
}


