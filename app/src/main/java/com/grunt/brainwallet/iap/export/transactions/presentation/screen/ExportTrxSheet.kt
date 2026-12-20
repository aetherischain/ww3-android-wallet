package com.grunt.brainwallet.iap.export.transactions.presentation.screen

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.grunt.brainwallet.core.presentation.theme.BrainwalletTheme
import com.grunt.brainwallet.iap.export.transactions.presentation.model.ExportedTransaction
import kotlinx.collections.immutable.PersistentList

@Composable
fun ExportTrxSheet(
    transactions: PersistentList<ExportedTransaction>,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Export ${transactions.size} transactions (CSV)",
            color = BrainwalletTheme.colors.content
        )
        Button(
            onClick = {
                val csv = buildString {
                    appendLine("timestamp,blockHeight,txid,sent,received,fee,to")
                    transactions.forEach { tx ->
                        appendLine("${tx.timeStamp},${tx.blockHeight},${tx.txHashReversed},${tx.sent},${tx.received},${tx.fee},\"${tx.to.joinToString(";")}\"")
                    }
                }
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/csv"
                    putExtra(Intent.EXTRA_TEXT, csv)
                }
                context.startActivity(Intent.createChooser(shareIntent, "Export WW3 Transactions"))
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2EE58A),
                contentColor = Color(0xFF0E1117)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Share CSV")
        }
    }
}
