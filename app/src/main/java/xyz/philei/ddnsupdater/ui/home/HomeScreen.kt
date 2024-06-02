package xyz.philei.ddnsupdater.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.providersMap
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun HomeScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
) {
    // val mainViewModel: MainViewModel = viewModel()
    val viewState by mainViewModel.mainState

    DDNSUpdaterTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            val hostList =
                mainViewModel.getAllHosts
                    .collectAsState(initial = listOf())

            Column {
                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        "Dynamic DNS Updater",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(20.dp)
                    )
                }
                LazyColumn(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(16.dp)
                ) {
                    items(hostList.value, key = { it.id }) { provider ->
                        ProviderListItem(
                            mainViewModel = mainViewModel,
                            provider = provider,
                            onEditClick = {
                                // finding out which item we are editing and setting isEditing to true
                                // providers = providers.map { it.copy(isEditing = it.id == provider.id) }
                            }
                        )
                    }
                }
                Text("LAST REPSONSE: ${viewState.response}")
            }
        }
    }
}

@Composable
fun ProviderListItem(
    mainViewModel: MainViewModel,
    provider: HostSettings,
    onEditClick: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .padding(8.dp)
                .border(
                    border = BorderStroke(1.dp, Color.DarkGray),
                    shape = RoundedCornerShape(20).copy()
                )
                .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier =
                Modifier
                    .padding(8.dp)
        ) {
            Row(modifier = Modifier.padding(8.dp)) {
                Text(
                    text =
                        if (providersMap.contains(provider.name)) {
                            providersMap.getValue(provider.name)
                        } else {
                            provider.name
                        }
                )
            }
            Row(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = "Status: ${provider.status}"
                )
            }
            Row(modifier = Modifier.padding(8.dp)) {
                Text(
                    text = "Current IP: "
                )
            }
        }
        Column {
            Row(verticalAlignment = Alignment.Bottom) {
                IconButton(onClick = {
                    mainViewModel.updateIp(provider = provider)
                }) {
                    Icon(imageVector = Icons.Default.Refresh, contentDescription = "Update IP")
                }
            }
        }
    }
}
