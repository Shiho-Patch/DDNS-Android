package xyz.philei.ddnsupdater.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.data.repository.ProviderSettingsDao
import xyz.philei.ddnsupdater.ui.providers.ProviderListItem
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme
import xyz.philei.ddnsupdater.utils.buildUrl

@Composable
fun HomeScreen(navController: NavController) {
    val overviewViewModel: OverviewViewModel = viewModel()
    val viewState by overviewViewModel.mainState

    val providers by remember { mutableStateOf(ProviderSettingsDao().getProviders()) }

    DDNSUpdaterTheme {


        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column {

                Row(verticalAlignment = Alignment.Top) {
                    Text(
                        "Dynamic DNS Updater",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(20.dp)
                    )
                }
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    items(providers) { provider ->

                        ProviderListItem(provider = provider,
                            onEditClick = {
                                // finding out which item we are editing and setting isEditing to true
                                // providers = providers.map { it.copy(isEditing = it.id == provider.id) }
                            }
                        )
                        Button(
                            onClick = {
                               overviewViewModel.updateIp(buildUrl(provider = provider))
                            }
                        )
                        {
                            Text(
                                text = "Update IP"
                            )
                        }
                        Text(
                            text = "${viewState.response}"
                        )
                    }

                }
            }

        }
    }
}
