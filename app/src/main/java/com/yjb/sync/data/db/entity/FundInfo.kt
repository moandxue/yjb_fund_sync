package com.yjb.sync.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 基金信息表
 */
@Entity(tableName = "fund_info")
data class FundInfo(
    @PrimaryKey
    val code: String,       // 基金代码
    val name: String,       // 基金名称（缩写）
    val fullName: String,   // 基金全称
    val type: String        // 基金类型
)
