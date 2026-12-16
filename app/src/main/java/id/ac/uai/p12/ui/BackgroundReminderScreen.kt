package id.ac.uai.p12.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BackgroundReminderScreen(
    onBack: () -> Unit,
    viewModel: ReminderViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Cek ulang izin setiap kembali ke layar (mis. setelah ubah izin di Settings).
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.refreshPermission() }

    // Izin diminta SETELAH pengguna menekan tombol, bukan saat startup.
    // Apa pun hasilnya (grant/deny), pekerjaan tetap dijadwalkan.
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        viewModel.onPermissionResult(granted)
        viewModel.schedule()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Background Reminder") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Sinkronisasi Daftar Buku",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                "Pekerjaan dijalankan oleh WorkManager setelah jeda (delay). " +
                    "Delay hanya jaminan minimum: waktu eksekusi TIDAK eksak karena " +
                    "dipengaruhi sistem Android (Doze, baterai, constraint).",
                style = MaterialTheme.typography.bodySmall
            )

            // --- Status izin ---
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp)) {
                    Text("Izin notifikasi", style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (state.permissionGranted) "Diberikan"
                        else "Belum diberikan / ditolak (pekerjaan tetap berjalan, tanpa notifikasi)"
                    )
                }
            }

            // --- Pengaturan ---
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Pengaturan", style = MaterialTheme.typography.titleSmall)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Delay:", Modifier.padding(end = 8.dp))
                        listOf(10L, 30L, 60L).forEach { sec ->
                            val selected = state.delaySeconds == sec
                            if (selected) {
                                Button(
                                    onClick = { viewModel.setDelaySeconds(sec) },
                                    enabled = !state.isActive,
                                    modifier = Modifier.padding(start = 4.dp)
                                ) { Text("${sec}s") }
                            } else {
                                OutlinedButton(
                                    onClick = { viewModel.setDelaySeconds(sec) },
                                    enabled = !state.isActive,
                                    modifier = Modifier.padding(start = 4.dp)
                                ) { Text("${sec}s") }
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Butuh jaringan (constraint)")
                        Switch(
                            checked = state.requireNetwork,
                            onCheckedChange = viewModel::setRequireNetwork,
                            enabled = !state.isActive
                        )
                    }
                }
            }

            // --- Tombol aksi ---
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        val needsAsk = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !state.permissionGranted
                        if (needsAsk) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            viewModel.schedule()
                        }
                    }
                ) { Text("Jadwalkan") }

                OutlinedButton(
                    onClick = viewModel::cancel,
                    enabled = state.isActive
                ) { Text("Batalkan") }
            }

            state.message?.let {
                Text(it, color = MaterialTheme.colorScheme.error)
            }

            // --- Status WorkInfo ---
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Status pekerjaan", style = MaterialTheme.typography.titleSmall)
                    Text(
                        statusLabel(state.status),
                        style = MaterialTheme.typography.headlineSmall
                    )
                    if (state.status == ReminderStatus.RUNNING) {
                        LinearProgressIndicator(
                            progress = { state.progress / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("${state.progress}%")
                    }
                    if (state.status == ReminderStatus.BLOCKED ||
                        (state.status == ReminderStatus.ENQUEUED && state.requireNetwork)
                    ) {
                        Text(
                            "Menunggu delay dan/atau jaringan tersedia.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    if (state.status == ReminderStatus.SUCCEEDED) {
                        Text(
                            if (state.notified == true) "Notifikasi terkirim."
                            else "Selesai tanpa notifikasi (izin ditolak / notifikasi dimatikan). " +
                                "Hasil tetap tercatat di sini."
                        )
                    }
                }
            }

            // --- Data lokal ---
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        "Daftar buku lokal (${state.books.size})",
                        style = MaterialTheme.typography.titleSmall
                    )
                    state.books.forEach { Text("• $it") }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Sinkronisasi terakhir: ${state.lastSync ?: "belum pernah"}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    TextButton(onClick = viewModel::resetData, enabled = !state.isActive) {
                        Text("Reset data uji")
                    }
                }
            }
        }
    }
}

private fun statusLabel(status: ReminderStatus): String = when (status) {
    ReminderStatus.IDLE -> "IDLE (belum dijadwalkan)"
    ReminderStatus.ENQUEUED -> "ENQUEUED (menunggu jadwal)"
    ReminderStatus.RUNNING -> "RUNNING (sedang diproses)"
    ReminderStatus.SUCCEEDED -> "SUCCEEDED (berhasil)"
    ReminderStatus.FAILED -> "FAILED (gagal)"
    ReminderStatus.CANCELLED -> "CANCELLED (dibatalkan)"
    ReminderStatus.BLOCKED -> "BLOCKED (menunggu constraint)"
}
