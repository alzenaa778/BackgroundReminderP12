package id.ac.uai.p12.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import id.ac.uai.p12.data.BookRepository
import id.ac.uai.p12.notification.NotificationHelper
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay

/**
 * Pekerjaan tertunda: simulasi sinkronisasi daftar buku ke data lokal,
 * lalu mengirim notifikasi jika izin diberikan. Hasil tetap tercatat
 * di WorkInfo (outputData) walau notifikasi tidak muncul.
 */
class BookSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            setProgress(workDataOf(KEY_PROGRESS to 0))

            // Simulasi proses (5 langkah x 2 detik).
            for (step in 1..STEPS) {
                delay(STEP_DELAY_MS)
                setProgress(workDataOf(KEY_PROGRESS to step * 100 / STEPS))
            }

            val total = BookRepository(applicationContext).simulateSync()
            val notified = NotificationHelper.showSyncDone(applicationContext, total)
            Log.d(TAG, "Sinkronisasi selesai. total=$total notified=$notified")

            Result.success(
                workDataOf(
                    KEY_TOTAL_BOOKS to total,
                    KEY_NOTIFIED to notified
                )
            )
        } catch (e: CancellationException) {
            throw e // jangan ditelan: WorkManager perlu tahu pekerjaan dibatalkan
        } catch (e: Exception) {
            Log.e(TAG, "Sinkronisasi gagal: ${e.javaClass.simpleName}")
            Result.failure()
        }
    }

    companion object {
        const val TAG = "BookSyncWorker"
        const val KEY_PROGRESS = "progress"
        const val KEY_TOTAL_BOOKS = "total_books"
        const val KEY_NOTIFIED = "notified"
        private const val STEPS = 5
        private const val STEP_DELAY_MS = 2_000L
    }
}
