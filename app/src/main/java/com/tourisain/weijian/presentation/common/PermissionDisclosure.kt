package com.tourisain.weijian.presentation.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.tourisain.weijian.R

enum class PermissionDisclosureScenario {
    FileImport,
    FileExport,
    Attachment,
    Avatar,
    Notification,
    ExactAlarm,
    WebDavNetwork,
    VoiceRecording
}

data class PermissionDisclosure(
    val title: String,
    val message: String,
    val confirmLabel: String,
    val dismissLabel: String
)

@Composable
fun permissionDisclosureFor(scenario: PermissionDisclosureScenario): PermissionDisclosure {
    val dismissLabel = stringResource(R.string.file_access_reject_cancel)
    return when (scenario) {
        PermissionDisclosureScenario.FileImport -> PermissionDisclosure(
            title = stringResource(R.string.file_access_restore_title),
            message = stringResource(R.string.file_access_restore_message),
            confirmLabel = stringResource(R.string.file_access_continue_select_file),
            dismissLabel = dismissLabel
        )
        PermissionDisclosureScenario.FileExport -> PermissionDisclosure(
            title = stringResource(R.string.file_access_save_title),
            message = stringResource(R.string.file_access_save_message),
            confirmLabel = stringResource(R.string.file_access_continue_save_location),
            dismissLabel = dismissLabel
        )
        PermissionDisclosureScenario.Attachment -> PermissionDisclosure(
            title = stringResource(R.string.file_access_attachment_title),
            message = stringResource(R.string.file_access_attachment_message),
            confirmLabel = stringResource(R.string.file_access_continue_select_file),
            dismissLabel = dismissLabel
        )
        PermissionDisclosureScenario.Avatar -> PermissionDisclosure(
            title = stringResource(R.string.file_access_avatar_title),
            message = stringResource(R.string.file_access_avatar_message),
            confirmLabel = stringResource(R.string.file_access_continue_select_image),
            dismissLabel = dismissLabel
        )
        PermissionDisclosureScenario.Notification -> PermissionDisclosure(
            title = stringResource(R.string.notification_permission_title),
            message = stringResource(R.string.notification_permission_message),
            confirmLabel = stringResource(R.string.file_access_continue_general),
            dismissLabel = dismissLabel
        )
        PermissionDisclosureScenario.ExactAlarm -> PermissionDisclosure(
            title = stringResource(R.string.exact_alarm_permission_title),
            message = stringResource(R.string.exact_alarm_permission_message),
            confirmLabel = stringResource(R.string.file_access_continue_general),
            dismissLabel = dismissLabel
        )
        PermissionDisclosureScenario.WebDavNetwork -> PermissionDisclosure(
            title = stringResource(R.string.webdav_network_title),
            message = stringResource(R.string.webdav_network_message),
            confirmLabel = stringResource(R.string.file_access_continue_general),
            dismissLabel = dismissLabel
        )
        PermissionDisclosureScenario.VoiceRecording -> PermissionDisclosure(
            title = stringResource(R.string.record_audio_permission_title),
            message = stringResource(R.string.record_audio_permission_message),
            confirmLabel = stringResource(R.string.record_audio_continue),
            dismissLabel = stringResource(R.string.record_audio_reject)
        )
    }
}
