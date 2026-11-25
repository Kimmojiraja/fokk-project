package com.adshield.app.engine

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.ByteBuffer
import java.nio.charset.StandardCharsets
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec
import kotlin.math.pow

/**
 * Fokk Sovereign Vault Engine:
 * - RFC 6238 TOTP 2FA Authenticator (Google Authenticator / Authy alternative)
 * - Zero-Knowledge Passwords & Credentials Locker with High-Entropy Generator
 * - AES-256-GCM authenticated encryption with PBKDF2 key derivation
 * - Dual-Vault Stealth Decoy Mode (Decoy PIN unlocks fake clean vault)
 */
object FokkSovereignVault {

    private const val PREFS_NAME = "fokk_sovereign_vault_store"
    private const val KEY_ENCRYPTED_TOTP = "encrypted_totp_items"
    private const val KEY_ENCRYPTED_CREDS = "encrypted_cred_items"
    private const val KEY_DECOY_TOTP = "decoy_totp_items"
    private const val KEY_DECOY_CREDS = "decoy_cred_items"
    private const val SALT_KEY = "fokk_vault_salt_b64"

    data class TotpItem(
        val id: String,
        val issuer: String,
        val account: String,
        val secret: String,
        val digits: Int = 6,
        val period: Int = 30,
        val createdAt: Long = System.currentTimeMillis()
    ) {
        fun currentCode(): String = computeTotp(secret, periodSeconds = period, digits = digits)
        fun secondsRemaining(): Int = getSecondsRemaining(periodSeconds = period)
    }

    data class CredentialItem(
        val id: String,
        val title: String,
        val url: String,
        val username: String,
        val password: String,
        val notes: String = "",
        val createdAt: Long = System.currentTimeMillis()
    )

    // =========================================================================
    // 1. RFC 6238 TOTP ENGINE & BASE32 DECODER
    // =========================================================================

    private const val BASE32_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ234567"

    fun decodeBase32(input: String): ByteArray {
        val clean = input.uppercase().replace("[^A-Z2-7]".toRegex(), "")
        if (clean.isEmpty()) return ByteArray(0)

        var buffer = 0
        var bitsLeft = 0
        val out = mutableListOf<Byte>()

        for (c in clean) {
            val valIndex = BASE32_ALPHABET.indexOf(c)
            if (valIndex < 0) continue
            buffer = (buffer shl 5) or valIndex
            bitsLeft += 5
            if (bitsLeft >= 8) {
                out.add(((buffer shr (bitsLeft - 8)) and 0xFF).toByte())
                bitsLeft -= 8
            }
        }
        return out.toByteArray()
    }

    fun computeTotp(
        secret: String,
        timeMs: Long = System.currentTimeMillis(),
        periodSeconds: Int = 30,
        digits: Int = 6
    ): String {
        return try {
            val keyBytes = decodeBase32(secret)
            if (keyBytes.isEmpty()) return "000000"

            val timeStep = (timeMs / 1000L) / periodSeconds
            val data = ByteBuffer.allocate(8).putLong(timeStep).array()

            val mac = Mac.getInstance("HmacSHA1")
            mac.init(SecretKeySpec(keyBytes, "HmacSHA1"))
            val hash = mac.doFinal(data)

            val offset = hash[hash.size - 1].toInt() and 0x0F
            val binary = ((hash[offset].toInt() and 0x7F) shl 24) or
                         ((hash[offset + 1].toInt() and 0xFF) shl 16) or
                         ((hash[offset + 2].toInt() and 0xFF) shl 8) or
                         (hash[offset + 3].toInt() and 0xFF)

            val modulus = 10.0.pow(digits.toDouble()).toInt()
            val otp = binary % modulus
            otp.toString().padStart(digits, '0')
        } catch (_: Exception) {
            "000000"
        }
    }

    fun getSecondsRemaining(
        timeMs: Long = System.currentTimeMillis(),
        periodSeconds: Int = 30
    ): Int {
        val seconds = (timeMs / 1000L) % periodSeconds
        return (periodSeconds - seconds).toInt()
    }

    fun parseOtpAuthUri(uriString: String): TotpItem? {
        try {
            if (!uriString.startsWith("otpauth://totp/", ignoreCase = true)) return null
            val pathAndQuery = uriString.substring("otpauth://totp/".length)
            val parts = pathAndQuery.split("?", limit = 2)
            val label = java.net.URLDecoder.decode(parts[0], "UTF-8")
            val query = if (parts.size > 1) parts[1] else ""

            var issuer = ""
            var account = label
            if (label.contains(":")) {
                val labelParts = label.split(":", limit = 2)
                issuer = labelParts[0].trim()
                account = labelParts[1].trim()
            }

            var secret = ""
            var digits = 6
            var period = 30

            for (param in query.split("&")) {
                val kv = param.split("=", limit = 2)
                if (kv.size == 2) {
                    val k = kv[0].lowercase().trim()
                    val v = java.net.URLDecoder.decode(kv[1], "UTF-8").trim()
                    when (k) {
                        "secret" -> secret = v
                        "issuer" -> if (issuer.isEmpty()) issuer = v
                        "digits" -> digits = v.toIntOrNull() ?: 6
                        "period" -> period = v.toIntOrNull() ?: 30
                    }
                }
            }

            if (secret.isEmpty()) return null
            if (issuer.isEmpty()) issuer = "Service"

            return TotpItem(
                id = java.util.UUID.randomUUID().toString(),
                issuer = issuer,
                account = account,
                secret = secret,
                digits = digits,
                period = period
            )
        } catch (_: Exception) {
            return null
        }
    }

    // =========================================================================
    // 2. HIGH-ENTROPY PASSWORD GENERATOR
    // =========================================================================

    private const val CHARS_UPPER = "ABCDEFGHJKLMNPQRSTUVWXYZ"
    private const val CHARS_LOWER = "abcdefghijkmnopqrstuvwxyz"
    private const val CHARS_DIGITS = "23456789"
    private const val CHARS_SYMBOLS = "!@#$%^&*()-_=+[]{}|;:,.<>?"

    fun generatePassword(
        length: Int = 16,
        useUpper: Boolean = true,
        useLower: Boolean = true,
        useDigits: Boolean = true,
        useSymbols: Boolean = true
    ): String {
        val pool = StringBuilder()
        if (useUpper) pool.append(CHARS_UPPER)
        if (useLower) pool.append(CHARS_LOWER)
        if (useDigits) pool.append(CHARS_DIGITS)
        if (useSymbols) pool.append(CHARS_SYMBOLS)
        if (pool.isEmpty()) pool.append(CHARS_LOWER).append(CHARS_DIGITS)

        val rng = SecureRandom()
        val sb = StringBuilder(length)
        if (useUpper) sb.append(CHARS_UPPER[rng.nextInt(CHARS_UPPER.length)])
        if (useLower) sb.append(CHARS_LOWER[rng.nextInt(CHARS_LOWER.length)])
        if (useDigits) sb.append(CHARS_DIGITS[rng.nextInt(CHARS_DIGITS.length)])
        if (useSymbols) sb.append(CHARS_SYMBOLS[rng.nextInt(CHARS_SYMBOLS.length)])

        while (sb.length < length) {
            sb.append(pool[rng.nextInt(pool.length)])
        }

        val chars = sb.toString().toCharArray()
        for (i in chars.indices.reversed()) {
            val j = rng.nextInt(i + 1)
            val tmp = chars[i]
            chars[i] = chars[j]
            chars[j] = tmp
        }
        return String(chars)
    }

    // =========================================================================
    // 3. ZERO-KNOWLEDGE AES-256-GCM LOCAL ENCRYPTION
    // =========================================================================

    private fun getOrCreateSalt(context: Context): ByteArray {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val saved = prefs.getString(SALT_KEY, null)
        if (saved != null) {
            return Base64.decode(saved, Base64.NO_WRAP)
        }
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        prefs.edit().putString(SALT_KEY, Base64.encodeToString(salt, Base64.NO_WRAP)).apply()
        return salt
    }

    private fun deriveKey(context: Context, masterKey: String): SecretKeySpec {
        val salt = getOrCreateSalt(context)
        val spec = PBEKeySpec(masterKey.toCharArray(), salt, 65536, 256)
        val f = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val keyBytes = f.generateSecret(spec).encoded
        return SecretKeySpec(keyBytes, "AES")
    }

    private fun encryptPayload(context: Context, plain: String, masterKey: String): String {
        val key = deriveKey(context, masterKey)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val ciphertext = cipher.doFinal(plain.toByteArray(StandardCharsets.UTF_8))
        val combined = ByteBuffer.allocate(iv.size + ciphertext.size)
            .put(iv)
            .put(ciphertext)
            .array()
        return Base64.encodeToString(combined, Base64.NO_WRAP)
    }

    private fun decryptPayload(context: Context, cipherTextB64: String, masterKey: String): String {
        val combined = Base64.decode(cipherTextB64, Base64.NO_WRAP)
        if (combined.size < 13) return ""
        val iv = combined.copyOfRange(0, 12)
        val ciphertext = combined.copyOfRange(12, combined.size)
        return try {
            val key = deriveKey(context, masterKey)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
        } catch (e: Exception) {
            val legacyKey = "FokkShield_SovereignVault_" + context.packageName
            if (masterKey != legacyKey) {
                val fallback = deriveKey(context, legacyKey)
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, fallback, GCMParameterSpec(128, iv))
                String(cipher.doFinal(ciphertext), StandardCharsets.UTF_8)
            } else {
                throw e
            }
        }
    }

    private fun getOrCreateKeystoreSecret(): javax.crypto.SecretKey? {
        return try {
            val ks = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
            val alias = "fokk_sovereign_vault_master_v2"
            val existing = (ks.getEntry(alias, null) as? java.security.KeyStore.SecretKeyEntry)?.secretKey
            if (existing != null) return existing
            val gen = javax.crypto.KeyGenerator.getInstance(
                android.security.keystore.KeyProperties.KEY_ALGORITHM_AES,
                "AndroidKeyStore"
            )
            gen.init(
                android.security.keystore.KeyGenParameterSpec.Builder(
                    alias,
                    android.security.keystore.KeyProperties.PURPOSE_ENCRYPT or
                        android.security.keystore.KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(android.security.keystore.KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(android.security.keystore.KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            gen.generateKey()
        } catch (_: Exception) {
            null
        }
    }

    // Hardware-backed Android Keystore wrapped per-install master secret
    private fun getDefaultMasterKey(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val wrapped = prefs.getString("vault_wrapped_master_v2", null)
        val ksKey = getOrCreateKeystoreSecret()
        if (ksKey != null) {
            if (!wrapped.isNullOrBlank()) {
                try {
                    val raw = Base64.decode(wrapped, Base64.NO_WRAP)
                    if (raw.size > 12) {
                        val iv = raw.copyOfRange(0, 12)
                        val enc = raw.copyOfRange(12, raw.size)
                        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                        cipher.init(Cipher.DECRYPT_MODE, ksKey, GCMParameterSpec(128, iv))
                        return Base64.encodeToString(cipher.doFinal(enc), Base64.NO_WRAP)
                    }
                } catch (_: Exception) {}
            }
            try {
                val randomSecret = ByteArray(32).also { SecureRandom().nextBytes(it) }
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.ENCRYPT_MODE, ksKey)
                val enc = cipher.doFinal(randomSecret)
                val combined = ByteBuffer.allocate(cipher.iv.size + enc.size).put(cipher.iv).put(enc).array()
                prefs.edit().putString("vault_wrapped_master_v2", Base64.encodeToString(combined, Base64.NO_WRAP)).apply()
                return Base64.encodeToString(randomSecret, Base64.NO_WRAP)
            } catch (_: Exception) {}
        }
        val localSecret = prefs.getString("vault_local_master_v2", null)
        if (!localSecret.isNullOrBlank()) return localSecret
        val generated = ByteArray(32).also { SecureRandom().nextBytes(it) }
        val encoded = Base64.encodeToString(generated, Base64.NO_WRAP)
        prefs.edit().putString("vault_local_master_v2", encoded).apply()
        return encoded
    }

    // =========================================================================
    // 4. PERSISTENCE & DECOY VAULT STORE
    // =========================================================================

    fun getTotpItems(context: Context, isDecoy: Boolean = false): List<TotpItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isDecoy) KEY_DECOY_TOTP else KEY_ENCRYPTED_TOTP
        val encrypted = prefs.getString(key, null) ?: return emptyList()
        return try {
            val jsonStr = decryptPayload(context, encrypted, getDefaultMasterKey(context))
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<TotpItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    TotpItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        issuer = obj.optString("issuer", "Unknown"),
                        account = obj.optString("account", ""),
                        secret = obj.optString("secret", ""),
                        digits = obj.optInt("digits", 6),
                        period = obj.optInt("period", 30),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveTotpItems(context: Context, items: List<TotpItem>, isDecoy: Boolean = false) {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("issuer", item.issuer)
                    put("account", item.account)
                    put("secret", item.secret)
                    put("digits", item.digits)
                    put("period", item.period)
                    put("createdAt", item.createdAt)
                }
            )
        }
        val encrypted = encryptPayload(context, arr.toString(), getDefaultMasterKey(context))
        val key = if (isDecoy) KEY_DECOY_TOTP else KEY_ENCRYPTED_TOTP
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, encrypted)
            .apply()
    }

    fun addTotpItem(context: Context, item: TotpItem, isDecoy: Boolean = false) {
        val list = getTotpItems(context, isDecoy).toMutableList()
        list.removeAll { it.id == item.id }
        list.add(0, item)
        saveTotpItems(context, list, isDecoy)
    }

    fun deleteTotpItem(context: Context, id: String, isDecoy: Boolean = false) {
        val list = getTotpItems(context, isDecoy).toMutableList()
        list.removeAll { it.id == id }
        saveTotpItems(context, list, isDecoy)
    }

    fun getCredentials(context: Context, isDecoy: Boolean = false): List<CredentialItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isDecoy) KEY_DECOY_CREDS else KEY_ENCRYPTED_CREDS
        val encrypted = prefs.getString(key, null) ?: return emptyList()
        return try {
            val jsonStr = decryptPayload(context, encrypted, getDefaultMasterKey(context))
            val arr = JSONArray(jsonStr)
            val list = mutableListOf<CredentialItem>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(
                    CredentialItem(
                        id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                        title = obj.optString("title", "Credential"),
                        url = obj.optString("url", ""),
                        username = obj.optString("username", ""),
                        password = obj.optString("password", ""),
                        notes = obj.optString("notes", ""),
                        createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveCredentials(context: Context, items: List<CredentialItem>, isDecoy: Boolean = false) {
        val arr = JSONArray()
        for (item in items) {
            arr.put(
                JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("username", item.username)
                    put("password", item.password)
                    put("notes", item.notes)
                    put("createdAt", item.createdAt)
                }
            )
        }
        val encrypted = encryptPayload(context, arr.toString(), getDefaultMasterKey(context))
        val key = if (isDecoy) KEY_DECOY_CREDS else KEY_ENCRYPTED_CREDS
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(key, encrypted)
            .apply()
    }

    fun addCredential(context: Context, item: CredentialItem, isDecoy: Boolean = false) {
        val list = getCredentials(context, isDecoy).toMutableList()
        list.removeAll { it.id == item.id }
        list.add(0, item)
        saveCredentials(context, list, isDecoy)
    }

    fun deleteCredential(context: Context, id: String, isDecoy: Boolean = false) {
        val list = getCredentials(context, isDecoy).toMutableList()
        list.removeAll { it.id == id }
        saveCredentials(context, list, isDecoy)
    }

    // =========================================================================
    // 5. ENCRYPTED .FOKKVAULT EXPORT & IMPORT
    // =========================================================================

    fun exportEncryptedBackup(context: Context, passphrase: String): String {
        val totpList = getTotpItems(context, isDecoy = false)
        val credList = getCredentials(context, isDecoy = false)

        val root = JSONObject().apply {
            put("version", 2)
            put("type", "fokkvault")
            put("exported_at", System.currentTimeMillis())
            put("totp_count", totpList.size)
            put("cred_count", credList.size)
            val totpArr = JSONArray()
            totpList.forEach { item ->
                totpArr.put(JSONObject().apply {
                    put("id", item.id)
                    put("issuer", item.issuer)
                    put("account", item.account)
                    put("secret", item.secret)
                    put("digits", item.digits)
                    put("period", item.period)
                })
            }
            put("totp", totpArr)

            val credArr = JSONArray()
            credList.forEach { item ->
                credArr.put(JSONObject().apply {
                    put("id", item.id)
                    put("title", item.title)
                    put("url", item.url)
                    put("username", item.username)
                    put("password", item.password)
                    put("notes", item.notes)
                })
            }
            put("credentials", credArr)
        }

        return encryptPayload(context, root.toString(), passphrase)
    }

    fun importEncryptedBackup(context: Context, encryptedPackage: String, passphrase: String): Pair<Int, Int> {
        val jsonStr = decryptPayload(context, encryptedPackage, passphrase)
        val root = JSONObject(jsonStr)
        val totpArr = root.optJSONArray("totp") ?: JSONArray()
        val credArr = root.optJSONArray("credentials") ?: JSONArray()

        var totpImported = 0
        var credImported = 0

        for (i in 0 until totpArr.length()) {
            val obj = totpArr.getJSONObject(i)
            addTotpItem(
                context,
                TotpItem(
                    id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                    issuer = obj.optString("issuer", "Imported"),
                    account = obj.optString("account", ""),
                    secret = obj.optString("secret", ""),
                    digits = obj.optInt("digits", 6),
                    period = obj.optInt("period", 30)
                )
            )
            totpImported++
        }

        for (i in 0 until credArr.length()) {
            val obj = credArr.getJSONObject(i)
            addCredential(
                context,
                CredentialItem(
                    id = obj.optString("id", java.util.UUID.randomUUID().toString()),
                    title = obj.optString("title", "Imported Credential"),
                    url = obj.optString("url", ""),
                    username = obj.optString("username", ""),
                    password = obj.optString("password", ""),
                    notes = obj.optString("notes", "")
                )
            )
            credImported++
        }

        return Pair(totpImported, credImported)
    }
}
