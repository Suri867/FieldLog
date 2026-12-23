package com.example.fieldlog.sync

import com.example.fieldlog.data.Visit
import kotlinx.coroutines.delay
import kotlin.random.Random

class FakeSyncApi(
    private val random: Random = Random.Default,
    private val latencyMs: Long = 400
) : SyncApi {
    override suspend fun upload(visit: Visit): Boolean {
        delay(latencyMs)
        return random.nextBoolean()
    }
}