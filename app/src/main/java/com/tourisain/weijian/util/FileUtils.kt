package com.tourisain.weijian.util

import java.util.Locale

fun formatFileSize(bytes: Long): String {
    val kb = 1024.0
    val mb = kb * 1024
    val gb = mb * 1024
    return when {
        bytes < 1024L -> "${bytes}B"
        bytes < mb -> String.format(Locale.US, "%.1fKB", bytes / kb)
        bytes < gb -> String.format(Locale.US, "%.1fMB", bytes / mb)
        else -> String.format(Locale.US, "%.1fGB", bytes / gb)
    }
}
