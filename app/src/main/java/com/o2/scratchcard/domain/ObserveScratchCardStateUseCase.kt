package com.o2.scratchcard.domain

import com.o2.scratchcard.data.ScratchCardRepository
import com.o2.scratchcard.model.ScratchCardState
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObserveScratchCardStateUseCase @Inject constructor(
	private val repository: ScratchCardRepository
) {
	fun execute(): StateFlow<ScratchCardState> {
		return repository.observeState()
	}
}


