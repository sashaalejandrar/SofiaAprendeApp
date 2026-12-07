package site.mannysys.sofiaaprende.ui.screens

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import org.json.JSONObject
import site.mannysys.sofiaaprende.BuildConfig
import site.mannysys.sofiaaprende.data.EduApi
import site.mannysys.sofiaaprende.ui.*

// ---------- Desafíos ----------
@Composable
fun ChallengesScreen(state: EduState?) {
    val d = state ?: return
    val allLessons = d.modules.flatMap { it.lessons }
    val perfects = allLessons.count { it.bestRating == "perfecta" }
    val challenges = listOf(
        Chal("📖", "Primera lección del día", "Completa al menos una lección hoy", 1, d.lessonsToday),
        Chal("🔥", "Racha de 3 días", "Estudia 3 días seguidos", 3, d.streak),
        Chal("🏆", "Lección perfecta", "Consigue una lección perfecta", 1, perfects),
        Chal("📚", "Mitad del camino", "Completa la mitad de las lecciones", d.totalLessons / 2, d.lessonsDone),
        Chal("🌟", "Coleccionista", "Completa 10 lecciones", 10, d.lessonsDone),
    )
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Desafíos", color = Brand.Text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Retos diarios y semanales", color = Brand.Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(challenges) { (icon, name, desc, target, cur) ->
                val done = cur >= target
                Card(colors = CardDefaults.cardColors(containerColor = Brand.Surface), shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (done) Brand.Green else Brand.Border)) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(icon, fontSize = 30.sp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(name, color = Brand.Text, fontWeight = FontWeight.Bold)
                            Text(desc, color = Brand.Muted, fontSize = 11.sp)
                            LinearProgressIndicator(progress = { (cur.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(6.dp).clip(RoundedCornerShape(99.dp)), color = if (done) Brand.Green else Brand.Magenta, trackColor = Brand.Border)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(if (done) "✓" else "$cur/$target", color = if (done) Brand.Green else Brand.Cyan, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
        }
    }
}

// ---------- Logros ----------
@Composable
fun AchievementsScreen(state: EduState?) {
    val d = state ?: return
    val lessons = d.modules.flatMap { it.lessons }
    val (lvl, _) = levelInfo(d.xp)
    val badges = listOf(
        Quad("🌱", "Primera lección", "Completa tu primera lección", d.lessonsDone >= 1),
        Quad("🔥", "Racha de fuego", "3 días seguidos estudiando", d.streak >= 3),
        Quad("📖", "Estudiante", "10 lecciones completadas", d.lessonsDone >= 10),
        Quad("🏆", "Perfeccionista", "Una lección perfecta", lessons.any { it.bestRating == "perfecta" }),
        Quad("🚀", "Nivel 5", "Alcanza el nivel 5", lvl >= 5),
        Quad("💎", "Nivel 10", "Alcanza el nivel 10", lvl >= 10),
        Quad("👑", "Leyenda Sofi", "Alcanza el nivel 21", lvl >= 21),
        Quad("🌙", "Noctámbulo", "Lecciones en 7 días distintos", d.streak >= 7),
    )
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Logros", color = Brand.Text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Text("Insignias por tu progreso", color = Brand.Muted, fontSize = 12.sp)
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 100.dp)) {
            items(badges.chunked(2)) { row ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { b ->
                        Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = if (b.fourth) Brand.Surface else Brand.BgDeep), shape = RoundedCornerShape(16.dp), border = androidx.compose.foundation.BorderStroke(1.dp, if (b.fourth) Brand.Gold.copy(alpha = 0.6f) else Brand.Border)) {
                            Column(Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(b.first, fontSize = 34.sp, modifier = Modifier.then(Modifier.alpha(if (b.fourth) 1f else 0.35f)))
                                Text(b.second, color = if (b.fourth) Brand.Text else Brand.Muted, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(b.third, color = Brand.Muted, fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}
private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
private data class Chal(val icon: String, val name: String, val desc: String, val target: Int, val cur: Int)

// ---------- Perfil ----------
@Composable
fun ProfileScreen(state: EduState?) {
    val d = state
    val (lvl, pct) = levelInfo(d?.xp ?: 0)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // hero perfil
        Card(colors = CardDefaults.cardColors(containerColor = Brand.Surface), shape = RoundedCornerShape(22.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Brand.Border)) {
            Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                SofiAvatar("celebrate", 84)
                Spacer(Modifier.height(10.dp))
                Text(eduUserName(), color = Brand.Text, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("Nivel $lvl · ${d?.xp ?: 0} XP", color = Brand.Magenta, fontWeight = FontWeight.Bold)
                LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().padding(top = 10.dp).height(8.dp).clip(RoundedCornerShape(99.dp)), color = Brand.Cyan, trackColor = Brand.Border)
            }
        }
        SectionCard("Tu progreso") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatPill("📖", "${d?.lessonsDone ?: 0}", "lecciones")
                StatPill("🔥", "${d?.streak ?: 0}", "racha")
                StatPill("✅", "${d?.lessonsToday ?: 0}", "hoy")
                StatPill("🏆", "${d?.modules?.flatMap { it.lessons }?.count { it.bestRating == "perfecta" } ?: 0}", "perfectas")
            }
        }
        SectionCard("Certificaciones") {
            Text("Las certificaciones se habilitan al completar módulos — disponible también en la web.", color = Brand.Muted, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            GradientButton("Abrir certificaciones web", { }, Modifier.fillMaxWidth(), "🎓")
        }
    }
}

fun eduUserName(): String = try {
    val u = JSONObject(EduApi.userJson ?: "{}")
    u.optString("name").ifBlank { u.optString("email").substringBefore('@') }.ifBlank { "Estudiante" }
} catch (e: Exception) { "Estudiante" }

// ---------- Ajustes ----------
@Composable
fun SettingsScreen(onLogout: () -> Unit, onOpenWeb: () -> Unit) {
    var sounds by remember { mutableStateOf(SoundFx.enabled) }
    var updateInfo by remember { mutableStateOf<String?>(null) }
    var updateRel by remember { mutableStateOf<Updater.Release?>(null) }
    var showUpdate by remember { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Ajustes", color = Brand.Text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)

        SectionCard("Perfil") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SofiAvatar("idle", 54)
                Spacer(Modifier.width(14.dp))
                Column {
                    Text(eduUserName(), color = Brand.Text, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text(runCatching { JSONObject(EduApi.userJson ?: "{}").optString("email") }.getOrNull() ?: "", color = Brand.Muted, fontSize = 12.sp)
                }
            }
        }

        SectionCard("Sonido y efectos") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Efectos de sonido", color = Brand.Text, fontWeight = FontWeight.SemiBold)
                    Text("Aciertos, monedas y nivel ups", color = Brand.Muted, fontSize = 11.sp)
                }
                Switch(checked = sounds, onCheckedChange = { sounds = it; SoundFx.enabled = it; if (it) SoundFx.play("success") }, colors = SwitchDefaults.colors(checkedTrackColor = Brand.Violet))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Click" to "click", "Éxito" to "success", "Error" to "error", "Moneda" to "coin", "Nivel" to "levelup").forEach { (label, snd) ->
                    SuggestionChip(label) { SoundFx.play(snd) }
                }
            }
        }

        SectionCard("Versión y actualizaciones") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Aprender Sofia v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})", color = Brand.Text, fontWeight = FontWeight.SemiBold)
                    Text(updateInfo ?: "App dedicada · Android + Windows", color = Brand.Muted, fontSize = 11.sp)
                }
                OutlinedButton(onClick = {
                    SoundFx.play("whoosh"); updateInfo = "Buscando…"
                    Updater.check(ctx) { r ->
                        if (r == null) updateInfo = "Sin conexión o sin releases"
                        else if (Updater.isNewer(r.version)) { updateRel = r; showUpdate = true; updateInfo = "v${r.version} disponible" }
                        else { updateInfo = "Estás al día"; SoundFx.play("success") }
                    }
                }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Brand.Cyan)) { Text("Buscar update", fontSize = 12.sp) }
            }
        }

        SectionCard("Web completa") {
            GradientButton("Abrir versión web", { SoundFx.play("click"); onOpenWeb() }, Modifier.fillMaxWidth(), "🌐")
        }

        SectionCard("Sesión") {
            GradientButton("Cerrar sesión", {
                SoundFx.play("whoosh"); EduApi.logout(); onLogout()
            }, Modifier.fillMaxWidth(), "⏻")
        }

        Text("Aprender Sofia Reborn · 💜 Aprende finanzas sin dolor", color = Brand.Muted.copy(alpha = 0.5f), fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
    }

    if (showUpdate && updateRel != null) {
        SofiaDialog(onDismiss = { showUpdate = false }, title = "Actualización v${updateRel!!.version}", confirmText = "Descargar", onConfirm = {
            SoundFx.play("coin"); Updater.download(ctx, updateRel!!) { ok -> if (ok) updateInfo = "Descarga iniciada" }
        }, dismissText = "Luego") {
            Text(updateRel!!.notes.ifBlank { "Nueva versión disponible." }, color = Brand.Muted, fontSize = 13.sp, maxLines = 6)
        }
    }
}

// ---------- WebView (misma sesión edu_token) ----------
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun WebScreen(onBack: () -> Unit) {
    var loading by remember { mutableStateOf(true) }
    var progress by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(Brand.Bg)) {
        Row(Modifier.fillMaxWidth().background(Brand.Surface).padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = { SoundFx.play("click"); onBack() }) { Text("‹ App", color = Brand.Cyan, fontWeight = FontWeight.Bold) }
            Text("Aprender · Web", color = Brand.Text, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), maxLines = 1)
            Text("v${BuildConfig.VERSION_NAME}", color = Brand.Muted, fontSize = 11.sp)
        }
        if (loading) LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().height(3.dp), color = Brand.Cyan, trackColor = Brand.Border)
        AndroidView(
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    settings.userAgentString = settings.userAgentString + " SofiaAprendeApp/${BuildConfig.VERSION_NAME}"
                    webChromeClient = object : android.webkit.WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) { progress = newProgress; loading = newProgress < 100 }
                    }
                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            loading = true
                            EduApi.token?.let { tok ->
                                val user = EduApi.userJson?.replace("\\", "\\\\")?.replace("'", "\\'") ?: "{}"
                                view?.evaluateJavascript("try{localStorage.setItem('edu_token','$tok');localStorage.setItem('edu_user','$user')}catch(e){}", null)
                            }
                        }
                        override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                            val u = request?.url?.toString() ?: return false
                            return if (u.startsWith(EduApi.SITE)) false else { android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(u)).also { ctx.startActivity(it) }; true }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxSize(),
            update = { w -> if (w.url == null) w.loadUrl(EduApi.SITE + "/login") },
        )
    }
}
