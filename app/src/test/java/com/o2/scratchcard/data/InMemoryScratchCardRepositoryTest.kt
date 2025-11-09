package com.o2.scratchcard.data

import com.o2.scratchcard.model.ScratchCardState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeVersionService(private val version: Int) : VersionService {
	override suspend fun fetchAndroidVersion(code: String): Int = version
}

@OptIn(ExperimentalCoroutinesApi::class)
class InMemoryScratchCardRepositoryTest {

	@Test
	fun `scratchWithCode cancels before completion keeps state unscratched`() = runTest {
		val dispatcher = StandardTestDispatcher(testScheduler)
		val repo = InMemoryScratchCardRepository(
			versionService = FakeVersionService(300000),
			workerDispatcher = dispatcher,
			codeGenerator = { "fixed-code" }
		)
		val scope = TestScope(dispatcher)
		val job: Job = scope.launch { repo.scratchCardWithCode("fixed-code") }
		advanceTimeBy(1000L)
		job.cancel()
		assertTrue(repo.observeState().value is ScratchCardState.Unscratched)
	}

	@Test
	fun `activate with version above threshold succeeds and updates state`() = runTest {
		val dispatcher = StandardTestDispatcher(testScheduler)
		val repo = InMemoryScratchCardRepository(
			versionService = FakeVersionService(300000),
			workerDispatcher = dispatcher,
			codeGenerator = { "fixed-code" }
		)
		val scope = TestScope(dispatcher)
		scope.launch { repo.scratchCardWithCode("fixed-code") }
		advanceTimeBy(2000L)
		val result = repo.activateScratchedCard()
		assertTrue(result is ActivationResult.Success)
		assertTrue(repo.observeState().value is ScratchCardState.Activated)
	}

	@Test
	fun `activate with version below threshold returns failure and keeps scratched`() = runTest {
		val dispatcher = StandardTestDispatcher(testScheduler)
		val repo = InMemoryScratchCardRepository(
			versionService = FakeVersionService(200000),
			workerDispatcher = dispatcher,
			codeGenerator = { "fixed-code" }
		)
		val scope = TestScope(dispatcher)
		scope.launch { repo.scratchCardWithCode("fixed-code") }
		advanceTimeBy(2000L)
		val result = repo.activateScratchedCard()
		assertTrue(result is ActivationResult.Failure)
		val state = repo.observeState().value
		assertTrue(state is ScratchCardState.Scratched)
		assertEquals("fixed-code", (state as ScratchCardState.Scratched).code)
	}
}


