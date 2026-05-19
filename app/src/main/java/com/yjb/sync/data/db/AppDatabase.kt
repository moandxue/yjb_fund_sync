package com.yjb.sync.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.yjb.sync.data.db.dao.FundInfoDao
import com.yjb.sync.data.db.dao.TransactionRecordDao
import com.yjb.sync.data.db.entity.FundInfo
import com.yjb.sync.data.db.entity.TransactionRecord

@Database(
    entities = [FundInfo::class, TransactionRecord::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun fundInfoDao(): FundInfoDao
    abstract fun transactionRecordDao(): TransactionRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "yjb_sync.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
