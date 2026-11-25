package com.adshield.app.engine

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Lightweight Userscript (.user.js) and Custom Filter List engine for Android WebView.
 * Parses standard ==UserScript== headers, matches URLs, injects GM_* compatibility shims,
 * and evaluates user-installed AdBlock/Hosts filter lists.
 */
object UserscriptEngine {

    private const val PREFS_NAME = "fokk_userscripts_store_v1"
    private const val KEY_USERSCRIPTS = "installed_userscripts"
    private const val KEY_FILTER_LISTS = "installed_filter_lists"
    private const val KEY_FILTER_DOMAINS = "cached_custom_filter_domains"

    data class Userscript(
        val id: String,
        val name: String,
        val version: String,
        val description: String,
        val sourceUrl: String,
        val matches: List<String>,
        val excludes: List<String>,
        val runAt: String,
        val enabled: Boolean,
        val code: String,
        val installedAt: Long
    )

    data class FilterList(
        val id: String,
        val name: String,
        val url: String,
        val domainCount: Int,
        val enabled: Boolean,
        val updatedAt: Long
    )

    private val customBlockedDomains = ConcurrentHashMap.newKeySet<String>()
    @Volatile
    private var loadedDomainsFromPrefs = false

    private fun ensureDomainsLoaded(context: Context) {
        if (loadedDomainsFromPrefs) return
        synchronized(this) {
            if (loadedDomainsFromPrefs) return
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            val saved = prefs.getStringSet(KEY_FILTER_DOMAINS, emptySet()).orEmpty()
            customBlockedDomains.clear()
            customBlockedDomains.addAll(saved)
            loadedDomainsFromPrefs = true
        }
    }

    fun isCustomFilterBlocked(context: Context, host: String): Boolean {
        if (host.isBlank()) return false
        ensureDomainsLoaded(context)
        if (customBlockedDomains.isEmpty()) return false
        var current = host.lowercase(Locale.ROOT).trimEnd('.')
        while (current.isNotEmpty()) {
            if (customBlockedDomains.contains(current)) return true
            val dot = current.indexOf('.')
            if (dot < 0 || dot + 1 >= current.length) break
            current = current.substring(dot + 1)
        }
        return false
    }

    fun getUserscripts(context: Context): List<Userscript> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_USERSCRIPTS, "[]") ?: "[]"
        val out = mutableListOf<Userscript>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    Userscript(
                        id = o.optString("id"),
                        name = o.optString("name", "Userscript"),
                        version = o.optString("version", "1.0"),
                        description = o.optString("description", ""),
                        sourceUrl = o.optString("sourceUrl", ""),
                        matches = jsonArrayToList(o.optJSONArray("matches")),
                        excludes = jsonArrayToList(o.optJSONArray("excludes")),
                        runAt = o.optString("runAt", "document-end"),
                        enabled = o.optBoolean("enabled", true),
                        code = o.optString("code", ""),
                        installedAt = o.optLong("installedAt", 0L)
                    )
                )
            }
        }
        return out
    }

    private fun saveUserscripts(context: Context, scripts: List<Userscript>) {
        val arr = JSONArray()
        for (s in scripts) {
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("name", s.name)
                put("version", s.version)
                put("description", s.description)
                put("sourceUrl", s.sourceUrl)
                put("matches", JSONArray(s.matches))
                put("excludes", JSONArray(s.excludes))
                put("runAt", s.runAt)
                put("enabled", s.enabled)
                put("code", s.code)
                put("installedAt", s.installedAt)
            })
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_USERSCRIPTS, arr.toString()).apply()
    }

    fun parseUserscript(rawCode: String, sourceUrl: String = ""): Userscript {
        var name = sourceUrl.substringAfterLast('/').substringBefore('?').removeSuffix(".user.js").ifBlank { "Custom Userscript" }
        var version = "1.0"
        var description = ""
        var runAt = "document-end"
        val matches = mutableListOf<String>()
        val excludes = mutableListOf<String>()

        val headerMatch = Regex("""==UserScript==([\s\S]*?)==/UserScript==""").find(rawCode)
        if (headerMatch != null) {
            val lines = headerMatch.groupValues[1].lines()
            for (line in lines) {
                val cleaned = line.trim().removePrefix("//").trim()
                if (!cleaned.startsWith("@")) continue
                val parts = cleaned.split(Regex("""\s+"""), limit = 2)
                if (parts.size < 2) continue
                val directive = parts[0].lowercase(Locale.ROOT)
                val value = parts[1].trim()
                when (directive) {
                    "@name" -> if (value.isNotBlank()) name = value
                    "@version" -> if (value.isNotBlank()) version = value
                    "@description" -> if (value.isNotBlank()) description = value
                    "@match", "@include" -> if (value.isNotBlank()) matches.add(value)
                    "@exclude" -> if (value.isNotBlank()) excludes.add(value)
                    "@run-at" -> runAt = value.lowercase(Locale.ROOT)
                }
            }
        }
        if (matches.isEmpty()) matches.add("*://*/*")
        val id = (sourceUrl.ifBlank { name } + "_" + name).hashCode().toString()
        return Userscript(
            id = id,
            name = name,
            version = version,
            description = description,
            sourceUrl = sourceUrl,
            matches = matches,
            excludes = excludes,
            runAt = runAt,
            enabled = true,
            code = rawCode,
            installedAt = System.currentTimeMillis()
        )
    }

    fun installOrUpdateUserscript(context: Context, script: Userscript) {
        val current = getUserscripts(context).toMutableList()
        current.removeAll { it.id == script.id || (script.sourceUrl.isNotBlank() && it.sourceUrl == script.sourceUrl) }
        current.add(0, script)
        saveUserscripts(context, current)
    }

    fun setUserscriptEnabled(context: Context, id: String, enabled: Boolean) {
        val updated = getUserscripts(context).map { if (it.id == id) it.copy(enabled = enabled) else it }
        saveUserscripts(context, updated)
    }

    fun deleteUserscript(context: Context, id: String) {
        val updated = getUserscripts(context).filterNot { it.id == id }
        saveUserscripts(context, updated)
    }

    suspend fun fetchAndInstallUserscript(context: Context, urlStr: String): Result<Userscript> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(urlStr.trim())
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "FokkBrowser/3.2")
            }
            if (conn.responseCode !in 200..299) {
                return@withContext Result.failure(IllegalStateException("HTTP ${conn.responseCode}"))
            }
            val body = BufferedReader(InputStreamReader(conn.inputStream)).use { it.readText() }
            if (body.isBlank() || body.trimStart().startsWith("<!DOCTYPE", ignoreCase = true) || body.trimStart().startsWith("<html", ignoreCase = true)) {
                return@withContext Result.failure(IllegalArgumentException("URL returned HTML instead of a .user.js script"))
            }
            val parsed = parseUserscript(body, urlStr.trim())
            installOrUpdateUserscript(context, parsed)
            Result.success(parsed)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    fun buildExecutablePayloadForUrl(context: Context, pageUrl: String, runAtFilter: String? = null): String {
        if (pageUrl.isBlank() || pageUrl.startsWith("file:///android_asset/") || pageUrl.startsWith("about:")) return ""
        val matching = getUserscripts(context).filter { script ->
            script.enabled &&
                (runAtFilter == null || script.runAt == runAtFilter || (runAtFilter == "document-end" && script.runAt != "document-start")) &&
                matchesUrl(pageUrl, script.matches, script.excludes)
        }
        if (matching.isEmpty()) return ""

        val sb = StringBuilder()
        sb.append("(function(){")
        for (script in matching) {
            val safeId = script.id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val safeName = JSONObject.quote(script.name)
            val safeVersion = JSONObject.quote(script.version)
            sb.append("""
                try {
                    (function() {
                        const _prefix = '__fokk_gm_${safeId}_';
                        const GM_info = { script: { name: $safeName, version: $safeVersion }, scriptHandler: 'FokkUserscript', version: '1.0' };
                        const GM_getValue = function(k, defVal) {
                            try {
                                const raw = localStorage.getItem(_prefix + k);
                                return raw === null ? defVal : JSON.parse(raw);
                            } catch(e) { return defVal; }
                        };
                        const GM_setValue = function(k, v) {
                            try { localStorage.setItem(_prefix + k, JSON.stringify(v)); } catch(e) {}
                        };
                        const GM_deleteValue = function(k) {
                            try { localStorage.removeItem(_prefix + k); } catch(e) {}
                        };
                        const GM_addStyle = function(css) {
                            try {
                                const st = document.createElement('style');
                                st.textContent = css;
                                (document.head || document.documentElement).appendChild(st);
                                return st;
                            } catch(e) { return null; }
                        };
                        const unsafeWindow = window;
                        const GM = {
                            info: GM_info,
                            getValue: function(k, d) { return Promise.resolve(GM_getValue(k, d)); },
                            setValue: function(k, v) { GM_setValue(k, v); return Promise.resolve(); },
                            deleteValue: function(k) { GM_deleteValue(k); return Promise.resolve(); },
                            addStyle: GM_addStyle
                        };
                        ${script.code}
                    })();
                } catch(__fokkUsErr) { console.warn('Fokk Userscript error:', __fokkUsErr); }
            """.trimIndent())
        }
        sb.append("})();")
        return sb.toString()
    }

    private fun matchesUrl(url: String, matches: List<String>, excludes: List<String>): Boolean {
        if (excludes.any { wildcardMatches(url, it) }) return false
        return matches.any { wildcardMatches(url, it) }
    }

    private fun wildcardMatches(url: String, patternRaw: String): Boolean {
        val pattern = patternRaw.trim()
        if (pattern == "*" || pattern == "<all_urls>" || pattern == "*://*/*") return true
        if (pattern.startsWith("/") && pattern.endsWith("/") && pattern.length > 2) {
            return runCatching { Regex(pattern.substring(1, pattern.length - 1)).containsMatchIn(url) }.getOrDefault(false)
        }
        val normalized = if (pattern.startsWith("*://")) {
            val rest = pattern.removePrefix("*://")
            if (rest.startsWith("*.")) {
                val hostAndPath = rest.removePrefix("*.")
                return runCatching {
                    val uri = Uri.parse(url)
                    val schemeOk = uri.scheme == "http" || uri.scheme == "https"
                    val targetHost = uri.host?.lowercase(Locale.ROOT) ?: return false
                    val patHost = hostAndPath.substringBefore('/').lowercase(Locale.ROOT)
                    val patPath = if ('/' in hostAndPath) "/" + hostAndPath.substringAfter('/') else "/*"
                    val hostOk = targetHost == patHost || targetHost.endsWith(".$patHost")
                    val pathRegex = wildcardToRegex(patPath)
                    val fullPath = (uri.encodedPath ?: "/") + (uri.encodedQuery?.let { "?$it" } ?: "")
                    schemeOk && hostOk && pathRegex.matches(fullPath)
                }.getOrDefault(false)
            }
            pattern
        } else pattern

        return runCatching { wildcardToRegex(normalized).matches(url) }.getOrDefault(false)
    }

    private fun wildcardToRegex(pattern: String): Regex {
        val sb = StringBuilder("^")
        for (ch in pattern) {
            when (ch) {
                '*' -> sb.append(".*")
                '?' -> sb.append('.')
                '.', '+', '(', ')', '[', ']', '{', '}', '^', '$', '|', '\\' -> sb.append('\\').append(ch)
                else -> sb.append(ch)
            }
        }
        sb.append('$')
        return Regex(sb.toString(), RegexOption.IGNORE_CASE)
    }

    // --- Custom Filter Lists (.txt / EasyList / Hosts) ---

    fun getFilterLists(context: Context): List<FilterList> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_FILTER_LISTS, "[]") ?: "[]"
        val out = mutableListOf<FilterList>()
        runCatching {
            val arr = JSONArray(raw)
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                out.add(
                    FilterList(
                        id = o.optString("id"),
                        name = o.optString("name", "Filter List"),
                        url = o.optString("url", ""),
                        domainCount = o.optInt("domainCount", 0),
                        enabled = o.optBoolean("enabled", true),
                        updatedAt = o.optLong("updatedAt", 0L)
                    )
                )
            }
        }
        return out
    }

    private fun saveFilterLists(context: Context, lists: List<FilterList>) {
        val arr = JSONArray()
        for (l in lists) {
            arr.put(JSONObject().apply {
                put("id", l.id)
                put("name", l.name)
                put("url", l.url)
                put("domainCount", l.domainCount)
                put("enabled", l.enabled)
                put("updatedAt", l.updatedAt)
            })
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString(KEY_FILTER_LISTS, arr.toString()).apply()
    }

    private fun listDomainsKey(id: String) = "filter_domains_$id"

    private fun rebuildActiveFilterDomains(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val merged = mutableSetOf<String>()
        for (list in getFilterLists(context)) {
            if (list.enabled) {
                merged.addAll(prefs.getStringSet(listDomainsKey(list.id), emptySet()).orEmpty())
            }
        }
        prefs.edit().putStringSet(KEY_FILTER_DOMAINS, merged).apply()
        customBlockedDomains.clear()
        customBlockedDomains.addAll(merged)
        loadedDomainsFromPrefs = true
    }

    fun setFilterListEnabled(context: Context, id: String, enabled: Boolean) {
        val updated = getFilterLists(context).map { if (it.id == id) it.copy(enabled = enabled) else it }
        saveFilterLists(context, updated)
        rebuildActiveFilterDomains(context)
    }

    fun deleteFilterList(context: Context, id: String) {
        val updated = getFilterLists(context).filterNot { it.id == id }
        saveFilterLists(context, updated)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().remove(listDomainsKey(id)).apply()
        rebuildActiveFilterDomains(context)
    }

    suspend fun fetchAndInstallFilterList(context: Context, urlStr: String, customName: String = ""): Result<FilterList> = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL(urlStr.trim())
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 8_000
                readTimeout = 12_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "FokkBrowser/3.2")
            }
            if (conn.responseCode !in 200..299) {
                return@withContext Result.failure(IllegalStateException("HTTP ${conn.responseCode}"))
            }
            val parsedDomains = HashSet<String>(4096)
            var detectedTitle = customName.trim()
            BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                var lineCount = 0
                while (lineCount < 150_000) {
                    val line = reader.readLine() ?: break
                    lineCount++
                    val trimmed = line.trim()
                    if (trimmed.isEmpty()) continue
                    if (trimmed.startsWith("!") || trimmed.startsWith("#")) {
                        if (detectedTitle.isBlank() && trimmed.contains("Title:", ignoreCase = true)) {
                            detectedTitle = trimmed.substringAfter("Title:", "").trim()
                        }
                        continue
                    }
                    val domain = extractDomainFromFilterLine(trimmed)
                    if (domain != null && parsedDomains.size < 80_000) {
                        parsedDomains.add(domain)
                    }
                }
            }
            if (parsedDomains.isEmpty()) {
                return@withContext Result.failure(IllegalArgumentException("No valid domains found in filter list"))
            }
            val id = urlStr.trim().hashCode().toString()
            val name = detectedTitle.ifBlank {
                url.host?.removePrefix("www.") ?: "Custom Filter List"
            }
            val item = FilterList(
                id = id,
                name = name,
                url = urlStr.trim(),
                domainCount = parsedDomains.size,
                enabled = true,
                updatedAt = System.currentTimeMillis()
            )
            val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            prefs.edit().putStringSet(listDomainsKey(id), parsedDomains).apply()
            val current = getFilterLists(context).toMutableList()
            current.removeAll { it.id == id }
            current.add(0, item)
            saveFilterLists(context, current)
            rebuildActiveFilterDomains(context)
            Result.success(item)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            runCatching { conn?.disconnect() }
        }
    }

    private fun extractDomainFromFilterLine(line: String): String? {
        // AdBlock / uBlock domain rule: ||example.com^ or ||example.com^$third-party
        if (line.startsWith("||")) {
            val rest = line.removePrefix("||")
            val host = rest.substringBefore('^').substringBefore('/').substringBefore('$').trim().lowercase(Locale.ROOT)
            if (isValidHost(host)) return host
            return null
        }
        // Hosts file format: 0.0.0.0 example.com or 127.0.0.1 example.com
        if (line.startsWith("0.0.0.0 ") || line.startsWith("127.0.0.1 ") || line.startsWith("0.0.0.0\t") || line.startsWith("127.0.0.1\t")) {
            val parts = line.split(Regex("""\s+"""))
            if (parts.size >= 2) {
                val host = parts[1].substringBefore('#').trim().lowercase(Locale.ROOT)
                if (host != "localhost" && isValidHost(host)) return host
            }
            return null
        }
        // Plain domain list line
        if (!line.contains(' ') && !line.contains('/') && !line.contains('*') && isValidHost(line.lowercase(Locale.ROOT))) {
            return line.lowercase(Locale.ROOT)
        }
        return null
    }

    private fun isValidHost(h: String): Boolean =
        h.length in 4..253 && '.' in h && !h.startsWith(".") && !h.endsWith(".") && !h.contains("..") &&
            h.all { it in 'a'..'z' || it in '0'..'9' || it == '.' || it == '-' }

    private fun jsonArrayToList(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val list = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val v = arr.optString(i)
            if (v.isNotBlank()) list.add(v)
        }
        return list
    }
}
