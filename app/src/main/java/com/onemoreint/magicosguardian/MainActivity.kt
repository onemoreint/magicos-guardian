package com.onemoreint.magicosguardian

import android.Manifest
import android.app.Activity
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.ContextCompat.startForegroundService
import android.net.Uri
import java.text.DateFormat
import java.util.Date

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GuardianScreen(this) }
    }
}

@Composable
private fun GuardianScreen(activity: Activity) {
    val bg = Color(0xFF0B1424)
    val panel = Color(0xFF19283D)
    val aqua = Color(0xFF64D6EF)
    var refresh by remember { mutableIntStateOf(0) }
    val prefs = remember { activity.getSharedPreferences("guardian", Activity.MODE_PRIVATE) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        refresh++
    }
    val manager = activity.getSystemService(NotificationManager::class.java)
    val pm = activity.getSystemService(PowerManager::class.java)
    val notificationsAllowed = if (Build.VERSION.SDK_INT >= 33) {
        ContextCompat.checkSelfPermission(activity, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    } else manager.areNotificationsEnabled()
    val excludedFromDoze = pm.isIgnoringBatteryOptimizations(activity.packageName)
    val actual = prefs.getInt("actual", -1)
    val expected = prefs.getInt("expected", 0)
    val lastRun = prefs.getLong("timestamp", 0L)
    MaterialTheme(colorScheme = darkColorScheme(primary = aqua, background = bg, surface = panel)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("MagicOS Guardian", style = MaterialTheme.typography.headlineMedium, color = aqua)
            Text("Your phone. Your apps. Your control.", style = MaterialTheme.typography.bodyMedium)
            Text("Device: ${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}")
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("System diagnostics", style = MaterialTheme.typography.titleLarge)
                    DiagnosticRow("Notifications", if (notificationsAllowed) "Allowed" else "Needs attention")
                    DiagnosticRow("Battery optimization", if (excludedFromDoze) "Exempt" else "May restrict background activity")
                    Text("These checks apply to Guardian itself; Android does not expose every other app's policy.")
                }
            }
            Button(onClick = {
                if (Build.VERSION.SDK_INT >= 33 && !notificationsAllowed) {
                    notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    try {
                        startForegroundService(activity, Intent(activity, BenchmarkService::class.java))
                    } catch (_: Exception) { /* OS policies may prevent launch. */ }
                }
                refresh++
            }, modifier = Modifier.fillMaxWidth()) { Text(if (!notificationsAllowed && Build.VERSION.SDK_INT >= 33) "Allow notifications first" else "Start 60-second benchmark") }
            OutlinedButton(onClick = {
                activity.startService(Intent(activity, BenchmarkService::class.java).setAction(BenchmarkService.STOP))
                refresh++
            }, modifier = Modifier.fillMaxWidth()) { Text("Stop benchmark") }
            if (actual >= 0) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp)) {
                        Text("Last benchmark", style = MaterialTheme.typography.titleLarge)
                        Text("Samples: $actual / $expected")
                        Text("Date: ${DateFormat.getDateTimeInstance().format(Date(lastRun))}")
                        Text("A single result is not proof of OS background-killing. Compare across settings and repeated runs.")
                    }
                }
            }
            Text("Guided fixes", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = {
                activity.startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:${activity.packageName}")))
            }, modifier = Modifier.fillMaxWidth()) { Text("Open app details") }
            OutlinedButton(onClick = {
                try {
                    activity.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                } catch (_: Exception) { activity.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }, modifier = Modifier.fillMaxWidth()) { Text("Battery optimization settings") }
            OutlinedButton(onClick = {
                try {
                    activity.startActivity(Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                        .putExtra(Settings.EXTRA_APP_PACKAGE, activity.packageName))
                } catch (_: Exception) { activity.startActivity(Intent(Settings.ACTION_SETTINGS)) }
            }, modifier = Modifier.fillMaxWidth()) { Text("Notification settings") }
            OutlinedButton(onClick = { refresh++ }, modifier = Modifier.fillMaxWidth()) { Text("Refresh diagnostics") }
            Text("Independent open-source project · Offline · No tracking", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DiagnosticRow(label: String, value: String) {
    Column { Text(label, style = MaterialTheme.typography.labelLarge); Text(value, style = MaterialTheme.typography.bodyMedium) }
}
