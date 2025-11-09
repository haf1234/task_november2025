package com.o2.scratchcard.ui

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.Surface
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.o2.scratchcard.domain.ScratchCardUseCase
import com.o2.scratchcard.ui.theme.ScratchCardTheme
import com.o2.scratchcard.ui.screens.ActivateScreen
import com.o2.scratchcard.ui.screens.HomeScreen
import com.o2.scratchcard.ui.screens.ScratchScreen
import com.o2.scratchcard.viewmodel.ScratchCardViewModel
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import com.o2.scratchcard.domain.ResetCardUseCase

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
	private val viewModel: ScratchCardViewModel by viewModels()
	@Inject lateinit var scratchCardUseCase: ScratchCardUseCase
	@Inject lateinit var resetCardUseCase: ResetCardUseCase

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContent {
			ScratchCardTheme {
				Surface {
					val navController = rememberNavController()
					NavHost(navController = navController, startDestination = "home") {
						composable("home") {
							HomeScreen(
								uiStateFlow = viewModel.uiState,
								onGoToScratch = { navController.navigate("scratch") },
								onGoToActivate = { navController.navigate("activate") },
								onResetCard = { resetCardUseCase.execute() }
							)
						}
						composable("scratch") {
							ScratchScreen(
								uiStateFlow = viewModel.uiState,
								onPreviewCode = { scratchCardUseCase.preview() },
								onScratchWithCode = { code -> scratchCardUseCase.scratchWithCode(code) },
								onFinished = {
									navController.navigate("activate")
								},
								onBack = {
									viewModel.cancelActivation()
									navController.popBackStack()
								},
								onCancelActivation = { viewModel.cancelActivation() }
							)
						}
						composable("activate") {
							ActivateScreen(
								uiStateFlow = viewModel.uiState,
								eventsFlow = viewModel.events,
								onActivate = { viewModel.activateCard() },
								onReturnHome = {
									navController.popBackStack("home", false)
								}
							)
						}
					}
				}
			}
		}
	}
}