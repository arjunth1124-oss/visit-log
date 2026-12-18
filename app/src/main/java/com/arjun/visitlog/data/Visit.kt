package com.arjun.visitlog.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

enum class Outcome(val label: String) {
    ORDER_PLACED("Order placed"),
    NO_ORDER("No order"),
    FOLLOW_UP("Follow up"),
    SHOP_CLOSED("Shop closed"),
}

/**
 * There is no SYNCING state on purpose. If it were saved and the app died mid-request,
 * the visit would be stuck on "syncing" with nothing to move it on.
 */
enum class SyncStatus { PENDING, FAILED, SYNCED }

@Entity(tableName = "visits")
data class Visit(
    // Created on the phone, so a visit sent twice carries the same ID both times.
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val shopName: String,
    val outcome: Outcome,
    val note: String,
    val createdAt: Long,
    val syncStatus: SyncStatus = SyncStatus.PENDING,
)
