package xyz.philei.ddnsupdater.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.ui.home.MainViewModel

/**
 * ProviderSelectionButton is a button that allows the user to select a DNS provider.
 * @param viewModel The main view model for the app.
 * @param selectedProvider The currently selected DNS provider.
 */
@Composable
fun ProviderSelectionButton(
    viewModel: MainViewModel,
    selectedProvider: Providers,
    providersToShow: List<Providers>,
) {
    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(8.dp)
    ) {
        OutlinedTextField(
            value = selectedProvider.displayName,
            onValueChange = { },
            readOnly = true,
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(0.dp)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null
                    ) { expanded = !expanded },
            label = { Text(text = "Provider") },
            trailingIcon = {
                Icon(
                    Icons.Filled.ArrowDropDown,
                    "Select Provider"
                )
            },
            enabled = false,
            colors =
                OutlinedTextFieldDefaults.colors(
                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier =
                Modifier
                    .background(MaterialTheme.colorScheme.background)
                    .align(Alignment.TopEnd)
        ) {
            providersToShow.forEach { provider ->
                DropdownMenuItem(
                    text = { Text(provider.displayName) },
                    onClick = {
                        viewModel.onHostNameChanged(provider.name)
                        expanded = false
                    }
                )
            }
        }
    }
}
