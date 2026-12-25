package com.tourisain.weijian.presentation.notebook

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.text.format.DateFormat
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.tourisain.weijian.R
import com.tourisain.weijian.presentation.common.AppleAlertDialog
import com.tourisain.weijian.presentation.icons.Lucide
import com.tourisain.weijian.util.ReminderSchedule
import java.util.Calendar

/**
 * 设置提醒的预设选择。
 *
 * 常用档位（1 分钟后 / 1 小时后 / 今晚 20:00 / 明天 9:00）+ 自定义时间 + 清除。
 * 自定义时间直接借平台的日期 / 时间选择器 —— 不自己再造一套日历控件。
 */
@Composable
fun ReminderPickerSheet(
    /** 已设置的提醒时刻；null 表示没设 */
    currentReminderAt: Long?,
    onPick: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // 自定义时间：平台选择器只能从组合外弹出，用请求计数触发（0 = 没请求）
    var dateRequest by remember { mutableIntStateOf(0) }
    var timeRequest by remember { mutableIntStateOf(0) }
    // 日期选择器选中的那天（时间选择器接着用它）
    val picked = remember(currentReminderAt) {
        Calendar.getInstance().apply {
            if (currentReminderAt != null) timeInMillis = currentReminderAt
        }
    }

    LaunchedEffect(dateRequest) {
        if (dateRequest == 0) return@LaunchedEffect
        val cal = picked
        DatePickerDialog(
            context,
            { _, year, month, day ->
                cal.set(Calendar.YEAR, year)
                cal.set(Calendar.MONTH, month)
                cal.set(Calendar.DAY_OF_MONTH, day)
                timeRequest++
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    LaunchedEffect(timeRequest) {
        if (timeRequest == 0) return@LaunchedEffect
        val cal = picked
        TimePickerDialog(
            context,
            { _, hour, minute ->
                onPick(
                    ReminderSchedule.customTarget(
                        System.currentTimeMillis(),
                        cal.get(Calendar.YEAR),
                        cal.get(Calendar.MONTH),
                        cal.get(Calendar.DAY_OF_MONTH),
                        hour,
                        minute
                    )
                )
                onDismiss()
            },
            cal.get(Calendar.HOUR_OF_DAY),
            cal.get(Calendar.MINUTE),
            DateFormat.is24HourFormat(context)
        ).show()
    }

    AppleAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reminder_set)) },
        text = {
            Column {
                ReminderSchedule.Preset.entries.forEach { preset ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onPick(ReminderSchedule.presetTarget(System.currentTimeMillis(), preset))
                                onDismiss()
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Lucide.Bell,
                            contentDescription = null,
                            tint = WeijianTheme.SecondaryText,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(preset.labelRes()),
                            style = AppType.Body,
                            color = WeijianTheme.PrimaryText
                        )
                    }
                }
                HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { dateRequest++ }
                        .padding(vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Lucide.CalendarClock,
                        contentDescription = null,
                        tint = WeijianTheme.SecondaryText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = stringResource(R.string.reminder_custom_time),
                        style = AppType.Body,
                        color = WeijianTheme.PrimaryText
                    )
                }
                if (currentReminderAt != null) {
                    HorizontalDivider(color = WeijianTheme.Separator, thickness = 0.5.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onPick(null)
                                onDismiss()
                            }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Lucide.X,
                            contentDescription = null,
                            tint = WeijianTheme.Destructive,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = stringResource(R.string.reminder_clear),
                            style = AppType.Body,
                            color = WeijianTheme.Destructive
                        )
                    }
                }
            }
        },
        confirmButton = {
            IconButton(onClick = onDismiss) {
                Icon(
                    imageVector = Lucide.X,
                    contentDescription = stringResource(R.string.close),
                    tint = WeijianTheme.TertiaryText,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    )
}

/** 预设档位的显示文案（文案归界面层，util 层不碰资源） */
@Composable
private fun ReminderSchedule.Preset.labelRes(): Int = when (this) {
    ReminderSchedule.Preset.IN_1_MINUTE -> R.string.reminder_in_1_minute
    ReminderSchedule.Preset.IN_1_HOUR -> R.string.reminder_in_1_hour
    ReminderSchedule.Preset.TONIGHT -> R.string.reminder_tonight
    ReminderSchedule.Preset.TOMORROW_MORNING -> R.string.reminder_tomorrow_morning
}
