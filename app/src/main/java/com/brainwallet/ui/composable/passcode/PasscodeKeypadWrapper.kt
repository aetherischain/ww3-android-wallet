package com.brainwallet.ui.composable.passcode
import androidx.compose.runtime.Composable

@Composable
fun PasscodeKeypadWrapper(
    onDelete: () -> Unit,
    onDigitPressed: (digit: Int, isValidPin: (String) -> Boolean) -> Unit,
    onValidatePin: (String) -> Boolean,
    showBiometric: Boolean = false,
    onBiometric: () -> Unit = {},
) {
    PasscodeKeypad(showBiometric = showBiometric) { passcodeKeypadEvent ->
        when (passcodeKeypadEvent) {
            PasscodeKeypadEvent.OnDelete -> onDelete()
            PasscodeKeypadEvent.OnBiometric -> onBiometric()
            is PasscodeKeypadEvent.OnPressed -> onDigitPressed(
                passcodeKeypadEvent.digit,
                onValidatePin,
            )
        }
    }
}
