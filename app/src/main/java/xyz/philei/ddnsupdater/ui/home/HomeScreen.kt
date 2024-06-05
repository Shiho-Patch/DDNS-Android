package xyz.philei.ddnsupdater.ui.home

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.providersMap
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun HomeScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
) {
    // val mainViewModel: MainViewModel = viewModel()
    val viewState by mainViewModel.mainState

    DDNSUpdaterTheme {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppBarView(
                    title = "Dynamic DNS Updater",
                    onBackNavClicked = { navController.popBackStack() }
                )
            }
        ) {
            val hostList =
                mainViewModel.getAllHosts
                    .collectAsState(initial = listOf())

            Column(Modifier.padding(it)) {
                ElevatedCard(
                    onClick = { mainViewModel.getCurrentDeviceIp() },
                    modifier =
                        Modifier
                            .padding(20.dp)
                            .fillMaxWidth()
                ) {
                    Row {
                        Text(
                            if (viewState.ip != null) {
                                "Current IP: ${viewState.ip}"
                            } else {
                                "Tap to get current IP"
                            },
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Spacer(modifier = Modifier.weight(1f))
                        Button(
                            onClick = {
                                mainViewModel.getCurrentDeviceIp()
                                Log.d("IP", "Calling getCurrentDeviceIp")
                            },
                            modifier = Modifier.padding(8.dp),
                            shape = MaterialTheme.shapes.extraSmall
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Update IP"
                            )
                        }
                    }
                }
                // Text("LAST REPSONSE: ${viewState.response}")
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                ) {
                    items(hostList.value, key = { it.id }) { provider ->
                        ProviderListItem(
                            mainViewModel = mainViewModel,
                            host = provider,
                            onUpdateClick = {
                                mainViewModel.updateIp(host = provider)
                            },
                            onEditClick = { /* TODO */ },
                            onDeleteClick = { /* TODO */ }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProviderListItem(
    mainViewModel: MainViewModel,
    host: HostSettings,
    onUpdateClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val status by mainViewModel.hostStatusById.collectAsState(initial = emptyMap())
    val hostStatus = status[host.id] ?: HostStatus(0, 0)

    Card(
        modifier =
            Modifier
                .padding(8.dp)
                .fillMaxWidth()
    ) {
        Column(
            modifier =
                Modifier
                    .padding(8.dp)
        ) {
            Row(modifier = Modifier.padding(8.dp)) {
                Text(
                    text =
                        if (providersMap.contains(host.name)) {
                            providersMap.getValue(host.name)
                        } else {
                            host.name
                        },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Row(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = "Status: ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text =
                        if (hostStatus.lastResponse == null) {
                            ""
                        } else if (hostStatus.lastResponse!!.lowercase().contains("ok") ||
                            hostStatus.lastResponse!!.lowercase().contains("nochg")
                        ) {
                            "OK: ${hostStatus.lastResponse}"
                        } else {
                            "ERROR: ${hostStatus.lastResponse}"
                        },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = "Current IP: ",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                IconButton(onClick = {
                    onUpdateClick()
                }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Update IP")
                }
            }
        }
    }
}
