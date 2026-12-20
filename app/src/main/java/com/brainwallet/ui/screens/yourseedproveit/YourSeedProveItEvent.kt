package com.brainwallet.ui.screens.yourseedproveit

sealed class YourSeedProveItEvent {
    data class OnLoad(
        val seedWords: List<String>
    ) : YourSeedProveItEvent()

    data class OnWordTyped(
        val index: Int,
        val word: String
    ) : YourSeedProveItEvent()

    data class OnDropSeedWordItem(
        val index: Int,
        val expectedWord: String,
        val actualWord: String
    ) : YourSeedProveItEvent()

    object OnGameAndSync : YourSeedProveItEvent()

    object OnCompletedPaperKey : YourSeedProveItEvent()

    object OnClear : YourSeedProveItEvent()
}
