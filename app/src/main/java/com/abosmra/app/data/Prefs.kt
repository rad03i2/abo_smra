package com.abosmra.app.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** تفضيلات الجهاز (ليست جزءًا من النسخة الاحتياطية) */
data class UiPrefs(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val fontScale: Float = 1f,
    val reduceMotion: Boolean = false,
    val onboardingDone: Boolean = false,
    val lockEnabled: Boolean = false,
    val biometricEnabled: Boolean = false,
    val lastBackupAt: Long = 0L,
    val lastDayClosed: Long = 0L,
    val lowStockNotify: Boolean = false,
)

class Prefs(context: Context) {
    private val sp: SharedPreferences = context.getSharedPreferences("abosmra_prefs", Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(read())
    val state: StateFlow<UiPrefs> = _state.asStateFlow()

    private fun read() = UiPrefs(
        themeMode = ThemeMode.entries.getOrElse(sp.getInt(K_THEME, 0)) { ThemeMode.SYSTEM },
        fontScale = sp.getFloat(K_FONT, 1f),
        reduceMotion = sp.getBoolean(K_MOTION, false),
        onboardingDone = sp.getBoolean(K_ONBOARD, false),
        lockEnabled = sp.getBoolean(K_LOCK, false) && sp.getString(K_PIN_HASH, null) != null,
        biometricEnabled = sp.getBoolean(K_BIO, false),
        lastBackupAt = sp.getLong(K_BACKUP, 0L),
        lastDayClosed = sp.getLong(K_DAY, 0L),
        lowStockNotify = sp.getBoolean(K_STOCK_NOTIFY, false),
    )

    private fun edit(block: SharedPreferences.Editor.() -> Unit) {
        sp.edit().apply(block).apply()
        _state.value = read()
    }

    fun setThemeMode(m: ThemeMode) = edit { putInt(K_THEME, m.ordinal) }
    fun setFontScale(v: Float) = edit { putFloat(K_FONT, v) }
    fun setReduceMotion(v: Boolean) = edit { putBoolean(K_MOTION, v) }
    fun setOnboardingDone() = edit { putBoolean(K_ONBOARD, true) }
    fun setBiometric(v: Boolean) = edit { putBoolean(K_BIO, v) }
    fun setLastBackup(at: Long) = edit { putLong(K_BACKUP, at) }
    fun setDayClosed(dayStart: Long) = edit { putLong(K_DAY, dayStart) }
    fun setLowStockNotify(v: Boolean) = edit { putBoolean(K_STOCK_NOTIFY, v) }

    // ---------------------------------------------------------------- رمز القفل (يُخزَّن مُجزّأً مع ملح، لا يُخزَّن الرمز نفسه)
    fun setPin(pin: String) {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        edit {
            putString(K_PIN_SALT, salt.toHex())
            putString(K_PIN_HASH, hash(pin, salt))
            putBoolean(K_LOCK, true)
        }
    }

    fun checkPin(pin: String): Boolean {
        val salt = sp.getString(K_PIN_SALT, null)?.fromHex() ?: return false
        val stored = sp.getString(K_PIN_HASH, null) ?: return false
        return MessageDigest.isEqual(stored.toByteArray(), hash(pin, salt).toByteArray())
    }

    fun disableLock() = edit {
        remove(K_PIN_HASH); remove(K_PIN_SALT); putBoolean(K_LOCK, false); putBoolean(K_BIO, false)
    }

    private fun hash(pin: String, salt: ByteArray): String {
        var h = salt + pin.toByteArray()
        val md = MessageDigest.getInstance("SHA-256")
        repeat(10_000) { h = md.digest(h + salt) }
        return h.toHex()
    }

    private fun ByteArray.toHex() = joinToString("") { Integer.toHexString(it.toInt() and 0xff).padStart(2, '0') }
    private fun String.fromHex() = chunked(2).map { it.toInt(16).toByte() }.toByteArray()

    private companion object {
        const val K_THEME = "theme"
        const val K_FONT = "font_scale"
        const val K_MOTION = "reduce_motion"
        const val K_ONBOARD = "onboarding_done"
        const val K_LOCK = "lock_enabled"
        const val K_PIN_HASH = "pin_hash"
        const val K_PIN_SALT = "pin_salt"
        const val K_BIO = "biometric"
        const val K_BACKUP = "last_backup"
        const val K_DAY = "last_day_closed"
        const val K_STOCK_NOTIFY = "low_stock_notify"
    }
}
