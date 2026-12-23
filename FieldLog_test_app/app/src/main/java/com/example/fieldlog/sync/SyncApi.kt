package com.example.fieldlog.sync

import com.example.fieldlog.data.Visit

interface SyncApi {
    suspend fun upload(visit: Visit): Boolean
}