package xyz.philei.ddnsupdater.ui.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

class SettingsViewModel : ViewModel() {
    // ...

    var darkMode by mutableStateOf(DarkMode.SYSTEM)
        private set
    fun updateDarkMode(darkMode: DarkMode) {
            this.darkMode = darkMode
            // Save the dark mode setting to persistent storage or a data store
    }

}