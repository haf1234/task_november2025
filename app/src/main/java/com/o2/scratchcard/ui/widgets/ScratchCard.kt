package com.o2.scratchcard.ui.widgets

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.pow
import kotlin.math.sqrt

@Composable
fun ScratchCard(
	modifier: Modifier = Modifier,
	overlayColor: Color = Color(0xFFB0BEC5),
	scratchingThresholdPercentage: Float = 0.8f,
	scratchLineWidth: Dp = 32.dp,
	scratchLineCap: StrokeCap = StrokeCap.Round,
	isScratched: Boolean = false,
	onScratchComplete: () -> Unit = {},
	onScratchRatioChanged: (Float) -> Unit = {},
	shape: Shape = RoundedCornerShape(12.dp),
	baseContent: @Composable BoxScope.() -> Unit
) {
	val scratchLines = remember { mutableStateListOf<Line>() }
	val totalScratchedArea = remember { mutableFloatStateOf(0f) }
	val canvasArea = remember { mutableFloatStateOf(1f) }

	Box(modifier = modifier.clip(shape)) {
		baseContent()
		Box(
			modifier = Modifier.graphicsLayer {
				compositingStrategy = CompositingStrategy.Offscreen
			}
		) {
			Canvas(
				modifier = Modifier
					.fillMaxSize()
					.pointerInput(true) {
						detectTapGestures(onTap = { position ->
							val line = Line(
								start = position,
								end = position,
								strokeWidth = scratchLineWidth.toPx()
							)
							totalScratchedArea.floatValue += line.calculateArea()
							scratchLines.add(line)
							val ratio = (totalScratchedArea.floatValue / canvasArea.floatValue).coerceIn(0f, 1f)
							onScratchRatioChanged(ratio)
						})
					}
					.pointerInput(true) {
						detectDragGestures { change, dragAmount ->
							change.consume()
							val line = Line(
								start = change.position - dragAmount,
								end = change.position,
								strokeWidth = scratchLineWidth.toPx()
							)
							totalScratchedArea.floatValue += line.calculateArea()
							scratchLines.add(line)
							val ratio = (totalScratchedArea.floatValue / canvasArea.floatValue).coerceIn(0f, 1f)
							onScratchRatioChanged(ratio)
						}
					}
			) {
				val maxCanvasArea = size.width * size.height
				if (maxCanvasArea > 0f) {
					canvasArea.floatValue = maxCanvasArea
				}
				if (!isScratched && totalScratchedArea.floatValue / maxCanvasArea < scratchingThresholdPercentage) {

					drawRect(color = overlayColor)
					scratchLines.forEach { line ->
						drawLine(
							color = Color.Transparent,
							start = line.start,
							end = line.end,
							strokeWidth = line.strokeWidth,
							cap = scratchLineCap,
							blendMode = BlendMode.Clear
						)
					}
				} else {
					if (totalScratchedArea.floatValue > 0) {
						if (!isScratched) {
							onScratchComplete()
						}
					}
				}
			}
		}
	}
}

private data class Line(
	val start: Offset,
	val end: Offset,
	val strokeWidth: Float
) {
	fun calculateArea(): Float {
		val lineLength = calculateLength()
		return lineLength * strokeWidth
	}

	private fun calculateLength(): Float {
		return sqrt((end.x - start.x).pow(2) + (end.y - start.y).pow(2))
	}
}


