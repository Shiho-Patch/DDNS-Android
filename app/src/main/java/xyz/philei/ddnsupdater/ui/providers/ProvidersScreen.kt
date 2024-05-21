package xyz.philei.ddnsupdater.ui.providers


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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.data.model.ProviderSettings
import xyz.philei.ddnsupdater.data.repository.ProviderSettingsDao
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun ProvidersScreen(navController: NavController) {
    val providers by remember { mutableStateOf(ProviderSettingsDao().getProviders()) }
    
    DDNSUpdaterTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(15.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Providers Screen",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(vertical = 20.dp)
                )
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
                    }

                }

            }
        }
    }
}

@Composable
fun ProviderListItem(
    provider: ProviderSettings,
    onEditClick: () -> Unit
) {
    Row(modifier = Modifier
        .padding(8.dp)
        .fillMaxWidth()
        .border(
            border = BorderStroke(1.dp, Color.DarkGray),
            shape = RoundedCornerShape(20)
        ),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = provider.name,
            modifier = Modifier.padding(8.dp))

        Row(modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onEditClick) {
                Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit")
            }
        }
    }
}

/*
@Composable
fun ProviderEdit() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                viewState.loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                viewState.error != null -> {
                    Column(modifier = Modifier.align(Alignment.Center)) {
                        Text(
                            text = "Error occured: ${viewState.error}"
                        )

                        Button(
                            onClick = { overviewViewModel.back() }
                        )
                        {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                            Text(text = "Back")
                        }
                    }
                }

                else -> {

                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            "Dynamic DNS Updater",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(20.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.fillMaxSize().padding(15.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.Center
                    ) {

                        Spacer(modifier = Modifier.height(16.dp))


                        Box(modifier = Modifier
                            /* .border(
                            width = 1.dp, color = MaterialTheme.colorScheme.outline,
                            shape = RoundedCornerShape(4.dp)) */
                            .padding(8.dp)
                            .clickable { isExpanded = true }) {
                            Row {
                                Text(text = providerLabel)
                                Icon(
                                    Icons.Default.ArrowDropDown,
                                    contentDescription = "Arrow Down"
                                )
                            }
                            DropdownMenu(
                                expanded = isExpanded,
                                onDismissRequest = { isExpanded = false }) {

                                for (entry in providersMap.entries) {
                                    DropdownMenuItem(
                                        text = { Text(entry.value) },
                                        onClick = {
                                            isExpanded = false
                                            provider = entry.key
                                            providerLabel = entry.value
                                        })
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = host,
                            onValueChange = {
                                host = it
                            },
                            label = { Text("Host") })
                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = token,
                            onValueChange = {
                                token = it
                            },
                            label = { Text("Token") })
                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                overviewViewModel.updateIp(
                                    buildUrl(
                                        provider = provider,
                                        token = token,
                                        host = host
                                    )
                                )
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
} */