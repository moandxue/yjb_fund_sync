package com.yjb.sync.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.yjb.sync.R
import com.yjb.sync.databinding.ActivityMainBinding
import timber.log.Timber

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupButtons()
        observeViewModel()

        Timber.d("MainActivity created")
    }

    private fun setupButtons() {
        binding.btnAuthorize.setOnClickListener {
            showAuthorizeDialog()
        }

        binding.btnStartSync.setOnClickListener {
            // TODO: 步骤6 - 开始同步流程（选择图片 -> OCR -> 确认 -> 同步）
            Toast.makeText(this, "同步功能将在后续步骤实现", Toast.LENGTH_SHORT).show()
            Timber.d("Start sync button clicked")
        }

        binding.btnSyncFunds.setOnClickListener {
            viewModel.syncFundData()
        }
    }

    private fun observeViewModel() {
        // 观察无障碍权限状态
        viewModel.accessibilityEnabled.observe(this) { enabled ->
            binding.tvAccessibilityStatus.text = if (enabled) {
                getString(R.string.accessibility_enabled)
            } else {
                getString(R.string.accessibility_not_enabled)
            }
            binding.viewAccessibilityStatus.setBackgroundResource(
                if (enabled) R.drawable.status_dot_active else R.drawable.status_dot_inactive
            )
        }

        // 观察悬浮窗权限状态
        viewModel.overlayEnabled.observe(this) { enabled ->
            binding.tvOverlayStatus.text = if (enabled) {
                getString(R.string.overlay_enabled)
            } else {
                getString(R.string.overlay_not_enabled)
            }
            binding.viewOverlayStatus.setBackgroundResource(
                if (enabled) R.drawable.status_dot_active else R.drawable.status_dot_inactive
            )
        }

        // 观察同步按钮可用状态
        viewModel.canStartSync.observe(this) { canSync ->
            binding.btnStartSync.isEnabled = canSync
        }

        // 观察基金数据数量
        viewModel.fundCount.observe(this) { count ->
            binding.tvFundCount.text = if (count > 0) {
                getString(R.string.fund_count_format, count)
            } else {
                getString(R.string.fund_count_empty)
            }
        }

        // 观察状态信息
        viewModel.statusText.observe(this) { text ->
            binding.tvStatusInfo.text = text
        }

        // 观察基金同步状态
        viewModel.isSyncingFunds.observe(this) { isSyncing ->
            binding.btnSyncFunds.isEnabled = !isSyncing
            binding.btnSyncFunds.text = if (isSyncing) {
                getString(R.string.btn_syncing_funds)
            } else {
                getString(R.string.btn_sync_funds)
            }
            binding.progressFundSync.visibility = if (isSyncing) View.VISIBLE else View.GONE
        }

        // 观察基金同步进度
        viewModel.fundSyncProgress.observe(this) { progress ->
            if (progress != null) {
                binding.tvFundSyncProgress.visibility = View.VISIBLE
                binding.tvFundSyncProgress.text = progress
            } else {
                binding.tvFundSyncProgress.visibility = View.GONE
            }
        }
    }

    /**
     * 显示授权选择对话框
     */
    private fun showAuthorizeDialog() {
        val accessibilityEnabled = viewModel.accessibilityEnabled.value == true
        val overlayEnabled = viewModel.overlayEnabled.value == true

        if (accessibilityEnabled && overlayEnabled) {
            Toast.makeText(this, "所有权限已授权", Toast.LENGTH_SHORT).show()
            return
        }

        val items = mutableListOf<String>()
        val actions = mutableListOf<() -> Unit>()

        if (!accessibilityEnabled) {
            items.add("开启无障碍服务")
            actions.add { openAccessibilitySettings() }
        }
        if (!overlayEnabled) {
            items.add("授权悬浮窗权限")
            actions.add { openOverlaySettings() }
        }

        if (items.size == 1) {
            actions[0]()
        } else {
            AlertDialog.Builder(this)
                .setTitle("请选择需要授权的权限")
                .setItems(items.toTypedArray()) { _, which ->
                    actions[which]()
                }
                .setNegativeButton("取消", null)
                .show()
        }
    }

    private fun openAccessibilitySettings() {
        try {
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
            Toast.makeText(this, "请找到\"养基宝同步\"并开启", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Timber.e(e, "Failed to open accessibility settings")
            Toast.makeText(this, "无法打开无障碍设置，请手动前往", Toast.LENGTH_SHORT).show()
        }
    }

    private fun openOverlaySettings() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        } catch (e: Exception) {
            Timber.e(e, "Failed to open overlay settings")
            Toast.makeText(this, "无法打开悬浮窗设置，请手动前往", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshPermissionStatus()
        viewModel.refreshFundCount()
    }
}
