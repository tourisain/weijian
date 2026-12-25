package com.tourisain.weijian.data.preferences

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.annotation.Keep
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.tourisain.weijian.util.AppLocaleManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

val Context.userDataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Keep
@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val PIN_SALT = "weijian_salt_v1"
    private val SECURE_KEYSTORE_ALIAS = "weijian_secure_prefs"
    private val CURRENT_USER_ID_KEY = stringPreferencesKey("current_user_id")
    private val PRIVACY_PASSWORD_KEY = stringPreferencesKey("privacy_password")
    private val IS_PRIVACY_MODE_ENABLED_KEY = booleanPreferencesKey("is_privacy_mode_enabled")
    private val PRIVACY_POLICY_ACCEPTED_KEY = booleanPreferencesKey("privacy_policy_accepted")
    private val USER_AGREEMENT_ACCEPTED_KEY = booleanPreferencesKey("user_agreement_accepted")
    private val WELCOME_SCREEN_SHOWN_KEY = booleanPreferencesKey("welcome_screen_shown")
    private val EDITOR_FIND_HINT_SHOWN_KEY = booleanPreferencesKey("editor_find_hint_shown")
    private val APP_LANGUAGE_KEY = stringPreferencesKey("app_language")
    private val APP_THEME_KEY = stringPreferencesKey("app_theme")
    private val ENABLE_SMART_REMINDERS_KEY = booleanPreferencesKey("enable_smart_reminders")
    private val ENABLE_SMART_CATEGORIZATION_KEY = booleanPreferencesKey("enable_smart_categorization")
    private val ENABLE_SMART_SUGGESTIONS_KEY = booleanPreferencesKey("enable_smart_suggestions")
    private val USER_INTERFACE_MODE_KEY = stringPreferencesKey("user_interface_mode")
    private val DASHBOARD_LAYOUT_KEY = stringPreferencesKey("dashboard_layout")
    private val TEXT_SCALE_KEY = stringPreferencesKey("text_scale")
    private val TEXT_COLOR_KEY = stringPreferencesKey("text_color")
    private val COLOR_SCHEME_KEY = stringPreferencesKey("color_scheme")
    private val CONFIRM_BEFORE_EXIT_KEY = booleanPreferencesKey("confirm_before_exit")
    private val APP_FONT_KEY = stringPreferencesKey("app_font")
    private val DYNAMIC_THEME_KEY = booleanPreferencesKey("dynamic_theme")
    private val WEBDAV_SERVER_URL_KEY = stringPreferencesKey("webdav_server_url")
    private val WEBDAV_USERNAME_KEY = stringPreferencesKey("webdav_username")
    private val WEBDAV_PASSWORD_KEY = stringPreferencesKey("webdav_password")
    private val IS_AUTO_CLOUD_BACKUP_ENABLED_KEY = booleanPreferencesKey("is_auto_cloud_backup_enabled")
    private val LAST_UPDATE_CHECK_DAY_KEY = intPreferencesKey("last_update_check_day")
    private val DISMISSED_UPDATE_VERSION_CODE_KEY = intPreferencesKey("dismissed_update_version_code")
    private val SEARCH_HISTORY_KEY = stringPreferencesKey("search_history")
    private val NOTE_SORT_ORDER_KEY = stringPreferencesKey("note_sort_order")
    private val CARD_STYLE_KEY = stringPreferencesKey("card_style")
    private val DETAIL_PRESET_KEY = stringPreferencesKey("detail_preset")
    private val COVER_POSITION_KEY = stringPreferencesKey("cover_position")
    private val THEME_COLOR_KEY = intPreferencesKey("theme_color")

    private val cardKeys = listOf("note")

    val currentUserId: Flow<String?> = context.userDataStore.data
        .map { it[CURRENT_USER_ID_KEY] }

    val privacyPassword: Flow<String?> = context.userDataStore.data
        .map { it[PRIVACY_PASSWORD_KEY]?.let { stored ->
            val decrypted = decryptString(stored)
            if (decrypted.isEmpty()) stored else decrypted
        } }

    val isPrivacyModeEnabled: Flow<Boolean> = context.userDataStore.data
        .map { it[IS_PRIVACY_MODE_ENABLED_KEY] ?: false }

    val isPrivacyPolicyAccepted: Flow<Boolean> = context.userDataStore.data
        .map { it[PRIVACY_POLICY_ACCEPTED_KEY] ?: false }

    val isUserAgreementAccepted: Flow<Boolean> = context.userDataStore.data
        .map { it[USER_AGREEMENT_ACCEPTED_KEY] ?: false }

    val autoBackupFrequencyDays: Flow<Int> = context.userDataStore.data
        .map { it[AUTO_BACKUP_FREQUENCY_DAYS_KEY] ?: 0 }

    val isWelcomeScreenShown: Flow<Boolean> = context.userDataStore.data
        .map { it[WELCOME_SCREEN_SHOWN_KEY] ?: false }

    /** 编辑器页内搜索是否已提示过「↓ 键跳下一个」（首次使用时提醒一次） */
    val isEditorFindHintShown: Flow<Boolean> = context.userDataStore.data
        .map { it[EDITOR_FIND_HINT_SHOWN_KEY] ?: false }

    val webDavServerUrl: Flow<String?> = context.userDataStore.data
        .map { it[WEBDAV_SERVER_URL_KEY] }

    val webDavUsername: Flow<String?> = context.userDataStore.data
        .map { it[WEBDAV_USERNAME_KEY] }

    val webDavPassword: Flow<String?> = context.userDataStore.data
        .map { it[WEBDAV_PASSWORD_KEY]?.let { stored ->
            val decrypted = decryptString(stored)
            when {
                decrypted.isNotEmpty() -> decrypted
                else -> try {
                    String(Base64.decode(stored, Base64.NO_WRAP), Charsets.UTF_8)
                } catch (e: Exception) {
                    stored
                }
            }
        } }

    val isAutoCloudBackupEnabled: Flow<Boolean> = context.userDataStore.data
        .map { it[IS_AUTO_CLOUD_BACKUP_ENABLED_KEY] ?: false }

    val appLanguage: Flow<String?> = context.userDataStore.data
        .map { it[APP_LANGUAGE_KEY] ?: "system" }

    val appTheme: Flow<String?> = context.userDataStore.data
        .map { it[APP_THEME_KEY] }

    val enableSmartReminders: Flow<Boolean> = context.userDataStore.data
        .map { it[ENABLE_SMART_REMINDERS_KEY] ?: true }

    val enableSmartCategorization: Flow<Boolean> = context.userDataStore.data
        .map { it[ENABLE_SMART_CATEGORIZATION_KEY] ?: true }

    val enableSmartSuggestions: Flow<Boolean> = context.userDataStore.data
        .map { it[ENABLE_SMART_SUGGESTIONS_KEY] ?: true }

    val userInterfaceMode: Flow<String?> = context.userDataStore.data
        .map { it[USER_INTERFACE_MODE_KEY] }

    val dashboardLayout: Flow<String?> = context.userDataStore.data
        .map { it[DASHBOARD_LAYOUT_KEY] }

    val textScale: Flow<String?> = context.userDataStore.data
        .map { it[TEXT_SCALE_KEY] }

    val textColor: Flow<String?> = context.userDataStore.data
        .map { it[TEXT_COLOR_KEY] }

    val colorScheme: Flow<String?> = context.userDataStore.data
        .map { it[COLOR_SCHEME_KEY] }

    val confirmBeforeExit: Flow<Boolean> = context.userDataStore.data
        .map { it[CONFIRM_BEFORE_EXIT_KEY] ?: true }

    val appFont: Flow<String?> = context.userDataStore.data
        .map { it[APP_FONT_KEY] }

    val dynamicTheme: Flow<Boolean?> = context.userDataStore.data
        .map { it[DYNAMIC_THEME_KEY] }

    suspend fun saveCardVisibility(key: String, visible: Boolean) {
        val cardKey = booleanPreferencesKey("card_visibility_$key")
        context.userDataStore.edit {
            it[cardKey] = visible
        }
    }

    fun getCardVisibilityFlow(): Flow<Map<String, Boolean>> {
        return context.userDataStore.data.map { preferences ->
            val visibilityMap = mutableMapOf<String, Boolean>()
            cardKeys.forEach { key ->
                val cardKey = booleanPreferencesKey("card_visibility_$key")
                preferences[cardKey]?.let { visible ->
                    visibilityMap[key] = visible
                }
            }
            visibilityMap
        }
    }

    suspend fun getCardVisibility(): Map<String, Boolean> {
        val preferences = context.userDataStore.data.first()
        val visibilityMap = mutableMapOf<String, Boolean>()
        cardKeys.forEach { key ->
            val cardKey = booleanPreferencesKey("card_visibility_$key")
            preferences[cardKey]?.let { visible ->
                visibilityMap[key] = visible
            }
        }
        return visibilityMap
    }

    suspend fun setCurrentUserId(userId: String) {
        context.userDataStore.edit { it[CURRENT_USER_ID_KEY] = userId }
    }

    suspend fun setAppLanguage(language: String) {
        AppLocaleManager.persistLanguage(context, language)
        context.userDataStore.edit { it[APP_LANGUAGE_KEY] = language }
    }

    suspend fun setWebDavConfig(url: String, username: String, pass: String) {
        context.userDataStore.edit {
            it[WEBDAV_SERVER_URL_KEY] = url
            it[WEBDAV_USERNAME_KEY] = username
            it[WEBDAV_PASSWORD_KEY] = encryptString(pass)
        }
    }

    suspend fun setAutoCloudBackupEnabled(enabled: Boolean) {
        context.userDataStore.edit { it[IS_AUTO_CLOUD_BACKUP_ENABLED_KEY] = enabled }
    }

    /** 上一次检查更新的「自然日」标记（见 RemoteUpdateChecker.todayMarker） */
    suspend fun getLastUpdateCheckDay(): Int {
        return context.userDataStore.data.first()[LAST_UPDATE_CHECK_DAY_KEY] ?: 0
    }

    suspend fun setLastUpdateCheckDay(day: Int) {
        context.userDataStore.edit { it[LAST_UPDATE_CHECK_DAY_KEY] = day }
    }

    suspend fun getDismissedUpdateVersionCode(): Int {
        return context.userDataStore.data.first()[DISMISSED_UPDATE_VERSION_CODE_KEY] ?: 0
    }

    suspend fun setDismissedUpdateVersionCode(versionCode: Int) {
        context.userDataStore.edit { it[DISMISSED_UPDATE_VERSION_CODE_KEY] = versionCode }
    }



    suspend fun setPrivacyPassword(password: String) {
        context.userDataStore.edit {
            it[PRIVACY_PASSWORD_KEY] = encryptString(password)
        }
    }

    suspend fun setPrivacyModeEnabled(enabled: Boolean) {
        context.userDataStore.edit { it[IS_PRIVACY_MODE_ENABLED_KEY] = enabled }
    }

    suspend fun disablePrivacyMode() {
        context.userDataStore.edit { it[IS_PRIVACY_MODE_ENABLED_KEY] = false }
    }

    // ── 本地自动备份（定时频次；进入软件后检查）──

    private val AUTO_BACKUP_FREQUENCY_DAYS_KEY = intPreferencesKey("auto_backup_frequency_days")
    private val LAST_AUTO_BACKUP_TIME_KEY = longPreferencesKey("last_auto_backup_time")

    /** 自动备份频次（天数；0 = 关闭）。 */
    suspend fun setAutoBackupFrequencyDays(days: Int) {
        context.userDataStore.edit { it[AUTO_BACKUP_FREQUENCY_DAYS_KEY] = days }
    }

    suspend fun getAutoBackupFrequencyDays(): Int =
        context.userDataStore.data.first()[AUTO_BACKUP_FREQUENCY_DAYS_KEY] ?: 0

    suspend fun setLastAutoBackupTime(time: Long) {
        context.userDataStore.edit { it[LAST_AUTO_BACKUP_TIME_KEY] = time }
    }

    suspend fun getLastAutoBackupTime(): Long =
        context.userDataStore.data.first()[LAST_AUTO_BACKUP_TIME_KEY] ?: 0L

    suspend fun setPrivacyPolicyAccepted(accepted: Boolean) {
        context.userDataStore.edit { it[PRIVACY_POLICY_ACCEPTED_KEY] = accepted }
    }

    suspend fun setUserAgreementAccepted(accepted: Boolean) {
        context.userDataStore.edit { it[USER_AGREEMENT_ACCEPTED_KEY] = accepted }
    }

    suspend fun setWelcomeScreenShown(shown: Boolean) {
        context.userDataStore.edit { it[WELCOME_SCREEN_SHOWN_KEY] = shown }
    }

    suspend fun setEditorFindHintShown(shown: Boolean) {
        context.userDataStore.edit { it[EDITOR_FIND_HINT_SHOWN_KEY] = shown }
    }

    suspend fun clearCurrentUserId() {
        context.userDataStore.edit { it.remove(CURRENT_USER_ID_KEY) }
    }

    suspend fun setAppTheme(theme: String) {
        context.userDataStore.edit { preferences ->
            val safeTheme = when (theme) {
                "system", "light", "dark" -> theme
                else -> "system"
            }
            if (preferences[APP_THEME_KEY] != safeTheme) {
                preferences[APP_THEME_KEY] = safeTheme
            }
        }
    }

    suspend fun setEnableSmartReminders(enabled: Boolean) {
        context.userDataStore.edit { it[ENABLE_SMART_REMINDERS_KEY] = enabled }
    }

    suspend fun setEnableSmartCategorization(enabled: Boolean) {
        context.userDataStore.edit { it[ENABLE_SMART_CATEGORIZATION_KEY] = enabled }
    }

    suspend fun setEnableSmartSuggestions(enabled: Boolean) {
        context.userDataStore.edit { it[ENABLE_SMART_SUGGESTIONS_KEY] = enabled }
    }

    suspend fun setUserInterfaceMode(mode: String) {
        context.userDataStore.edit { it[USER_INTERFACE_MODE_KEY] = mode }
    }

    suspend fun setDashboardLayout(layout: String) {
        context.userDataStore.edit { it[DASHBOARD_LAYOUT_KEY] = layout }
    }

    suspend fun setTextScale(scale: String) {
        context.userDataStore.edit { preferences ->
            val safeScale = when (scale) {
                "compact", "normal", "large" -> scale
                else -> "normal"
            }
            if (preferences[TEXT_SCALE_KEY] != safeScale) {
                preferences[TEXT_SCALE_KEY] = safeScale
            }
        }
    }

    suspend fun setTextColor(color: String) {
        context.userDataStore.edit { it[TEXT_COLOR_KEY] = color }
    }

    suspend fun setColorScheme(scheme: String) {
        context.userDataStore.edit { preferences ->
            val safeScheme = when (scheme) {
                "classic", "ios", "paper", "sage", "graphite" -> scheme
                else -> "classic"
            }
            if (preferences[COLOR_SCHEME_KEY] != safeScheme) {
                preferences[COLOR_SCHEME_KEY] = safeScheme
            }
        }
    }

    suspend fun setConfirmBeforeExit(confirm: Boolean) {
        context.userDataStore.edit { it[CONFIRM_BEFORE_EXIT_KEY] = confirm }
    }

    suspend fun setAppFont(font: String) {
        context.userDataStore.edit { preferences ->
            val safeFont = when (font) {
                "system", "serif", "mono" -> font
                else -> "system"
            }
            if (preferences[APP_FONT_KEY] != safeFont) {
                preferences[APP_FONT_KEY] = safeFont
            }
        }
    }

    suspend fun setDynamicTheme(dynamic: Boolean) {
        context.userDataStore.edit { preferences ->
            if (preferences[DYNAMIC_THEME_KEY] != dynamic) {
                preferences[DYNAMIC_THEME_KEY] = dynamic
            }
        }
    }

    fun getSearchHistory(): Flow<List<String>> = context.userDataStore.data
        .map { preferences ->
            val json = preferences[SEARCH_HISTORY_KEY]
            json?.let {
                try {
                    Json.decodeFromString<List<String>>(it)
                } catch (e: Exception) {
                    emptyList()
                }
            } ?: emptyList()
        }

    suspend fun setSearchHistory(history: List<String>) {
        val json = Json.encodeToString(history.distinct().takeLast(8))
        context.userDataStore.edit { it[SEARCH_HISTORY_KEY] = json }
    }

    suspend fun addSearchQuery(query: String) {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return
        val current = getSearchHistory().first()
        val updated = (current - trimmed) + trimmed
        setSearchHistory(updated)
    }

    fun getNoteSortOrder(): Flow<String> = context.userDataStore.data
        .map { it[NOTE_SORT_ORDER_KEY] ?: "modified_desc" }

    suspend fun setNoteSortOrder(order: String) {
        context.userDataStore.edit { it[NOTE_SORT_ORDER_KEY] = order }
    }
    /** 外观定制：卡片风格 / 详情页预设 / 封面位置 / 主题色 */
    fun getCardStyle(): Flow<String> = context.userDataStore.data
        .map { it[CARD_STYLE_KEY] ?: "classic" }

    suspend fun setCardStyle(style: String) {
        context.userDataStore.edit { it[CARD_STYLE_KEY] = style }
    }

    fun getDetailPreset(): Flow<String> = context.userDataStore.data
        .map { it[DETAIL_PRESET_KEY] ?: "classic" }

    suspend fun setDetailPreset(preset: String) {
        context.userDataStore.edit { it[DETAIL_PRESET_KEY] = preset }
    }

    fun getCoverPosition(): Flow<String> = context.userDataStore.data
        .map { it[COVER_POSITION_KEY] ?: "BOTH" }

    suspend fun setCoverPosition(position: String) {
        context.userDataStore.edit { it[COVER_POSITION_KEY] = position }
    }

    fun getThemeColor(): Flow<Int> = context.userDataStore.data
        .map { it[THEME_COLOR_KEY] ?: 2 }

    suspend fun setThemeColor(index: Int) {
        context.userDataStore.edit { it[THEME_COLOR_KEY] = index }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)
        (keyStore.getKey(SECURE_KEYSTORE_ALIAS, null) as? SecretKey)?.let { return it }
        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        val spec = KeyGenParameterSpec.Builder(
            SECURE_KEYSTORE_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private fun encryptString(plain: String): String {
        return try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val iv = cipher.iv
            val cipherText = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + cipherText.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(cipherText, 0, combined, iv.size, cipherText.size)
            Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (e: Exception) {
            plain
        }
    }

    private fun decryptString(cipherText: String): String {
        return try {
            val combined = Base64.decode(cipherText, Base64.NO_WRAP)
            if (combined.size < 12) return ""
            val iv = combined.copyOfRange(0, 12)
            val encrypted = combined.copyOfRange(12, combined.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (e: Exception) {
            ""
        }
    }
}
