package io.github.lightsongbook.core

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.net.HttpURLConnection
import java.net.URL

/**
 * Asks GitHub for the newest release of this tool. Installing stays with Bright Market or the
 * Tool Manager: a tool cannot install packages itself.
 */
object UpdateCheck {

    /** Must match versionName in tool/lighttool.toml (a unit test keeps them in step). */
    const val CURRENT_VERSION = "0.5.2"

    const val REPO = "meisterreineke83/FOX-Chords-Light"
    const val RELEASES_PAGE = "github.com/$REPO/releases"

    private val json = Json { ignoreUnknownKeys = true }

    /** True if [latest] (e.g. "v0.5.3") is a higher version than [current] (e.g. "0.5.2"). */
    fun isNewer(latest: String, current: String = CURRENT_VERSION): Boolean {
        val a = parts(latest)
        val b = parts(current)
        if (a.isEmpty()) return false
        for (i in 0 until maxOf(a.size, b.size)) {
            val x = a.getOrElse(i) { 0 }
            val y = b.getOrElse(i) { 0 }
            if (x != y) return x > y
        }
        return false
    }

    private fun parts(version: String): List<Int> =
        version.trim().removePrefix("v").removePrefix("V")
            .substringBefore('-')
            .split('.')
            .map { it.toIntOrNull() ?: return emptyList() }

    /** Reads the tag of the latest release from the GitHub API's answer. */
    fun tagFromResponse(body: String): String? =
        ((json.parseToJsonElement(body) as? JsonObject)?.get("tag_name") as? JsonPrimitive)
            ?.content?.removePrefix("v")?.takeIf { it.isNotBlank() }

    /** Newest released version, or null if GitHub can't be reached. Blocking: call off the main thread. */
    fun fetchLatest(): String? = try {
        val conn = URL("https://api.github.com/repos/$REPO/releases/latest").openConnection() as HttpURLConnection
        conn.connectTimeout = 8_000
        conn.readTimeout = 8_000
        conn.setRequestProperty("Accept", "application/vnd.github+json")
        conn.setRequestProperty("User-Agent", "FOX-Chords-Light/$CURRENT_VERSION")
        try {
            if (conn.responseCode == 200) tagFromResponse(conn.inputStream.bufferedReader().readText()) else null
        } finally {
            conn.disconnect()
        }
    } catch (e: Exception) {
        null
    }
}
