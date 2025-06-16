package xyz.philei.ddnsupdater.ui.settings

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.util.scheduleIpUpdateWorker

interface DropdownOption {
    val displayName: String
    val value: Any
}

data class IntervalOption(
    override val displayName: String,
    override val value: Long,
) : DropdownOption

/**
 * Composable for the settings screen.
 * @param mainViewModel The main view model.
 */
@SuppressLint("BatteryLife")
@Composable
fun SettingsScreen(mainViewModel: MainViewModel) {
    val theme by mainViewModel.theme.collectAsState()
    val useDynamicColors by mainViewModel.dynamicColor.collectAsState()
    var showAboutDialog by remember { mutableStateOf(false) }
    val loggingEnabled by mainViewModel.loggingEnabled.collectAsState()
    val workerEnabled by mainViewModel.workerEnabled.collectAsState()
    val updateWorkerInterval by mainViewModel.workerInterval.collectAsState()
    val context = LocalContext.current
    var showBatteryOptimizationDialog by remember { mutableStateOf(false) }
    val ignoreBatteryOptimizationDialog by mainViewModel.ignoreBatteryOptimizationDialog.collectAsState()
    val ipv4Api by mainViewModel.ipv4Api.collectAsState()
    val ipv6Api by mainViewModel.ipv6Api.collectAsState()
    val dnsApi by mainViewModel.dnsApi.collectAsState()

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(8.dp),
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
        ToggleItem(
            text = stringResource(R.string.use_dynamic_colors_material_you),
            isChecked = useDynamicColors ?: true,
            onCheckedChange = { newValue -> mainViewModel.toggleDynamicColor(newValue) }
        )

        Spacer(modifier = Modifier.padding(8.dp))
        // IP and DNS lookup settings
        SettingSubheader(text = stringResource(R.string.ip_and_dns))
        val ipv4LookupOptions = IpLookup.entries.map { IntervalOption(it.displayName, it.id) }
        SettingSelectionInput(
            onOptionSelected = { interval ->
                mainViewModel.setIpV4Api(interval.value)
            },
            currentValue = ipv4Api ?: 1,
            label = R.string.ipv4_api,
            options = ipv4LookupOptions,
            valueSelector = { it.value }
        )
        val ipv6LookupOptions = Ipv6Lookup.entries.map { IntervalOption(it.displayName, it.id) }
        SettingSelectionInput(
            onOptionSelected = { interval ->
                mainViewModel.setIpV6Api(interval.value)
            },
            currentValue = ipv6Api ?: 1,
            label = R.string.ipv6_api,
            options = ipv6LookupOptions,
            valueSelector = { it.value }
        )

        val dnsLookupOptions = DnsLookup.entries.map { IntervalOption(it.displayName, it.id) }
        SettingSelectionInput(
            onOptionSelected = { interval ->
                mainViewModel.setDnsApi(interval.value)
            },
            currentValue = dnsApi ?: 1,
            label = R.string.dns_api,
            options = dnsLookupOptions,
            valueSelector = { it.value }
        )

        Spacer(modifier = Modifier.padding(8.dp))
        // Other settings
        SettingSubheader(text = stringResource(R.string.other))
        ToggleItem(
            text = stringResource(R.string.enable_logging),
            isChecked = loggingEnabled ?: false,
            onCheckedChange = { newValue -> mainViewModel.toggleLogging(newValue) }
        )
        ToggleItem(
            text = stringResource(R.string.enable_worker),
            isChecked = workerEnabled ?: false,
            onCheckedChange = { newValue ->
                if (newValue && !isIgnoringBatteryOptimizations(context) && ignoreBatteryOptimizationDialog != true) {
                    showBatteryOptimizationDialog = true
                }
                mainViewModel.toggleWorker(newValue)
                scheduleIpUpdateWorker(context = context)
            }
        )
        if (workerEnabled == true) {
            val intervalOptions = Intervals.entries.map { IntervalOption(it.displayName, it.minutes) }
            SettingSelectionInput(
                onOptionSelected = { interval ->
                    mainViewModel.setUpdateWorkerInterval(interval.value)
                    scheduleIpUpdateWorker(context = context)
                },
                currentValue = updateWorkerInterval ?: 15,
                label = R.string.worker_interval,
                options = intervalOptions,
                valueSelector = { it.value }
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

        if (showBatteryOptimizationDialog) {
            BatteryOptimizationDialog(
                onDismiss = { showBatteryOptimizationDialog = false },
                onGoToSettings = {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
                    intent.data = "package:${context.packageName}".toUri()
                    context.startActivity(intent)
                    showBatteryOptimizationDialog = false
                },
                onDoNotShowAgain = {
                    mainViewModel.toggleIgnoreBatteryOptimizationDialog(it)
                }
            )
        }
    }
}

/**
 * Composable for the about screen.
 * @param text Sub-heading text.
 */
@Composable
fun SettingSubheader(text: String) {
    Text(
        text = text,
        modifier = Modifier.padding(16.dp),
        style = MaterialTheme.typography.titleLarge
    )
}

/**
 * Composable for a setting item.
 * @param text Setting text.
 * @param isChecked Whether the setting is checked.
 * @param onCheckedChange Callback for when the setting is checked/unchecked.
 */
@Composable
fun ToggleItem(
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

/**
 * Composable for a generic setting item with a dropdown selection.
 * @param onOptionSelected Callback when an option is selected.
 * @param currentValue The currently selected value.
 * @param label The resource ID for the label of the setting.
 * @param options A list of options to display in the dropdown.
 * @param valueSelector A function to extract the value to compare against `currentValue`.
 */
@Composable
fun <T : DropdownOption> SettingSelectionInput(
    onOptionSelected: (T) -> Unit,
    currentValue: Any,
    label: Int,
    options: List<T>,
    valueSelector: (T) -> Any,
) {
    var expanded by remember { mutableStateOf(false) }
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 2.dp)
                .height(36.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(label),
            modifier =
                Modifier
                    .weight(1f),
            // Temporary border for Text,
            style = MaterialTheme.typography.bodyLarge
        )
        OutlinedButton(
            onClick = { expanded = true },
            shape = RoundedCornerShape(4.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surface)
        ) {
            Text(
                text =
                    options.find { valueSelector(it) == currentValue }?.displayName
                        ?: stringResource(R.string.please_choose),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                Icons.Filled.ArrowDropDown,
                "Select"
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

/**
 * Composable for about screen items.
 * @param text About text.
 * @param isChecked Whether the item is checked.
 * @param onCheckedChange Callback for when the item is checked/unchecked.
 */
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

/**
 * Composable for theme setting items.
 * @param text Text to display.
 * @param selectedTheme Selected theme.
 * @param onThemeChange Callback for when the theme is changed.
 */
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

/**
 * Composable for theme radio buttons.
 * @param selectedTheme Selected theme.
 * @param onThemeChange Callback for when the theme is changed.
 */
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

/**
 * Composable for a theme radio button.
 * @param text Text to display.
 * @param theme Theme to display.
 * @param selectedTheme Selected theme.
 */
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

@Composable
fun BatteryOptimizationDialog(
    onDismiss: () -> Unit,
    onGoToSettings: () -> Unit,
    onDoNotShowAgain: (Boolean) -> Unit,
) {
    var doNotShowAgainChecked by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(text = "Battery Optimization")
        },
        text = {
            Column {
                Text(text = stringResource(R.string.battery_optimization_prompt))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = doNotShowAgainChecked,
                        onCheckedChange = { doNotShowAgainChecked = it }
                    )
                    Text(text = "Do not show again")
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onGoToSettings()
                onDoNotShowAgain(doNotShowAgainChecked)
            }) {
                Text("Go to Settings")
            }
        },
        dismissButton = {
            TextButton(onClick = {
                onDismiss()
                onDoNotShowAgain(doNotShowAgainChecked) // Pass checkbox state on Cancel
            }) {
                Text("Cancel")
            }
        }
    )
}

fun isIgnoringBatteryOptimizations(context: Context): Boolean {
    val powerManager = context.getSystemService(Context.POWER_SERVICE) as PowerManager
    return powerManager.isIgnoringBatteryOptimizations(context.packageName)
}
