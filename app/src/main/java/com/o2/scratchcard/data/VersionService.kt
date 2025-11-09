package com.o2.scratchcard.data

import com.squareup.moshi.Json
import retrofit2.Retrofit
import retrofit2.http.GET
import retrofit2.http.Query

interface VersionService {
	suspend fun fetchAndroidVersion(code: String): Int
}

class NetworkVersionService(
	retrofit: Retrofit
) : VersionService {
	private val api: VersionApi = retrofit.create(VersionApi::class.java)

	override suspend fun fetchAndroidVersion(code: String): Int {
		val response: VersionResponse = api.getVersion(code)
		return response.android.toIntOrNull() ?: 0
	}

	private interface VersionApi {
		@GET("version")
		suspend fun getVersion(@Query("code") code: String): VersionResponse
	}

	private data class VersionResponse(
		@Json(name = "android") val android: String
	)
}


