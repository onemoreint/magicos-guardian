package com.onemoreint.magicosguardian

import android.app.ActivityManager
import android.app.NotificationManager
import android.content.*
import android.net.Uri
import android.os.*
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource as label
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val mint = Color(0xFF69F5D9)
private val full = Modifier.fillMaxWidth()

class MainActivity : ComponentActivity() {
    private var revision by mutableIntStateOf(0)
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ -> revision++ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        results().registerOnSharedPreferenceChangeListener(listener)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = mint, surface = Color(0xFF102339))) {
                Dashboard(revision)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        revision++
    }

    override fun onDestroy() {
        results().unregisterOnSharedPreferenceChangeListener(listener)
        super.onDestroy()
    }

    private fun attempt(action: () -> Unit) {
        try { action() } catch (_: RuntimeException) {
            Toast.makeText(this, R.string.failed, Toast.LENGTH_LONG).show()
        }
        revision++
    }

    @Composable
    private fun Dashboard(revisionId: Int) {
        val prefs = remember(revisionId) { results() }
        val power = getSystemService(POWER_SERVICE) as PowerManager
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        val notices = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        val queued = prefs.contains("start")
        val pending = queued && scheduler().getPendingJob(JOB) != null
        val count = prefs.getInt("count", 0)
        val state = when (prefs.getString("state", "")) {
            "running" -> if (Probe.active) R.string.running else R.string.lost
            "done" -> R.string.done
            "cancel" -> R.string.cancel
            else -> null
        }
        Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(
            Color(0xFF123147), Color(0xFF060C19)))).systemBarsPadding()
            .verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.guardian), null, Modifier.size(62.dp))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("MagicOS Guardian", color = Color.White, fontSize = 23.sp)
                    Text("${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE}", color = mint)
                }
            }
            Text(label(R.string.local), color = Color.White)
            Panel(R.string.diag) {
                CheckLine(R.string.notify_label, notices.areNotificationsEnabled())
                CheckLine(R.string.saving, power.isPowerSaveMode)
                CheckLine(R.string.exempt, power.isIgnoringBatteryOptimizations(packageName))
                if (Build.VERSION.SDK_INT >= 28) CheckLine(R.string.restricted, manager.isBackgroundRestricted)
                OutlinedButton({ attempt {
                    startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
                } }, full) { Text(label(R.string.app_settings)) }
                OutlinedButton({ attempt {
                    startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
                } }, full) { Text(label(R.string.battery)) }
            }
            Panel(R.string.pulse) {
                Text(label(R.string.guide))
                if (state != null) {
                    Text(label(state) + "  ·  $count / 12", color = mint, fontSize = 22.sp)
                    LinearProgressIndicator(progress = { count / 12f }, modifier = full)
                    if (state == R.string.done || state == R.string.cancel)
                        Text("${prefs.getLong("elapsed", 0) / 1000} s")
                }
                Button({ if (Probe.active) Probe.stop() else Probe.begin(this@MainActivity) }, full) {
                    Text(label(if (Probe.active) R.string.stop_test else R.string.start_test))
                }
            }
            Panel(R.string.job_title) {
                Text(label(R.string.job_help))
                if (queued) Text(label(if (pending) R.string.waiting else R.string.lost), color = mint)
                if (prefs.contains("late")) Text(label(R.string.late) + "  ·  ${prefs.getLong("late", 0)} ms", color = mint)
                Button({ attempt {
                    if (pending) {
                        scheduler().cancel(JOB)
                        prefs.edit().remove("start").apply()
                    } else check(schedule(this@MainActivity))
                } }, full) { Text(label(if (pending) R.string.stop_test else R.string.plan)) }
            }
            TextButton({ prefs.edit().clear().apply()
                getSharedPreferences("guardian", MODE_PRIVATE).edit().clear().apply()
                revision++
            }, full, enabled = !pending && !Probe.active) {
                Text(label(R.string.wipe))
            }
        }
    }
}

@Composable
private fun Panel(title: Int, body: @Composable ColumnScope.() -> Unit) {
    Surface(full, shape = RoundedCornerShape(24.dp), border = BorderStroke(1.dp, Color(0xFF315068))) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(label(title), color = mint, style = MaterialTheme.typography.titleLarge)
            body()
        }
    }
}

@Composable
private fun CheckLine(title: Int, enabled: Boolean) {
    Row(full, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label(title), Modifier.weight(1f))
        Text(label(if (enabled) R.string.yes else R.string.no), color = mint)
    }
}
