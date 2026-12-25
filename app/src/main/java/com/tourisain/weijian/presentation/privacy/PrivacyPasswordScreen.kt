package com.tourisain.weijian.presentation.privacy

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.tourisain.weijian.R
import kotlinx.coroutines.launch
import com.tourisain.weijian.presentation.common.PageHeader
import com.tourisain.weijian.presentation.common.popBackStackStable
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.navigation.Screen
import com.tourisain.weijian.presentation.notebook.AppType
import com.tourisain.weijian.presentation.notebook.WeijianTheme
import com.tourisain.weijian.presentation.settings.SettingsDivider
import com.tourisain.weijian.presentation.settings.SettingsGroup
import com.tourisain.weijian.presentation.settings.SettingItem

/** 隐私密码设置页：设置/修改/关闭隐私密码（仅调用 PrivacyViewModel 现有接口，不改其逻辑）。 */
@Composable
fun PrivacyPasswordScreen(navController: NavController) {
    val privacyViewModel: PrivacyViewModel = hiltViewModel()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val isPrivacyEnabled by privacyViewModel.isPrivacyEnabled.collectAsStateWithLifecycle()
    val passwordLength by privacyViewModel.passwordLength.collectAsStateWithLifecycle()

    var password by remember { mutableStateOf("") }
    var disableInput by remember { mutableStateOf("") }

    Scaffold(
        containerColor = WeijianTheme.Background,
        topBar = {}
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(WeijianTheme.Background)
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            PageHeader(
                title = stringResource(R.string.privacy_password),
                onBack = { navController.popBackStackStable(Screen.Settings.route) }
            )

            // 状态卡
            SettingsGroup {
                SettingItem(
                        icon = Lucide.Lock,
                        title = stringResource(R.string.app_privacy),
                        onClick = null,
                        trailingContent = {
                            Text(
                                text = stringResource(
                                    if (isPrivacyEnabled) R.string.privacy_password_enabled
                                    else R.string.privacy_password_disabled
                                ),
                                style = AppType.Caption,
                                color = if (isPrivacyEnabled) WeijianTheme.AccentBlack else WeijianTheme.TertiaryText
                            )
                        }
                    )
            }

            // 设置 / 修改密码
            SettingsGroup {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.privacy_password_hint),
                        style = AppType.Caption,
                        color = WeijianTheme.SecondaryText
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text(stringResource(R.string.privacy_password)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = WeijianTheme.AccentBlack,
                            unfocusedBorderColor = WeijianTheme.Separator,
                            cursorColor = WeijianTheme.AccentBlack,
                            focusedLabelColor = WeijianTheme.AccentBlack
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            privacyViewModel.setPrivacyPassword(password)
                            Toast.makeText(
                                context,
                                context.getString(R.string.privacy_password_set_success),
                                Toast.LENGTH_SHORT
                            ).show()
                            password = ""
                        },
                        enabled = password.length >= 4,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WeijianTheme.AccentBlack,
                            contentColor = WeijianTheme.OnAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.privacy_password_set))
                    }
                }
            }

            // 关闭隐私密码（仅已开启时显示）
            if (isPrivacyEnabled) {
                SettingsGroup {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = disableInput,
                            onValueChange = {
                                disableInput = it.filter { c -> c.isDigit() }
                                    .take(passwordLength.coerceAtLeast(4))
                            },
                            label = { Text(stringResource(R.string.privacy_password_close)) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = WeijianTheme.AccentBlack,
                                unfocusedBorderColor = WeijianTheme.Separator,
                                cursorColor = WeijianTheme.AccentBlack,
                                focusedLabelColor = WeijianTheme.AccentBlack
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                scope.launch {
                                    if (privacyViewModel.disablePrivacyMode(disableInput)) {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.privacy_password_closed_success),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        disableInput = ""
                                    } else {
                                        Toast.makeText(
                                            context,
                                            context.getString(R.string.privacy_wrong_password),
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            enabled = disableInput.length >= passwordLength,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = WeijianTheme.AccentBlack,
                                contentColor = WeijianTheme.OnAccent
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(stringResource(R.string.privacy_password_close))
                        }
                    }
                }
            }

            // ── 笔记隐私：单篇笔记加密 ──
            PrivacySectionHeader(stringResource(R.string.note_privacy))
            SettingsGroup {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.note_privacy_desc),
                        style = AppType.Caption,
                        color = WeijianTheme.SecondaryText
                    )
                }
                SettingsDivider()
                SettingItem(
                    icon = Lucide.Lock,
                    title = stringResource(R.string.view_private_notes),
                    onClick = { navController.navigate(Screen.PrivateNotes.route) }
                )
            }
        }
    }
}

/** 分区小标题（衬线藏青） */
@Composable
private fun PrivacySectionHeader(text: String) {
    Text(
        text = text,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        color = WeijianTheme.AccentBlack,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}
