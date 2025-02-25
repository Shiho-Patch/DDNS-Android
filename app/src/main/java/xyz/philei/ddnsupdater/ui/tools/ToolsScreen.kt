package xyz.philei.ddnsupdater.ui.tools

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatusLog
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.home.MainViewModel

@Composable
fun HostsScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            AppBarView(
                title = stringResource(R.string.tools),
                onBackNavClicked = { navController.popBackStack() }
            )
        }
    ) {
        val configuredHosts = mainViewModel.getAllHosts.collectAsState(initial = emptyList())
        var selectedHost by remember { mutableStateOf<HostSettings?>(null) }
        var selectedTool by remember { mutableStateOf(Tools.DNS_RECORDS) }

        // Handle empty state
        if (configuredHosts.value.isNotEmpty()) {
            selectedHost = selectedHost ?: configuredHosts.value.first() // Initialize if null

            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(it),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                HostSelectionButton(
                    viewModel = mainViewModel,
                    selectedHost = selectedHost,
                    onHostSelected = { host ->
                        selectedHost = host
                    }
                )
                ToolSelectionButton(
                    selectedTool = selectedTool,
                    onToolSelected = { tool ->
                        selectedTool = tool
                    }
                )

                if (selectedTool == Tools.DNS_RECORDS) {
                    RecordListItem(
                        mainViewModel = mainViewModel,
                        onEditClicked = { },
                        onDeleteClicked = { },
                        onUpdateClicked = {
                            mainViewModel.getDnsRecords(
                                selectedHost!!.domain,
                                selectedHost!!.id
                            )
                        },
                        provider = Providers.valueOf(selectedHost!!.name),
                        selectedHost = selectedHost
                    )
                } else if (selectedTool == Tools.LOG) {
                    LogView(
                        mainViewModel = mainViewModel,
                        selectedHost = selectedHost
                    )
                }
            }
        } else {
            // Display a message or provide a way to add new hosts
            Text("No hosts configured yet.")
        }
    }
}

@Composable
fun HostSelectionButton(
    viewModel: MainViewModel,
    selectedHost: HostSettings?,
    onHostSelected: (HostSettings) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val configuredHosts = viewModel.getAllHosts.collectAsState(initial = emptyList())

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
            text = selectedHost?.domain ?: "Select Host", // Display selected host or placeholder
            style = TextStyle(fontSize = 18.sp)
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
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
            style = TextStyle(fontSize = 18.sp)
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

@Composable
fun RecordListItem(
    provider: Providers,
    mainViewModel: MainViewModel,
    selectedHost: HostSettings?,
    onEditClicked: () -> Unit,
    onDeleteClicked: () -> Unit,
    onUpdateClicked: () -> Unit,
) {
    val dnsRecordState by mainViewModel.dnsRecordState.collectAsState() // Observe state changes
    val dnsRecord = dnsRecordState.hostDnsRecords[selectedHost!!.id] // Access records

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
                text =
                    "A Record: $aRecordState \n" +
                        "AAAA Record: $aaaaRecordState \n" +
                        "TXT Record: $txtRecordState",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun LogView(
    mainViewModel: MainViewModel,
    selectedHost: HostSettings?,
) {
    val logListState by mainViewModel.getHostStatusLogById(selectedHost!!.id).collectAsState(initial = emptyList())
    val loggingEnabledState by mainViewModel.loggingEnabled.collectAsState()

    Card(
        modifier =
            Modifier
                .padding(8.dp)
                .fillMaxSize()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            if (loggingEnabledState == false) {
                Text(
                    text = "Logging disabled",
                    style = MaterialTheme.typography.titleMedium
                )
            } else {
                LazyColumn {
                    items(logListState) { logEntry ->
                        LogEntryItem(logEntry = logEntry)
                    }
                }
            }
        }
    }
}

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
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Message: ${logEntry.log}",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
