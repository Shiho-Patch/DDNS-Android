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
import androidx.compose.runtime.derivedStateOf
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
    val inputState = viewModel.inputState.collectAsState(initial = InputState(name = Providers.CUSTOM.name))
    val validationState = viewModel.validationState.collectAsState(initial = ValidationState())

    if (id != 0L) {
        val host =
            viewModel
                .getHostById(id)
                .collectAsState(
                    initial = HostSettings(0, Providers.CUSTOM.toString(), "", "", 0)
                ).value
        viewModel.onHostNameChanged(host.name)
        viewModel.onHostDomainChanged(host.domain)
        viewModel.onHostSecretChanged(host.secret)
        viewModel.onHostUsernameChanged(host.username ?: "")
        viewModel.onHostZoneIdChanged(host.zoneId ?: "")
        viewModel.onHostUsernameChanged(host.username ?: "")
        viewModel.onHostUrlChanged(host.url ?: "")
    } else {
        viewModel.onHostNameChanged(Providers.CUSTOM.toString())
        viewModel.onHostDomainChanged("")
        viewModel.onHostSecretChanged("")
        viewModel.onHostZoneIdChanged("")
        viewModel.onHostUsernameChanged("")
        viewModel.onHostUrlChanged("")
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
    ) { innerPadding ->
        val provider by remember {
            if (Providers.entries.find { it.name.lowercase() == inputState.value.name.lowercase() } != null) {
                derivedStateOf {
                    Providers.valueOf(inputState.value.name)
                }
            } else {
                derivedStateOf { Providers.CUSTOM }
            }
        }

        Column(
            modifier =
                Modifier
                    .padding(innerPadding)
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

            if (provider.domainRequired && provider.secretRequired) {
                StandardFields(viewModel = viewModel)
            } else if (provider.domainRequired) {
                HostTextField(
                    label = stringResource(R.string.domain),
                    value = inputState.value.domain,
                    onValueChanged = {
                        viewModel.onHostDomainChanged(it)
                        viewModel.validateInput()
                    },
                    isError = !validationState.value.domain
                )
                if (!validationState.value.domain) {
                    Text(
                        text = "Domain is required",
                        style = TextStyle(color = MaterialTheme.colorScheme.error)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (provider.usernameRequired) {
                UserNameField(
                    label = stringResource(R.string.username),
                    value = inputState.value.username,
                    onValueChanged = {
                        viewModel.onHostUsernameChanged(it)
                        viewModel.validateInput()
                    },
                    isError = !validationState.value.username
                )
                if (!validationState.value.username) {
                    Text(
                        text = "Username is required",
                        style = TextStyle(color = MaterialTheme.colorScheme.error)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            if (provider.urlRequired) {
                HostTextField(
                    label = stringResource(R.string.url),
                    value = inputState.value.url,
                    onValueChanged = {
                        viewModel.onHostUrlChanged(it)
                        viewModel.validateInput()
                    },
                    isError = !validationState.value.url
                )
                if (!validationState.value.url) {
                    Text(
                        text = "URL is required",
                        style = TextStyle(color = MaterialTheme.colorScheme.error)
                    )
                }
            }
            if (provider.zoneIdRequired) {
                HostTextField(
                    label = stringResource(R.string.zone_id),
                    value = inputState.value.zoneId ?: "",
                    onValueChanged = { viewModel.onHostZoneIdChanged(it) },
                    isError = !validationState.value.zoneId
                )
            }
            if (!validationState.value.zoneId) {
                Text(
                    text = "Zone ID is required",
                    style = TextStyle(color = MaterialTheme.colorScheme.error)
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
    LaunchedEffect(viewModel.inputState) {
        // Observe changes to hostNameState
        selectedProvider = Providers.entries.find {
            it.name.lowercase() ==
                viewModel.inputState.value.name
                    .lowercase()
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
    val inputState = viewModel.inputState.collectAsState(initial = InputState())
    val validationState = viewModel.validationState.collectAsState(initial = ValidationState())

    Spacer(modifier = Modifier.height(10.dp))
    HostTextField(
        label = stringResource(R.string.domain),
        value = inputState.value.domain,
        onValueChanged = {
            viewModel.onHostDomainChanged(it)
            viewModel.validateInput()
        },
        isError = !validationState.value.domain
    )

    if (!validationState.value.domain) {
        Text(
            text = "Domain is required",
            style = TextStyle(color = MaterialTheme.colorScheme.error)
        )
    }
    Spacer(modifier = Modifier.height(10.dp))
    HostTextField(
        label = stringResource(R.string.token),
        value = inputState.value.secret,
        onValueChanged = {
            viewModel.onHostSecretChanged(it)
            viewModel.validateInput()
        },
        isError = !validationState.value.secret
    )
    if (!validationState.value.secret) {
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
    val validationState = viewModel.validationState.collectAsState(initial = ValidationState())

    Button(onClick = {
        viewModel.validateInput()
        if (validationState.value.allRequired) {
            if (id != 0L) {
                viewModel.updateHost(
                    HostSettings(
                        id = id,
                        name =
                            viewModel.inputState.value.name
                                .trim(),
                        domain =
                            viewModel.inputState.value.domain
                                .trim(),
                        secret =
                            viewModel.inputState.value.secret
                                .trim(),
                        status = 0L,
                        username =
                            viewModel.inputState.value.username
                                .trim(),
                        url =
                            viewModel.inputState.value.url
                                .trim(),
                        zoneId =
                            viewModel.inputState.value.zoneId
                                .trim()
                    )
                )
            } else {
                viewModel.addHost(
                    HostSettings(
                        id = id,
                        name =
                            viewModel.inputState.value.name
                                .trim(),
                        domain =
                            viewModel.inputState.value.domain
                                .trim(),
                        secret =
                            viewModel.inputState.value.secret
                                .trim(),
                        status = 0L,
                        username =
                            viewModel.inputState.value.username
                                .trim(),
                        url =
                            viewModel.inputState.value.url
                                .trim()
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
