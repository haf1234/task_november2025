package com.o2.scratchcard.ui.widgets

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

@Composable
fun O2Header(modifier: Modifier = Modifier) {
	Image(
		painter = painterResource(id = com.o2.scratchcard.R.drawable.o2_header),
		contentDescription = null,
		contentScale = ContentScale.Crop,
		modifier = modifier
	)
}


