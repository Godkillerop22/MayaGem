package com.mayagem.android.features.rea

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AppInspectionSummary(
    val packageName: String,
    val appName: String,
    val versionName: String,
    val isSystemApp: Boolean,
    val targetSdk: Int,
    val apkSizeMb: Float
)

data class AppDeepDetails(
    val summary: AppInspectionSummary,
    val apkPath: String,
    val permissions: List<String>,
    val exportedActivities: List<String>,
    val exportedServices: List<String>,
    val exportedReceivers: List<String>
)

class ReaInspector(private val context: Context) {

    suspend fun listInstalledApps(includeSystem: Boolean = false): List<AppInspectionSummary> =
        withContext(Dispatchers.IO) {
            val pm = context.packageManager
            val packages = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getInstalledPackages(PackageManager.PackageInfoFlags.of(0L))
            } else {
                @Suppress("DEPRECATION")
                pm.getInstalledPackages(0)
            }

            packages.mapNotNull { pkg ->
                val appInfo = pkg.applicationInfo ?: return@mapNotNull null
                val isSys = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                if (!includeSystem && isSys) return@mapNotNull null
                val label = pm.getApplicationLabel(appInfo).toString()
                val sizeMb = runCatching { File(appInfo.sourceDir).length() / (1024f * 1024f) }.getOrDefault(0f)
                AppInspectionSummary(
                    packageName = pkg.packageName,
                    appName = label,
                    versionName = pkg.versionName ?: "?",
                    isSystemApp = isSys,
                    targetSdk = appInfo.targetSdkVersion,
                    apkSizeMb = sizeMb
                )
            }.sortedBy { it.appName.lowercase() }
        }

    suspend fun inspectPackage(packageName: String): AppDeepDetails? = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val flags = (PackageManager.GET_PERMISSIONS or
            PackageManager.GET_ACTIVITIES or
            PackageManager.GET_SERVICES or
            PackageManager.GET_RECEIVERS).toLong()

        val pkg: PackageInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pm.getPackageInfo(packageName, PackageManager.PackageInfoFlags.of(flags))
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, flags.toInt())
            }
        }.getOrNull() ?: return@withContext null

        val appInfo = pkg.applicationInfo ?: return@withContext null
        val isSys = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
        val sizeMb = runCatching { File(appInfo.sourceDir).length() / (1024f * 1024f) }.getOrDefault(0f)

        AppDeepDetails(
            summary = AppInspectionSummary(
                packageName = pkg.packageName,
                appName = pm.getApplicationLabel(appInfo).toString(),
                versionName = pkg.versionName ?: "?",
                isSystemApp = isSys,
                targetSdk = appInfo.targetSdkVersion,
                apkSizeMb = sizeMb
            ),
            apkPath = appInfo.sourceDir ?: "",
            permissions = pkg.requestedPermissions?.toList().orEmpty(),
            exportedActivities = pkg.activities?.filter { it.exported }?.map { it.name }.orEmpty(),
            exportedServices = pkg.services?.filter { it.exported }?.map { it.name }.orEmpty(),
            exportedReceivers = pkg.receivers?.filter { it.exported }?.map { it.name }.orEmpty()
        )
    }
}
