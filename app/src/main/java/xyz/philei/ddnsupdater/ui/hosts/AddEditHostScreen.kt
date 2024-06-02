package xyz.philei.ddnsupdater.ui.hosts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.rememberScaffoldState
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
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
import xyz.philei.ddnsupdater.ui.common.AppBarView

@Composable
fun AddEditHostScreen(
    id: Long,
    viewModel: HostViewModel = viewModel(),
    navController: NavController,
) {
    val scope = rememberCoroutineScope()
    val scaffoldState = rememberScaffoldState()

    if (id != 0L) {
        val host =
            viewModel.getHostById(id).collectAsState(
                initial = HostSettings(0, "", "", "", "", "")
            ).value
        viewModel.hostNameState = host.name
        viewModel.hostDomainState = host.domain
        viewModel.hostSecretState = host.secret
    } else {
        viewModel.hostNameState = ""
        viewModel.hostDomainState = ""
        viewModel.hostSecretState = ""
    }

    Scaffold(
        scaffoldState = scaffoldState,
        topBar = {
            AppBarView(
                title =
                    if (id != 0L) {
                        "Update Host"
                    } else {
                        "Add Host"
                    }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier =
                Modifier
                    .padding(it)
                    .wrapContentSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            HostTextField(
                label = "Provider",
                value = viewModel.hostNameState,
                onValueChanged = { viewModel.onHostNameChanged(it) }
            )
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
                                status = null,
                                currentIp = null
                            )
                        )
                    } else {
                        viewModel.addHost(
                            HostSettings(
                                id = id,
                                name = viewModel.hostNameState.trim(),
                                domain = viewModel.hostDomainState.trim(),
                                secret = viewModel.hostSecretState.trim(),
                                status = null,
                                currentIp = null
                            )
                        )
                    }
                } else {
                    // TODO error: enter fields for wish to be created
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
        label = { Text(text = label, color = Color.Black) },
        modifier = Modifier.fillMaxWidth().padding(all = 8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        colors =
            TextFieldDefaults.outlinedTextFieldColors(
                textColor = Color.Black,
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color.Black,
                cursorColor = Color.Black,
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color.Black
            )
    )
}
