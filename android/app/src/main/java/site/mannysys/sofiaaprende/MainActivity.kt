package site.mannysys.sofiaaprende

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch
import site.mannysys.sofiaaprende.data.EduApi
import site.mannysys.sofiaaprende.ui.Brand
import site.mannysys.sofiaaprende.ui.LoadingOverlay
import site.mannysys.sofiaaprende.ui.SofiaTheme
import site.mannysys.sofiaaprende.ui.SoundFx
import site.mannysys.sofiaaprende.ui.screens.*

class MainActivity : ComponentActivity() {
    private val notifLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent { SofiaTheme { SofiaRoot() } }
    }
}

@Composable
fun SofiaRoot() {
    var logged by remember { mutableStateOf(EduApi.token != null) }
    var edu by remember { mutableStateOf<EduState?>(null) }
    var loading by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var activeLesson by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val nav = rememberNavController()

    fun refresh() {
        scope.launch {
            loading = true; err = null
            try { edu = loadEduState(); SoundFx.play("whoosh") }
            catch (e: Exception) { err = e.message }
            loading = false
        }
    }
    LaunchedEffect(logged) { if (logged) refresh() }

    if (!logged) { LoginScreen(onLogged = { logged = true }); return }

    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route ?: "learn"
    val inPlayer = activeLesson != null || route.startsWith("web")

    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Brand.BgDeep, Brand.Bg)))) {
        Box(Modifier.weight(1f)) {
            if (activeLesson != null) {
                LessonPlayer(activeLesson!!, onClose = { activeLesson = null }, onFinished = { refresh() })
            } else {
                NavHost(navController = nav, startDestination = "learn") {
                    composable("learn") { LearnScreen(edu, loading, ::refresh) { id -> activeLesson = id } }
                    composable("challenges") { ChallengesScreen(edu) }
                    composable("achievements") { AchievementsScreen(edu) }
                    composable("profile") { ProfileScreen(edu) }
                    composable("settings") { SettingsScreen(onLogout = { logged = false; edu = null; nav.navigate("learn") { popUpTo(0) } }, onOpenWeb = { nav.navigate("web") }) }
                    composable("web") { WebScreen(onBack = { nav.popBackStack() }) }
                }
            }
        }
        if (!inPlayer) {
            NavigationBar(containerColor = Brand.Surface, tonalElevation = 0.dp) {
                val items = listOf(
                    Triple("learn", "🗺️", "Aprender"), Triple("challenges", "🏆", "Retos"),
                    Triple("achievements", "🎖️", "Logros"), Triple("profile", "👤", "Perfil"),
                    Triple("settings", "⚙️", "Ajustes"),
                )
                items.forEach { (r, icon, label) ->
                    NavigationBarItem(
                        selected = route == r,
                        onClick = { SoundFx.play("click"); if (route != r) nav.navigate(r) { launchSingleTop = true; popUpTo("learn") { saveState = true }; restoreState = true } },
                        icon = { Text(icon, fontSize = 19.sp) },
                        label = { Text(label, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Brand.Magenta, selectedTextColor = Brand.Magenta,
                            unselectedIconColor = Brand.Muted, unselectedTextColor = Brand.Muted,
                            indicatorColor = Brand.Violet.copy(alpha = 0.25f),
                        ),
                    )
                }
            }
        }
        LoadingOverlay(loading && edu == null, "Trazando tu camino…")
        err?.let {
            LaunchedEffect(it) { SoundFx.play("error"); kotlinx.coroutines.delay(3000); err = null }
        }
    }
}

