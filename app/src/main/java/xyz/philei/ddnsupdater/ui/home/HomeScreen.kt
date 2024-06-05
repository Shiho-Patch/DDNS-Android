package xyz.philei.ddnsupdater.ui.home

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.navigation.Screens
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
            },
            floatingActionButton = {
                FloatingActionButton(
                    modifier = Modifier.padding(all = 20.dp),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        navController.navigate(Screens.AddHost.route + "/0L")
                    }
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                }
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
                            onEditClick = {
                                val id = provider.id
                                navController.navigate(Screens.AddHost.route + "/$id")
                            },
                            onDeleteClick = { mainViewModel.deleteHost(provider) }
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
    val viewState by mainViewModel.mainState

    Card(
        modifier =
            Modifier
                .padding(8.dp)
                .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(8.dp)
                        .weight(1f)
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

            Spacer(modifier = Modifier.weight(1f))

            Column(
                modifier =
                    Modifier.padding(8.dp),
                horizontalAlignment = Alignment.End
            ) {
                /* IconButton(
                    onClick = { onEditClick() }
                ) {
                    Icon(imageVector = Icons.Rounded.Edit, contentDescription = "Edit Host")
                }
                 */
                HostActions(
                    onEditClick = onEditClick,
                    onDeleteClick = onDeleteClick
                )

                Spacer(modifier = Modifier.weight(1f))

                // TODO: align button properly
                AnimatedUpdateButton(
                    isUpdating = viewState.loading,
                    onUpdateClick = {
                        onUpdateClick()
                    }
                )
            }
        }
    }
}

@Composable
fun HostActions(
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    var itemClicked by remember { mutableStateOf<String?>(null) }

    Column {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Filled.MoreVert, contentDescription = "More Options")
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            DropdownMenuItem(
                text = { Text("Edit") },
                onClick = {
                    itemClicked = "Edit"
                }
            )
            DropdownMenuItem(
                text = { Text("Delete") },
                onClick = {
                    itemClicked = "Delete"
                }
            )
        }
        // Handle item click with delay
        LaunchedEffect(itemClicked) {
            if (itemClicked != null) {
                delay(150) // Adjust delay as needed
                when (itemClicked) {
                    "Edit" -> onEditClick()
                    "Delete" -> onDeleteClick()
                }
                itemClicked = null // Reset clicked item
                expanded = false // Close menu
            }
        }
    }
}

@Composable
fun AnimatedUpdateButton(
    isUpdating: Boolean, // State to control animation
    onUpdateClick: () -> Unit,
) {
    val infiniteTransition = rememberInfiniteTransition()
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
    )

    IconButton(
        onClick = onUpdateClick,
        modifier = Modifier.padding(8.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Update IP",
            modifier = Modifier.rotate(if (isUpdating) angle else 0f)
        )
    }
}
