package xyz.philei.ddnsupdater.ui.home

import android.content.Context
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.IpUpdateCapability
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.ui.common.ProviderSelectionButton

/**
 * AddEditHostScreen is the screen that allows the user to add or edit a host.
 * @param id The id of the host to edit.
 * @param viewModel The view model for the app.
 * @param navController The navigation controller for the app.
 */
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
                    initial = HostSettings(0, "${Providers.CUSTOM}", "", "", 0)
                ).value
        Log.d("AddEditHostScreen", "Host: $host")
        viewModel.onHostNameChanged(host.name)
        viewModel.onHostDomainChanged(host.domain)
        viewModel.onHostSecretChanged(host.secret)
        viewModel.onHostUsernameChanged(host.username ?: "")
    } else {
        viewModel.onHostNameChanged("${Providers.CUSTOM}")
        viewModel.onHostDomainChanged("")
        viewModel.onHostSecretChanged("")
        viewModel.onHostUsernameChanged("")
    }

    val provider by remember { derivedStateOf { Providers.valueOf(inputState.value.name) } } // Get the selected provider

    Surface(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(8.dp),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier =
                Modifier
                    .padding(8.dp)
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
            ProviderSelectionButton(
                viewModel = viewModel,
                selectedProvider = provider
            )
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
                HostTextField(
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
                } else {
                    Text(
                        text = stringResource(R.string.custom_url_placeholders),
                        style = MaterialTheme.typography.bodySmall,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (provider.capability != IpUpdateCapability.IPV4_ONLY &&
                provider.capability != IpUpdateCapability.IPV6_ONLY
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (provider.capability == IpUpdateCapability.IPV4_AND_IPV6_COMBINED ||
                        provider.capability == IpUpdateCapability.IPV4_AND_IPV6_SEPARATE
                    ) {
                        Text(text = "Use IPv4")
                        Checkbox(
                            checked = inputState.value.ipv4,
                            onCheckedChange = { viewModel.setUseIPv4(it) }
                        )
                    }

                    if (provider.capability == IpUpdateCapability.IPV4_AND_IPV6_COMBINED ||
                        provider.capability == IpUpdateCapability.IPV4_AND_IPV6_SEPARATE
                    ) {
                        Spacer(modifier = Modifier.width(10.dp))

                        Text(text = "Use IPv6")
                        Checkbox(
                            checked = inputState.value.ipv6,
                            onCheckedChange = { viewModel.setUseIPv6(it) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            AddHostButton(
                viewModel = viewModel,
                id = id,
                navController = navController,
                scope = scope
            )
        }
    }
}

/**
 * StandardFields is a composable that displays the standard fields that are shared by all providers.
 * @param viewModel The view model for the app.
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

/**
 * AddHostButton is a button that adds or updates a host.
 * @param viewModel The view model for the app.
 * @param id The id of the host to add or update.
 * @param navController The navigation controller for the app.
 * @param scope The coroutine scope for the app.
 * @param context The context for the app.
 */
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
                        // check if entered hosts includes the providers domain and, if not, add it ad the end, only for duckdns
                        domain =
                            if (viewModel.inputState.value.name == Providers.DUCKDNS.name &&
                                !viewModel.inputState.value.domain
                                    .contains(Providers.DUCKDNS.domain)
                            ) {
                                "${viewModel.inputState.value.domain}.${Providers.DUCKDNS.domain}"
                            } else {
                                viewModel.inputState.value.domain
                                    .trim()
                            },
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
                        useIpv4 = viewModel.inputState.value.ipv4,
                        useIpv6 = viewModel.inputState.value.ipv6
                    )
                )
            } else {
                viewModel.addHost(
                    HostSettings(
                        id = id,
                        name =
                            viewModel.inputState.value.name
                                .trim(),
                        // check if entered hosts includes the providers domain and, if not, add it ad the end, only for duckdns
                        domain =
                            if (viewModel.inputState.value.name == Providers.DUCKDNS.name &&
                                !viewModel.inputState.value.domain
                                    .contains(Providers.DUCKDNS.domain)
                            ) {
                                "${viewModel.inputState.value.domain}.${Providers.DUCKDNS.domain}"
                            } else {
                                viewModel.inputState.value.domain
                                    .trim()
                            },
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
                        useIpv4 = viewModel.inputState.value.ipv4,
                        useIpv6 = viewModel.inputState.value.ipv6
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

/**
 * HostTextField is a text input field for adding or editing hosts.
 * @param label The label for the text field.
 * @param value The value of the text field.
 * @param onValueChanged The callback to be invoked when the value of the text field changes.
 * @param isError Whether the text field is in an error state.
 */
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
