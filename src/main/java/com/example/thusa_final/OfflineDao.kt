package com.example.thusa_final

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface OfflineDao {
    @Insert
    suspend fun insertSOS(sos: LocalSOS)

    @Insert
    suspend fun insertReport(report: LocalReport)

    @Query("SELECT * FROM pending_sos WHERE synced = 0")
    suspend fun getUnsyncedSOS(): List<LocalSOS>

    @Query("SELECT * FROM pending_report WHERE synced = 0")
    suspend fun getUnsyncedReports(): List<LocalReport>

    @Query("UPDATE pending_sos SET synced = 1 WHERE id = :id")
    suspend fun markSOSSynced(id: String)

    @Query("UPDATE pending_report SET synced = 1 WHERE id = :id")
    suspend fun markReportSynced(id: String)

}