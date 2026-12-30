package com.example.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.seed.CricketStudioCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        TemplateEntity::class,
        ProjectEntity::class,
        JobEntity::class,
        ReportEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun templateDao(): TemplateDao
    abstract fun projectDao(): ProjectDao
    abstract fun jobDao(): JobDao
    abstract fun reportDao(): ReportDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "cricketmotion_studio.db",
                ).build().also { db ->
                    INSTANCE = db
                    CoroutineScope(Dispatchers.IO).launch {
                        if (db.templateDao().count() == 0) {
                            db.templateDao().insertAll(CricketStudioCatalog.buildSeedTemplates())
                        }
                    }
                }
            }
    }
}
