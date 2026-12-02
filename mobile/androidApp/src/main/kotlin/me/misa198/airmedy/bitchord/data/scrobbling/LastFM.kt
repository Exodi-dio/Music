package me.misa198.airmedy.bitchord.data.scrobbling

import java.security.MessageDigest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import me.misa198.airmedy.bitchord.data.Http
import okhttp3.FormBody
import okhttp3.Request

/** Last.fm's password-session API, used by BitChord's account settings. */
object LastFM {
    const val DEFAULT_API_ENDPOINT = "https://ws.audioscrobbler.com/2.0/"

    @Serializable
    data class Session(val name: String, val key: String, val subscriber: Int = 0)

    @Serializable
    data class Authentication(val session: Session)

    private var apiKey = ""
    private var secret = ""
    private val json = Json { ignoreUnknownKeys = true }

    fun initialize(apiKey: String, secret: String) {
        this.apiKey = apiKey
        this.secret = secret
    }

    suspend fun getMobileSession(username: String, password: String): Result<Authentication> = withContext(Dispatchers.IO) {
        runCatching {
            val params = sortedMapOf(
                "method" to "auth.getMobileSession",
                "username" to username,
                "password" to password,
                "api_key" to apiKey,
            )
            val signature = md5(params.entries.joinToString("") { it.key + it.value } + secret)
            val body = FormBody.Builder().apply {
                params.forEach { (key, value) -> add(key, value) }
                add("api_sig", signature)
                add("format", "json")
            }.build()
            val request = Request.Builder().url(DEFAULT_API_ENDPOINT).post(body).build()
            val text = Http.client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("Last.fm HTTP ${response.code}")
                response.body?.string().orEmpty()
            }
            val root = json.parseToJsonElement(text) as? JsonObject ?: error("Invalid Last.fm response")
            if (root["error"] != null) {
                error(root["message"]?.jsonPrimitive?.contentOrNull ?: "Last.fm sign-in failed")
            }
            val session = root["session"] as? JsonObject ?: error("Last.fm did not return a session")
            Authentication(
                Session(
                    name = session["name"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    key = session["key"]?.jsonPrimitive?.contentOrNull.orEmpty(),
                    subscriber = session["subscriber"]?.jsonPrimitive?.intOrNull ?: 0,
                ),
            )
        }
    }

    private fun md5(value: String): String = MessageDigest.getInstance("MD5")
        .digest(value.toByteArray())
        .joinToString("") { "%02x".format(it) }
}
