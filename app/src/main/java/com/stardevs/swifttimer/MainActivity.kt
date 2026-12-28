package com.stardevs.swifttimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

private data class Solve(val millis: Long, val time: String, val scramble: String)
private enum class Screen { TIMER, HISTORY, PERSONALIZE, AR }
private val darkBg = Color(0xFF101010)
private val lightBg = Color(0xFFF3F3F0)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SwiftTimerApp() }
    }
}

@Composable
private fun SwiftTimerApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("swift_timer", 0) }
    var light by remember { mutableStateOf(prefs.getBoolean("light", false)) }
    var accent by remember { mutableLongStateOf(prefs.getLong("accent", 0xFFE8E8E8L)) }
    var screen by remember { mutableStateOf(Screen.TIMER) }
    var scramble by remember { mutableStateOf(newScramble()) }
    var running by remember { mutableStateOf(false) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var elapsed by remember { mutableLongStateOf(0L) }

    fun loadSolves(): List<Solve> = runCatching {
        val array = JSONArray(prefs.getString("solves", "[]"))
        List(array.length()) { i ->
            val item = array.getJSONObject(i)
            val millis = item.getLong("millis")
            Solve(millis, formatTime(millis), item.optString("scramble"))
        }
    }.getOrDefault(emptyList())

    var solves by remember { mutableStateOf(loadSolves()) }
    fun persistSolves(items: List<Solve>) {
        val array = JSONArray()
        items.forEach { solve ->
            array.put(JSONObject().put("millis", solve.millis).put("scramble", solve.scramble))
        }
        prefs.edit().putString("solves", array.toString()).apply()
    }

    val bg = if (light) lightBg else darkBg
    val fg = if (light) Color(0xFF171717) else Color(0xFFEAEAEA)
    val muted = if (light) Color(0xFF707070) else Color(0xFF858585)
    val accentColor = Color(accent.toULong())

    LaunchedEffect(running) {
        while (running) {
            elapsed = System.currentTimeMillis() - startedAt
            delay(16)
        }
    }

    fun reset() {
        running = false
        elapsed = 0L
    }

    fun stopAndSave() {
        if (!running) return
        running = false
        val result = elapsed
        solves = listOf(Solve(result, formatTime(result), scramble)) + solves
        persistSolves(solves)
    }

    MaterialTheme(colorScheme = if (light) lightColorScheme() else darkColorScheme()) {
        Column(Modifier.fillMaxSize().background(bg).padding(horizontal = 20.dp)) {
            Row(
                Modifier.fillMaxWidth().padding(top = 18.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).background(fg, RoundedCornerShape(3.dp)), contentAlignment = Alignment.Center) {
                        Text("S", color = bg, fontWeight = FontWeight.Black, fontSize = 21.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("SWIFT", color = fg, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
                        Text("TIMER", color = muted, fontSize = 9.sp, letterSpacing = 2.sp)
                    }
                }
                Text("0.0.1 · ANDROID", color = muted, fontSize = 10.sp)
            }

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("TIMER", "HISTORY", "PERSONALIZE", "AR").forEachIndexed { i, label ->
                    val target = listOf(Screen.TIMER, Screen.HISTORY, Screen.PERSONALIZE, Screen.AR)[i]
                    Text(
                        label,
                        Modifier.weight(1f).clickable { screen = target }.padding(vertical = 12.dp),
                        color = if (screen == target) fg else muted,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }
            HorizontalDivider(color = if (light) Color.LightGray else Color(0xFF303030))

            when (screen) {
                Screen.TIMER -> {
                    Spacer(Modifier.height(38.dp))
                    Text("3×3×3 · SCRAMBLE", color = muted, fontSize = 10.sp, letterSpacing = 2.sp)
                    Text(
                        scramble,
                        Modifier.fillMaxWidth().padding(vertical = 25.dp),
                        color = fg,
                        fontSize = 19.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 30.sp
                    )
                    Spacer(Modifier.weight(1f))
                    Column(
                        Modifier.fillMaxWidth().clickable {
                            if (running) stopAndSave()
                            else {
                                startedAt = System.currentTimeMillis() - elapsed
                                running = true
                            }
                        }.padding(vertical = 30.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(formatTime(elapsed), color = accentColor, fontSize = 66.sp, fontWeight = FontWeight.Light, letterSpacing = (-3).sp)
                        Spacer(Modifier.height(12.dp))
                        Text(
                            if (running) "TAP TO STOP" else "TAP TO START",
                            color = muted,
                            fontSize = 10.sp,
                            letterSpacing = 1.5.sp
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        OutlinedButton(onClick = { reset() }) { Text("RESET") }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = {
                            if (!running && elapsed > 0) {
                                solves = listOf(Solve(elapsed, formatTime(elapsed), scramble)) + solves
                                persistSolves(solves)
                                elapsed = 0
                                scramble = newScramble()
                            }
                        }) { Text("SAVE") }
                        Spacer(Modifier.width(8.dp))
                        OutlinedButton(onClick = { if (!running) scramble = newScramble() }) { Text("NEW SCRAMBLE") }
                    }
                    Spacer(Modifier.height(24.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Stat("SOLVES", solves.size.toString(), fg, muted)
                        Stat("BEST", solves.minByOrNull { it.millis }?.time ?: "—", fg, muted)
                        Stat(
                            "AVERAGE",
                            solves.take(5).takeIf { it.isNotEmpty() }
                                ?.let { formatTime(it.map(Solve::millis).average().toLong()) } ?: "—",
                            fg,
                            muted
                        )
                    }
                    Spacer(Modifier.height(26.dp))
                }

                Screen.HISTORY -> {
                    Text("History", Modifier.padding(top = 30.dp, bottom = 18.dp), color = fg, fontSize = 36.sp, fontWeight = FontWeight.Bold)
                    if (solves.isEmpty()) Text("No saved solves yet.", color = muted)
                    LazyColumn {
                        itemsIndexed(solves) { i, solve ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 13.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("${solves.size - i}", color = muted, modifier = Modifier.width(35.dp))
                                Text(solve.time, color = fg, fontSize = 20.sp, modifier = Modifier.weight(1f))
                                TextButton(onClick = {
                                    solves = solves.filterIndexed { index, _ -> index != i }
                                    persistSolves(solves)
                                }) { Text("DELETE") }
                            }
                            HorizontalDivider(color = if (light) Color.LightGray else Color(0xFF303030))
                        }
                    }
                }

                Screen.PERSONALIZE -> {
                    Text("Personalization", Modifier.padding(top = 30.dp, bottom = 24.dp), color = fg, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 18.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Appearance", color = fg, fontWeight = FontWeight.SemiBold)
                            Text("Dark or light surface", color = muted, fontSize = 12.sp)
                        }
                        Switch(checked = light, onCheckedChange = {
                            light = it
                            prefs.edit().putBoolean("light", it).apply()
                        })
                    }
                    Text("Accent color", color = fg, fontWeight = FontWeight.SemiBold)
                    Text("Choose a simple timer accent", color = muted, fontSize = 12.sp)
                    Row(Modifier.padding(top = 18.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf(0xFFE8E8E8L, 0xFFB6D7FFL, 0xFFFFC66DL, 0xFFB8D9B0L, 0xFFE7A9B8L).forEach { value ->
                            Box(
                                Modifier.size(38.dp)
                                    .background(Color(value.toULong()), RoundedCornerShape(50))
                                    .clickable {
                                        accent = value
                                        prefs.edit().putLong("accent", value).apply()
                                    }
                            )
                        }
                    }
                }

                Screen.AR -> {
                    Text("AR Cube Timer", Modifier.padding(top = 30.dp, bottom = 16.dp), color = fg, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Physical cube recognition is not implemented yet. This screen is reserved for genuine camera tracking and will not fake cube state or solve detection.",
                        color = muted,
                        lineHeight = 22.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun Stat(label: String, value: String, fg: Color, muted: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = fg, fontSize = 19.sp)
        Text(label, color = muted, fontSize = 9.sp, letterSpacing = 1.sp)
    }
}

private fun formatTime(ms: Long): String {
    val seconds = ms / 1000.0
    val minutes = (seconds / 60).toInt()
    val rest = seconds - minutes * 60
    return if (minutes > 0) String.format(Locale.US, "%d:%05.2f", minutes, rest)
    else String.format(Locale.US, "%.2f", seconds)
}

private fun newScramble(): String {
    val faces = listOf("R", "L", "U", "D", "F", "B")
    val suffix = listOf("", "'", "2")
    val axes = mapOf("R" to 0, "L" to 0, "U" to 1, "D" to 1, "F" to 2, "B" to 2)
    val result = mutableListOf<String>()
    while (result.size < 20) {
        val face = faces.random()
        if (result.lastOrNull()?.firstOrNull()?.toString() == face) continue
        if (result.lastOrNull()?.let { axes[it.first().toString()] == axes[face] } == true) continue
        result += face + suffix.random()
    }
    return result.joinToString(" ")
}
