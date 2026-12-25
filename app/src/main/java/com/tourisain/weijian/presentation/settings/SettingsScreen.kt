package com.tourisain.weijian.presentation.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.tourisain.weijian.BuildConfig
import com.tourisain.weijian.R
import com.tourisain.weijian.data.di.UserPreferencesEntryPoint
import com.tourisain.weijian.presentation.common.CircularIconButton
import com.tourisain.weijian.presentation.common.findActivity
import com.tourisain.weijian.presentation.common.navigateStable
import com.tourisain.weijian.presentation.common.popBackStackStable
import com.tourisain.weijian.presentation.common.popBackToHome
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.icons.AppBrushIcons
import com.tourisain.weijian.presentation.navigation.Screen
import com.tourisain.weijian.presentation.notebook.AppType
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import com.tourisain.weijian.presentation.update.UpdateFlowDialog
import com.tourisain.weijian.util.RemoteUpdateChecker
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.launch
import android.widget.Toast

@Composable
fun SettingsScreen(navController: NavController) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val userPreferences = remember {
        // ContextWrapper/宿主包裹场景下软转型，找不到 Activity 时安全降级
        context.findActivity()?.let {
            EntryPointAccessors.fromActivity(it, UserPreferencesEntryPoint::class.java)
        }?.userPreferences()
    }
    val updateInfo = remember { mutableStateOf<RemoteUpdateChecker.UpdateInfo?>(null) }
    val checking = remember { mutableStateOf(false) }

    Scaffold(
        containerColor = WeijianTheme.Background,
        topBar = {}
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding)
                
                .padding(horizontal = 12.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // PageHeader 不支持 style 参数，此处自渲衬线标题行（AppType.Heading）
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp),
                    style = AppType.Heading,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                CircularIconButton(
                    onClick = { navController.popBackToHome() },
                    icon = AppBrushIcons.ArrowBackBrush,
                    contentDescription = stringResource(R.string.back)
                )
            }

            SettingsGroup {
                SettingItem(
                    icon = Lucide.Globe,
                    title = stringResource(R.string.language_settings),
                    onClick = { navController.navigate(Screen.LanguageSettings.route) { launchSingleTop = true } }
                )
            }

            SettingsGroup {
                SettingItem(
                    icon = Lucide.Archive,
                    title = stringResource(R.string.backup_settings),
                    onClick = { navController.navigate(Screen.BackupSettings.route) { launchSingleTop = true } }
                )
            }

            SettingsGroup {
                SettingItem(
                    icon = Lucide.Lock,
                    title = stringResource(R.string.privacy_password),
                    onClick = { navController.navigate(Screen.PrivacyPassword.route) { launchSingleTop = true } }
                )
            }

            SettingsGroup {
                SettingItem(
                    icon = Lucide.RefreshCw,
                    title = stringResource(R.string.check_update),
                    trailingContent = if (checking.value) {
                        { Text(stringResource(R.string.checking_update), style = AppType.Caption, color = WeijianTheme.TertiaryText) }
                    } else null,
                    onClick = {
                        if (checking.value) return@SettingItem
                        scope.launch {
                            checking.value = true
                            try {
                                val result = RemoteUpdateChecker.fetch()
                                val info = result.getOrNull()
                                when {
                                    result.isFailure -> Toast.makeText(
                                        context,
                                        context.getString(R.string.update_check_failed),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    info == null -> Toast.makeText(
                                        context,
                                        context.getString(R.string.update_check_disabled),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    !RemoteUpdateChecker.isNewer(info, BuildConfig.VERSION_CODE) -> Toast.makeText(
                                        context,
                                        context.getString(R.string.already_latest_version),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    else -> updateInfo.value = info
                                }
                            } finally {
                                checking.value = false
                            }
                        }
                    }
                )
            }

            SettingsGroup {
                SettingItem(
                    icon = Lucide.Info,
                    title = stringResource(R.string.about_privacy),
                    onClick = { navController.navigateStable(Screen.ComplianceCenter.route) }
                )
            }

                      SettingsGroup {
                SettingItem(
                    title = stringResource(R.string.app_version) + " " + BuildConfig.VERSION_NAME,
                    onClick = null
                )
            }

            // 永久免费是最硬的差异化，但用户看不见就等于没有 —— 明写出来
            Text(
                text = stringResource(R.string.app_free_forever_promise),
                style = AppType.Caption,
                color = WeijianTheme.TertiaryText,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
        }
        updateInfo.value?.let { info ->
            UpdateFlowDialog(
                info = info,
                currentVersionName = BuildConfig.VERSION_NAME,
                onLater = {
                    scope.launch {
                        userPreferences?.setDismissedUpdateVersionCode(info.versionCode)
                    }
                    updateInfo.value = null
                }
            )
        }
    }
}
