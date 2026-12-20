package com.brainwallet.ui.screens.setpasscode

import com.brainwallet.constants.BWConstants.BW_PIN_LENGTH

data class SetPasscodeState(
    val isConfirm: Boolean = false,
    val passcode: List<Int> = List(BW_PIN_LENGTH) { -1 },
    val passcodeConfirm: List<Int> = List(BW_PIN_LENGTH) { -1 },
    val isUpdatePin: Boolean = false,
)

fun SetPasscodeState.isMatchPasscode(): Boolean =
    passcode.isNotEmpty() && passcodeConfirm.isNotEmpty() && passcode == passcodeConfirm

fun SetPasscodeState.isPasscodeFilled(): Boolean = passcode.all { it > -1 } && isConfirm.not()
