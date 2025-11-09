package com.o2.scratchcard.domain

import com.o2.scratchcard.data.ScratchCardRepository
import javax.inject.Inject

class ScratchCardUseCase @Inject constructor(
	private val repository: ScratchCardRepository
) {
	fun preview(): String {
		return repository.generateCodePreview()
	}

	suspend fun scratchWithCode(code: String) {
		repository.scratchCardWithCode(code)
	}
}


