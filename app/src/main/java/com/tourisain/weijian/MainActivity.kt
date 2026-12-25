package com.tourisain.weijian

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.SideEffect
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.tourisain.weijian.presentation.navigation.AppNavigation
import com.tourisain.weijian.presentation.notebook.AppearanceState
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import com.tourisain.weijian.presentation.privacy.PrivacyLockScreen
import com.tourisain.weijian.presentation.privacy.PrivacyViewModel
import com.tourisain.weijian.presentation.note.components.AppleNotesStyle
import com.tourisain.weijian.presentation.theme.MemoAppTheme
import dagger.hilt.android.AndroidEntryPoint
import androidx.hilt.navigation.compose.hiltViewModel
import com.tourisain.weijian.presentation.common.AppleAlertDialog
import com.tourisain.weijian.presentation.update.UpdateFlowDialog
import com.tourisain.weijian.util.RemoteUpdateChecker
import com.tourisain.weijian.presentation.splash.SplashScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import com.tourisain.weijian.util.ErrorReporter
import androidx.core.view.WindowCompat
import androidx.lifecycle.lifecycleScope
import com.tourisain.weijian.util.ActivityLifecycleMonitor
import com.tourisain.weijian.util.AppLocaleManager

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var userPreferences: com.tourisain.weijian.data.preferences.UserPreferences

    private val showExitDialog = mutableStateOf(false)
    // 远程更新提示：检查到新版时挂上来（放在 Activity 上，onResume 里也能写）
    private val updateInfo = mutableStateOf<RemoteUpdateChecker.UpdateInfo?>(null)
    // Guard against accidental repeated clicks while navigation settles.
    private var lastClickTime = 0L
    private val CLICK_INTERVAL = 500L

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLocaleManager.wrapContext(newBase))
    }

    private fun applySavedLanguageBeforeContent() {
        try {
            AppLocaleManager.applyToResources(this, AppLocaleManager.storedLanguage(this))
        } catch (e: Exception) {
            ErrorReporter.reportException(this, e)
        }
    }

    private fun requestExit(confirmBeforeExit: Boolean) {
        if (confirmBeforeExit) {
            showExitDialog.value = true
        } else {
            performExit()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applySavedLanguageBeforeContent()
        ActivityLifecycleMonitor.init(application)
        enableEdgeToEdge()
        setContent {
            val appTheme by userPreferences.appTheme.collectAsStateWithLifecycle(initialValue = "system")
            val dynamicTheme by userPreferences.dynamicTheme.collectAsStateWithLifecycle(initialValue = true)
            val colorScheme by userPreferences.colorScheme.collectAsStateWithLifecycle(initialValue = "classic")
            val appFont by userPreferences.appFont.collectAsStateWithLifecycle(initialValue = "system")
            val textScale by userPreferences.textScale.collectAsStateWithLifecycle(initialValue = "normal")
            val confirmBeforeExit by userPreferences.confirmBeforeExit.collectAsStateWithLifecycle(initialValue = true)
    val themeColorIndex by userPreferences.getThemeColor()
        .collectAsStateWithLifecycle(initialValue = com.tourisain.weijian.util.Appearance.DEFAULT_THEME)
    val cardStyleId by userPreferences.getCardStyle()
        .collectAsStateWithLifecycle(initialValue = "classic")
    val detailPresetId by userPreferences.getDetailPreset()
        .collectAsStateWithLifecycle(initialValue = "classic")
    val coverPosition by userPreferences.getCoverPosition()
        .collectAsStateWithLifecycle(initialValue = com.tourisain.weijian.util.Appearance.CoverSlot.BOTH.name)
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (appTheme) {
                "dark" -> true
                "light" -> false
                else -> systemDark
            }
            val styleMode = when (colorScheme) {
                "ios", "paper", "sage", "graphite" -> colorScheme.orEmpty()
                else -> "classic"
            }
            MemoAppTheme(
                darkTheme = darkTheme,
                themeMode = styleMode,
                appFont = appFont ?: "system",
                textScale = textScale ?: "normal"
            ) {
                val materialColors = MaterialTheme.colorScheme
                val useDynamicStyle = shouldApplyDynamicAppearance(
                    dynamicTheme = dynamicTheme,
                    sdkInt = Build.VERSION.SDK_INT,
                    styleMode = styleMode
                )
                SideEffect {
                    WeijianTheme.isDark = darkTheme
                    AppearanceState.themeColorIndex = themeColorIndex
                    AppearanceState.cardStyleId = cardStyleId
                    AppearanceState.detailPresetId = detailPresetId
                    AppearanceState.coverSlot =
                        com.tourisain.weijian.util.Appearance.coverSlot(coverPosition)
                    AppleNotesStyle.applyAppearance(
                        darkTheme = darkTheme,
                        style = styleMode,
                        dynamicBackground = materialColors.background.takeIf { useDynamicStyle },
                        dynamicSurface = materialColors.surface.takeIf { useDynamicStyle },
                        dynamicSearchSurface = materialColors.surfaceVariant.takeIf { useDynamicStyle },
                        dynamicAccent = materialColors.primary.takeIf { useDynamicStyle }
                    )
                }
                @OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = WeijianTheme.Background
                ) {
                    val privacyViewModel: PrivacyViewModel = hiltViewModel()
                    val isPrivacyEnabled by privacyViewModel.isPrivacyEnabled.collectAsStateWithLifecycle()
                    val isUnlocked by privacyViewModel.isUnlocked.collectAsStateWithLifecycle()

                    val showSplash = remember { mutableStateOf(true) }
                    val hasAgreedToPrivacyPolicy by userPreferences.isPrivacyPolicyAccepted.collectAsStateWithLifecycle(initialValue = false)
                    val hasAgreedToUserAgreement by userPreferences.isUserAgreementAccepted.collectAsStateWithLifecycle(initialValue = false)
                    // 外部深链：桌面小组件点某条笔记 / 第三方 App 唤起某个目标页
                    val routeTo = remember(intent) {
                        com.tourisain.weijian.util.DeepLinkResolver.resolve(
                            routeTo = intent.getStringExtra("route_to"),
                            // 集合型小组件的点击走「模板 + 填充」：Launcher 把每行的
                            // fill-in extras 平铺合并进最终 Intent
                            fillInNoteId = intent.getStringExtra(
                                com.tourisain.weijian.util.DeepLinkResolver.EXTRA_NOTE_ID
                            )
                        )
                    }
                    // 分享接收：从别的 App 分享文字进来 → 直接建一篇笔记
                    val sharedText = remember(intent) {
                        if (intent.action == Intent.ACTION_SEND) {
                            intent.getStringExtra(Intent.EXTRA_TEXT)
                        } else {
                            null
                        }
                    }

                    // 远程更新：仅在用户已同意隐私政策后检查，且最多每 24 小时一次
                    Box {
                        if (showSplash.value) {
                            SplashScreen(onSplashComplete = {
                                showSplash.value = false
                            })
                        } else if (!hasAgreedToPrivacyPolicy || !hasAgreedToUserAgreement) {
                            com.tourisain.weijian.presentation.privacy.PrivacyConsentScreen(
                                onAccept = {
                                    lifecycleScope.launch {
                                        userPreferences.setPrivacyPolicyAccepted(true)
                                        userPreferences.setUserAgreementAccepted(true)
                                        (application as? MemoApplication)?.runPostConsentInitialization()
                                    }
                                },
                                onExit = { finish() }
                            )
                        } else if (isPrivacyEnabled && !isUnlocked) {
                            PrivacyLockScreen(onUnlock = { })
                        } else {
                            @OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3Api::class)
                            AppNavigation(
                                routeTo = routeTo,
                                sharedText = sharedText,
                                onExitRequested = { requestExit(confirmBeforeExit) }
                            )
                        }
                        if (showExitDialog.value) {
                            AppleAlertDialog(
                                onDismissRequest = { showExitDialog.value = false },
                                title = {
                                    Text(
                                        getString(R.string.confirm_exit_title),
                                        fontFamily = FontFamily.Serif,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 18.sp,
                                        color = WeijianTheme.AccentBlack
                                    )
                                },
                                text = { Text(getString(R.string.confirm_exit_message), color = WeijianTheme.SecondaryText) },
                                confirmButton = {
                                    TextButton(onClick = {
                                        showExitDialog.value = false
                                        performExit()
                                    }) {
                                        Text(
                                            getString(R.string.ok),
                                            color = WeijianTheme.AccentBlack,
                                            fontFamily = FontFamily.Serif,
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showExitDialog.value = false }) {
                                        Text(
                                            getString(R.string.cancel),
                                            color = WeijianTheme.SecondaryText,
                                            fontFamily = FontFamily.Serif
                                        )
                                    }
                                }
                            )
                        }
                        updateInfo.value?.let { info ->
                            UpdateFlowDialog(
                                info = info,
                                currentVersionName = BuildConfig.VERSION_NAME,
                                onLater = {
                                    lifecycleScope.launch {
                                        userPreferences.setDismissedUpdateVersionCode(info.versionCode)
                                    }
                                    updateInfo.value = null
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        checkUpdateOnDailyFirstEntry()
    }

    /**
     * 每日首次进入 App 时自动检查更新。
     *
     * 挂在 onResume 而不是启动时的 LaunchedEffect：App 在后台放一夜，
     * 第二天用户切回来也算「今日首次进入」，这时该查一次。
     *
     * 按**自然日**计（不是滚动 24 小时）：昨晚 23:50 查过，今早 00:10 再进来仍算今天第一次。
     * 断网 / 请求失败不占用今天的额度 —— 下次进入还能重试。
     */
    private fun checkUpdateOnDailyFirstEntry() {
        lifecycleScope.launch {
            runCatching {
                if (!userPreferences.isPrivacyPolicyAccepted.first()) return@runCatching
                if (!userPreferences.isUserAgreementAccepted.first()) return@runCatching
                val today = RemoteUpdateChecker.todayMarker(System.currentTimeMillis())
                if (userPreferences.getLastUpdateCheckDay() == today) return@runCatching
                val result = RemoteUpdateChecker.fetch()
                if (result.isFailure) return@runCatching   // 断网：今天不记，下次进入再试
                userPreferences.setLastUpdateCheckDay(today)
                val info = result.getOrNull() ?: return@runCatching
                if (!RemoteUpdateChecker.isNewer(info, BuildConfig.VERSION_CODE)) return@runCatching
                if (info.versionCode == userPreferences.getDismissedUpdateVersionCode()) return@runCatching
                updateInfo.value = info
            }.onFailure { ErrorReporter.reportException(this@MainActivity, it) }
        }
    }

    override fun onBackPressed() {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < CLICK_INTERVAL) {
            return
        }
        lastClickTime = currentTime
        try {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        } catch (e: Exception) {
            ErrorReporter.reportException(this, e)
            runOnUiThread {
                android.widget.Toast.makeText(this, getString(R.string.operation_failed_retry), android.widget.Toast.LENGTH_SHORT).show()
            }
        }
    }

    /** 桌面快捷方式/小部件二次触发（App 已在运行）：更新 intent 并重建以读取 create_type */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        recreate()
    }

    fun isClickAllowed(): Boolean {
        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < CLICK_INTERVAL) {
            return false
        }
        lastClickTime = currentTime
        return true
    }

    override fun finish() {
        performExit()
    }

    private fun performExit() {
        try {
            super.finish()
        } catch (e: Exception) {
            ErrorReporter.reportException(this, e)
            android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        lifecycleScope.launch {
            try {
                val currentLanguage = userPreferences.appLanguage.first()
                AppLocaleManager.applyToResources(this@MainActivity, currentLanguage)
            } catch (e: Exception) {
                ErrorReporter.reportException(this@MainActivity, e)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
    }

}

internal fun shouldApplyDynamicAppearance(dynamicTheme: Boolean?, sdkInt: Int, styleMode: String): Boolean {
    return dynamicTheme == true &&
        sdkInt >= Build.VERSION_CODES.S &&
        styleMode == "classic"
}
