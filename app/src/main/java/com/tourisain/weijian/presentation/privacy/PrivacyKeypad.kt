package com.tourisain.weijian.presentation.privacy

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.presentation.notebook.WeijianTheme

@Composable
internal fun PrivacyKeypad(viewModel: PrivacyViewModel) {
    val input by viewModel.inputPassword.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val passwordLength by viewModel.passwordLength.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.privacy_unlock_title),
            color = WeijianTheme.PrimaryText,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.privacy_unlock_subtitle),
            color = WeijianTheme.SecondaryText,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(36.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            repeat(passwordLength.coerceAtLeast(1)) { index ->
                Surface(
                    modifier = Modifier.size(14.dp),
                    shape = CircleShape,
                    color = if (index < input.length) WeijianTheme.PrimaryText else WeijianTheme.TrackSurface
                ) {}
            }
        }
        Spacer(Modifier.height(16.dp))
        Box(modifier = Modifier.height(20.dp), contentAlignment = Alignment.Center) {
            if (error != null) {
                Text(
                    text = stringResource(R.string.privacy_wrong_password),
                    color = WeijianTheme.Destructive,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
        Spacer(Modifier.height(24.dp))

        listOf(
            listOf("1", "2", "3"),
            listOf("4", "5", "6"),
            listOf("7", "8", "9")
        ).forEach { rowDigits ->
            KeypadRow(rowDigits) { digit ->
                viewModel.onPasswordChange(input + digit)
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.size(76.dp))
            KeypadKey(label = "0") { viewModel.onPasswordChange(input + "0") }
            KeypadKey(
                icon = Lucide.Trash2,
                contentDescription = stringResource(R.string.privacy_delete_digit)
            ) {
                viewModel.onPasswordChange(input.dropLast(1))
            }
        }
    }
}

@Composable
private fun KeypadRow(digits: List<String>, onDigit: (String) -> Unit) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(vertical = 8.dp)
    ) {
        digits.forEach { digit -> KeypadKey(label = digit) { onDigit(digit) } }
    }
}

@Composable
private fun KeypadKey(
    label: String? = null,
    icon: ImageVector? = null,
    contentDescription: String? = null,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(76.dp),
        shape = CircleShape,
        color = WeijianTheme.White
    ) {
        Box(contentAlignment = Alignment.Center) {
            if (icon != null) {
                Icon(
                    icon,
                    contentDescription = contentDescription,
                    tint = WeijianTheme.PrimaryText,
                    modifier = Modifier.size(26.dp)
                )
            } else {
                Text(
                    text = label.orEmpty(),
                    color = WeijianTheme.PrimaryText,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
