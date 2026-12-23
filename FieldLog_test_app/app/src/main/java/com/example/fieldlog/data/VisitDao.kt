package com.example.fieldlog.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Insert suspend fun insert(visit: Visit): Long
    @Query("SELECT * FROM visits WHERE createdAt >= :startOfDay ORDER BY createdAt DESC")
    fun visitsToday(startOfDay: Long): Flow<List<Visit>>
    @Query("SELECT * FROM visits WHERE synced = 0")
    suspend fun unsynced(): List<Visit>
    @Query("UPDATE visits SET synced = 1 WHERE id = :id")
    suspend fun markSynced(id: Long)
}