@file:OptIn(ExperimentalMaterial3Api::class)

package com.brainwallet.ui.screens.yourseedproveit

import android.media.MediaPlayer
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.R
import com.brainwallet.navigation.OnNavigate
import com.brainwallet.navigation.UiEffect
import com.brainwallet.ui.composable.BrainwalletScaffold
import com.brainwallet.ui.composable.BrainwalletTopAppBar
import com.brainwallet.ui.theme.DesignTheme
import com.brainwallet.ui.theme.IBMPlexSans
import com.brainwallet.ui.theme.ww3BorderDark
import com.brainwallet.ui.theme.ww3BorderLight
import com.brainwallet.ui.theme.ww3Emerald
import com.brainwallet.ui.theme.ww3EmeraldDark
import com.brainwallet.ui.theme.ww3Red
import com.brainwallet.ui.theme.ww3SurfaceDark
import com.brainwallet.ui.theme.ww3SurfaceLight
import com.brainwallet.ui.theme.ww3TextMuted
import org.koin.compose.koinInject

@Composable
fun YourSeedProveItScreen(
    onNavigate: OnNavigate,
    seedWords: List<String>,
    viewModel: YourSeedProveItViewModel = koinInject()
) {
    val state by viewModel.state.collectAsState()
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current
    val coinAudioPlayer = remember { MediaPlayer.create(context, R.raw.coinflip) }

    LaunchedEffect(Unit) {
        viewModel.onEvent(YourSeedProveItEvent.OnLoad(seedWords))
        viewModel.uiEffect.collect { effect ->
            when (effect) {
                is UiEffect.Navigate -> onNavigate.invoke(effect)
                else -> Unit
            }
        }
    }

    LaunchedEffect(state.orderCorrected) {
        if (state.orderCorrected) {
            runCatching { coinAudioPlayer.start() }
            viewModel.onEvent(YourSeedProveItEvent.OnCompletedPaperKey)
        }
    }

    val isDark = DesignTheme.colors.background == com.brainwallet.ui.theme.ww3BgDark
    val surfaceColor = if (isDark) ww3SurfaceDark else ww3SurfaceLight
    val defaultBorder = if (isDark) ww3BorderDark else ww3BorderLight
    val secondaryText = if (isDark) ww3TextMuted else Color(0xFF64748B)
    val accent = if (isDark) ww3Emerald else ww3EmeraldDark

    BrainwalletScaffold(
        topBar = {
            BrainwalletTopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = { onNavigate.invoke(UiEffect.Navigate.Back()) },
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                }
            )
        },
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DesignTheme.colors.background)
                .padding(paddingValues)
                .imePadding()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (state.orderCorrected) {
                    "Frază confirmată!"
                } else {
                    "Confirmă cuvintele de recuperare"
                },
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontFamily = IBMPlexSans,
                    fontWeight = FontWeight.Bold,
                    color = DesignTheme.colors.content,
                    textAlign = TextAlign.Center
                ),
            )

            Text(
                text = if (state.orderCorrected) {
                    "Toate cele ${state.correctSeedWords.size} cuvinte au fost introduse corect."
                } else {
                    "Scrie pe rând cele ${state.correctSeedWords.size} cuvinte salvate la pasul anterior (cu litere mici, fără spații)."
                },
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = IBMPlexSans,
                    textAlign = TextAlign.Center,
                    color = secondaryText
                )
            )

            Spacer(modifier = Modifier.height(4.dp))

            val total = state.correctSeedWords.size
            val pairs = (0 until total step 2)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                pairs.forEach { rowStart ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (colOffset in 0..1) {
                            val idx = rowStart + colOffset
                            val item = state.correctSeedWords[idx]
                            if (item != null) {
                                val isMatch = item.actual.trim().equals(item.expected.trim(), ignoreCase = true)
                                val showMismatch = item.actual.isNotBlank() &&
                                    !item.expected.trim().startsWith(item.actual.trim(), ignoreCase = true)
                                val borderColor = when {
                                    isMatch -> accent
                                    showMismatch -> ww3Red
                                    else -> defaultBorder
                                }
                                OutlinedTextField(
                                    value = item.actual,
                                    onValueChange = { typed ->
                                        viewModel.onEvent(
                                            YourSeedProveItEvent.OnWordTyped(idx, typed.replace(" ", ""))
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    singleLine = true,
                                    prefix = {
                                        Text(
                                            text = "${idx + 1}. ",
                                            color = secondaryText,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    trailingIcon = if (isMatch) {
                                        {
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    } else {
                                        null
                                    },
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Ascii,
                                        autoCorrectEnabled = false,
                                        imeAction = if (idx < total - 1) ImeAction.Next else ImeAction.Done
                                    ),
                                    keyboardActions = KeyboardActions(
                                        onNext = { focusManager.moveFocus(FocusDirection.Next) },
                                        onDone = { focusManager.clearFocus() }
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedContainerColor = surfaceColor,
                                        unfocusedContainerColor = surfaceColor,
                                        focusedBorderColor = if (isMatch) accent else DesignTheme.colors.info,
                                        unfocusedBorderColor = borderColor,
                                        focusedTextColor = DesignTheme.colors.content,
                                        unfocusedTextColor = DesignTheme.colors.content,
                                        cursorColor = accent
                                    )
                                )
                            } else {
                                Box(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.onEvent(YourSeedProveItEvent.OnClear) },
                    modifier = Modifier.weight(0.4f).height(52.dp),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.clear),
                        color = DesignTheme.colors.content
                    )
                }

                Button(
                    onClick = { viewModel.onEvent(YourSeedProveItEvent.OnGameAndSync) },
                    enabled = state.orderCorrected,
                    modifier = Modifier.weight(0.6f).height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        contentColor = Color(0xFF0A140F),
                        disabledContainerColor = accent.copy(alpha = 0.25f),
                        disabledContentColor = Color(0xFF0A140F).copy(alpha = 0.45f)
                    )
                ) {
                    Text(
                        text = "CONTINUĂ ÎN PORTOFEL",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
