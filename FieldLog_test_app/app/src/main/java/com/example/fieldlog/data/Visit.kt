package com.example.fieldlog.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visits")
data class Visit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val shopName: String,
    val outcome: Outcome,
    val note: String,
    val createdAt: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
