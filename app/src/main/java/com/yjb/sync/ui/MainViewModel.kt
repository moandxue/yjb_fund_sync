package com.yjb.sync.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.yjb.sync.data.db.AppDatabase
import com.yjb.sync.data.repository.FundRepository
import com.yjb.sync.data.sync.FundDataSync
import com.yjb.sync.service.YjbAccessibilityService
import com.yjb.sync.util.PermissionHelper
import kotlinx.coroutines.launch
import timber.log.Timber

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val repository = FundRepository(db.fundInfoDao(), db.transactionRecordDao())
    private val fundDataSync = FundDataSync(db.fundInfoDao())

    // 无障碍权限状态
    private val _accessibilityEnabled = MutableLiveData(false)
    val accessibilityEnabled: LiveData<Boolean> = _accessibilityEnabled

    // 悬浮窗权限状态
    private val _overlayEnabled = MutableLiveData(false)
    val overlayEnabled: LiveData<Boolean> = _overlayEnabled

    // 基金数据数量
    private val _fundCount = MutableLiveData(0)
    val fundCount: LiveData<Int> = _fundCount

    // 是否可以开始同步（两个权限都开启）
    private val _canStartSync = MutableLiveData(false)
    val canStartSync: LiveData<Boolean> = _canStartSync

    // 状态信息文本
    private val _statusText = MutableLiveData("准备就绪")
    val statusText: LiveData<String> = _statusText

    // 基金数据同步中
    private val _isSyncingFunds = MutableLiveData(false)
    val isSyncingFunds: LiveData<Boolean> = _isSyncingFunds

    // 基金同步进度文本
    private val _fundSyncProgress = MutableLiveData<String?>(null)
    val fundSyncProgress: LiveData<String?> = _fundSyncProgress

    /**
     * 刷新权限状态
     */
    fun refreshPermissionStatus() {
        val context = getApplication<Application>()

        val accessibilityOn = PermissionHelper.isAccessibilityServiceEnabled(
            context, YjbAccessibilityService::class.java
        )
        val overlayOn = PermissionHelper.canDrawOverlays(context)

        _accessibilityEnabled.value = accessibilityOn
        _overlayEnabled.value = overlayOn
        _canStartSync.value = accessibilityOn && overlayOn

        Timber.d("Permission status - Accessibility: $accessibilityOn, Overlay: $overlayOn")

        // 更新状态提示文本（仅在非同步状态下更新）
        if (_isSyncingFunds.value != true) {
            _statusText.value = when {
                !accessibilityOn && !overlayOn -> "请先授权无障碍服务和悬浮窗权限"
                !accessibilityOn -> "请先开启无障碍服务"
                !overlayOn -> "请先授权悬浮窗权限"
                else -> "准备就绪，可以开始同步"
            }
        }
    }

    /**
     * 刷新基金数据数量
     */
    fun refreshFundCount() {
        viewModelScope.launch {
            try {
                val count = repository.getFundCount()
                _fundCount.postValue(count)
            } catch (e: Exception) {
                Timber.e(e, "Failed to get fund count")
                _fundCount.postValue(0)
            }
        }
    }

    /**
     * 同步基金数据（从东方财富下载）
     */
    fun syncFundData() {
        if (_isSyncingFunds.value == true) return

        _isSyncingFunds.value = true
        _statusText.value = "正在同步基金数据..."
        _fundSyncProgress.value = "正在连接服务器..."

        viewModelScope.launch {
            try {
                val count = fundDataSync.downloadAndUpdateFundList { current, total ->
                    _fundSyncProgress.postValue("正在入库：$current / $total")
                }

                _fundCount.postValue(count)
                _fundSyncProgress.postValue(null)
                _statusText.postValue("基金数据同步完成，共 $count 条")
                Timber.d("Fund sync completed: $count funds")
            } catch (e: Exception) {
                Timber.e(e, "Fund sync failed")
                _fundSyncProgress.postValue(null)
                _statusText.postValue("基金数据同步失败：${e.message}")
            } finally {
                _isSyncingFunds.postValue(false)
            }
        }
    }
}
