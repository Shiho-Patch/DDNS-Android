package xyz.philei.ddnsupdater.ui.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun SettingsScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
    darkTheme: Boolean,
    appVersion: String,
    dynamicColor: Boolean?,
) {
    val theme by mainViewModel.theme.collectAsState()
    val useDynamicColors by mainViewModel.dynamicColor.collectAsState()

    DDNSUpdaterTheme(
        darkTheme = darkTheme,
        dynamicColor = dynamicColor ?: true
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppBarView(
                    title = "Settings",
                    onBackNavClicked = { navController.popBackStack() }
                )
            }
        ) { innerPadding ->
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                horizontalAlignment = Alignment.Start
            ) {
                // Theme settings
                SettingSubheader(text = "Theme")
                theme?.let {
                    ThemeSettingItem(
                        text = "Dark mode",
                        selectedTheme = it,
                        onThemeChange = { newTheme -> mainViewModel.changeTheme(newTheme) }
                    )
                }
                SettingItem(
                    text = "Use dynamic colors (Material You)",
                    isChecked = useDynamicColors ?: true,
                    onCheckedChange = { newValue -> mainViewModel.toggleDynamicColor(newValue) }
                )

                // Other settings
                SettingSubheader(text = "Other")
                SettingItem(text = "Notifications", isChecked = false, onCheckedChange = { /*TODO*/ })
                SettingItem(text = "Data usage", isChecked = false, onCheckedChange = { /*TODO*/ })
                SettingItem(text = "Advanced settings", isChecked = false, onCheckedChange = { /*TODO*/ })

                // Version information
                Spacer(modifier = Modifier.weight(1f)) // Push version info to bottom
                Text(
                    text = "Version $appVersion",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun SettingSubheader(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(16.dp),
        style = MaterialTheme.typography.titleLarge
    )
}

@Composable
fun SettingItem(
    text: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge
        )
        Switch(checked = isChecked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ThemeSettingItem(
    text: String,
    selectedTheme: Theme,
    onThemeChange: (Theme) -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
        ThemeRadioGroup(
            selectedTheme = selectedTheme,
            onThemeChange = onThemeChange
        )
    }
}

@Composable
fun ThemeRadioGroup(
    selectedTheme: Theme,
    onThemeChange: (Theme) -> Unit,
) {
    Row {
        ThemeRadioButton(
            text = "Light",
            theme = Theme.DARK_NO,
            selectedTheme = selectedTheme,
            onThemeChange = onThemeChange
        )
        ThemeRadioButton(
            text = "Dark",
            theme = Theme.DARK_YES,
            selectedTheme = selectedTheme,
            onThemeChange = onThemeChange
        )
        ThemeRadioButton(
            text = "Follow System",
            theme = Theme.FOLLOW_SYSTEM,
            selectedTheme = selectedTheme,
            onThemeChange = onThemeChange
        )
    }
}

@Composable
fun ThemeRadioButton(
    text: String,
    theme: Theme,
    selectedTheme: Theme,
    onThemeChange: (Theme) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(
            selected = theme == selectedTheme,
            onClick = { onThemeChange(theme) }
        )
        Text(text = text)
    }
}
