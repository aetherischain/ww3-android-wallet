package com.brainwallet.ui.screens.unlock

import com.brainwallet.constants.BWConstants.BW_PIN_LENGTH

data class UnLockState(
    val passcode: List<Int> = List(BW_PIN_LENGTH) { -1 },
    val biometricEnabled: Boolean = false,
    val iso: String = "USD",
    val formattedCurrency: String = "",
    val isUpdatePin: Boolean = false,
    val formattedVersion: String = ""
)

fun UnLockState.isPasscodeFilled(): Boolean = passcode.all { it > -1 }

// todo
