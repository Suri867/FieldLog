package com.example.fieldlog.data

import android.content.Context
import android.os.Build
import androidx.annotation.RequiresApi
import kotlinx.coroutines.flow.Flow

class VisitRepository(context: Context) {
    private val dao = VisitDatabase.get(context).visitDao()

    @RequiresApi(Build.VERSION_CODES.O)
    fun visitsToday(): Flow<List<Visit>> {
        val start = java.time.LocalDate.now()
            .atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        return dao.visitsToday(start)
    }

    suspend fun logVisit(shopName: String, outcome: Outcome, note: String): Long =
        dao.insert(Visit(shopName = shopName, outcome = outcome, note = note))

    suspend fun unsynced(): List<Visit> = dao.unsynced()
    suspend fun markSynced(id: Long) = dao.markSynced(id)
}