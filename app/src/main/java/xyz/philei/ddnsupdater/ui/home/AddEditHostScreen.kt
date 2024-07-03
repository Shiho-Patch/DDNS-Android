package xyz.philei.ddnsupdater.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.theme.provider

@Composable
fun AddEditHostScreen(
    id: Long,
    viewModel: MainViewModel,
    navController: NavController,
) {
    val scope = rememberCoroutineScope()

    if (id != 0L) {
        val host =
            viewModel
                .getHostById(id)
                .collectAsState(
                    initial = HostSettings(0, "", "", "", 0)
                ).value
        viewModel.hostNameState = host.name
        viewModel.hostDomainState = host.domain
        viewModel.hostSecretState = host.secret
    } else {
        viewModel.hostNameState = "${Providers.CUSTOM}"
        viewModel.hostDomainState = ""
        viewModel.hostSecretState = ""
    }

    Scaffold(
        topBar = {
            AppBarView(
                title =
                    if (id != 0L) {
                        "Update Host"
                    } else {
                        "Add Host"
                    },
                onBackNavClicked = { navController.popBackStack() }
            )
        },
        modifier = Modifier.fillMaxSize(),
        contentColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier =
                Modifier
                    .padding(it)
                    .wrapContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            var selectedProvider by remember { mutableStateOf(Providers.CUSTOM) }

            LaunchedEffect(viewModel.hostNameState) {
                // Observe changes to hostNameState
                selectedProvider = Providers.entries.find {
                    it.name.lowercase() == viewModel.hostNameState.lowercase()
                } ?: Providers.CUSTOM
            }

            var expanded by remember { mutableStateOf(false) }

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = { expanded = true },
                modifier = Modifier.fillMaxWidth().padding(all = 8.dp),
                shape = RoundedCornerShape(4.dp), // Adjust corner radius to match text fields
                border = BorderStroke(1.dp, Color.Gray) // Adjust border color and thickness
            ) {
                Text(
                    text = selectedProvider.displayName,
                    style = TextStyle(fontSize = 18.sp)
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    Providers.entries.forEach { provider ->
                        DropdownMenuItem(
                            text = { Text(provider.displayName) },
                            onClick = {
                                selectedProvider = provider
                                expanded = false
                                viewModel.onHostNameChanged(provider.name)
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            HostTextField(
                label = "Domain",
                value = viewModel.hostDomainState,
                onValueChanged = { viewModel.onHostDomainChanged(it) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            HostTextField(
                label = "Token",
                value = viewModel.hostSecretState,
                onValueChanged = { viewModel.onHostSecretChanged(it) }
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(onClick = {
                if (viewModel.hostNameState.isNotEmpty() &&
                    viewModel.hostSecretState.isNotEmpty() &&
                    viewModel.hostDomainState.isNotEmpty()
                ) {
                    if (id != 0L) {
                        viewModel.updateHost(
                            HostSettings(
                                id = id,
                                name = viewModel.hostNameState.trim(),
                                domain = viewModel.hostDomainState.trim(),
                                secret = viewModel.hostSecretState.trim(),
                                status = 0L
                            )
                        )
                    } else {
                        viewModel.addHost(
                            HostSettings(
                                id = id,
                                name = viewModel.hostNameState.trim(),
                                domain = viewModel.hostDomainState.trim(),
                                secret = viewModel.hostSecretState.trim(),
                                status = 0L
                            )
                        )
                    }
                } else {
                    // TODO error: enter fields
                }
                scope.launch {
                    navController.navigateUp()
                }
            }) {
                Text(
                    text =
                        if (id != 0L) {
                            stringResource(id = R.string.update_host)
                        } else {
                            stringResource(id = R.string.add_host)
                        },
                    style = TextStyle(fontSize = 18.sp)
                )
            }
        }
    }
}

@Composable
fun HostTextField(
    label: String,
    value: String,
    onValueChanged: (String) -> Unit,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        label = { Text(text = label, color = MaterialTheme.colorScheme.onSurface) },
        modifier = Modifier.fillMaxWidth().padding(all = 8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors()
    )
}
