package com.o2.scratchcard.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.o2.scratchcard.viewmodel.ScratchCardEvent
import com.o2.scratchcard.viewmodel.ScratchCardUiState
import com.o2.scratchcard.model.ScratchCardState
import com.o2.scratchcard.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

@Composable
fun ActivateScreen(
	uiStateFlow: StateFlow<ScratchCardUiState>,
	eventsFlow: Flow<ScratchCardEvent>,
	onActivate: () -> Unit,
	onReturnHome: () -> Unit
) {
	val uiState: ScratchCardUiState by uiStateFlow.collectAsState()
	var showError: Boolean by remember { mutableStateOf(false) }
	var showSuccess: Boolean by remember { mutableStateOf(false) }
	var started: Boolean by remember { mutableStateOf(false) }

	LaunchedEffect(Unit) {
		eventsFlow.collect { event ->
			if (event is ScratchCardEvent.ActivationFailed) {
				showError = true
			}
			if (event is ScratchCardEvent.ActivationSucceeded) {
				showSuccess = true
			}
		}
	}
	LaunchedEffect(uiState.cardState, uiState.isActivating) {
		if (!started && !uiState.isActivating && uiState.cardState is ScratchCardState.Scratched) {
			started = true
			onActivate()
		}
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.padding(PaddingValues(24.dp))
	) {
		// Title at top-left using theme title style
		Text(
			text = stringResource(R.string.activate_title),
			style = MaterialTheme.typography.titleLarge,
			modifier = Modifier.align(Alignment.TopStart)
		)
		// Subtext under title with UUID, if available
		val code: String? = when (val s = uiState.cardState) {
			is ScratchCardState.Scratched -> s.code
			is ScratchCardState.Activated -> s.code
			else -> null
		}
		if (code != null) {
			Text(
				text = stringResource(R.string.card_will_be_activated, code),
				style = MaterialTheme.typography.bodyLarge,
				color = MaterialTheme.colorScheme.onSurfaceVariant,
				modifier = Modifier
					.align(Alignment.TopStart)
					.padding(top = 40.dp)
			)
		}
		// Centered status content
		Column(
			modifier = Modifier.align(Alignment.Center),
			horizontalAlignment = Alignment.CenterHorizontally,
			verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
		) {
			if (uiState.isActivating) {
				CircularProgressIndicator()
				Text(text = stringResource(R.string.activation_in_progress))
			} else {
				if (showError) {
					Text(
						text = stringResource(R.string.activation_failed_title),
						color = MaterialTheme.colorScheme.error
					)
				}
				if (showSuccess) {
					Text(text = stringResource(R.string.card_activated_headline), style = MaterialTheme.typography.titleLarge)
					if (code != null) {
						Text(
							text = stringResource(R.string.card_will_be_activated, code),
							style = MaterialTheme.typography.bodyLarge
						)
					}
				}
			}
		}
		// Bottom-aligned action row
		Row(
			modifier = Modifier
				.align(Alignment.BottomCenter)
				.fillMaxWidth(),
			horizontalArrangement = Arrangement.spacedBy(16.dp),
			verticalAlignment = Alignment.CenterVertically
		) {
			Button(
				onClick = onActivate,
				enabled = !uiState.isActivating,
				shape = RoundedCornerShape(4.dp),
				modifier = Modifier.weight(1f)
			) {
				Text(text = stringResource(R.string.btn_activate))
			}
			Button(
				onClick = onReturnHome,
				shape = RoundedCornerShape(4.dp),
				modifier = Modifier.weight(1f)
			) {
				Text(text = stringResource(R.string.btn_return_home))
			}
		}
	}

	if (showError) {
		AlertDialog(
			onDismissRequest = { showError = false },
			confirmButton = {
				TextButton(onClick = { showError = false }) { Text(stringResource(R.string.btn_ok)) }
			},
			title = { Text(stringResource(R.string.activation_failed_title)) },
			text = { Text(stringResource(R.string.activation_failed_msg)) }
		)
	}
	if (showSuccess) {
		AlertDialog(
			onDismissRequest = { showSuccess = false },
			confirmButton = {
				TextButton(onClick = { showSuccess = false }) { Text(stringResource(R.string.btn_ok)) }
			},
			title = { Text(stringResource(R.string.activation_success_title)) },
			text = { Text(stringResource(R.string.activation_success_msg)) }
		)
	}
}


