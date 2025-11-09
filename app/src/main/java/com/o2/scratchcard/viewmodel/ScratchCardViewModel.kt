package com.o2.scratchcard.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.o2.scratchcard.data.ActivationResult
import com.o2.scratchcard.domain.ActivateCardUseCase
import com.o2.scratchcard.domain.ObserveScratchCardStateUseCase
import com.o2.scratchcard.model.ScratchCardState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.CancellationException
import javax.inject.Inject

data class ScratchCardUiState(
	val cardState: ScratchCardState,
	val isActivating: Boolean
)

sealed class ScratchCardEvent {
	data object ActivationFailed : ScratchCardEvent()
	data object ActivationSucceeded : ScratchCardEvent()
}

@HiltViewModel
class ScratchCardViewModel @Inject constructor(
	private val activateCardUseCase: ActivateCardUseCase,
	private val observeScratchCardStateUseCase: ObserveScratchCardStateUseCase
) : ViewModel() {
	private val isActivatingFlow: MutableStateFlow<Boolean> = MutableStateFlow(false)
	private val eventsFlow: MutableSharedFlow<ScratchCardEvent> = MutableSharedFlow()
	private var activationJob: Job? = null

	val uiState: StateFlow<ScratchCardUiState> = combine(
		observeScratchCardStateUseCase.execute(),
		isActivatingFlow
	) { state: ScratchCardState, isActivating: Boolean ->
		ScratchCardUiState(cardState = state, isActivating = isActivating)
	}.stateIn(
		scope = viewModelScope,
		started = SharingStarted.Lazily,
		initialValue = ScratchCardUiState(
			cardState = observeScratchCardStateUseCase.execute().value,
			isActivating = false
		)
	)

	val events = eventsFlow.asSharedFlow()

	fun activateCard() {
		if (isActivatingFlow.value) return
		activationJob = viewModelScope.launch {
			try {
				isActivatingFlow.value = true
				val result: ActivationResult = activateCardUseCase.execute()
				when (result) {
					is ActivationResult.Failure -> eventsFlow.emit(ScratchCardEvent.ActivationFailed)
					is ActivationResult.Success -> eventsFlow.emit(ScratchCardEvent.ActivationSucceeded)
				}
			} catch (_: CancellationException) {
				// Swallow cancellation; treat as user-initiated cancel
			} finally {
				isActivatingFlow.value = false
			}
		}
	}

	fun cancelActivation() {
		activationJob?.cancel()
	}
}


