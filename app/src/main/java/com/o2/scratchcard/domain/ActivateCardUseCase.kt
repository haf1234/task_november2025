package com.o2.scratchcard.domain

import com.o2.scratchcard.data.ActivationResult
import com.o2.scratchcard.data.ScratchCardRepository
import javax.inject.Inject

class ActivateCardUseCase @Inject constructor(
	private val repository: ScratchCardRepository
) {
	suspend fun execute(): ActivationResult {
		return repository.activateScratchedCard()
	}
}


