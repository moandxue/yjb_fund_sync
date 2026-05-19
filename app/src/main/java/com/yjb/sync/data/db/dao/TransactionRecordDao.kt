package com.yjb.sync.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.yjb.sync.data.db.entity.TransactionRecord

@Dao
interface TransactionRecordDao {

    @Insert
    suspend fun insert(record: TransactionRecord): Long

    @Insert
    suspend fun insertAll(records: List<TransactionRecord>): List<Long>

    @Update
    suspend fun update(record: TransactionRecord)

    @Query("SELECT * FROM transaction_record WHERE status = :status")
    suspend fun getByStatus(status: String): List<TransactionRecord>

    @Query("SELECT * FROM transaction_record WHERE status = '未处理' ORDER BY id ASC")
    suspend fun getPendingRecords(): List<TransactionRecord>

    @Query("SELECT * FROM transaction_record ORDER BY id DESC")
    suspend fun getAll(): List<TransactionRecord>

    @Query("UPDATE transaction_record SET status = :status, failReason = :reason WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String, reason: String? = null)

    @Query("UPDATE transaction_record SET fundCode = :fundCode WHERE id = :id")
    suspend fun updateFundCode(id: Long, fundCode: String)

    @Query("DELETE FROM transaction_record")
    suspend fun deleteAll()

    @Query("SELECT COUNT(*) FROM transaction_record WHERE status = :status")
    suspend fun getCountByStatus(status: String): Int
}
