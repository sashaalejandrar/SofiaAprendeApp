package site.mannysys.sofiaaprende.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import org.json.JSONObject
import site.mannysys.sofiaaprende.data.EduApi
import site.mannysys.sofiaaprende.ui.*

// ---------- estado edu ----------
data class EduState(
    val xp: Int, val streak: Int, val lessonsDone: Int, val totalLessons: Int,
    val lessonsToday: Int, val modules: List<ModuleData>,
)
data class ModuleData(val id: String, val title: String, val icon: String, val lessons: List<LessonRef>)
data class LessonRef(val id: String, val title: String, val unlocked: Boolean, val done: Boolean, val bestRating: String)

suspend fun loadEduState(): EduState {
    val j = EduApi.get("edu_state")
    val mods = mutableListOf<ModuleData>()
    val arr = j.optJSONArray("modules") ?: org.json.JSONArray()
    for (i in 0 until arr.length()) {
        val m = arr.getJSONObject(i)
        val lessons = mutableListOf<LessonRef>()
        val la = m.optJSONArray("lessons") ?: org.json.JSONArray()
        for (k in 0 until la.length()) {
            val l = la.getJSONObject(k)
            lessons.add(LessonRef(
                l.optString("id"), l.optString("title"),
                l.optBoolean("unlocked"), l.optBoolean("done"),
                l.optString("best_rating", ""),
            ))
        }
        mods.add(ModuleData(m.optString("id"), m.optString("title", m.optString("name", "Módulo")), m.optString("icon", "📘"), lessons))
    }
    return EduState(
        j.optInt("xp"), j.optInt("streak"), j.optInt("lessons_done"), j.optInt("total_lessons"),
        j.optInt("lessons_today"), mods,
    )
}

fun levelInfo(xp: Int): Pair<Int, Int> {
    val level = xp / 200 + 1
    val into = xp % 200
    return level to (into * 100 / 200)
}

// ---------- pantalla principal: camino de aprendizaje ----------
@Composable
fun LearnScreen(state: EduState?, loading: Boolean, onRefresh: () -> Unit, onLesson: (String) -> Unit) {
    var confetti by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Brand.BgDeep, Brand.Bg)))) {
        // header con XP / racha / nivel
        Card(colors = CardDefaults.cardColors(containerColor = Brand.Surface), shape = RoundedCornerShape(20.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Brand.Border), modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Column(Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SofiAvatar("idle", 50)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        val (lvl, pct) = levelInfo(state?.xp ?: 0)
                        Text("Nivel $lvl · ${state?.xp ?: 0} XP", color = Brand.Text, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(8.dp).clip(RoundedCornerShape(99.dp)), color = Brand.Magenta, trackColor = Brand.Border)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                    StatPill("🔥", "${state?.streak ?: 0}", "racha")
                    StatPill("📖", "${state?.lessonsDone ?: 0}/${state?.totalLessons ?: 0}", "lecciones")
                    StatPill("✅", "${state?.lessonsToday ?: 0}", "hoy")
                }
            }
        }

        if (loading && state == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Brand.Violet) }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalArrangement = Arrangement.spacedBy(14.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                state?.modules?.forEachIndexed { mi, m ->
                    item {
                        // separador de "temporada" cada 5 módulos
                        if (mi > 0 && mi % 5 == 0) {
                            Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                HorizontalDivider(Modifier.weight(1f), color = Brand.Border)
                                Text("  Temporada ${mi / 5 + 1}  ", color = Brand.Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                HorizontalDivider(Modifier.weight(1f), color = Brand.Border)
                            }
                        }
                        ModuleCard(m, onLesson, onRefresh)
                    }
                }
            }
        }
        Confetti(confetti, Modifier.fillMaxSize())
    }
}

@Composable
fun StatPill(icon: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 20.sp)
        Text(value, color = Brand.Text, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        Text(label, color = Brand.Muted, fontSize = 10.sp)
    }
}

@Composable
fun ModuleCard(m: ModuleData, onLesson: (String) -> Unit, onRefresh: () -> Unit) {
    var expanded by remember { mutableStateOf(true) }
    val doneCount = m.lessons.count { it.done }
    Card(colors = CardDefaults.cardColors(containerColor = Brand.Surface), shape = RoundedCornerShape(18.dp), border = androidx.compose.foundation.BorderStroke(1.dp, Brand.Border)) {
        Column(Modifier.padding(14.dp)) {
            Row(Modifier.fillMaxWidth().clickable { expanded = !expanded; SoundFx.play("click") }, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Brush.radialGradient(listOf(Brand.Violet.copy(alpha = 0.4f), Brand.Cyan.copy(alpha = 0.1f)))), contentAlignment = Alignment.Center) {
                    Text(m.icon.ifBlank { "📘" }, fontSize = 22.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(m.title, color = Brand.Text, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("$doneCount/${m.lessons.size} lecciones", color = Brand.Muted, fontSize = 11.sp)
                }
                Text(if (expanded) "▾" else "▸", color = Brand.Cyan, fontSize = 16.sp)
            }
            AnimatedVisibility(expanded) {
                Column(Modifier.padding(top = 10.dp)) {
                    m.lessons.forEachIndexed { i, l ->
                        LessonNode(i, l, onLesson)
                    }
                }
            }
        }
    }
}

@Composable
fun LessonNode(idx: Int, l: LessonRef, onLesson: (String) -> Unit) {
    val done = l.done
    val locked = !l.unlocked
    val color = when {
        done -> Brand.Green
        locked -> Brand.Muted.copy(alpha = 0.4f)
        else -> Brand.Violet
    }
    Row(
        Modifier.fillMaxWidth().padding(vertical = 6.dp).clip(RoundedCornerShape(12.dp))
            .background(if (locked) Brand.BgDeep else Brand.SurfaceHi.copy(alpha = 0.5f))
            .clickable(enabled = !locked) { SoundFx.play(if (done) "click" else "coin"); onLesson(l.id) }
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).background(color.copy(alpha = 0.18f)).border(1.5.dp, color, CircleShape), contentAlignment = Alignment.Center) {
            Text(if (done) "✓" else if (locked) "🔒" else "${idx + 1}", color = color, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
        }
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(l.title, color = if (locked) Brand.Muted else Brand.Text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 2)
            if (l.bestRating.isNotBlank()) Text("Mejor: ${l.bestRating}", color = Brand.Gold, fontSize = 10.sp)
        }
        Text(if (done) "🏆" else if (locked) "" else "▶", color = if (done) Brand.Gold else Brand.Cyan, fontSize = 15.sp)
    }
}

// ---------- reproductor de lección ----------
@Composable
fun LessonPlayer(lessonId: String, onClose: () -> Unit, onFinished: () -> Unit) {
    var lesson by remember { mutableStateOf<JSONObject?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var qi by remember { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<Int?>(null) }
    var checked by remember { mutableStateOf<JSONObject?>(null) }
    var answers by remember { mutableStateOf<List<Int?>>(emptyList()) }
    var result by remember { mutableStateOf<JSONObject?>(null) }
    var busy by remember { mutableStateOf(false) }
    var confetti by remember { mutableIntStateOf(0) }
    val startedAt = remember { System.currentTimeMillis() }
    val scope = rememberCoroutineScope()

    fun submit() {
        scope.launch {
            busy = true
            try {
                val time = ((System.currentTimeMillis() - startedAt) / 1000).toInt()
                val ansArr = org.json.JSONArray()
                answers.forEach { ansArr.put(it ?: -1) }
                val r = EduApi.post("edu_submit", JSONObject().put("lesson_id", lessonId).put("answers", ansArr).put("time_seconds", time))
                result = r
                confetti = System.currentTimeMillis().toInt()
                SoundFx.play(if (r.optString("rating") == "perfecta") "levelup" else "success")
            } catch (e: Exception) { err = e.message; SoundFx.play("error") }
            busy = false
        }
    }

    LaunchedEffect(lessonId) {
        try {
            val r = EduApi.get("edu_lesson", mapOf("id" to lessonId))
            lesson = r.optJSONObject("lesson")
            answers = List(lesson?.optJSONArray("questions")?.length() ?: 0) { null }
        } catch (e: Exception) { err = e.message }
    }

    val questions = lesson?.optJSONArray("questions")
    val total = questions?.length() ?: 0
    val q = questions?.optJSONObject(qi)
    val progress = if (total > 0) (qi + if (result != null) 1 else 0) * 100 / total else 0

    Box(Modifier.fillMaxSize().background(Brand.Bg)) {
        Column(Modifier.fillMaxSize().padding(16.dp)) {
            // header
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = { SoundFx.play("click"); onClose() }) { Text("‹ Salir", color = Brand.Muted) }
                Spacer(Modifier.weight(1f))
                Text("${qi + 1}/$total", color = Brand.Cyan, fontWeight = FontWeight.Bold)
            }
            LinearProgressIndicator(progress = { progress / 100f }, modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).height(8.dp).clip(RoundedCornerShape(99.dp)), color = Brand.Magenta, trackColor = Brand.Border)

            when {
                err != null -> EmptyState("⚠️", err!!)
                lesson == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Brand.Violet) }
                result != null -> LessonResult(result!!, onClose = { onFinished(); onClose() })
                q != null -> {
                    Text(q.optString("q"), color = Brand.Text, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 16.dp))
                    val opts = q.optJSONArray("options") ?: org.json.JSONArray()
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (i in 0 until opts.length()) {
                            val optText = opts.optString(i)
                            val isPicked = picked == i
                            val isRight = checked?.optBoolean("correct") == true && checked?.optInt("right_answer") == i
                            val isWrong = isPicked && checked != null && !checked!!.optBoolean("correct")
                            val bg = when {
                                isRight -> Brand.Green.copy(alpha = 0.2f)
                                isWrong -> Brand.Red.copy(alpha = 0.2f)
                                isPicked -> Brand.Violet.copy(alpha = 0.3f)
                                else -> Brand.Surface
                            }
                            val border = when {
                                isRight -> Brand.Green; isWrong -> Brand.Red; isPicked -> Brand.Cyan; else -> Brand.Border
                            }
                            Card(
                                onClick = { if (checked == null) { picked = i; SoundFx.play("click") } },
                                colors = CardDefaults.cardColors(containerColor = bg),
                                shape = RoundedCornerShape(14.dp),
                                border = androidx.compose.foundation.BorderStroke(if (isPicked || isRight || isWrong) 1.5.dp else 1.dp, border),
                            ) {
                                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Box(Modifier.size(28.dp).clip(CircleShape).background(border.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                                        Text("${'A' + i}", color = border, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Text(optText, color = Brand.Text, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                    if (isRight) Text("✓", color = Brand.Green, fontWeight = FontWeight.ExtraBold)
                                    if (isWrong) Text("✗", color = Brand.Red, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                    checked?.let { c ->
                        Card(colors = CardDefaults.cardColors(containerColor = Brand.SurfaceHi), shape = RoundedCornerShape(14.dp), modifier = Modifier.padding(top = 14.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(if (c.optBoolean("correct")) "¡Correcto! 🎉" else "Casi — la respuesta era ${'A' + c.optInt("right_answer")}", color = if (c.optBoolean("correct")) Brand.Green else Brand.Gold, fontWeight = FontWeight.Bold)
                                c.optString("explain").takeIf { it.isNotBlank() }?.let { Text(it, color = Brand.Muted, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp)) }
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (checked == null) {
                            GradientButton("Verificar", {
                                if (picked == null) return@GradientButton
                                busy = true
                                scope.launch {
                                    try {
                                        val r = EduApi.post("edu_check", JSONObject().put("lesson_id", lessonId).put("question_index", qi).put("answer", picked))
                                        checked = r
                                        if (r.optBoolean("correct")) SoundFx.play("success") else SoundFx.play("error")
                                    } catch (e: Exception) { err = e.message }
                                    busy = false
                                }
                            }, Modifier.weight(1f), "✓")
                        } else {
                            GradientButton(if (qi < total - 1) "Siguiente →" else "Terminar 🏁", {
                                answers = answers.toMutableList().also { it[qi] = picked }
                                if (qi < total - 1) { qi++; picked = null; checked = null } else submit()
                            }, Modifier.weight(1f), "→")
                        }
                    }
                }
            }
        }
        LoadingOverlay(busy, "Revisando…")
        Confetti(confetti, Modifier.fillMaxSize())
    }
}

@Composable
fun LessonResult(r: JSONObject, onClose: () -> Unit) {
    val rating = r.optString("rating")
    val meta = when (rating) {
        "perfecta" -> "🏆" to "¡Lección perfecta!"
        "buena" -> "⭐" to "¡Muy bien!"
        "intermedia" -> "💪" to "Vas bien, pero puedes más"
        else -> "🌱" to "Sigue practicando"
    }
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        SofiAvatar(if (rating == "perfecta" || rating == "buena") "celebrate" else "idle", 90)
        Spacer(Modifier.height(16.dp))
        Text(meta.first, fontSize = 52.sp)
        Text(meta.second, color = Brand.Text, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text("${r.optInt("correct")}/${r.optInt("total")} correctas · +${r.optInt("xp_earned")} XP", color = Brand.Muted)
        Spacer(Modifier.height(24.dp))
        GradientButton("Continuar", onClose, Modifier.fillMaxWidth(), "→")
    }
}
