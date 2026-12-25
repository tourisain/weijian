package com.tourisain.weijian.presentation.settings

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tourisain.weijian.R
import com.tourisain.weijian.data.di.UserPreferencesEntryPoint
import com.tourisain.weijian.data.preferences.UserPreferences
import com.tourisain.weijian.presentation.common.PageHeader
import com.tourisain.weijian.presentation.common.findActivity
import com.tourisain.weijian.presentation.common.popBackStackStable
import com.tourisain.weijian.presentation.navigation.Screen
import com.tourisain.weijian.presentation.notebook.AppType
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import com.tourisain.weijian.util.AppLocaleManager
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch

/** 语言设置页：跟随系统 / 简体中文 / English / Français，切换后立即刷新界面。 */
@Composable
fun LanguageSettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferences = remember {
        // ContextWrapper/宿主包裹场景下软转型，找不到 Activity 时安全降级
        context.findActivity()?.let {
            EntryPointAccessors.fromActivity(it, UserPreferencesEntryPoint::class.java).userPreferences()
        }
    }
    if (preferences == null) return

    val currentLanguage by preferences.appLanguage.collectAsStateWithLifecycle(initialValue = "system")

    fun applyLanguage(language: String) {
        scope.launch {
            preferences.setAppLanguage(language)
            AppLocaleManager.applyToResources(context, language)
            Toast.makeText(context, context.getString(R.string.language_changed_restart), Toast.LENGTH_SHORT).show()
            (context.findActivity())?.recreate()
        }
    }

    Scaffold(
        containerColor = WeijianTheme.Background,
        topBar = {}
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PageHeader(
                title = stringResource(R.string.language_settings),
                onBack = { navController.popBackStackStable(Screen.Settings.route) }
            )

            SettingsGroup {
                LanguageOption(
                    label = stringResource(R.string.language_settings_system),
                    selected = currentLanguage == "system",
                    onClick = { applyLanguage("system") }
                )
                SettingsDivider()
                LanguageOption(
                    label = stringResource(R.string.language_settings_chinese),
                    selected = currentLanguage == "zh-CN",
                    onClick = { applyLanguage("zh-CN") }
                )
                SettingsDivider()
                LanguageOption(
                    label = stringResource(R.string.language_settings_english),
                    selected = currentLanguage == "en",
                    onClick = { applyLanguage("en") }
                )
                SettingsDivider()
                LanguageOption(
                    label = stringResource(R.string.language_settings_french),
                    selected = currentLanguage == "fr",
                    onClick = { applyLanguage("fr") }
                )
            }
        }
    }
}

@Composable
private fun LanguageOption(label: String, selected: Boolean, onClick: () -> Unit) {
    SettingItem(
        title = label,
        onClick = onClick,
        trailingContent = {
            if (selected) {
                Text(
                    text = "✓",
                    style = AppType.Caption,
                    color = WeijianTheme.AccentBlack
                )
            }
        }
    )
}
