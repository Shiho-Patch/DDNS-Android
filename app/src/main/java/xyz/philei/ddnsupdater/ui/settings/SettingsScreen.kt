package xyz.philei.ddnsupdater.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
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
) {
    val theme by mainViewModel.theme.collectAsState()

    DDNSUpdaterTheme(darkTheme = darkTheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppBarView(
                    title = "Settings",
                    onBackNavClicked = { navController.popBackStack() }
                )
            }
        ) { innerPadding ->
            Row(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Under construction",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.headlineMedium
                    )
                    theme?.let {
                        ThemeRadioGroup(
                            selectedTheme = it,
                            onThemeChange = { newTheme ->
                                mainViewModel.changeTheme(newTheme)
                            }
                        )
                    }
                    Text(text = theme.toString(), modifier = Modifier.padding(16.dp))
                }
            }
        }
    }
}

@Composable
fun ThemeRadioGroup(
    selectedTheme: Theme,
    onThemeChange: (Theme) -> Unit,
) {
    Column {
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
