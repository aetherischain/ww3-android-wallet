package com.grunt.brainwallet.iap.export.transactions.presentation.model

import androidx.compose.runtime.Immutable

@Immutable
data class ExportedTransaction(
    val timeStamp: Long,
    val blockHeight: Int,
    val txHashReversed: String,
    val sent: Long,
    val received: Long,
    val fee: Long,
    val to: List<String>,
)
