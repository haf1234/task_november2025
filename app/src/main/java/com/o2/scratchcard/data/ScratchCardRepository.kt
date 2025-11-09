package com.o2.scratchcard.data

import com.o2.scratchcard.model.ScratchCardState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.util.UUID

interface ScratchCardRepository {
	fun observeState(): StateFlow<ScratchCardState>
	fun generateCodePreview(): String
	suspend fun scratchCardWithCode(code: String)
	suspend fun activateScratchedCard(): ActivationResult
	fun resetCard()
}

sealed class ActivationResult {
	data object Success : ActivationResult()
	data class Failure(val reason: String) : ActivationResult()
}

class InMemoryScratchCardRepository(
	private val versionService: VersionService,
	private val workerDispatcher: CoroutineDispatcher = Dispatchers.Default,
	private val codeGenerator: () -> String = { UUID.randomUUID().toString() }
) : ScratchCardRepository {
	private val mutableState: MutableStateFlow<ScratchCardState> = MutableStateFlow(ScratchCardState.Unscratched)

	override fun observeState(): StateFlow<ScratchCardState> {
		return mutableState.asStateFlow()
	}

	override fun generateCodePreview(): String {
		return codeGenerator.invoke()
	}

	override suspend fun scratchCardWithCode(code: String) {
		withContext(workerDispatcher) {
			delay(2000L)
			mutableState.value = ScratchCardState.Scratched(code)
		}
	}

	override suspend fun activateScratchedCard(): ActivationResult {
		val current: ScratchCardState = mutableState.value
		if (current !is ScratchCardState.Scratched) {
			return ActivationResult.Failure("Card is not scratched.")
		}
		return withContext(workerDispatcher) {
			return@withContext try {
				val androidVersion: Int = versionService.fetchAndroidVersion(code = current.code)
				if (androidVersion > 277028) {
					mutableState.value = ScratchCardState.Activated(current.code)
					ActivationResult.Success
				} else {
					ActivationResult.Failure("Version threshold not met.")
				}
			} catch (t: Throwable) {
				ActivationResult.Failure("Network error.")
			}
		}
	}

	override fun resetCard() {
		mutableState.value = ScratchCardState.Unscratched
	}
}


