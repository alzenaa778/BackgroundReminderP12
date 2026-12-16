package id.ac.uai.p12.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Pembungkus WorkManager. UI/ViewModel tidak perlu tahu detail WorkRequest.
 *
 * ExistingWorkPolicy.KEEP dipilih agar tap ganda pada tombol "Jadwalkan" tidak
 * membuat pekerjaan duplikat: selama pekerjaan dengan nama unik yang sama
 * masih ENQUEUED/RUNNING, permintaan baru diabaikan.
 *
 * Catatan: setInitialDelay hanya menjamin pekerjaan TIDAK berjalan lebih awal.
 * Waktu eksekusi tidak eksak karena dipengaruhi Doze, baterai, dan constraint.
 */
class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun schedule(delaySeconds: Long, requireNetwork: Boolean) {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(
                if (requireNetwork) NetworkType.CONNECTED else NetworkType.NOT_REQUIRED
            )
            .build()

        val request = OneTimeWorkRequestBuilder<BookSyncWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setConstraints(constraints)
            .addTag(TAG)
            .build()

        workManager.enqueueUniqueWork(UNIQUE_WORK_NAME, ExistingWorkPolicy.KEEP, request)
    }

    fun cancel() {
        workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
    }

    /** WorkInfo terbaru untuk pekerjaan unik ini (null jika belum pernah dijadwalkan). */
    fun observeLatest(): Flow<WorkInfo?> =
        workManager.getWorkInfosForUniqueWorkFlow(UNIQUE_WORK_NAME).map { it.lastOrNull() }

    companion object {
        const val UNIQUE_WORK_NAME = "book_sync_reminder"
        const val TAG = "book_sync"
    }
}
