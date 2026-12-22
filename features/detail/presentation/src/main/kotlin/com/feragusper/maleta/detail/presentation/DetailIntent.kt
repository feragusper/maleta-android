package com.feragusper.maleta.detail.presentation

sealed interface DetailIntent {
    data object RetryClicked : DetailIntent
}
