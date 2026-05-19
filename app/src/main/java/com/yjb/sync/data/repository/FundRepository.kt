package com.yjb.sync.data.repository

import com.yjb.sync.data.db.dao.FundInfoDao
import com.yjb.sync.data.db.dao.TransactionRecordDao
import com.yjb.sync.data.db.entity.FundInfo
import com.yjb.sync.data.db.entity.TransactionRecord

/**
 * 数据仓库 - 统一管理数据访问
 * 将在步骤4中实现基金数据同步逻辑
 */
class FundRepository(
    private val fundInfoDao: FundInfoDao,
    private val transactionRecordDao: TransactionRecordDao
) {

    // --- 基金信息 ---

    suspend fun getFundCount(): Int = fundInfoDao.getCount()

    suspend fun searchFundByName(name: String): List<FundInfo> = fundInfoDao.searchByName(name)

    suspend fun getFundByCode(code: String): FundInfo? = fundInfoDao.getByCode(code)

    suspend fun insertFunds(funds: List<FundInfo>) = fundInfoDao.insertAll(funds)

    // --- 交易记录 ---

    suspend fun insertRecords(records: List<TransactionRecord>): List<Long> =
        transactionRecordDao.insertAll(records)

    suspend fun getPendingRecords(): List<TransactionRecord> =
        transactionRecordDao.getPendingRecords()

    suspend fun getAllRecords(): List<TransactionRecord> =
        transactionRecordDao.getAll()

    suspend fun updateRecordStatus(id: Long, status: String, reason: String? = null) =
        transactionRecordDao.updateStatus(id, status, reason)

    suspend fun updateRecordFundCode(id: Long, fundCode: String) =
        transactionRecordDao.updateFundCode(id, fundCode)
}
