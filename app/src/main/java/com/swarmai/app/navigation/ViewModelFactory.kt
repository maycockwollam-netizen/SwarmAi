package com.swarmai.app.navigation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.CreationExtras
import com.swarmai.app.SwarmApplication
import com.swarmai.app.core.common.AppContainer

/**
 * Factory ViewModel dùng chung: truy xuất [AppContainer] qua Application
 * và nạp dependency cho từng ViewModel.
 */
fun <T : ViewModel> appViewModel(create: (AppContainer) -> T): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <VM : ViewModel> create(modelClass: Class<VM>, extras: CreationExtras): VM {
            val container = extras.appContainer()
            return create(container) as VM
        }
    }

/** Lấy AppContainer từ CreationExtras (Application đã đăng ký trong manifest). */
fun CreationExtras.appContainer(): AppContainer {
    val app = this[APPLICATION_KEY] as SwarmApplication
    return app.container
}