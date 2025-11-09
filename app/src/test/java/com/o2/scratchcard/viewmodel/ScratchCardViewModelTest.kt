package com.o2.scratchcard.viewmodel

import com.o2.scratchcard.data.ActivationResult
import com.o2.scratchcard.data.ScratchCardRepository
import com.o2.scratchcard.domain.ActivateCardUseCase
import com.o2.scratchcard.domain.ObserveScratchCardStateUseCase
import com.o2.scratchcard.model.ScratchCardState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeRepo(
	initial: ScratchCardState,
	private val activationResult: ActivationResult,
	private val activationDelayMs: Long = 0L
) : ScratchCardRepository {
	private val state = MutableStateFlow(initial)
	override fun observeState(): StateFlow<ScratchCardState> = state
	override fun generateCodePreview(): String = "code"
	override suspend fun scratchCardWithCode(code: String) { state.value = ScratchCardState.Scratched(code) }
	override suspend fun activateScratchedCard(): ActivationResult {
		if (activationDelayMs > 0) delay(activationDelayMs)
		if (activationResult is ActivationResult.Success) {
			val current = state.value as ScratchCardState.Scratched
			state.value = ScratchCardState.Activated(current.code)
		}
		return activationResult
	}
	override fun resetCard() { state.value = ScratchCardState.Unscratched }
}

@OptIn(ExperimentalCoroutinesApi::class)
class ScratchCardViewModelTest {

	@Test
	fun `activate success emits event and toggles loading`() = runTest {
		val dispatcher = StandardTestDispatcher(testScheduler)
		val repo = FakeRepo(ScratchCardState.Scratched("abc"), ActivationResult.Success)
		val vm = ScratchCardViewModel(
			activateCardUseCase = ActivateCardUseCase(repo),
			observeScratchCardStateUseCase = ObserveScratchCardStateUseCase(repo)
		)
		var eventReceived = false
		val job: Job = TestScope(dispatcher).launch {
			vm.events.collect { evt ->
				if (evt is ScratchCardEvent.ActivationSucceeded) {
					eventReceived = true
					cancel()
				}
			}
		}
		vm.activateCard()
		advanceUntilIdle()
		assertTrue(eventReceived)
		assertEquals(false, vm.uiState.value.isActivating)
		job.cancel()
	}

	@Test
	fun `cancelActivation stops loading`() = runTest {
		val dispatcher = StandardTestDispatcher(testScheduler)
		val repo = FakeRepo(ScratchCardState.Scratched("abc"), ActivationResult.Success, activationDelayMs = 10_000L)
		val vm = ScratchCardViewModel(
			activateCardUseCase = ActivateCardUseCase(repo),
			observeScratchCardStateUseCase = ObserveScratchCardStateUseCase(repo)
		)
		vm.activateCard()
		// Immediately cancel
		vm.cancelActivation()
		advanceUntilIdle()
		assertEquals(false, vm.uiState.value.isActivating)
	}
}


