package xyz.philei.ddnsupdater.ui.tools

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.providersMap
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.home.HostViewModel
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun HostsScreen(
    navController: NavController,
    hostViewModel: HostViewModel = viewModel(),
) {
    DDNSUpdaterTheme {
        val context = LocalContext.current
        val hostList =
            hostViewModel.getAllHosts()
                .collectAsState(initial = listOf())

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            topBar = {
                AppBarView(
                    title = "Tools",
                    onBackNavClicked = { navController.popBackStack() }
                )
            }
        ) {
            Column(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(it),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Under construction",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.headlineMedium
                )
            }
        }
    }
}

@Composable
fun HostListItem(
    provider: HostSettings,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    OutlinedCard(
        modifier =
            Modifier
                .padding(8.dp)
                .fillMaxWidth()
    ) {
        Column(
            modifier =
                Modifier
                    .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Text(
                    text =
                        if (providersMap.contains(provider.name)) {
                            providersMap.getValue(provider.name)
                        } else {
                            provider.name
                        }
                )
                Spacer(modifier = Modifier.weight(1f))
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = "Edit Icon",
                    Modifier
                        .clickable {
                            onEditClick()
                        }
                )
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = "Delete Icon",
                    Modifier
                        .clickable {
                            onDeleteClick()
                        }
                )
            }
        }
    }
}
