package xyz.philei.ddnsupdater.ui.home

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import xyz.philei.ddnsupdater.utils.buildUrl
import xyz.philei.ddnsupdater.providersMap
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun HomeScreen(navController: NavController) {
    val overviewViewModel: OverviewViewModel = viewModel()
    val viewState by overviewViewModel.mainState

    var provider by remember { mutableStateOf("") }
    var providerLabel by remember { mutableStateOf("Provider") }
    var host by remember { mutableStateOf("xyzphileiddnsupdater") }
    var token by remember { mutableStateOf("fa15bdfb-eaed-4faf-8971-47c264392868") }
    var isExpanded by remember { mutableStateOf(false) }

    DDNSUpdaterTheme {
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
    }
}
