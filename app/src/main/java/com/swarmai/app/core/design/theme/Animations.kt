package com.swarmai.app.core.design.theme

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

/** Đọc animator duration scale của hệ thống (tôn trọng "Remove animations"). */
@Composable
fun rememberSystemAnimatorScale(): Float {
    val context = LocalContext.current.applicationContext
    return remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f)
        }.getOrDefault(1f)
    }
}

/** Người dùng bật giảm chuyển động → các animation nên gần như tức thì. */
@Composable
fun rememberReduceMotion(): Boolean = rememberSystemAnimatorScale() == 0f