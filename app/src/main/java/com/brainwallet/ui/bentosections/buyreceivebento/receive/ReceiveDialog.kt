@file:OptIn(ExperimentalMaterial3Api::class, FlowPreview::class)

package com.brainwallet.ui.bentosections.buyreceivebento.receive

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.AssistChip
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.brainwallet.R
import com.brainwallet.constants.bentoBorderWidth
import com.brainwallet.data.model.AppSetting
import com.brainwallet.data.model.getFormattedText
import com.brainwallet.data.model.isCustom
import com.brainwallet.navigation.MoonPayWidgetLauncher
import com.brainwallet.navigation.MoonPayWidgetLauncherViewModel
import com.brainwallet.navigation.UiEffect
import com.brainwallet.ui.LoadingState
import com.brainwallet.ui.composable.MoonpayBuyButton
import com.brainwallet.ui.composable.VerticalWheelPicker
import com.brainwallet.ui.composable.WheelPickerState
import com.brainwallet.ui.composable.rememberWheelPickerState
import com.brainwallet.ui.theme.BrainwalletAppTheme
import com.brainwallet.ui.theme.DesignTheme
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import org.koin.compose.viewmodel.koinViewModel
import timber.log.Timber
import com.brainwallet.ui.composable.WheelPickerFocusVertical

@Composable
fun ReceiveDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReceiveDialogViewModel = koinViewModel(),
    moonPayWidgetLauncherViewModel: MoonPayWidgetLauncherViewModel = koinViewModel()
) {
    val state by viewModel.state.collectAsState()
    val loadingState by viewModel.loadingState.collectAsState()
    val appSetting by viewModel.appSetting.collectAsState()
    val context = LocalContext.current
    val wheelPickerFiatCurrencyState = rememberWheelPickerState(0)
    LaunchedEffect(Unit) {
        viewModel.onEvent(ReceiveDialogEvent.OnLoad(context))
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is UiEffect.ShowMessage -> Toast.makeText(
                    context,
                    effect.message,
                    Toast.LENGTH_SHORT
                ).show()

                else -> Unit
            }
        }
    }
    // Set the initial index to the selected fiat currency
    LaunchedEffect(Unit) {
        delay(500)
        wheelPickerFiatCurrencyState.scrollToIndex(state.getSelectedFiatCurrencyIndex())
    }
    // Listen for changes in the selected fiat currency index
    LaunchedEffect(wheelPickerFiatCurrencyState) {
        snapshotFlow { wheelPickerFiatCurrencyState.currentIndex }
            .filter { it > -1 }
            .distinctUntilChanged()
            .debounce(700)
            .collect {
                Timber.i("wheelPickerFiatCurrencyState: currentIndex $it")

                viewModel.onEvent(ReceiveDialogEvent.OnFiatCurrencyChange(state.fiatCurrencies[it]))
            }
    }
    ReceiveDialog(
        state = state,
        loadingState = loadingState,
        modifier = modifier,
        appSetting = appSetting,
        wheelPickerFiatCurrencyState = wheelPickerFiatCurrencyState,
        onDismissRequest = onDismissRequest,
        onMoonPayLaunch = moonPayWidgetLauncherViewModel::launch,
        onEvent = viewModel::onEvent
    )
    MoonPayWidgetLauncher(
        viewModel = moonPayWidgetLauncherViewModel,
        onResult = onDismissRequest
    )
}

@Composable
private fun ReceiveDialog(
    state: ReceiveDialogState,
    modifier: Modifier = Modifier,
    appSetting: AppSetting = AppSetting(),
    loadingState: LoadingState = LoadingState(),
    wheelPickerFiatCurrencyState: WheelPickerState = rememberWheelPickerState(0),
    onDismissRequest: () -> Unit = {},
    onMoonPayLaunch: (Map<String, String>) -> Unit = {},
    onEvent: (ReceiveDialogEvent) -> Unit = {}
) {
    val context = LocalContext.current
    val isDark = appSetting.isDarkMode
    val surfaceColor = if (isDark) com.brainwallet.ui.theme.ww3SurfaceDark else Color.White
    val borderColor = if (isDark) com.brainwallet.ui.theme.ww3BorderDark else com.brainwallet.ui.theme.ww3BorderLight
    val primaryText = if (isDark) com.brainwallet.ui.theme.ww3TextPrimary else Color(0xFF0E1117)
    val secondaryText = if (isDark) com.brainwallet.ui.theme.ww3TextMuted else Color(0xFF64748B)
    val accent = if (isDark) com.brainwallet.ui.theme.ww3Emerald else com.brainwallet.ui.theme.ww3EmeraldDark

    Box(
        modifier = modifier
            .background(
                color = surfaceColor,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
            )
            .border(
                width = 1.dp,
                color = borderColor,
                shape = androidx.compose.foundation.shape.RoundedCornerShape(22.dp)
            )
            .padding(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "PRIMEȘTE WW3",
                    style = DesignTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = primaryText
                    )
                )
                IconButton(
                    modifier = Modifier.testTag("buttonClose"),
                    onClick = onDismissRequest
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = stringResource(R.string.AccessibilityLabels_close),
                        tint = secondaryText
                    )
                }
            }

            Box(
                modifier = Modifier
                    .background(Color.White, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                state.qrBitmap?.asImageBitmap()?.let { imageBitmap ->
                    Image(
                        modifier = Modifier.size(200.dp),
                        bitmap = imageBitmap,
                        contentDescription = "QR WW3",
                        colorFilter = ColorFilter.tint(Color.Black)
                    )
                } ?: Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color(0xFFE2E8F0))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (isDark) com.brainwallet.ui.theme.ww3BgDark else Color(0xFFF1F5F9),
                        androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                    )
                    .border(
                        1.dp,
                        borderColor,
                        androidx.compose.foundation.shape.RoundedCornerShape(14.dp)
                    )
                    .padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "ADRESA TA WAYA WOLF COIN V3",
                    style = DesignTheme.typography.labelSmall.copy(color = secondaryText)
                )
                Text(
                    text = state.address.ifBlank { "Se încarcă..." },
                    style = DesignTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = primaryText
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                androidx.compose.material3.Button(
                    onClick = {
                        onEvent(ReceiveDialogEvent.OnCopyClick(context))
                        Toast.makeText(context, R.string.Receive_copied, Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                    colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF0A140F)
                    )
                ) {
                    Text("Copiază adresa", fontWeight = FontWeight.Bold)
                }

                androidx.compose.material3.OutlinedButton(
                    onClick = {
                        if (state.address.isNotBlank()) {
                            val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(android.content.Intent.EXTRA_TEXT, state.address)
                            }
                            context.startActivity(android.content.Intent.createChooser(sendIntent, "Distribuie adresa WW3"))
                        }
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp)
                ) {
                    Text("Distribuie", color = primaryText, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun ReceiveDialogPreview() {
    val appSetting = AppSetting(isDarkMode = isSystemInDarkTheme())
    BrainwalletAppTheme(appSetting) {
        ReceiveDialog(
            modifier = Modifier.padding(12.dp),
            state = ReceiveDialogState(),
            appSetting = appSetting
        )
    }
}
