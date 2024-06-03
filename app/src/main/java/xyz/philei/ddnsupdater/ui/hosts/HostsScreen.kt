package xyz.philei.ddnsupdater.ui.hosts

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.navigation.Screens
import xyz.philei.ddnsupdater.providersMap
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun HostsScreen(
    navController: NavController,
    hostViewModel: HostViewModel = viewModel(),
) {
    DDNSUpdaterTheme {
        val context = LocalContext.current
        val hostList =
            hostViewModel.getAllHosts()
                .collectAsState(initial = listOf())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppBarView(
                    title = "Configure Hosts",
                    onBackNavClicked = { navController.popBackStack() }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    modifier = Modifier.padding(all = 20.dp),
                    contentColor = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        Toast.makeText(context, "FAButton Clicked", Toast.LENGTH_SHORT).show()
                        navController.navigate(Screens.AddHost.route + "/0L")
                    }
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = null)
                }
            }
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(it),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                ) {
                    items(hostList.value, key = { it.id }) { provider ->
                        HostListItem(
                            provider = provider,
                            onEditClick = {
                                // finding out which item we are editing and setting isEditing to true
                                // providers = providers.map { it.copy(isEditing = it.id == provider.id) }
                            },
                            onDeleteClick = {
                                hostViewModel.deleteHost(provider)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HostListItem(
    provider: HostSettings,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    OutlinedCard(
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
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text =
                        if (providersMap.contains(provider.name)) {
                            providersMap.getValue(provider.name)
                        } else {
                            provider.name
                        }
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit Icon",
                    Modifier
                        .clickable {
                            onEditClick()
                        }
                )
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete Icon",
                    Modifier
                        .clickable {
                            onDeleteClick()
                        }
                )
            }
        }
    }
}
