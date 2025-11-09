package com.o2.scratchcard.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.o2.scratchcard.ui.widgets.ScratchCard
import com.o2.scratchcard.R
import com.o2.scratchcard.viewmodel.ScratchCardUiState
import com.o2.scratchcard.model.ScratchCardState
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.runtime.collectAsState
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

@Composable
fun ScratchScreen(
	uiStateFlow: StateFlow<ScratchCardUiState>,
	onPreviewCode: () -> String,
	onScratchWithCode: suspend (String) -> Unit,
	onFinished: () -> Unit,
	onBack: () -> Unit = {},
	onCancelActivation: () -> Unit = {}
) {
	val uiState: ScratchCardUiState by uiStateFlow.collectAsState()
	var revealedCode: String? by remember { mutableStateOf(null) }
	var isLoading: Boolean by remember { mutableStateOf(false) }
	var scratchedRatio: Float by remember { mutableStateOf(0f) }
	val scope = rememberCoroutineScope()
	var job: Job? by remember { mutableStateOf(null) }
	var triggerScratch: Boolean by remember { mutableStateOf(false) }

	DisposableEffect(Unit) {
		onDispose {
			job?.cancel()
		}
	}

	LaunchedEffect(Unit) {
		revealedCode = onPreviewCode.invoke()
	}

	LaunchedEffect(triggerScratch) {
		if (triggerScratch && !isLoading) {
			isLoading = true
			job = scope.launch {
				try {
					val code: String? = revealedCode
					if (code != null) {
						onScratchWithCode.invoke(code)
					}
					// brief moment to show the code before navigating
					kotlinx.coroutines.delay(500L)
					onFinished.invoke()
				} finally {
					isLoading = false
					triggerScratch = false
				}
			}
		}
	}

	Box(
		modifier = Modifier
			.fillMaxSize()
			.padding(PaddingValues(16.dp))
	) {
		Column(
			modifier = Modifier.align(Alignment.TopStart),
			horizontalAlignment = Alignment.Start,
			verticalArrangement = Arrangement.spacedBy(16.dp)
		) {
			Row(
				verticalAlignment = Alignment.CenterVertically,
				horizontalArrangement = Arrangement.spacedBy(8.dp)
			) {
				IconButton(onClick = {
					onCancelActivation()
					onBack()
				}) {
					Icon(
						imageVector = Icons.Default.KeyboardArrowLeft,
						contentDescription = stringResource(R.string.btn_return_home)
					)
				}
				Text(
					text = stringResource(R.string.scratch_title),
					style = MaterialTheme.typography.titleLarge
				)
			}
			ScratchCard(
				modifier = Modifier
					.fillMaxWidth()
					.height(160.dp),
				overlayColor = MaterialTheme.colorScheme.surfaceVariant,
				isScratched = isLoading,
				onScratchRatioChanged = { ratio -> scratchedRatio = ratio },
				onScratchComplete = {
					if (!isLoading) {
						triggerScratch = true
					}
				},
				baseContent = {
					Box(
						modifier = Modifier.fillMaxSize()
					) {
						Column(
							modifier = Modifier
								.fillMaxSize(),
							horizontalAlignment = Alignment.CenterHorizontally,
							verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
						) {
							val code: String? = revealedCode ?: when (val s = uiState.cardState) {
								is ScratchCardState.Scratched -> s.code
								is ScratchCardState.Activated -> s.code
								else -> null
							}
							if (code != null) {
								Text(
									text = "${stringResource(R.string.code_label)} $code",
									style = MaterialTheme.typography.titleMedium
								)
							} else {
								Text(text = stringResource(R.string.scratch_to_reveal))
							}
						}
						if (isLoading) {
							Box(
								modifier = Modifier
									.fillMaxSize()
									.background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
								contentAlignment = Alignment.Center
							) {
								Column(
									horizontalAlignment = Alignment.CenterHorizontally,
									verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically)
								) {
									CircularProgressIndicator()
									Text(text = stringResource(R.string.activating_card_in_progress))
								}
							}
						}
					}
				}
			)
			Text(
				text = stringResource(R.string.scratch_card_subtitle),
				style = MaterialTheme.typography.titleMedium
			)
			Text(
				text = stringResource(R.string.scratch_card_description),
				style = MaterialTheme.typography.bodyLarge,
				color = MaterialTheme.colorScheme.onSurfaceVariant
			)
		}
		if (scratchedRatio >= 0.2f && !isLoading) {
			Button(
				onClick = {
					if (job?.isActive == true) return@Button
					job = scope.launch {
						try {
							isLoading = true
							val code = revealedCode
							if (code != null) {
								onScratchWithCode.invoke(code)
							}
							onFinished.invoke()
						} finally {
							isLoading = false
						}
					}
				},
				shape = RoundedCornerShape(4.dp),
				modifier = Modifier
					.align(Alignment.BottomCenter)
					.fillMaxWidth()
					.padding(horizontal = 16.dp, vertical = 16.dp)
			) {
				Text(text = stringResource(R.string.btn_activate))
			}
		}
	}
}


