package id.ac.uai.p12.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.WorkInfo
import id.ac.uai.p12.data.BookRepository
import id.ac.uai.p12.notification.NotificationHelper
import id.ac.uai.p12.work.BookSyncWorker
import id.ac.uai.p12.work.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ReminderStatus { IDLE, ENQUEUED, RUNNING, SUCCEEDED, FAILED, CANCELLED, BLOCKED }

data class ReminderUiState(
    val status: ReminderStatus = ReminderStatus.IDLE,
    val progress: Int = 0,
    val delaySeconds: Long = 10,
    val requireNetwork: Boolean = false,
    val permissionGranted: Boolean = false,
    val notified: Boolean? = null,
    val books: List<String> = emptyList(),
    val lastSync: String? = null,
    val message: String? = null
) {
    val isActive: Boolean
        get() = status == ReminderStatus.ENQUEUED ||
            status == ReminderStatus.RUNNING ||
            status == ReminderStatus.BLOCKED
}

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val scheduler = ReminderScheduler(application)
    private val repository = BookRepository(application)

    private val _uiState = MutableStateFlow(
        ReminderUiState(
            books = repository.getBooks(),
            lastSync = repository.getLastSync(),
            permissionGranted = NotificationHelper.hasPermission(application)
        )
    )
    val uiState: StateFlow<ReminderUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            scheduler.observeLatest().collect { info -> onWorkInfo(info) }
        }
    }

    private fun onWorkInfo(info: WorkInfo?) {
        if (info == null) return
        _uiState.update { current ->
            val status = when (info.state) {
                WorkInfo.State.ENQUEUED -> ReminderStatus.ENQUEUED
                WorkInfo.State.RUNNING -> ReminderStatus.RUNNING
                WorkInfo.State.SUCCEEDED -> ReminderStatus.SUCCEEDED
                WorkInfo.State.FAILED -> ReminderStatus.FAILED
                WorkInfo.State.CANCELLED -> ReminderStatus.CANCELLED
                WorkInfo.State.BLOCKED -> ReminderStatus.BLOCKED
            }
            val finished = info.state.isFinished
            current.copy(
                status = status,
                progress = if (info.state == WorkInfo.State.RUNNING) {
                    info.progress.getInt(BookSyncWorker.KEY_PROGRESS, 0)
                } else if (info.state == WorkInfo.State.SUCCEEDED) {
                    100
                } else {
                    0
                },
                notified = if (info.state == WorkInfo.State.SUCCEEDED) {
                    info.outputData.getBoolean(BookSyncWorker.KEY_NOTIFIED, false)
                } else {
                    null
                },
                books = if (finished) repository.getBooks() else current.books,
                lastSync = if (finished) repository.getLastSync() else current.lastSync
            )
        }
    }

    fun onPermissionResult(granted: Boolean) {
        _uiState.update { it.copy(permissionGranted = granted) }
    }

    /** Dipanggil saat layar kembali aktif (mis. setelah pengguna mengubah izin di Settings). */
    fun refreshPermission() {
        val granted = NotificationHelper.hasPermission(getApplication())
        _uiState.update { it.copy(permissionGranted = granted) }
    }

    fun setRequireNetwork(value: Boolean) {
        _uiState.update { it.copy(requireNetwork = value) }
    }

    fun setDelaySeconds(value: Long) {
        _uiState.update { it.copy(delaySeconds = value) }
    }

    fun schedule() {
        val state = _uiState.value
        if (state.isActive) {
            // Pengaman tambahan di UI; keunikan sebenarnya dijamin ExistingWorkPolicy.KEEP.
            _uiState.update { it.copy(message = "Pekerjaan sudah dijadwalkan, tap ganda diabaikan.") }
            scheduler.schedule(state.delaySeconds, state.requireNetwork) // tetap KEEP
            return
        }
        scheduler.schedule(state.delaySeconds, state.requireNetwork)
        _uiState.update { it.copy(message = null) }
    }

    fun cancel() {
        scheduler.cancel()
        _uiState.update { it.copy(message = null) }
    }

    fun resetData() {
        repository.reset()
        _uiState.update {
            it.copy(books = repository.getBooks(), lastSync = repository.getLastSync())
        }
    }
}
