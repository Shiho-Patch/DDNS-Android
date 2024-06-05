package xyz.philei.ddnsupdater.ui.settings

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import xyz.philei.ddnsupdater.data.SettingStore

class SettingsViewModel(context: Context) : ViewModel() {
    var darkMode by mutableStateOf(true)
    val store = SettingStore(context)

    suspend fun setDarkMode(darkMode: Boolean) {
        store.setDarkMode(darkMode)
    }
}
