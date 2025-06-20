package xyz.philei.ddnsupdater.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.IpUpdateCapability
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.navigation.Screens

/**
 * HomeScreen is the screen that displays the list of configured hosts.
 * @param navController The navigation controller for the app.
 * @param mainViewModel The main view model for the app.
 */
@Composable
fun HomeScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
) {
    val viewState by mainViewModel.updateState

    val hostList =
        mainViewModel.getAllHosts
            .collectAsState(initial = listOf())

    Column(
        Modifier
            .padding(8.dp)
            .fillMaxSize()
    ) {
        var isLoading by remember { mutableStateOf(viewState[0]?.ip == null) }
        ElevatedCard(
            onClick = {
                mainViewModel.getCurrentDeviceIp()
            },
            modifier =
                Modifier
                    .padding(20.dp)
                    .fillMaxWidth()
        ) {
            LaunchedEffect(viewState[0]?.ip) {
                if (viewState[0]?.ip != null) {
                    isLoading = false
                } else {
                    // Periodically re-check if IP has been fetched
                    while (isLoading) {
                        mainViewModel.getCurrentDeviceIp()
                        delay(1000)
                        if (viewState[0]?.ip != null) {
                            isLoading = false
                        }
                    }
                }
            }

            if (isLoading) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column {
                    Row {
                        Text(
                            if (viewState[0]?.ip != null) {
                                stringResource(R.string.current_ip) + viewState[0]?.ip
                            } else {
                                stringResource(R.string.tap_to_get_current_ip)
                            },
                            modifier = Modifier.padding(top = 20.dp, start = 20.dp, end = 20.dp),
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    Row {
                        Text(
                            stringResource(R.string.current_ipv6) + viewState[0]?.ipv6,
                            modifier = Modifier.padding(bottom = 20.dp, start = 20.dp, end = 20.dp),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        LazyColumn(
            modifier =
                Modifier
                    .fillMaxSize()
        ) {
            items(hostList.value, key = { it.id }) { host ->
                HostListItem(
                    mainViewModel = mainViewModel,
                    host = host,
                    onUpdateClick = {
                        mainViewModel.updateIp(host = host)
                    },
                    onEditClick = {
                        val id = host.id
                        navController.navigate(Screens.UpdateHost.route + "/$id")
                    },
                    onDeleteClick = { mainViewModel.deleteHost(host) }
                )
            }
        }
    }
}

/**
 * ProviderListItem is a list item that displays a configured host.
 * @param mainViewModel The main view model for the app.
 * @param host The host to display.
 * @param onUpdateClick The callback to be invoked when the update button is clicked.
 * @param onEditClick The callback to be invoked when the edit button is clicked.
 * @param onDeleteClick The callback to be invoked when the delete button is clicked.
 */
@Composable
fun HostListItem(
    mainViewModel: MainViewModel,
    host: HostSettings,
    onUpdateClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val hostStatus by mainViewModel.getHostStatusById(host.id).collectAsState(initial = HostStatus(0))
    val viewState by mainViewModel.updateState
    var showDialog by remember { mutableStateOf(false) }

    mainViewModel.getCurrentIp(host = host)

    Card(
        modifier =
            Modifier
                .padding(8.dp)
                .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier =
                    Modifier
                        .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text =
                            Providers.valueOf(host.name).displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    AnimatedUpdateButton(
                        isUpdating = (viewState[host.id]?.loading == true),
                        onUpdateClick = {
                            onUpdateClick()
                        }
                    )
                    HostActions(
                        onEditClick = onEditClick,
                        onDeleteClick = onDeleteClick
                    )
                }

                Row(
                    modifier =
                        Modifier.padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.host_name),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = host.domain,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    modifier = Modifier.padding(start = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.status),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = parseResponse(hostStatus),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (hostStatus.lastResponse != null) {
                        IconButton(
                            onClick = { showDialog = true },
                            modifier =
                                Modifier
                                    .padding(start = 8.dp)
                                    .size(18.dp)
                        ) {
                            Icon(Icons.Filled.Info, contentDescription = stringResource(R.string.show_info))
                        }
                    }

                    if (showDialog) {
                        InfoDialog(
                            onDismiss = { showDialog = false },
                            hostStatus = hostStatus
                        )
                    }
                }

                if (host.useIpv4 && Providers.valueOf(host.name).capability != IpUpdateCapability.IPV6_ONLY) {
                    Row(modifier = Modifier.padding(start = 8.dp)) {
                        Text(
                            text = stringResource(R.string.current_ip),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = hostStatus.currentIP ?: stringResource(R.string.n_a),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (host.useIpv6 && Providers.valueOf(host.name).capability != IpUpdateCapability.IPV4_ONLY) {
                    Row(modifier = Modifier.padding(start = 8.dp)) {
                        Text(
                            text = stringResource(R.string.current_ipv6),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = hostStatus.currentIPv6 ?: stringResource(R.string.n_a),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier =
                        Modifier.padding(
                            start = 8.dp,
                            bottom = 8.dp
                        )
                ) {
                    Text(
                        text = stringResource(R.string.host_last_update),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = hostStatus.lastUpdate ?: "n/a",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Parses the last response of a host and returns a string indicating the status.
 * @param hostStatus The status of the host.
 * @return A string indicating the status.
 */
@Composable
private fun parseResponse(hostStatus: HostStatus): String {
    val response = hostStatus.lastResponse
    if (response.isNullOrBlank()) {
        return ""
    }

    // Split the combined response string into individual responses
    val individualResponses = response.lowercase().split("\n").filter { it.isNotBlank() }

    val errorKeywords =
        listOf(
            "error",
            "timeout",
            "refused",
            "deny",
            "unauthorized",
            "unable to resolve host",
            "badauth",
            "notfqdn",
            "nohost",
            "numhost",
            "abuse"
        )
    val okKeywords =
        listOf(
            "ok",
            "good",
            "success",
            "updated"
        )

    var hasError = false
    var hasOk = false
    var allNoChange = individualResponses.isNotEmpty() // Assume true until proven otherwise

    individualResponses.forEach { res ->
        if (errorKeywords.any { keyword -> res.contains(keyword) }) {
            hasError = true
            allNoChange = false
        } else if (okKeywords.any { keyword -> res.contains(keyword) }) {
            hasOk = true
            allNoChange = false
        }
    }

    return when {
        hasError -> stringResource(R.string.host_error)
        hasOk -> stringResource(R.string.host_ok)
        allNoChange -> stringResource(R.string.host_no_change)
        else -> ""
    }
}

/**
 * HostActions is a row of buttons that allows the user to edit and delete a host.
 * @param onEditClick The callback to be invoked when the edit button is clicked.
 * @param onDeleteClick The callback to be invoked when the delete button is clicked.
 */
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
                text = { Text(stringResource(R.string.edit)) },
                onClick = {
                    itemClicked = "Edit"
                }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.delete)) },
                onClick = {
                    itemClicked = "Delete"
                }
            )
        }
        // Handle item click with delay
        LaunchedEffect(itemClicked) {
            if (itemClicked != null) {
                delay(150)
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

/**
 * AnimatedUpdateButton is a button that updates the IP address of a host.
 * @param isUpdating State to control animation.
 * @param onUpdateClick The callback to be invoked when the update button is clicked.
 */
@Composable
fun AnimatedUpdateButton(
    isUpdating: Boolean, // State to control animation
    onUpdateClick: () -> Unit,
) {
    val infiniteTransition =
        rememberInfiniteTransition(
            label = "AnimatedUpdateButton"
        )
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec =
            infiniteRepeatable(
                animation = tween(1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
        label = "AnimatedUpdateButton"
    )

    IconButton(
        onClick = onUpdateClick
    ) {
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Update IP",
            modifier = Modifier.rotate(if (isUpdating) angle else 0f)
        )
    }
}

/**
 * InfoDialog is a dialog that displays the last response of a host.
 * @param hostStatus The status of the host.
 * @param onDismiss The callback to be invoked when the dialog is dismissed.
 */
@Composable
fun InfoDialog(
    hostStatus: HostStatus,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.host_last_response)) },
        text = { Text("${hostStatus.lastResponse}") },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.ok)) }
        }
    )
}

/**
 * MultiFab is a floating action button that allows the user to add a new host, or to update all hosts.
 * @param onUpdateAllHosts The callback to be invoked when the update all hosts button is clicked.
 * @param onAddNewHost The callback to be invoked when the add new host button is clicked.
 */
@Composable
fun MultiFab(
    onUpdateAllHosts: () -> Unit,
    onAddNewHost: () -> Unit,
) {
    var isFabExpanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    val viewConfiguration = LocalViewConfiguration.current
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(interactionSource) {
        var isLongClick = false
        var pressJob: Job? = null
        interactionSource.interactions.collectLatest { interaction ->
            when (interaction) {
                is PressInteraction.Press -> {
                    isLongClick = false
                    pressJob?.cancel()
                    pressJob =
                        launch {
                            delay(viewConfiguration.longPressTimeoutMillis)
                            isLongClick = true
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            // Simulate a Release after long press
                            isFabExpanded = !isFabExpanded
                        }
                }

                is PressInteraction.Release -> {
                    pressJob?.cancel()
                    pressJob = null
                    if (!isLongClick && !isFabExpanded) {
                        onAddNewHost()
                    } else if (!isLongClick) {
                        isFabExpanded = false
                    }
                    isLongClick = false
                }

                is PressInteraction.Cancel -> {
                    pressJob?.cancel()
                    pressJob = null
                    isLongClick = false
                }
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.End
    ) {
        // This spacer pushes the FAB to the bottom
        Spacer(modifier = Modifier.weight(1f))

        // AnimatedVisibility for the "Update all hosts" FAB
        AnimatedVisibility(visible = isFabExpanded) {
            Row(modifier = Modifier.padding(bottom = 8.dp, end = 4.dp)) {
                Card(
                    modifier =
                        Modifier
                            .padding(all = 8.dp)
                            .align(Alignment.CenterVertically),
                    shape = MaterialTheme.shapes.small,
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                ) {
                    Text(
                        text = stringResource(R.string.update_all_hosts),
                        modifier = Modifier.padding(start = 6.dp, end = 6.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                SmallFloatingActionButton(
                    onClick = {
                        onUpdateAllHosts()
                        isFabExpanded = false
                    },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Update all hosts")
                }
            }
        }

        // AnimatedVisibility for the "Add new host" FAB
        AnimatedVisibility(visible = isFabExpanded) {
            Row(modifier = Modifier.padding(bottom = 8.dp, end = 4.dp)) {
                Card(
                    modifier =
                        Modifier
                            .padding(all = 8.dp)
                            .align(Alignment.CenterVertically),
                    shape = MaterialTheme.shapes.small,
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer
                        )
                ) {
                    Text(
                        text = stringResource(R.string.add_new_host),
                        modifier = Modifier.padding(start = 6.dp, end = 6.dp),
                        color = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                }
                SmallFloatingActionButton(
                    onClick = {
                        onAddNewHost()
                        isFabExpanded = false
                    },
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add new host")
                }
            }
        }

        FloatingActionButton(
            onClick = {},
            interactionSource = interactionSource
        ) {
            Icon(
                imageVector = if (isFabExpanded) Icons.Default.Close else Icons.Default.Add,
                contentDescription = if (isFabExpanded) "Close" else "Add new host"
            )
        }
    }
}
