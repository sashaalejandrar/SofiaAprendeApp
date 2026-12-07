package site.mannysys.sofiaaprende.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/** API de Aprender Sofia (edu_*), mismo contrato que la web. */
object EduApi {
    const val BASE = "https://aprender.sofiareborn.mannysys.site/api.php"
    const val SOFIA_API = "https://sofiareborn.mannysys.site/api.php"
    const val SITE = "https://aprender.sofiareborn.mannysys.site"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS).readTimeout(30, TimeUnit.SECONDS).build()

    private lateinit var prefs: android.content.SharedPreferences
    fun init(ctx: Context) { prefs = ctx.getSharedPreferences("edu", Context.MODE_PRIVATE) }

    var token: String?
        get() = prefs.getString("token", null)
        set(v) = prefs.edit().putString("token", v).apply()
    var userJson: String?
        get() = prefs.getString("user", null)
        set(v) = prefs.edit().putString("user", v).apply()

    fun logout() { prefs.edit().remove("token").remove("user").clear().apply() }

    class ApiError(val status: Int, message: String) : Exception(message)

    private suspend fun call(base: String, action: String, body: JSONObject?, params: Map<String, String>, withToken: Boolean): JSONObject = withContext(Dispatchers.IO) {
        val qs = StringBuilder(base).append("?action=").append(action)
        params.forEach { (k, v) -> qs.append('&').append(k).append('=').append(java.net.URLEncoder.encode(v, "UTF-8")) }
        if (withToken) token?.let { qs.append("&token=").append(it) }
        val rb = Request.Builder().url(qs.toString())
            .header("X-Requested-With", "XMLHttpRequest")
            .header("Content-Type", "application/json")
        if (withToken) token?.let { rb.header("Authorization", "Bearer $it") }
        val req = if (body != null) {
            rb.method("POST", body.toString().toRequestBody("application/json".toMediaType())).build()
        } else rb.get().build()
        client.newCall(req).execute().use { res ->
            val text = res.body?.string() ?: "{}"
            val json = try { JSONObject(text) } catch (e: Exception) { throw ApiError(res.code, "Respuesta inválida") }
            if (!res.isSuccessful) throw ApiError(res.code, json.optString("error", "Error ${res.code}"))
            json
        }
    }

    suspend fun get(action: String, params: Map<String, String> = emptyMap()) = call(BASE, action, null, params, true)
    suspend fun post(action: String, body: JSONObject? = null, params: Map<String, String> = emptyMap()) = call(BASE, action, body, params, true)

    // API de Reborn (login/registro/SSO emiten mobile_token)
    suspend fun sofiaPost(action: String, body: JSONObject) = call(SOFIA_API, action, body, emptyMap(), false)

    // ---------- flujo de sesión (igual que la web) ----------
    suspend fun login(email: String, pass: String) {
        val r = sofiaPost("mobile_login", JSONObject().put("email", email).put("password", pass))
        exchange(r.optString("token"))
    }
    suspend fun register(name: String, email: String, pass: String) {
        val r = sofiaPost("mobile_register", JSONObject().put("name", name).put("email", email).put("password", pass))
        exchange(r.optString("token"))
    }
    private suspend fun exchange(mobileToken: String) {
        val r = post("edu_session", JSONObject().put("token", mobileToken))
        token = r.optString("token", mobileToken)
        userJson = r.optJSONObject("user")?.toString()
    }
    suspend fun sso(code: String) {
        val r = post("edu_sso", JSONObject().put("code", code))
        token = r.optString("token")
        userJson = r.optJSONObject("user")?.toString()
    }
}
