package xyz.philei.ddnsupdater.ui.settings

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.util.scheduleIpUpdateWorker

@Composable
fun SettingsScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
) {
    val theme by mainViewModel.theme.collectAsState()
    val useDynamicColors by mainViewModel.dynamicColor.collectAsState()
    var showAboutDialog by remember { mutableStateOf(false) }
    val loggingEnabled by mainViewModel.loggingEnabled.collectAsState()
    val workerEnabled by mainViewModel.workerEnabled.collectAsState()
    val updateWorkerInterval by mainViewModel.workerInterval.collectAsState()
    val context = LocalContext.current

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppBarView(
                title = stringResource(R.string.settings),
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
            SettingSubheader(text = stringResource(R.string.theme))
            theme?.let {
                ThemeSettingItem(
                    text = stringResource(R.string.dark_mode),
                    selectedTheme = it,
                    onThemeChange = { newTheme -> mainViewModel.changeTheme(newTheme) }
                )
            }
            SettingItem(
                text = stringResource(R.string.use_dynamic_colors_material_you),
                isChecked = useDynamicColors ?: true,
                onCheckedChange = { newValue -> mainViewModel.toggleDynamicColor(newValue) }
            )

            // Other settings
            SettingSubheader(text = stringResource(R.string.other))
            SettingItem(
                text = stringResource(R.string.enable_logging),
                isChecked = loggingEnabled ?: false,
                onCheckedChange = { newValue -> mainViewModel.toggleLogging(newValue) }
            )
            SettingItem(
                text = stringResource(R.string.enable_worker),
                isChecked = workerEnabled ?: false,
                onCheckedChange = { newValue ->
                    mainViewModel.toggleWorker(newValue)
                    scheduleIpUpdateWorker(context = context)
                }
            )
            if (workerEnabled == true) {
                SettingIntervalInput(
                    onOptionSelected = { interval ->
                        mainViewModel.setUpdateWorkerInterval(interval.minutes)
                        scheduleIpUpdateWorker(context = context)
                    },
                    interval = updateWorkerInterval ?: 15
                )
            }

            // Version information
            Spacer(modifier = Modifier.weight(1f)) // Push version info to bottom
            AboutItem(
                text = stringResource(R.string.about_app),
                isChecked = false,
                onCheckedChange = { showAboutDialog = true }
            )
            if (showAboutDialog) {
                AboutScreen(onDismiss = { showAboutDialog = false })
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
fun SettingIntervalInput(
    onOptionSelected: (Intervals) -> Unit,
    interval: Long,
) {
    var expanded by remember { mutableStateOf(false) }
    val options = Intervals.entries.toTypedArray()
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.worker_interval),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge
        )
        OutlinedButton(
            onClick = { expanded = true },
            modifier =
                Modifier.padding(all = 8.dp),
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, Color.Gray)
        ) {
            Text(
                text = options.find { it.minutes == interval }?.displayName ?: "Please choose",
                style = MaterialTheme.typography.bodyLarge
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.displayName) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun AboutItem(
    text: String,
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val context: Context = LocalContext.current
    val packageInfo = context.packageManager.getPackageInfo(context.packageName, 0)
    val appVersion = packageInfo.versionName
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
        Text(
            text = "Version $appVersion",
            modifier = Modifier.padding(16.dp),
            style = MaterialTheme.typography.bodySmall
        )
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Info",
            modifier = Modifier.clickable { onCheckedChange(!isChecked) }
        )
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
