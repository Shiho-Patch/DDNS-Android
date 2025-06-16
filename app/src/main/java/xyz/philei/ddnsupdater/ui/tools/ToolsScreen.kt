package xyz.philei.ddnsupdater.ui.tools

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatusLog
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.ui.common.ScrollBar
import xyz.philei.ddnsupdater.ui.home.MainViewModel

/**
 * ToolsScreen is the screen that displays various DNS tools.
 * @param mainViewModel The main view model for the app.
 */
@Composable
fun ToolsScreen(mainViewModel: MainViewModel) {
    val configuredHosts = mainViewModel.getAllHosts.collectAsState(initial = emptyList())
    var selectedHostState by remember { mutableStateOf<HostSettings?>(null) }
    var selectedToolState by remember { mutableStateOf(Tools.LOG) }
    val context = LocalContext.current

    // Effect to initialize selectedHostState when configuredHosts load
    LaunchedEffect(configuredHosts.value) {
        if (configuredHosts.value.isNotEmpty() && selectedHostState == null) {
            selectedHostState = configuredHosts.value.first()
        }
    }
    val currentSelectedHost = selectedHostState

    if (configuredHosts.value.isEmpty()) {
        Text("No hosts configured yet.")
        return
    }

    // Trigger DNS record fetch when selectedHostState changes or selectedTool changes to DNS_RECORDS
    LaunchedEffect(currentSelectedHost, selectedToolState) {
        // check network state before attempting
        if (!mainViewModel.isNetworkAvailable(context)) {
            Log.e("ToolsScreen", "Network is not available")
            return@LaunchedEffect
        }
        if (currentSelectedHost != null && selectedToolState == Tools.DNS_RECORDS) {
            mainViewModel.getDnsRecords(currentSelectedHost.domain, currentSelectedHost.id)
        }
    }

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HostSelectionButton(
            viewModel = mainViewModel,
            selectedHost = currentSelectedHost,
            onHostSelected = { host ->
                selectedHostState = host
            }
        )
        ToolSelectionButton(
            selectedTool = selectedToolState,
            onToolSelected = { tool ->
                selectedToolState = tool
            }
        )

        // Ensure selectedHost is not null before rendering content that depends on it
        currentSelectedHost?.let { host ->
            if (selectedToolState == Tools.DNS_RECORDS) {
                if (mainViewModel.dnsUpdateState.value) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    RecordListItem(
                        mainViewModel = mainViewModel,
                        onEditClicked = { },
                        onDeleteClicked = { },
                        onUpdateClicked = {
                            mainViewModel.getDnsRecords(
                                host.domain,
                                host.id
                            )
                        },
                        provider = Providers.valueOf(currentSelectedHost.name),
                        selectedHost = currentSelectedHost
                    )
                }
            } else if (selectedToolState == Tools.LOG) {
                LogView(
                    mainViewModel = mainViewModel,
                    selectedHost = host
                )
                DisposableEffect(Unit) {
                    onDispose {
                        mainViewModel.resetLogPageSize()
                    }
                }
            }
        }
    }
}

/**
 * HostSelectionButton is a button that allows the user to select a host.
 * @param viewModel The main view model for the app.
 * @param selectedHost The currently selected host.
 * @param onHostSelected The callback to be invoked when a host is selected.
 */
@Composable
fun HostSelectionButton(
    viewModel: MainViewModel,
    selectedHost: HostSettings?,
    onHostSelected: (HostSettings) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val configuredHosts = viewModel.getAllHosts.collectAsState(initial = emptyList())

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(8.dp)
    ) {
        OutlinedTextField(
            value = selectedHost?.domain ?: "Please select",
            onValueChange = { },
            readOnly = true,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(0.dp)
                    .clickable { expanded = !expanded },
            label = { Text(text = "Host") },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    "Select Host"
                )
            },
            enabled = false,
            colors =
                OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier =
                Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .align(Alignment.TopEnd)
        ) {
            configuredHosts.value.forEach { host ->
                DropdownMenuItem(
                    text = { Text(host.domain) },
                    onClick = {
                        onHostSelected(host)
                        expanded = false
                    }
                )
            }
        }
    }
}

/**
 * ToolSelectionButton is a button that allows the user to select a DNS tool.
 * @param selectedTool The currently selected DNS tool.
 * @param onToolSelected The callback to be invoked when a DNS tool is selected.
 */
@Composable
fun ToolSelectionButton(
    selectedTool: Tools,
    onToolSelected: (Tools) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = { expanded = true },
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, Color.Gray)
    ) {
        Text(
            text = selectedTool.displayName,
            style = TextStyle(fontSize = 18.sp, color = MaterialTheme.colorScheme.onSurface)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            Tools.entries.forEach { tool ->
                DropdownMenuItem(
                    text = { Text(tool.toString()) },
                    onClick = {
                        onToolSelected(tool)
                    }
                )
            }
        }
    }
}

/**
 * RecordListItem is a composable that displays a DNS record.
 * @param provider The provider of the DNS record.
 * @param mainViewModel The main view model for the app.
 * @param selectedHost The currently selected host.
 * @param onEditClicked The callback to be invoked when the edit button is clicked.
 * @param onDeleteClicked The callback to be invoked when the delete button is clicked.
 */
@Composable
fun RecordListItem(
    provider: Providers,
    mainViewModel: MainViewModel,
    selectedHost: HostSettings,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    onUpdateClicked: () -> Unit,
) {
    val dnsRecordState by mainViewModel.dnsRecordState.collectAsState() // Observe state changes
    val dnsRecord = dnsRecordState.hostDnsRecords[selectedHost.id] // Access records

    val aRecordState = dnsRecord?.aRecords?.firstOrNull()?.record ?: "No A Record"
    val aaaaRecordState = dnsRecord?.aaaaRecords?.firstOrNull()?.record ?: "No AAAA Record"
    val txtRecordState = dnsRecord?.txtRecords?.firstOrNull()?.record ?: "No TXT Record"

    Card(
        modifier =
            Modifier
                .padding(8.dp)
                .fillMaxSize(),
        onClick = onUpdateClicked
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = provider.displayName,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = selectedHost.domain,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text =
                    "A Record: $aRecordState \n" +
                        "AAAA Record: $aaaaRecordState \n" +
                        "TXT Record: $txtRecordState",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

/**
 * Displays the logs for a selected host.
 *
 * @param mainViewModel The application's main view model.
 * @param selectedHost The currently selected host, or null if no host is selected.
 */
@Composable
fun LogView(
    mainViewModel: MainViewModel,
    selectedHost: HostSettings?,
) {
    val logListFlow: Flow<List<HostStatusLog>> =
        remember(selectedHost) {
            selectedHost?.let { mainViewModel.getHostStatusLogById(it.id) } ?: flowOf(emptyList())
        }
    val logListState by logListFlow.collectAsState(initial = emptyList())
    val loggingEnabledState by mainViewModel.loggingEnabled.collectAsState()
    val lazyListState = rememberLazyListState()
    var showClearLogsDialog by remember { mutableStateOf(false) }
    var lazyColumnSize by remember { mutableStateOf(IntSize.Zero) }

    Card(
        modifier =
            Modifier
                .padding(8.dp)
                .fillMaxSize()
    ) {
        loggingEnabledState?.let {
            if (!it) {
                DisplayLoggingDisabledMessage()
            } else {
                val pageSize by mainViewModel.logPageSize.collectAsState()
                Box(
                    modifier = Modifier.fillMaxSize()
                ) {
                    LogContent(
                        logListState = logListState,
                        lazyListState = lazyListState,
                        onSizeChanged = { size -> lazyColumnSize = size },
                        modifier = Modifier.matchParentSize(),
                        onLoadMore = { mainViewModel.loadMoreLogs() },
                        pageSize = pageSize
                    )
                    ScrollBar(
                        lazyListState = lazyListState,
                        modifier = Modifier.align(Alignment.CenterEnd),
                        columnSize = lazyColumnSize
                    )
                    IconButton(
                        onClick = { showClearLogsDialog = true },
                        modifier =
                            Modifier
                                .align(Alignment.TopEnd)
                                .padding(16.dp)
                    ) {
                        Icon(
                            Icons.Filled.Delete,
                            contentDescription = stringResource(R.string.clear_logs)
                        )
                    }
                }
            }
        }
    }

    if (showClearLogsDialog) {
        ClearLogsConfirmationDialog(
            onConfirm = {
                selectedHost?.let { mainViewModel.clearLogsForHost(it.id) }
                showClearLogsDialog = false
            },
            onDismiss = { showClearLogsDialog = false }
        )
    }
}

@Composable
fun DisplayLoggingDisabledMessage() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.logging_disabled_message),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@Composable
fun LogContent(
    logListState: List<HostStatusLog>,
    lazyListState: LazyListState,
    modifier: Modifier = Modifier,
    onSizeChanged: (IntSize) -> Unit,
    onLoadMore: () -> Unit,
    pageSize: Int,
) {
    Layout(
        content = {
            LazyColumn(
                state = lazyListState,
                modifier = Modifier.padding(16.dp)
            ) {
                items(logListState.reversed().take(pageSize)) { logEntry ->
                    LogEntryItem(logEntry = logEntry)
                }
                if (logListState.size > pageSize) {
                    item {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outline,
                            modifier = Modifier.padding(top = 16.dp, bottom = 16.dp)
                        )
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Showing $pageSize of ${logListState.size} log entries.",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            TextButton(onClick = onLoadMore) {
                                Text(stringResource(R.string.load_more))
                            }
                        }
                    }
                }
            }
//            InfiniteListHandler(listState = lazyListState) {
//                onLoadMore()
//            }
        },
        modifier = modifier
    ) { measurables, constraints ->
        val placeable = measurables.first().measure(constraints)
        onSizeChanged(IntSize(placeable.width, placeable.height)) // Report size
        layout(placeable.width, placeable.height) {
            placeable.place(0, 0)
        }
    }
}

@Composable
fun ClearLogsConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.confirm_clear_logs_title)) },
        text = { Text(stringResource(R.string.confirm_clear_logs_message)) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(
                    stringResource(R.string.clear),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    stringResource(R.string.cancel),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    )
}

/**
 * Displays a single log entry.
 *
 * @param logEntry The log entry to display.
 */
@Composable
fun LogEntryItem(logEntry: HostStatusLog) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
    ) {
        Text(
            text = "[${logEntry.date}]",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant // Use theme colors
        )
        Text(
            text = "Message: ${logEntry.log}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface // Use theme colors
        )
    }
}
