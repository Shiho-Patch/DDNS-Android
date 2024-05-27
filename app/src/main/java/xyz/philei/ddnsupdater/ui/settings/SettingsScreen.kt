package xyz.philei.ddnsupdater.ui.providers

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.ui.settings.DarkMode
import xyz.philei.ddnsupdater.ui.settings.SettingsViewModel
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun SettingsScreen(navController: NavController) {
    val viewModel: SettingsViewModel = viewModel()

    DDNSUpdaterTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(15.dp)
            ) {

                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        "Settings",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(20.dp)
                    )
                }
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Dark Mode",
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = viewModel.darkMode == DarkMode.DARK,
                        onCheckedChange = { isChecked ->
                            viewModel.updateDarkMode(if (isChecked) DarkMode.DARK else DarkMode.LIGHT)
                        }
                    )
                }


            }
        }
    }
}