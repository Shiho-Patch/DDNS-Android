package xyz.philei.ddnsupdater.ui.home

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.ui.common.AppBarView

@Composable
fun AddEditHostScreen(
    id: Long,
    viewModel: MainViewModel,
    navController: NavController,
) {
    val focusManager = LocalFocusManager.current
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
        viewModel.hostUsernameState = host.username ?: ""
    } else {
        viewModel.hostNameState = "${Providers.CUSTOM}"
        viewModel.hostDomainState = ""
        viewModel.hostSecretState = ""
        viewModel.hostUsernameState = ""
    }

    Scaffold(
        topBar = {
            AppBarView(
                title =
                    if (id != 0L) {
                        stringResource(id = R.string.update_host)
                    } else {
                        stringResource(id = R.string.add_host)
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
                    .wrapContentSize()
                    .fillMaxHeight()
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = {
                                focusManager.clearFocus()
                                viewModel.validateInput()
                            }
                        )
                    },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            ProviderSelectionButton(viewModel = viewModel)
            Spacer(modifier = Modifier.height(10.dp))
            if (viewModel.hostNameState != Providers.CUSTOM.name) {
                StandardFields(viewModel = viewModel)
                Spacer(modifier = Modifier.height(10.dp))
                if (viewModel.hostNameState == Providers.NOIP.name) {
                    UserNameField(
                        label = stringResource(R.string.username),
                        value = viewModel.hostUsernameState,
                        onValueChanged = {
                            viewModel.onHostUsernameChanged(it)
                            viewModel.usernameValid = it.isNotEmpty()
                        },
                        isError = !viewModel.usernameValid
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(10.dp))
                HostTextField(
                    label = stringResource(R.string.domain),
                    value = viewModel.hostDomainState,
                    onValueChanged = {
                        viewModel.onHostDomainChanged(it)
                        viewModel.domainValid = it.isNotEmpty()
                    },
                    isError = !viewModel.domainValid
                )
                if (!viewModel.domainValid) {
                    Text(
                        text = "Domain is required",
                        style = TextStyle(color = MaterialTheme.colorScheme.error)
                    )
                }
                UserNameField(
                    label = stringResource(R.string.url),
                    value = viewModel.hostUsernameState,
                    onValueChanged = {
                        viewModel.onHostUsernameChanged(it)
                        viewModel.usernameValid = it.isNotEmpty()
                    },
                    isError = !viewModel.usernameValid
                )
            }
            AddHostButton(viewModel = viewModel, id = id, navController = navController, scope = scope)
        }
    }
}

/** Provider selection button */
@Composable
fun ProviderSelectionButton(viewModel: MainViewModel) {
    var selectedProvider by remember { mutableStateOf(Providers.CUSTOM) }
    var expanded by remember { mutableStateOf(false) }

    // this is needed to update the provider when the user changes it
    LaunchedEffect(viewModel.hostNameState) {
        // Observe changes to hostNameState
        selectedProvider = Providers.entries.find {
            it.name.lowercase() == viewModel.hostNameState.lowercase()
        } ?: Providers.CUSTOM
    }

    OutlinedButton(
        onClick = { expanded = true },
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
        shape = RoundedCornerShape(4.dp),
        border = BorderStroke(1.dp, Color.Gray)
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
}

/**
 * Standard fields that are common to all providers
 */
@Composable
fun StandardFields(viewModel: MainViewModel) {
    Spacer(modifier = Modifier.height(10.dp))
    HostTextField(
        label = stringResource(R.string.domain),
        value = viewModel.hostDomainState,
        onValueChanged = {
            viewModel.onHostDomainChanged(it)
            viewModel.domainValid = it.isNotEmpty()
        },
        isError = !viewModel.domainValid
    )
    if (!viewModel.domainValid) {
        Text(
            text = "Domain is required",
            style = TextStyle(color = MaterialTheme.colorScheme.error)
        )
    }
    Spacer(modifier = Modifier.height(10.dp))
    HostTextField(
        label = stringResource(R.string.token),
        value = viewModel.hostSecretState,
        onValueChanged = {
            viewModel.onHostSecretChanged(it)
            viewModel.secretValid = it.isNotEmpty()
        },
        isError = !viewModel.secretValid
    )
    if (!viewModel.secretValid) {
        Text(
            text = "Secret is required",
            style = TextStyle(color = MaterialTheme.colorScheme.error)
        )
    }
    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
fun AddHostButton(
    viewModel: MainViewModel,
    id: Long,
    navController: NavController,
    scope: CoroutineScope,
    context: Context = LocalContext.current,
) {
    Button(onClick = {
        viewModel.validateInput()
        if (viewModel.domainValid && viewModel.secretValid) {
            if (id != 0L) {
                viewModel.updateHost(
                    HostSettings(
                        id = id,
                        name = viewModel.hostNameState.trim(),
                        domain = viewModel.hostDomainState.trim(),
                        secret = viewModel.hostSecretState.trim(),
                        status = 0L,
                        username = viewModel.hostUsernameState.trim()
                    )
                )
            } else {
                viewModel.addHost(
                    HostSettings(
                        id = id,
                        name = viewModel.hostNameState.trim(),
                        domain = viewModel.hostDomainState.trim(),
                        secret = viewModel.hostSecretState.trim(),
                        status = 0L,
                        username = viewModel.hostUsernameState.trim()
                    )
                )
            }
            scope.launch {
                navController.navigateUp()
            }
        } else {
            Toast.makeText(context, "Please enter all necessary fields", Toast.LENGTH_SHORT).show()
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

@Composable
fun HostTextField(
    label: String,
    value: String,
    onValueChanged: (String) -> Unit,
    isError: Boolean,
) {
    val labelColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface

    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        label = { Text(text = label, color = labelColor) },
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(),
        isError = isError
    )
}

@Composable
fun UserNameField(
    label: String,
    value: String,
    onValueChanged: (String) -> Unit,
    isError: Boolean,
) {
    val labelColor = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface

    OutlinedTextField(
        value = value,
        onValueChange = onValueChanged,
        label = { Text(text = label, color = labelColor) },
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(all = 8.dp),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        colors = OutlinedTextFieldDefaults.colors(),
        isError = isError
    )
}
