package com.offplay.presentation.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.offplay.R
import com.offplay.utils.AppColors

@Composable
fun LibraryScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Black),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.nav_library),
            style = MaterialTheme.typography.titleLarge,
            color = AppColors.TextPrimary
        )
    }
}
