package com.grunt.brainwallet.iap.trustednode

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
import androidx.compose.ui.unit.dp

@Composable
fun TrustedLTCNodeSheet(
    onPurchased: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "WW3 Trusted Node", color = Color.White)
        Button(
            onClick = onPurchased,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2EE58A),
                contentColor = Color(0xFF0E1117)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "Configure Node")
        }
    }
}
