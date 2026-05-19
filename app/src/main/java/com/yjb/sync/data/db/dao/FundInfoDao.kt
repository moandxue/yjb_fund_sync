package com.yjb.sync.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.yjb.sync.data.db.entity.FundInfo

@Dao
interface FundInfoDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(funds: List<FundInfo>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(fund: FundInfo)

    @Query("SELECT * FROM fund_info WHERE name LIKE '%' || :name || '%' OR fullName LIKE '%' || :name || '%'")
    suspend fun searchByName(name: String): List<FundInfo>

    @Query("SELECT * FROM fund_info WHERE code = :code")
    suspend fun getByCode(code: String): FundInfo?

    @Query("SELECT COUNT(*) FROM fund_info")
    suspend fun getCount(): Int

    @Query("DELETE FROM fund_info")
    suspend fun deleteAll()
}
