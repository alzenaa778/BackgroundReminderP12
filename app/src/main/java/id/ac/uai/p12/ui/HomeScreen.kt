package id.ac.uai.p12.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * PLACEHOLDER layar beranda. Pada project asli, JANGAN pakai file ini:
 * pertahankan layar-layar dari P11 dan cukup tambahkan satu destination
 * "reminder" + tombol/menu yang menuju ke sana.
 */
@Composable
fun HomeScreen(onOpenReminder: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Beranda (placeholder P11)", style = MaterialTheme.typography.titleLarge)
        Button(onClick = onOpenReminder) { Text("Buka Background Reminder") }
    }
}
