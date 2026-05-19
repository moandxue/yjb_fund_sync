package com.yjb.sync.util

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.provider.Settings

/**
 * 权限工具类
 * 将在步骤5中实现完整逻辑
 */
object PermissionHelper {

    /**
     * 检查无障碍服务是否已开启
     */
    fun isAccessibilityServiceEnabled(context: Context, serviceClass: Class<out AccessibilityService>): Boolean {
        val enabledServices = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false

        val colonSplitter = enabledServices.split(":")
        val componentName = "${context.packageName}/${serviceClass.name}"
        return colonSplitter.any { it.equals(componentName, ignoreCase = true) }
    }

    /**
     * 检查悬浮窗权限是否已授权
     */
    fun canDrawOverlays(context: Context): Boolean {
        return Settings.canDrawOverlays(context)
    }
}
