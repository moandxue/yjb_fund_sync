package com.yjb.sync.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 交易记录表
 */
@Entity(tableName = "transaction_record")
data class TransactionRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val fundName: String,           // 基金名称
    val fundCode: String? = null,   // 基金代码（通过数据库匹配获取）
    val transactionTime: String,    // 交易时间
    val isBefore3pm: Boolean,       // 是否在15点前
    val amount: Double,             // 交易金额
    val transactionType: String,    // 交易行为：买入、取出、转换、定投
    val status: String = "未处理",   // 处理状态：未处理、已处理、处理失败
    val accountName: String,        // 账户名称
    val failReason: String? = null  // 失败原因
)
