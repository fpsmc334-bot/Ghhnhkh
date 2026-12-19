package com.example.data

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.NotificationManager
import android.app.WallpaperManager
import android.app.role.RoleManager
import android.bluetooth.BluetoothManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.AlarmClock
import android.provider.MediaStore
import android.provider.Settings
import android.view.KeyEvent
import android.view.WindowManager
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.example.R
import com.example.model.AppCategory
import com.example.model.InstalledApp
import com.example.model.NovaToolId
import com.example.model.SearchProvider
import com.example.model.SystemStatus
import com.example.model.WallpaperId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object DeviceSystemController {

    fun getWallpaperDrawableRes(wallpaperId: WallpaperId): Int = when (wallpaperId) {
        WallpaperId.LIQUID_GLASS -> R.drawable.img_wallpaper_liquid_glass
        WallpaperId.COLOR_OS -> R.drawable.img_wallpaper_coloros
        WallpaperId.VOID_MINIMAL -> R.drawable.img_wallpaper_void_minimal
        WallpaperId.AMOLED -> R.drawable.img_wallpaper_amoled
        else -> R.drawable.img_wallpaper_liquid_glass
    }

    suspend fun loadInstalledApps(context: Context): List<InstalledApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = pm.queryIntentActivities(intent, 0)
        val ownPackage = context.packageName

        val novaTools = NovaToolId.entries.map { tool ->
            InstalledApp(
                packageName = tool.packageKey,
                activityName = tool.name,
                label = tool.defaultLabel,
                category = AppCategory.NOVA,
                isSystemApp = false,
                novaToolId = tool,
                installTimeMs = System.currentTimeMillis()
            )
        }

        val realApps = resolved
            .filter { it.activityInfo.packageName != ownPackage }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val appInfo = info.activityInfo.applicationInfo
                val label = runCatching { info.loadLabel(pm).toString() }.getOrDefault(pkg.substringAfterLast('.'))
                val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
                val isSys = (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                val installTime = runCatching { pm.getPackageInfo(pkg, 0).firstInstallTime }.getOrDefault(0L)
                InstalledApp(
                    packageName = pkg,
                    activityName = info.activityInfo.name,
                    label = label,
                    category = classifyApp(pkg, label, appInfo),
                    iconDrawable = drawable,
                    isSystemApp = isSys,
                    novaToolId = null,
                    installTimeMs = installTime
                )
            }
            .sortedBy { it.label.lowercase() }

        novaTools + realApps
    }

    fun discoverIconPacks(context: Context): List<Pair<String, String>> {
        val pm = context.packageManager
        val results = mutableMapOf<String, String>()
        listOf("org.adw.launcher.THEMES", "com.novalauncher.THEME").forEach { action ->
            runCatching {
                pm.queryIntentActivities(Intent(action), 0).forEach { info ->
                    val pkg = info.activityInfo.packageName
                    val label = info.loadLabel(pm).toString()
                    results[pkg] = label
                }
            }
        }
        return results.entries.map { it.key to it.value }.sortedBy { it.second }
    }

    private fun classifyApp(pkg: String, label: String, info: ApplicationInfo): AppCategory {
        val low = "$pkg $label".lowercase()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            when (info.category) {
                ApplicationInfo.CATEGORY_GAME -> return AppCategory.GAMES
                ApplicationInfo.CATEGORY_SOCIAL -> return AppCategory.SOCIAL
                ApplicationInfo.CATEGORY_AUDIO,
                ApplicationInfo.CATEGORY_VIDEO,
                ApplicationInfo.CATEGORY_IMAGE -> return AppCategory.MEDIA
                ApplicationInfo.CATEGORY_PRODUCTIVITY -> return AppCategory.PRODUCTIVITY
            }
        }
        return when {
            listOf("chat", "msg", "social", "mail", "phone", "dial", "contact", "whatsapp", "telegram", "insta").any { it in low } -> AppCategory.SOCIAL
            listOf("music", "photo", "cam", "gallery", "video", "youtube", "media", "spotify", "netflix").any { it in low } -> AppCategory.MEDIA
            listOf("calc", "note", "doc", "sheet", "calendar", "clock", "task", "drive", "pdf", "office").any { it in low } -> AppCategory.PRODUCTIVITY
            listOf("game", "play.games").any { it in low } -> AppCategory.GAMES
            else -> AppCategory.TOOLS
        }
    }

    fun launchApp(context: Context, app: InstalledApp): Boolean {
        return runCatching {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                component = ComponentName(app.packageName, app.activityName)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
            context.startActivity(intent)
            true
        }.getOrElse {
            val fallback = context.packageManager.getLaunchIntentForPackage(app.packageName)
            if (fallback != null) {
                fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                runCatching { context.startActivity(fallback); true }.getOrDefault(false)
            } else false
        }
    }

    fun openAppInfo(context: Context, packageName: String) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            )
        }
    }

    fun isDefaultLauncher(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val res = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return res?.activityInfo?.packageName == context.packageName
    }

    fun createDefaultLauncherIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
                rm.createRequestRoleIntent(RoleManager.ROLE_HOME)
            } else {
                Intent(Settings.ACTION_HOME_SETTINGS)
            }
        } else {
            Intent(Settings.ACTION_HOME_SETTINGS)
        }
    }

    @SuppressLint("MissingPermission")
    fun readSystemStatus(context: Context, isTorchOn: Boolean): SystemStatus {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100 / scale) else 86
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        val plugged = batteryIntent?.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0) ?: 0
        val plugLabel = when (plugged) {
            BatteryManager.BATTERY_PLUGGED_AC -> "Fast AC"
            BatteryManager.BATTERY_PLUGGED_USB -> "USB"
            BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
            else -> if (charging) "Charging" else "Battery"
        }
        val tempC = (batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 290) ?: 290) / 10f

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeCaps = cm?.activeNetwork?.let { cm.getNetworkCapabilities(it) }
        val wifiConnected = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val wifiLabel = when {
            wifiConnected -> "Connected"
            activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Cellular"
            else -> "Wi-Fi"
        }

        val btEnabled = runCatching {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            bm?.adapter?.isEnabled == true
        }.getOrDefault(false)

        val airplane = runCatching {
            Settings.Global.getInt(context.contentResolver, Settings.Global.AIRPLANE_MODE_ON, 0) == 1
        }.getOrDefault(false)

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val hasDndAccess = nm?.isNotificationPolicyAccessGranted == true
        val dndOn = if (nm != null) {
            nm.currentInterruptionFilter != NotificationManager.INTERRUPTION_FILTER_ALL
        } else false

        val rotationLocked = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.ACCELEROMETER_ROTATION, 1) == 0
        }.getOrDefault(false)

        val brightness = runCatching {
            Settings.System.getInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, 165) / 255f
        }.getOrDefault(0.65f).coerceIn(0.05f, 1f)

        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val mediaVol = am?.getStreamVolume(AudioManager.STREAM_MUSIC) ?: 7
        val mediaMax = am?.getStreamMaxVolume(AudioManager.STREAM_MUSIC)?.coerceAtLeast(1) ?: 15
        val ringVol = am?.getStreamVolume(AudioManager.STREAM_RING) ?: 5
        val ringMax = am?.getStreamMaxVolume(AudioManager.STREAM_RING)?.coerceAtLeast(1) ?: 7
        val notifVol = am?.getStreamVolume(AudioManager.STREAM_NOTIFICATION) ?: 4
        val notifMax = am?.getStreamMaxVolume(AudioManager.STREAM_NOTIFICATION)?.coerceAtLeast(1) ?: 7
        val alarmVol = am?.getStreamVolume(AudioManager.STREAM_ALARM) ?: 6
        val alarmMax = am?.getStreamMaxVolume(AudioManager.STREAM_ALARM)?.coerceAtLeast(1) ?: 7

        val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        @Suppress("DEPRECATION")
        val display = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { context.display }.getOrNull() ?: wm?.defaultDisplay
        } else {
            wm?.defaultDisplay
        }
        val currentHz = display?.refreshRate ?: 60f
        val supportedRates = runCatching {
            display?.supportedModes?.map { it.refreshRate }?.distinct()?.sorted() ?: listOf(currentHz)
        }.getOrDefault(listOf(currentHz))

        val activityManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        activityManager?.getMemoryInfo(memInfo)
        val totalMb = memInfo.totalMem / (1024L * 1024L)
        val usedMb = (memInfo.totalMem - memInfo.availMem).coerceAtLeast(0L) / (1024L * 1024L)

        val hasNotifAccess = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

        return SystemStatus(
            batteryPercent = batteryPct,
            isCharging = charging,
            chargingType = plugLabel,
            batteryTempC = tempC,
            wifiEnabled = wifiConnected,
            wifiLabel = wifiLabel,
            bluetoothEnabled = btEnabled,
            airplaneMode = airplane,
            dndEnabled = dndOn,
            isTorchOn = isTorchOn,
            rotationLocked = rotationLocked,
            screenBrightness = brightness,
            mediaVolume = mediaVol,
            mediaMaxVolume = mediaMax,
            ringVolume = ringVol,
            ringMaxVolume = ringMax,
            notificationVolume = notifVol,
            notificationMaxVolume = notifMax,
            alarmVolume = alarmVol,
            alarmMaxVolume = alarmMax,
            displayRefreshRateHz = currentHz,
            supportedRefreshRates = supportedRates,
            memoryUsedMb = usedMb,
            memoryTotalMb = totalMb,
            isDefaultLauncher = isDefaultLauncher(context),
            hasWriteSettings = Settings.System.canWrite(context),
            hasDndAccess = hasDndAccess,
            hasNotificationAccess = hasNotifAccess,
            mediaIsPlaying = am?.isMusicActive == true
        )
    }

    fun setStreamVolume(context: Context, streamType: Int, volume: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            val max = am.getStreamMaxVolume(streamType)
            am.setStreamVolume(streamType, volume.coerceIn(0, max), 0)
        }
    }

    fun dispatchMediaKey(context: Context, keyCode: Int) {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        runCatching {
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
            am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        }
    }

    fun toggleFlashlight(context: Context, enable: Boolean): Result<Boolean> = runCatching {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: error("Camera service unavailable.")
        val camId = cm.cameraIdList.firstOrNull { id ->
            cm.getCameraCharacteristics(id).get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: error("No flashlight hardware detected on this device.")
        cm.setTorchMode(camId, enable)
        enable
    }

    fun setScreenBrightness(context: Context, fraction: Float): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS_MODE,
                Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL
            )
            val value = (fraction.coerceIn(0.05f, 1f) * 255f).toInt()
            Settings.System.putInt(context.contentResolver, Settings.System.SCREEN_BRIGHTNESS, value)
            true
        }.getOrDefault(false)
    }

    fun setRotationLock(context: Context, locked: Boolean): Boolean {
        if (!Settings.System.canWrite(context)) return false
        return runCatching {
            Settings.System.putInt(
                context.contentResolver,
                Settings.System.ACCELEROMETER_ROTATION,
                if (locked) 0 else 1
            )
            true
        }.getOrDefault(false)
    }

    fun toggleDnd(context: Context, enable: Boolean): Boolean {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false
        if (!nm.isNotificationPolicyAccessGranted) return false
        return runCatching {
            nm.setInterruptionFilter(
                if (enable) NotificationManager.INTERRUPTION_FILTER_PRIORITY
                else NotificationManager.INTERRUPTION_FILTER_ALL
            )
            true
        }.getOrDefault(false)
    }

    suspend fun applySystemWallpaper(
        context: Context,
        wallpaperId: WallpaperId,
        customPath: String?,
        targetFlag: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val wm = WallpaperManager.getInstance(context)
            val bmp = if (wallpaperId == WallpaperId.CUSTOM_URI && !customPath.isNullOrBlank()) {
                BitmapFactory.decodeFile(customPath)
            } else {
                BitmapFactory.decodeResource(context.resources, getWallpaperDrawableRes(wallpaperId))
            } ?: error("Wallpaper image could not be loaded.")
            wm.setBitmap(bmp, null, true, targetFlag)
            bmp.recycle()
        }
    }

    fun openSystemAction(context: Context, action: String) {
        val intent = Intent(action).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
        runCatching { context.startActivity(intent) }
    }

    fun openInternetPanel(context: Context) {
        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Intent(Settings.Panel.ACTION_INTERNET_CONNECTIVITY)
        } else {
            Intent(Settings.ACTION_WIFI_SETTINGS)
        }.apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK }
        runCatching { context.startActivity(intent) }
    }

    fun openWriteSettingsPermission(context: Context) {
        runCatching {
            context.startActivity(
                Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS).apply {
                    data = "package:${context.packageName}".toUri()
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
            )
        }
    }

    fun openDndAccessSettings(context: Context) {
        openSystemAction(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
    }

    fun openNotificationListenerSettings(context: Context) {
        openSystemAction(context, Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
    }

    fun openCameraShortcut(context: Context) {
        val intent = Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun openAlarmShortcut(context: Context) {
        val intent = Intent(AlarmClock.ACTION_SHOW_ALARMS).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    fun openWebSearch(context: Context, provider: SearchProvider, query: String) {
        val prefix = provider.searchUrlPrefix ?: return
        val encoded = Uri.encode(query.trim())
        val intent = Intent(Intent.ACTION_VIEW, "$prefix$encoded".toUri()).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK
        }
        runCatching { context.startActivity(intent) }
    }

    @SuppressLint("WrongConstant")
    fun expandSystemNotifications(context: Context): Boolean {
        return runCatching {
            val sb = context.getSystemService("statusbar") ?: return false
            val cls = Class.forName("android.app.StatusBarManager")
            val method = cls.getMethod("expandNotificationsPanel")
            method.invoke(sb)
            true
        }.getOrDefault(false)
    }

    fun performHaptic(context: Context, enabled: Boolean, durationMs: Long = 16L) {
        if (!enabled) return
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(durationMs)
            }
        }
    }
}
