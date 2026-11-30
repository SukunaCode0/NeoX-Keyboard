package helium314.keyboard.latin.ai
// Phase-1: multi-backend provider. Uses HttpURLConnection (no new dep) so debug APK still builds.
// SPDX-License-Identifier: GPL-3.0-only
import android.content.Context
import helium314.keyboard.latin.utils.prefs
import kotlinx.serialization.json.*
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class AiMsg(val role: String, val content: String)

interface AiProvider {
  fun chat(messages: List<AiMsg>, systemStyle: String?): String
}

object AiProviderFactory {
  fun fromPrefs(ctx: Context): AiProvider {
    val p = ctx.prefs()
    val provider = p.getString("pref_ai_provider", "deepseek") ?: "deepseek"
    if (provider == "pollinations") return PollinationsProvider()
    val endpoint = p.getString("pref_ai_endpoint", AiEndpoints.DEEPSEEK_URL) ?: AiEndpoints.DEEPSEEK_URL
    val model = p.getString("pref_ai_model", AiEndpoints.DEEPSEEK_MODEL) ?: AiEndpoints.DEEPSEEK_MODEL
    val key = p.getString("pref_ai_api_key", "") ?: ""
    return OpenAiCompatibleProvider(endpoint, model, key)
  }
}

class OpenAiCompatibleProvider(
  private val endpoint: String,
  private val model: String,
  private val apiKey: String
) : AiProvider {
  override fun chat(messages: List<AiMsg>, systemStyle: String?): String {
    val all = buildList {
      if (!systemStyle.isNullOrBlank()) add(AiMsg("system", systemStyle))
      addAll(messages)
    }
    val payload = buildJsonObject {
      put("model", model)
      put("messages", buildJsonArray {
        all.forEach { m -> add(buildJsonObject { put("role", m.role); put("content", m.content) }) }
      })
      put("stream", false)
    }.toString()
    val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
      requestMethod = "POST"
      connectTimeout = 30000; readTimeout = 60000
      doOutput = true
      setRequestProperty("Content-Type", "application/json")
      if (apiKey.isNotBlank()) setRequestProperty("Authorization", "Bearer $apiKey")
    }
    OutputStreamWriter(conn.outputStream).use { it.write(payload) }
    val code = conn.responseCode
    val stream = if (code in 200..299) conn.inputStream else conn.errorStream
    val body = BufferedReader(InputStreamReader(stream)).readText()
    if (code !in 200..299) throw IllegalStateException("AI error $code: ${body.take(300)}")
    val json = Json.parseToJsonElement(body).jsonObject
    return json["choices"]?.jsonArray?.getOrNull(0)?.jsonObject
      ?.get("message")?.jsonObject?.get("content")?.jsonPrimitive?.content
      ?: json["choices"]?.jsonArray?.getOrNull(0)?.jsonObject
        ?.get("text")?.jsonPrimitive?.content
      ?: throw IllegalStateException("unexpected AI response")
  }
}

class PollinationsProvider : AiProvider {
  override fun chat(messages: List<AiMsg>, systemStyle: String?): String {
    val prompt = ((systemStyle?.let { "$it\n\n" } ?: "") +
      messages.joinToString("\n") { "${it.role}: ${it.content}" })
    val url = AiEndpoints.POLLINATIONS_URL + URLEncoder.encode(prompt, "UTF-8")
    val conn = (URL(url).openConnection() as HttpURLConnection).apply {
      requestMethod = "GET"; connectTimeout = 30000; readTimeout = 60000
    }
    val code = conn.responseCode
    val body = BufferedReader(InputStreamReader(if (code in 200..299) conn.inputStream else conn.errorStream)).readText()
    if (code !in 200..299) throw IllegalStateException("Pollinations error $code")
    return body
  }
}
