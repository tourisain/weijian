package com.tourisain.weijian.presentation.privacy

import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.navigation.compose.hiltViewModel
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.common.findActivity
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.notebook.WeijianTheme

@Composable
fun PrivacyLockScreen(
    onUnlock: () -> Unit,
    requirePassword: Boolean = false,
    viewModel: PrivacyViewModel = hiltViewModel()
) {
    val isUnlocked by viewModel.isUnlocked.collectAsStateWithLifecycle()
    LaunchedEffect(requirePassword) {
        if (requirePassword) viewModel.startRequiredUnlock()
    }
    LaunchedEffect(isUnlocked) { if (isUnlocked) onUnlock() }

    val context = LocalContext.current
    val canUseBiometric = remember {
        context is FragmentActivity &&
            BiometricManager.from(context)
                .canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK) == BiometricManager.BIOMETRIC_SUCCESS
    }

    Box(modifier = Modifier.fillMaxSize()) {
        PrivacyKeypad(viewModel = viewModel)
        if (canUseBiometric) {
            Surface(
                color = WeijianTheme.TrackSurface,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 32.dp)
                    .size(56.dp)
                    .clickable {
                        // 软转型：ContextWrapper 包裹场景下安全降级
                        val fragmentActivity = context.findActivity() as? FragmentActivity ?: return@clickable
                        val executor = ContextCompat.getMainExecutor(context)
                        val promptInfo = BiometricPrompt.PromptInfo.Builder()
                            .setTitle(context.getString(R.string.biometric_unlock_title))
                            .setSubtitle(context.getString(R.string.biometric_unlock_subtitle))
                            .setNegativeButtonText(context.getString(R.string.cancel))
                            .build()
                        val biometricPrompt = BiometricPrompt(
                            fragmentActivity,
                            executor,
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                    viewModel.unlockByBiometric()
                                }
                            }
                        )
                        biometricPrompt.authenticate(promptInfo)
                    }
            ) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Icon(
                        Lucide.Fingerprint,
                        contentDescription = stringResource(R.string.biometric_unlock_title),
                        tint = WeijianTheme.PrimaryText,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
