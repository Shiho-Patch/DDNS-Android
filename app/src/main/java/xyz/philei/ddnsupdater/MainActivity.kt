package xyz.philei.ddnsupdater

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import dagger.hilt.android.AndroidEntryPoint
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.ui.common.BottomNavigationBar
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    private val mainViewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Get app version
        val packageInfo = packageManager.getPackageInfo(packageName, 0)
        val appVersion = packageInfo.versionName

        setContent {
            val theme by mainViewModel.theme.collectAsState()
            val dynamicColor by mainViewModel.dynamicColor.collectAsState()

            val darkTheme =
                when (theme) {
                    Theme.DARK_YES -> true
                    Theme.DARK_NO -> false
                    Theme.FOLLOW_SYSTEM -> isSystemInDarkTheme()
                    null -> return@setContent
                }

            DDNSUpdaterTheme(
                darkTheme = darkTheme,
                dynamicColor = dynamicColor ?: true
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BottomNavigationBar(mainViewModel, darkTheme, appVersion = appVersion, dynamicColor = dynamicColor)
                }
            }
        }
    }
}
