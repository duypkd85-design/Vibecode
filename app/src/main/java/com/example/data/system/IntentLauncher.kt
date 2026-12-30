package com.example.data.system

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.LaunchActionType

sealed interface LaunchResult {
    data class Success(val message: String) : LaunchResult
    data class Failure(val message: String) : LaunchResult
}

object IntentLauncher {
    fun buildIntent(context: Context, shortcut: CarAppShortcutEntity): Intent? {
        return when (shortcut.actionTypeEnum) {
            LaunchActionType.GEO_URI -> {
                val uri = shortcut.actionUri.ifBlank { "geo:0,0?q=" }
                Intent(Intent.ACTION_VIEW, Uri.parse(uri))
            }
            LaunchActionType.TEL_URI -> {
                val uri = shortcut.actionUri.ifBlank { "tel:" }
                Intent(Intent.ACTION_DIAL, Uri.parse(uri))
            }
            LaunchActionType.SMS_URI -> {
                val uri = shortcut.actionUri.ifBlank { "smsto:" }
                Intent(Intent.ACTION_SENDTO, Uri.parse(uri))
            }
            LaunchActionType.WEB_URI -> {
                val raw = shortcut.actionUri.trim()
                val normalized = if (raw.startsWith("http://") || raw.startsWith("https://")) {
                    raw
                } else {
                    "https://$raw"
                }
                Intent(Intent.ACTION_VIEW, Uri.parse(normalized))
            }
            LaunchActionType.APP_INTENT -> {
                context.packageManager.getLaunchIntentForPackage(shortcut.packageName)
            }
        }?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun launchShortcut(context: Context, shortcut: CarAppShortcutEntity): LaunchResult {
        val intent = buildIntent(context, shortcut)
            ?: return LaunchResult.Failure("Không tìm thấy ứng dụng phù hợp để mở \"${shortcut.displayName}\".")

        return runCatching {
            context.startActivity(intent)
            LaunchResult.Success("Đang mở ${shortcut.displayName}")
        }.getOrElse {
            LaunchResult.Failure("Thiết bị chưa có ứng dụng xử lý \"${shortcut.displayName}\".")
        }
    }

    fun launchSplitScreenPair(
        context: Context,
        primary: CarAppShortcutEntity,
        secondary: CarAppShortcutEntity
    ): LaunchResult {
        val firstIntent = buildIntent(context, primary)
            ?: return LaunchResult.Failure("Không thể mở \"${primary.displayName}\" trên thiết bị này.")
        val secondIntent = buildIntent(context, secondary)
            ?: return LaunchResult.Failure("Không thể mở \"${secondary.displayName}\" trên thiết bị này.")

        firstIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_MULTIPLE_TASK)
        secondIntent.addFlags(
            Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_LAUNCH_ADJACENT or
                Intent.FLAG_ACTIVITY_MULTIPLE_TASK
        )

        val firstOk = runCatching { context.startActivity(firstIntent) }.isSuccess
        if (!firstOk) {
            return LaunchResult.Failure("Thiết bị chưa có ứng dụng xử lý \"${primary.displayName}\".")
        }
        val secondOk = runCatching { context.startActivity(secondIntent) }.isSuccess
        return if (secondOk) {
            LaunchResult.Success("Đã mở chia đôi: ${primary.displayName} + ${secondary.displayName}")
        } else {
            LaunchResult.Failure("Đã mở \"${primary.displayName}\", nhưng không mở được \"${secondary.displayName}\".")
        }
    }

    fun openAndroidAutoSettings(context: Context): LaunchResult {
        val candidates = listOf(
            Intent("com.google.android.projection.gearhead.SETTINGS_ACTIVITY").apply {
                setPackage("com.google.android.projection.gearhead")
            },
            context.packageManager.getLaunchIntentForPackage("com.google.android.projection.gearhead"),
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:com.google.android.projection.gearhead")
            },
            Intent(Settings.ACTION_BLUETOOTH_SETTINGS),
            Intent(Settings.ACTION_SETTINGS)
        )

        for (candidate in candidates) {
            if (candidate == null) continue
            candidate.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            val opened = runCatching { context.startActivity(candidate) }.isSuccess
            if (opened) {
                return LaunchResult.Success("Đã mở cài đặt kết nối ô tô")
            }
        }
        return LaunchResult.Failure("Không thể mở cài đặt Android Auto trên thiết bị này.")
    }
}
