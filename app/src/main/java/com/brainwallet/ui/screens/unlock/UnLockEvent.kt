package com.brainwallet.ui.screens.unlock

import com.brainwallet.constants.BWConstants.BW_PIN_LENGTH

sealed class UnLockEvent {
    data class OnLoad(
        val isUpdatePin: Boolean = false,
        val pinLength: Int = BW_PIN_LENGTH,
        val biometricEnabled: Boolean = false,
    ) : UnLockEvent()
    data class OnPinDigitChange(
        val digit: Int,
        val isValidPin: (String) -> Boolean
    ) : UnLockEvent()
    object OnToggleDarkMode : UnLockEvent()
    object OnQrClicked : UnLockEvent()
    object OnDeletePinDigit : UnLockEvent()
    object OnBiometricSuccess : UnLockEvent()
    object OnClearPin : UnLockEvent()
}
