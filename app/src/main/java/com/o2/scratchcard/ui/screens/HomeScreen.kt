package com.o2.scratchcard.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.Text
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.o2.scratchcard.model.ScratchCardState
import com.o2.scratchcard.viewmodel.ScratchCardUiState
import kotlinx.coroutines.flow.StateFlow
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.os.LocaleListCompat
import com.o2.scratchcard.R
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import java.util.Locale
import com.o2.scratchcard.ui.widgets.ScratchStatusCard
import com.o2.scratchcard.ui.widgets.O2Header

@Composable
fun HomeScreen(
	uiStateFlow: StateFlow<ScratchCardUiState>,
	onGoToScratch: () -> Unit,
	onGoToActivate: () -> Unit,
	onResetCard: () -> Unit
) {
	val uiState: ScratchCardUiState by uiStateFlow.collectAsState()
	var showLanguageMenu: Boolean by remember { mutableStateOf(false) }
	var showScratchedDecision: Boolean by remember { mutableStateOf(false) }

	val stateText: String = when (uiState.cardState) {
		is ScratchCardState.Unscratched -> stringResource(R.string.state_unscratched)
		is ScratchCardState.Scratched -> stringResource(R.string.state_scratched)
		is ScratchCardState.Activated -> stringResource(R.string.state_activated)
	}
	val currentLang = Locale.getDefault().language
	val accent = MaterialTheme.colorScheme.primary
	Column(
		modifier = Modifier
			.fillMaxSize()
	) {
		// Header with menu overlay
		Box(
			modifier = Modifier
				.fillMaxWidth()
				.height(160.dp)
		) {
			O2Header(
				modifier = Modifier
					.fillMaxWidth()
					.height(160.dp)
			)
			Column(
				modifier = Modifier
					.align(Alignment.TopEnd)
					.padding(0.dp)
			) {
				IconButton(onClick = { showLanguageMenu = true }) {
					Icon(
						imageVector = Icons.Filled.Menu,
						contentDescription = stringResource(R.string.language),
						tint = Color.White
					)
				}
				DropdownMenu(expanded = showLanguageMenu, onDismissRequest = { showLanguageMenu = false }) {
					DropdownMenuItem(
						text = {
							Text(
								text = stringResource(R.string.lang_en),
								color = if (currentLang == "en") accent else MaterialTheme.colorScheme.onSurface
							)
						},
						onClick = {
							AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("en"))
							showLanguageMenu = false
						}
					)
					DropdownMenuItem(
						text = {
							Text(
								text = stringResource(R.string.lang_sk),
								color = if (currentLang == "sk") accent else MaterialTheme.colorScheme.onSurface
							)
						},
						onClick = {
							AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("sk"))
							showLanguageMenu = false
						}
					)
					DropdownMenuItem(
						text = {
							Text(
								text = stringResource(R.string.lang_pl),
								color = if (currentLang == "pl") accent else MaterialTheme.colorScheme.onSurface
							)
						},
						onClick = {
							AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("pl"))
							showLanguageMenu = false
						}
					)
				}
			}
		}

		ScratchStatusCard(
			stateText = stateText,
			cardState = uiState.cardState,
			onClick = {
				when (uiState.cardState) {
					is ScratchCardState.Scratched, is ScratchCardState.Activated -> onGoToActivate()
					else -> onGoToScratch()
				}
			}
		)
		Spacer(modifier = Modifier.weight(1f))
		Button(
			onClick = {
				when (uiState.cardState) {
					is ScratchCardState.Scratched -> showScratchedDecision = true
					is ScratchCardState.Activated -> onGoToActivate()
					else -> onGoToScratch()
				}
			},
			shape = RoundedCornerShape(4.dp),
			modifier = Modifier
				.fillMaxWidth()
				.padding(16.dp)
		) {
			Text(text = stringResource(R.string.btn_go_scratch))
		}
	}

	if (showScratchedDecision) {
		AlertDialog(
			onDismissRequest = { showScratchedDecision = false },
			title = { Text(text = stringResource(R.string.dialog_scratched_title)) },
			text = { Text(text = stringResource(R.string.dialog_scratched_message)) },
			confirmButton = {
				TextButton(onClick = {
					showScratchedDecision = false
					onGoToActivate()
				}) {
					Text(text = stringResource(R.string.btn_activate))
				}
			},
			dismissButton = {
				TextButton(onClick = {
					showScratchedDecision = false
					onResetCard()
					onGoToScratch()
				}) {
					Text(text = stringResource(R.string.btn_restart))
				}
			}
		)
	}
}
