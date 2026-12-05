package com.atlas.assistant

import android.Manifest
import android.app.role.RoleManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.view.accessibility.AccessibilityEvent
import android.accessibilityservice.AccessibilityService
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen

val Bg = Color(0xFF05010F)
val SurfaceDark = Color(0xFF120A2B)
val Violet = Color(0xFF8B5CF6)
val VioletLight = Color(0xFFC4B5FD)
val TextMain = Color(0xFFF3EEFF)

@Composable
fun AtlasTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Violet,
            onPrimary = Color.White,
            secondary = VioletLight,
            background = Bg,
            onBackground = TextMain,
            surface = SurfaceDark,
            onSurface = TextMain,
        ),
        content = content
    )
}

class AtlasAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}

class MainActivity : ComponentActivity() {
    private var refresh by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )
        setContent { AtlasTheme { AtlasApp(refresh) } }
    }

    override fun onResume() {
        super.onResume()
        refresh++
    }
}

@Composable
fun AtlasApp(refresh: Int) {
    var showHome by remember { mutableStateOf(false) }
    Surface(
        modifier = Modifier.fillMaxSize().systemBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        if (showHome) HomeScreen() else PermissionsScreen(refresh) { showHome = true }
    }
}

@Composable
fun HomeScreen() {
        add(Step("Ассистент по умолчанию", "Запуск Атласа как Bixby",
        isDone = ::isDefaultAssistant,
        intent = ::assistantIntent))
    var listening by remember { mutableStateOf(false) }

    val transition = rememberInfiniteTransition(label = "orb")
    val scale by transition.animateFloat(
        initialValue = 1f,
        targetValue = if (listening) 1.12f else 1.03f,
        animationSpec = infiniteRepeatable(
            tween(1400, easing = FastOutSlowInEasing), RepeatMode.Reverse
        ),
        label = "orbScale"
    )

    Column(
        Modifier.fillMaxSize().padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        Box(Modifier.size(220.dp).scale(scale), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.radialGradient(listOf(Violet.copy(alpha = 0.55f), Color.Transparent)),
                    radius = size.minDimension / 2
                )
                drawCircle(
                    color = VioletLight.copy(alpha = 0.5f),
                    radius = size.minDimension / 3,
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Violet.copy(alpha = 0.35f),
                    radius = size.minDimension / 2.3f,
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            Text("A", fontSize = 72.sp, fontWeight = FontWeight.Light, color = VioletLight)
        }

        Spacer(Modifier.height(12.dp))
        Text("Привет!", fontSize = 28.sp, fontWeight = FontWeight.SemiBold)
        Text(
            if (listening) "Атлас слушает…" else "Чем могу помочь?",
            color = VioletLight,
            fontSize = 16.sp
        )

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { listening = !listening },
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            contentPadding = PaddingValues(0.dp)
        ) {
            Text(if (listening) "■" else "🎤", fontSize = 28.sp)
        }

        Spacer(Modifier.weight(1f))

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickCard("💬", "Задать вопрос", Modifier.weight(1f))
                QuickCard("⚡", "Получить совет", Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickCard("📊", "Решить задачу", Modifier.weight(1f))
                QuickCard("⋯", "Ещё функции", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun QuickCard(icon: String, title: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.clickable { },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceDark),
        border = BorderStroke(1.dp, Violet.copy(alpha = 0.35f))
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text(title, fontSize = 15.sp)
        }
    }
}

class Step(
    val title: String,
    val why: String,
    val isDone: (Context) -> Boolean,
    val runtimePerms: Array<String>? = null,
    val intent: ((Context) -> Intent)? = null,
)

private fun Context.has(p: String) =
    ContextCompat.checkSelfPermission(this, p) == PackageManager.PERMISSION_GRANTED

private fun isAccessibilityOn(c: Context): Boolean {
    val me = ComponentName(c, AtlasAccessibilityService::class.java)
    val enabled = Settings.Secure.getString(
        c.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false
    return enabled.split(':').any { ComponentName.unflattenFromString(it) == me }
}

private fun isBatteryFree(c: Context) =
    (c.getSystemService(Context.POWER_SERVICE) as PowerManager)
        .isIgnoringBatteryOptimizations(c.packageName)

private fun isDefaultAssistant(c: Context): Boolean {
    if (Build.VERSION.SDK_INT < 29) return false
    val rm = c.getSystemService(RoleManager::class.java)
    return rm.isRoleAvailable(RoleManager.ROLE_ASSISTANT) &&
        rm.isRoleHeld(RoleManager.ROLE_ASSISTANT)
}

private fun assistantIntent(c: Context): Intent {
    if (Build.VERSION.SDK_INT >= 29) {
        val rm = c.getSystemService(RoleManager::class.java)
        if (rm.isRoleAvailable(RoleManager.ROLE_ASSISTANT))
            return rm.createRequestRoleIntent(RoleManager.ROLE_ASSISTANT)
    }
    return Intent(Settings.ACTION_VOICE_INPUT_SETTINGS)
}

fun buildSteps(): List<Step> = buildList {
    add(Step("Микрофон", "Слушать твои команды",
        isDone = { it.has(Manifest.permission.RECORD_AUDIO) },
        runtimePerms = arrayOf(Manifest.permission.RECORD_AUDIO)))

    if (Build.VERSION.SDK_INT >= 33)
        add(Step("Уведомления", "Показывать, что Атлас слушает",
            isDone = { it.has(Manifest.permission.POST_NOTIFICATIONS) },
            runtimePerms = arrayOf(Manifest.permission.POST_NOTIFICATIONS)))

    add(Step("Контакты и звонки", "Звонить по имени",
        isDone = { it.has(Manifest.permission.READ_CONTACTS) && it.has(Manifest.permission.CALL_PHONE) },
        runtimePerms = arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE)))

    add(Step("Работа в фоне", "Не засыпать при выключенном экране",
        isDone = ::isBatteryFree,
        intent = { Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:${it.packageName}")) }))

    add(Step("Управление экраном", "Нажимать и листать в других приложениях",
        isDone = ::isAccessibilityOn,
        intent = { Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS) }))

    add(Step("Ассистент по умолчанию", "Запуск Атласа как Bixby",
        isDone = ::isDefaultAssistant,
        intent = ::assistantIntent))
}

@Composable
fun PermissionsScreen(refresh: Int, onAllDone: () -> Unit) {
    val ctx = LocalContext.current
    val steps = remember { buildSteps() }
    var tick by remember { mutableIntStateOf(0) }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()) { tick++ }
    val intentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()) { tick++ }

    val done = remember(refresh, tick) { steps.map { it.isDone(ctx) } }
    val next = steps.indices.firstOrNull { !done[it] }?.let { steps[it] }

    fun run(s: Step) {
        try {
            s.runtimePerms?.let { permLauncher.launch(it) }
            s.intent?.let { intentLauncher.launch(it(ctx)) }
        } catch (e: Exception) {
            intentLauncher.launch(Intent(
                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                Uri.parse("package:${ctx.packageName}")))
        }
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Разрешения для Атласа", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(12.dp))

        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(steps) { i, s ->
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SurfaceDark)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(s.title, style = MaterialTheme.typography.titleMedium)
                            Text(s.why, style = MaterialTheme.typography.bodySmall)
                        }
                        if (done[i]) Text("✅")
                        else Button(onClick = { run(s) }) { Text("Разрешить") }
                    }
                }
            }
        }

        Button(
            onClick = { if (next == null) onAllDone() else run(next) },
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (next == null) "Готово, запустить Атласа" else "Дальше") }
    }
}
