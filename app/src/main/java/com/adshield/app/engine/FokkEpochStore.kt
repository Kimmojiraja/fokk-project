package com.adshield.app.engine

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.net.Uri
import java.security.MessageDigest
import java.util.Locale

data class EpochSnapshot(
    val id: Long,
    val url: String,
    val domain: String,
    val title: String,
    val cleanText: String,
    val wordCount: Int,
    val contentHash: String,
    val capturedAt: Long,
    val updatedAt: Long,
    val imageUrls: String = ""
)

data class EpochMonitor(
    val id: Long,
    val url: String,
    val domain: String,
    val title: String,
    val selector: String,
    val targetLabel: String,
    val baselineValue: String,
    val currentValue: String,
    val previousValue: String,
    val lastCheckedAt: Long,
    val lastChangedAt: Long,
    val hasUnreadChange: Boolean,
    val createdAt: Long
)

/**
 * Local-first storage for Fokk Epoch:
 *  - Offline clean-text page snapshots with full-text search
 *  - Tap-to-watch DOM element monitors with change tracking
 */
class FokkEpochStore private constructor(context: Context) :
    SQLiteOpenHelper(context.applicationContext, DB_NAME, null, DB_VERSION) {

    private var ftsTableName: String = "epoch_snapshots_fts"
    private var ftsEnabled: Boolean = true

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS epoch_snapshots (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                url TEXT NOT NULL UNIQUE,
                domain TEXT NOT NULL,
                title TEXT NOT NULL,
                clean_text TEXT NOT NULL,
                word_count INTEGER NOT NULL DEFAULT 0,
                content_hash TEXT NOT NULL,
                captured_at INTEGER NOT NULL,
                updated_at INTEGER NOT NULL,
                image_urls TEXT NOT NULL DEFAULT ''
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_epoch_snap_updated ON epoch_snapshots(updated_at DESC)")

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS epoch_monitors (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                url TEXT NOT NULL,
                domain TEXT NOT NULL,
                title TEXT NOT NULL,
                selector TEXT NOT NULL,
                target_label TEXT NOT NULL,
                baseline_value TEXT NOT NULL,
                current_value TEXT NOT NULL,
                previous_value TEXT NOT NULL DEFAULT '',
                last_checked_at INTEGER NOT NULL,
                last_changed_at INTEGER NOT NULL DEFAULT 0,
                has_unread_change INTEGER NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )
            """.trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_epoch_mon_created ON epoch_monitors(created_at DESC)")

        createFtsTable(db)
    }

    private fun createFtsTable(db: SQLiteDatabase) {
        try {
            db.execSQL(
                "CREATE VIRTUAL TABLE IF NOT EXISTS epoch_snapshots_fts USING fts5(title, domain, clean_text, content='epoch_snapshots', content_rowid='id')"
            )
            ftsEnabled = true
        } catch (_: Throwable) {
            try {
                db.execSQL(
                    "CREATE VIRTUAL TABLE IF NOT EXISTS epoch_snapshots_fts USING fts4(title, domain, clean_text)"
                )
                ftsEnabled = true
            } catch (_: Throwable) {
                ftsEnabled = false
            }
        }
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        runCatching {
            db.execSQL("ALTER TABLE epoch_snapshots ADD COLUMN image_urls TEXT NOT NULL DEFAULT ''")
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        onCreate(db)
        onOpen(db)
    }

    fun saveSnapshot(
        url: String,
        title: String,
        cleanText: String,
        isPrivateTab: Boolean,
        isPro: Boolean,
        imageUrls: String = ""
    ): Boolean {
        if (isPrivateTab || !shouldIndexUrl(url, title)) return false
        val normalizedText = cleanText
            .replace("\r\n", "\n")
            .replace(Regex("[ \\t]+"), " ")
            .replace(Regex(" *\\n *"), "\n")
            .replace(Regex("\\n{3,}"), "\n\n")
            .trim()
        if (normalizedText.length < 120) return false

        val trimmedText = if (normalizedText.length > 40_000) normalizedText.substring(0, 40_000) else normalizedText
        val wordCount = trimmedText.split(Regex("\\s+")).count { it.isNotBlank() }
        val domain = extractDomain(url)
        val safeTitle = title.trim().ifBlank { domain }
        val hash = sha256(trimmedText)
        val now = System.currentTimeMillis()

        val db = writableDatabase
        db.beginTransaction()
        try {
            val existingId = querySnapshotId(db, url)
            val cv = ContentValues().apply {
                put("url", url)
                put("domain", domain)
                put("title", safeTitle)
                put("clean_text", trimmedText)
                put("word_count", wordCount)
                put("content_hash", hash)
                put("updated_at", now)
                if (imageUrls.isNotBlank()) put("image_urls", imageUrls.take(1500))
            }
            val rowId: Long
            if (existingId != null) {
                db.update("epoch_snapshots", cv, "id = ?", arrayOf(existingId.toString()))
                rowId = existingId
            } else {
                cv.put("captured_at", now)
                rowId = db.insertWithOnConflict("epoch_snapshots", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
            }

            if (ftsEnabled && rowId > 0) {
                runCatching {
                    db.execSQL("DELETE FROM $ftsTableName WHERE rowid = ?", arrayOf(rowId))
                    db.execSQL(
                        "INSERT INTO $ftsTableName(rowid, title, domain, clean_text) VALUES (?, ?, ?, ?)",
                        arrayOf(rowId, safeTitle, domain, trimmedText)
                    )
                }
            }

            pruneSnapshotsToLimit(db, if (isPro) PRO_SNAPSHOT_LIMIT else FREE_SNAPSHOT_LIMIT)
            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun listSnapshots(limit: Int = 100): List<EpochSnapshot> {
        val db = readableDatabase
        val out = mutableListOf<EpochSnapshot>()
        db.rawQuery(
            "SELECT id, url, domain, title, clean_text, word_count, content_hash, captured_at, updated_at, COALESCE(image_urls, '') FROM epoch_snapshots ORDER BY updated_at DESC LIMIT ?",
            arrayOf(limit.toString())
        ).use { c ->
            while (c.moveToNext()) {
                out.add(readSnapshotCursor(c))
            }
        }
        return out
    }

    fun searchSnapshots(query: String, limit: Int = 50): List<EpochSnapshot> {
        val clean = query.trim()
        if (clean.isBlank()) return listSnapshots(limit)
        val db = readableDatabase

        if (ftsEnabled) {
            val ftsQuery = clean.split(Regex("\\s+"))
                .map { it.replace(Regex("[^\\p{L}\\p{N}_-]"), "") }
                .filter { it.isNotBlank() }
                .joinToString(" ") { "$it*" }
            if (ftsQuery.isNotBlank()) {
                val ftsResults = runCatching {
                    val list = mutableListOf<EpochSnapshot>()
                    db.rawQuery(
                        """
                        SELECT s.id, s.url, s.domain, s.title, s.clean_text, s.word_count, s.content_hash, s.captured_at, s.updated_at, COALESCE(s.image_urls, '')
                        FROM epoch_snapshots s
                        JOIN $ftsTableName f ON s.id = f.rowid
                        WHERE $ftsTableName MATCH ?
                        ORDER BY s.updated_at DESC
                        LIMIT ?
                        """.trimIndent(),
                        arrayOf(ftsQuery, limit.toString())
                    ).use { c ->
                        while (c.moveToNext()) list.add(readSnapshotCursor(c))
                    }
                    list
                }.getOrNull()
                if (ftsResults != null) return ftsResults
            }
        }

        val like = "%$clean%"
        val out = mutableListOf<EpochSnapshot>()
        db.rawQuery(
            "SELECT id, url, domain, title, clean_text, word_count, content_hash, captured_at, updated_at, COALESCE(image_urls, '') FROM epoch_snapshots WHERE title LIKE ? OR domain LIKE ? OR clean_text LIKE ? ORDER BY updated_at DESC LIMIT ?",
            arrayOf(like, like, like, limit.toString())
        ).use { c ->
            while (c.moveToNext()) out.add(readSnapshotCursor(c))
        }
        return out
    }

    fun deleteSnapshot(id: Long) {
        val db = writableDatabase
        db.delete("epoch_snapshots", "id = ?", arrayOf(id.toString()))
        if (ftsEnabled) {
            runCatching { db.execSQL("DELETE FROM $ftsTableName WHERE rowid = ?", arrayOf(id)) }
        }
    }

    fun getSnapshotCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM epoch_snapshots", null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    fun getMonitorCount(): Int {
        readableDatabase.rawQuery("SELECT COUNT(*) FROM epoch_monitors", null).use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    fun canAddMonitor(isPro: Boolean): Boolean {
        val limit = if (isPro) PRO_MONITOR_LIMIT else FREE_MONITOR_LIMIT
        return getMonitorCount() < limit
    }

    fun addMonitor(
        url: String,
        title: String,
        selector: String,
        targetLabel: String,
        initialValue: String
    ): Long {
        val now = System.currentTimeMillis()
        val domain = extractDomain(url)
        val cleanVal = initialValue.replace(Regex("\\s+"), " ").trim().take(280)
        val cv = ContentValues().apply {
            put("url", url)
            put("domain", domain)
            put("title", title.trim().ifBlank { domain })
            put("selector", selector.trim())
            put("target_label", targetLabel.trim().ifBlank { "Selected element" })
            put("baseline_value", cleanVal)
            put("current_value", cleanVal)
            put("previous_value", "")
            put("last_checked_at", now)
            put("last_changed_at", 0L)
            put("has_unread_change", 0)
            put("created_at", now)
        }
        return writableDatabase.insert("epoch_monitors", null, cv)
    }

    fun listMonitors(): List<EpochMonitor> {
        val out = mutableListOf<EpochMonitor>()
        readableDatabase.rawQuery(
            "SELECT id, url, domain, title, selector, target_label, baseline_value, current_value, previous_value, last_checked_at, last_changed_at, has_unread_change, created_at FROM epoch_monitors ORDER BY has_unread_change DESC, created_at DESC",
            null
        ).use { c ->
            while (c.moveToNext()) {
                out.add(
                    EpochMonitor(
                        id = c.getLong(0),
                        url = c.getString(1),
                        domain = c.getString(2),
                        title = c.getString(3),
                        selector = c.getString(4),
                        targetLabel = c.getString(5),
                        baselineValue = c.getString(6),
                        currentValue = c.getString(7),
                        previousValue = c.getString(8),
                        lastCheckedAt = c.getLong(9),
                        lastChangedAt = c.getLong(10),
                        hasUnreadChange = c.getInt(11) == 1,
                        createdAt = c.getLong(12)
                    )
                )
            }
        }
        return out
    }

    fun updateMonitorValue(id: Long, newValue: String): Boolean {
        val cleanNew = newValue.replace(Regex("\\s+"), " ").trim().take(280)
        if (cleanNew.isBlank()) return false
        val now = System.currentTimeMillis()
        val db = writableDatabase
        var current = ""
        db.rawQuery("SELECT current_value FROM epoch_monitors WHERE id = ?", arrayOf(id.toString())).use { c ->
            if (c.moveToFirst()) current = c.getString(0)
        }
        val changed = current.isNotBlank() && current != cleanNew
        val cv = ContentValues().apply {
            put("last_checked_at", now)
            if (changed) {
                put("previous_value", current)
                put("current_value", cleanNew)
                put("last_changed_at", now)
                put("has_unread_change", 1)
            }
        }
        db.update("epoch_monitors", cv, "id = ?", arrayOf(id.toString()))
        return changed
    }

    fun markMonitorRead(id: Long) {
        val cv = ContentValues().apply { put("has_unread_change", 0) }
        writableDatabase.update("epoch_monitors", cv, "id = ?", arrayOf(id.toString()))
    }

    fun deleteMonitor(id: Long) {
        writableDatabase.delete("epoch_monitors", "id = ?", arrayOf(id.toString()))
    }

    private fun pruneSnapshotsToLimit(db: SQLiteDatabase, maxRows: Int) {
        db.execSQL(
            """
            DELETE FROM epoch_snapshots
            WHERE id NOT IN (
                SELECT id FROM epoch_snapshots ORDER BY updated_at DESC LIMIT ?
            )
            """.trimIndent(),
            arrayOf(maxRows.toString())
        )
    }

    private fun querySnapshotId(db: SQLiteDatabase, url: String): Long? {
        db.rawQuery("SELECT id FROM epoch_snapshots WHERE url = ? LIMIT 1", arrayOf(url)).use { c ->
            return if (c.moveToFirst()) c.getLong(0) else null
        }
    }

    private fun readSnapshotCursor(c: android.database.Cursor): EpochSnapshot = EpochSnapshot(
        id = c.getLong(0),
        url = c.getString(1),
        domain = c.getString(2),
        title = c.getString(3),
        cleanText = c.getString(4),
        wordCount = c.getInt(5),
        contentHash = c.getString(6),
        capturedAt = c.getLong(7),
        updatedAt = c.getLong(8),
        imageUrls = if (c.columnCount > 9) c.getString(9).orEmpty() else ""
    )

    private fun shouldIndexUrl(url: String, title: String): Boolean {
        val lower = url.lowercase(Locale.ROOT)
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) return false
        if (lower.contains("localhost") || lower.contains("127.0.0.1")) return false
        if (FokkAiEngine.isAdultDomainOrUrl(extractDomain(url), url)) return false
        val sensitive = listOf("/login", "/signin", "/auth", "/checkout", "/payment", "/otp", "/banking")
        if (sensitive.any { lower.contains(it) }) return false
        if (title.lowercase(Locale.ROOT).contains("sign in")) return false
        return true
    }

    private fun extractDomain(url: String): String {
        return runCatching {
            Uri.parse(url).host?.lowercase(Locale.ROOT)?.removePrefix("www.").orEmpty()
        }.getOrDefault("").ifBlank { "web" }
    }

    private fun sha256(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }.take(16)
    }

    companion object {
        private const val DB_NAME = "fokk_epoch.db"
        private const val DB_VERSION = 1
        const val FREE_MONITOR_LIMIT = 3
        const val FREE_SNAPSHOT_LIMIT = 100
        const val PRO_MONITOR_LIMIT = 25
        const val PRO_SNAPSHOT_LIMIT = 500

        @Volatile
        private var instance: FokkEpochStore? = null

        fun getInstance(context: Context): FokkEpochStore {
            return instance ?: synchronized(this) {
                instance ?: FokkEpochStore(context).also { instance = it }
            }
        }
    }
}
