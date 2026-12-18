package com.arjun.visitlog

import android.app.Application
import androidx.room.Room
import com.arjun.visitlog.data.VisitDatabase
import com.arjun.visitlog.sync.FakeVisitApi
import com.arjun.visitlog.sync.SyncEngine

/** Holds the few objects shared by the screens and the sync worker. */
class VisitLogApp : Application() {

    private val database by lazy {
        Room.databaseBuilder(this, VisitDatabase::class.java, "visits.db").build()
    }
    val visitDao by lazy { database.visitDao() }
    val api by lazy { FakeVisitApi() }
    val syncEngine by lazy { SyncEngine(visitDao, api) }
}
