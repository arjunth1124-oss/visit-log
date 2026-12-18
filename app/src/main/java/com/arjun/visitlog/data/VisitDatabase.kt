package com.arjun.visitlog.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.Query
import androidx.room.RoomDatabase
import com.arjun.visitlog.sync.VisitStore
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao : VisitStore {

    @Insert
    suspend fun insert(visit: Visit)

    @Query("SELECT * FROM visits WHERE createdAt >= :dayStart ORDER BY createdAt DESC")
    fun visitsSince(dayStart: Long): Flow<List<Visit>>

    // Counts every day, not just today, so an old unsynced visit is never hidden.
    @Query("SELECT COUNT(*) FROM visits WHERE syncStatus != 'SYNCED'")
    fun unsyncedCount(): Flow<Int>

    @Query("SELECT * FROM visits WHERE syncStatus != 'SYNCED' ORDER BY createdAt ASC")
    override suspend fun unsynced(): List<Visit>

    @Query("UPDATE visits SET syncStatus = 'SYNCED' WHERE id = :id")
    override suspend fun markSynced(id: String)

    // The extra check stops a late failure from overwriting a success.
    @Query("UPDATE visits SET syncStatus = 'FAILED' WHERE id = :id AND syncStatus != 'SYNCED'")
    override suspend fun markFailed(id: String)
}

@Database(entities = [Visit::class], version = 1, exportSchema = false)
abstract class VisitDatabase : RoomDatabase() {
    abstract fun visitDao(): VisitDao
}
