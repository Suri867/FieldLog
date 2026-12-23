package com.example.fieldlog.sync

import com.example.fieldlog.data.VisitRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SyncManager(
    private val repo: VisitRepository,
    private val api: SyncApi,
    private val scope: CoroutineScope,
    private val sleeper: suspend (Long) -> Unit = { delay(it) }
) {
    private var job: Job? = null
    @Volatile private var running = false

    fun trigger() {
        if (running) return
        running = true
        job = scope.launch(Dispatchers.IO) {
            var attempt = 0
            while (attempt < MAX_ATTEMPTS) {
                if (syncOnce()) { running = false; return@launch }
                attempt++
                sleeper(BASE_DELAY_MS * (1L shl (attempt - 1)))
            }
            running = false
        }
    }

    suspend fun syncOnce(): Boolean = withContext(Dispatchers.IO) {
        for (visit in repo.unsynced()) {
            if (!api.upload(visit)) return@withContext false
            repo.markSynced(visit.id)
        }
        true
    }

    companion object {
        const val MAX_ATTEMPTS = 4
        const val BASE_DELAY_MS = 1_000L
    }
}