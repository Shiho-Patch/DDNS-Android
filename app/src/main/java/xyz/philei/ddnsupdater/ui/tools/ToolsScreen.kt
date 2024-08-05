package xyz.philei.ddnsupdater.ui.tools

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.ui.common.AppBarView
import xyz.philei.ddnsupdater.ui.home.MainViewModel
import xyz.philei.ddnsupdater.ui.theme.DDNSUpdaterTheme

@Composable
fun HostsScreen(
    navController: NavController,
    mainViewModel: MainViewModel,
    darkTheme: Boolean,
    dynamicColor: Boolean?,
) {
    DDNSUpdaterTheme(darkTheme = darkTheme) {
        // val context = LocalContext.current
        val statusList =
            mainViewModel
                .getAllHostStatus()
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
            /* Column(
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
            } */
            LazyColumn(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(it)
            ) {
                items(statusList.value, key = { it.id }) { status ->

                    Text(
                        text = status.toString(),
                        modifier = Modifier.padding(16.dp)
                    )

                    IconButton(
                        onClick = {
                            CoroutineScope(Dispatchers.IO).launch {
                                mainViewModel.deleteHostStatus(status)
                            }
                        }
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Delete Statuses")
                    }
                }
            }
        }
    }
}
