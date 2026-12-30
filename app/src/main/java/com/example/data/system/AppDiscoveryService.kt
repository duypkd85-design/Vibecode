package com.example.data.system

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import com.example.data.local.AppCategory
import com.example.data.local.CarAppShortcutEntity
import com.example.data.local.LaunchActionType
import com.example.data.local.SafetyTier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Discovers real installed apps compatible with our targeted manifest <queries> filters.
 * Avoids QUERY_ALL_PACKAGES to remain strictly compliant with Google Play policies.
 */
class AppDiscoveryService(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private val selfPackage = context.packageName

    suspend fun discoverCompatibleApps(): List<CarAppShortcutEntity> = withContext(Dispatchers.IO) {
        val discovered = LinkedHashMap<String, CarAppShortcutEntity>()

        fun register(
            pkg: String,
            label: String,
            category: AppCategory,
            isCarNative: Boolean,
            safetyTier: SafetyTier,
            subtitle: String
        ) {
            if (pkg == selfPackage || pkg.isBlank()) return
            val existing = discovered[pkg]
            if (existing == null || (isCarNative && !existing.isCarNativeSupported)) {
                discovered[pkg] = CarAppShortcutEntity(
                    id = "app_$pkg",
                    displayName = label.ifBlank { pkg },
                    packageName = pkg,
                    category = if (isCarNative && existing == null) AppCategory.AA_NATIVE.name else category.name,
                    safetyTier = safetyTier.name,
                    launchActionType = LaunchActionType.APP_INTENT.name,
                    actionUri = "",
                    isPinned = false,
                    isCarNativeSupported = isCarNative || (existing?.isCarNativeSupported == true),
                    isCustomShortcut = false,
                    sortOrder = 100,
                    subtitle = subtitle
                )
            }
        }

        // 1. Android Auto templated apps (CarAppService)
        val carServices = queryIntentServicesCompat(Intent("androidx.car.app.CarAppService"))
        for (info in carServices) {
            val svc = info.serviceInfo ?: continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(svc.packageName)
            register(
                pkg = svc.packageName,
                label = label,
                category = AppCategory.AA_NATIVE,
                isCarNative = true,
                safetyTier = SafetyTier.DRIVING_SAFE,
                subtitle = "Hỗ trợ Android Auto gốc"
            )
        }

        // 2. MediaBrowserService apps (music, podcasts, radio)
        val mediaServices = queryIntentServicesCompat(Intent("android.media.browse.MediaBrowserService"))
        for (info in mediaServices) {
            val svc = info.serviceInfo ?: continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(svc.packageName)
            register(
                pkg = svc.packageName,
                label = label,
                category = AppCategory.MEDIA,
                isCarNative = true,
                safetyTier = SafetyTier.DRIVING_SAFE,
                subtitle = "Âm thanh & giải trí trên xe"
            )
        }

        // 3. Music launcher apps
        val musicIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC)
        for (info in queryIntentActivitiesCompat(musicIntent)) {
            val act = info.activityInfo ?: continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(act.packageName)
            register(
                pkg = act.packageName,
                label = label,
                category = AppCategory.MEDIA,
                isCarNative = false,
                safetyTier = SafetyTier.DRIVING_SAFE,
                subtitle = "Ứng dụng phát nhạc"
            )
        }

        // 4. Navigation / Geo apps
        val geoIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q="))
        for (info in queryIntentActivitiesCompat(geoIntent)) {
            val act = info.activityInfo ?: continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(act.packageName)
            register(
                pkg = act.packageName,
                label = label,
                category = AppCategory.NAVIGATION,
                isCarNative = true,
                safetyTier = SafetyTier.DRIVING_SAFE,
                subtitle = "Bản đồ & dẫn đường"
            )
        }

        // 5. Dialer / Phone apps
        val telIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
        for (info in queryIntentActivitiesCompat(telIntent)) {
            val act = info.activityInfo ?: continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(act.packageName)
            register(
                pkg = act.packageName,
                label = label,
                category = AppCategory.COMMUNICATION,
                isCarNative = true,
                safetyTier = SafetyTier.DRIVING_SAFE,
                subtitle = "Gọi điện rảnh tay"
            )
        }

        // 6. Messaging apps
        val smsIntent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
        for (info in queryIntentActivitiesCompat(smsIntent)) {
            val act = info.activityInfo ?: continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(act.packageName)
            register(
                pkg = act.packageName,
                label = label,
                category = AppCategory.COMMUNICATION,
                isCarNative = true,
                safetyTier = SafetyTier.DRIVING_SAFE,
                subtitle = "Liên lạc & tin nhắn"
            )
        }

        // 7. Web / Parked browser apps
        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://example.com"))
        for (info in queryIntentActivitiesCompat(webIntent)) {
            val act = info.activityInfo ?: continue
            val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(act.packageName)
            register(
                pkg = act.packageName,
                label = label,
                category = AppCategory.PARKED_UTILITY,
                isCarNative = false,
                safetyTier = SafetyTier.PARKED_ONLY,
                subtitle = "Trình duyệt — chỉ dùng khi đỗ xe"
            )
        }

        discovered.values.sortedWith(
            compareByDescending<CarAppShortcutEntity> { it.isCarNativeSupported }
                .thenBy { it.displayName.lowercase() }
        )
    }

    fun loadAppIcon(packageName: String): Drawable? {
        if (packageName.startsWith("intent.")) return null
        return runCatching { pm.getApplicationIcon(packageName) }.getOrNull()
    }

    private fun queryIntentServicesCompat(intent: Intent): List<ResolveInfo> {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentServices(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentServices(intent, 0)
            }
        }.getOrDefault(emptyList())
    }

    private fun queryIntentActivitiesCompat(intent: Intent): List<ResolveInfo> {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.queryIntentActivities(
                    intent,
                    PackageManager.ResolveInfoFlags.of(PackageManager.MATCH_DEFAULT_ONLY.toLong())
                )
            } else {
                @Suppress("DEPRECATION")
                pm.queryIntentActivities(intent, 0)
            }
        }.getOrDefault(emptyList())
    }
}
