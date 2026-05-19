package com.yjb.sync.data.sync

import com.google.gson.Gson
import com.yjb.sync.data.db.dao.FundInfoDao
import com.yjb.sync.data.db.entity.FundInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import timber.log.Timber
import java.util.concurrent.TimeUnit

/**
 * 基金数据同步器
 * 从东方财富接口下载基金列表并存入数据库
 */
class FundDataSync(private val fundInfoDao: FundInfoDao) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val FUND_LIST_URL = "http://fund.eastmoney.com/js/fundcode_search.js"
    }

    /**
     * 下载并更新基金列表
     * @param onProgress 进度回调 (已处理数, 总数)
     * @return 同步的基金总数
     */
    suspend fun downloadAndUpdateFundList(
        onProgress: ((current: Int, total: Int) -> Unit)? = null
    ): Int = withContext(Dispatchers.IO) {
        Timber.d("Starting fund list download from: $FUND_LIST_URL")

        // 1. 请求基金列表
        val request = Request.Builder()
            .url(FUND_LIST_URL)
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36")
            .header("Referer", "http://fund.eastmoney.com/")
            .build()

        val response = httpClient.newCall(request).execute()
        if (!response.isSuccessful) {
            throw Exception("请求基金列表失败，HTTP 状态码: ${response.code}")
        }

        val jsContent = response.body?.string()
            ?: throw Exception("响应内容为空")

        Timber.d("Downloaded fund list JS, length: ${jsContent.length}")

        // 2. 提取 JSON 部分：var r = [...];
        val jsonStr = jsContent
            .substringAfter("var r = ")
            .substringBefore(";")
            .trim()

        if (jsonStr.isEmpty() || !jsonStr.startsWith("[")) {
            throw Exception("无法解析基金列表数据")
        }

        // 3. 解析 JSON 列表
        // 格式: [["000001","HXCZHH","华夏成长混合","混合型-偏股","HUAXIACHENGZHANGHUNHE"], ...]
        val fundArray = Gson().fromJson(jsonStr, Array<Array<String>>::class.java)
        val totalCount = fundArray.size
        Timber.d("Parsed $totalCount funds from response")

        // 4. 批量入库（每 500 条为一批）
        val batchSize = 500
        var processedCount = 0

        fundArray.toList().chunked(batchSize).forEach { batch ->
            val fundList = batch.mapNotNull { item ->
                if (item.size >= 4) {
                    FundInfo(
                        code = item[0],     // 基金代码
                        name = item[2],     // 基金简称
                        fullName = item[2], // 全称（此接口简称和全称相同）
                        type = item[3]      // 基金类型
                    )
                } else {
                    Timber.w("Invalid fund item: ${item.toList()}")
                    null
                }
            }

            fundInfoDao.insertAll(fundList)
            processedCount += batch.size
            onProgress?.invoke(processedCount, totalCount)
        }

        Timber.d("Fund list sync completed: $totalCount funds")
        totalCount
    }
}
