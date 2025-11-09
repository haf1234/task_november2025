package com.o2.scratchcard.domain

import com.o2.scratchcard.data.ScratchCardRepository
import javax.inject.Inject

class ResetCardUseCase @Inject constructor(
	private val repository: ScratchCardRepository
) {
	fun execute() {
		repository.resetCard()
	}
}


