package xyz.philei.ddnsupdater.ui.home

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.Graph
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.repository.HostSettingsRepository
import xyz.philei.ddnsupdater.utils.RetrofitClient
import xyz.philei.ddnsupdater.utils.buildUrl

class OverviewViewModel(
    private val hostSettingsRepository: HostSettingsRepository = Graph.hostSettingsRepository,
) : ViewModel() {
    private val _mainState = mutableStateOf(MainState())
    val mainState: State<MainState> = _mainState

    // in-memory plaintext for testing
    val duckDns =
        HostSettings(
            1,
            "duckdns",
            "xyzphileiddnsupdater",
            "fa15bdfb-eaed-4faf-8971-47c264392868",
            "test",
            ""
        )

    val nsupdate =
        HostSettings(
            2,
            "nsupdate",
            "xyzphileiddnsupdater.nsupdate.info",
            "rVMK3ZfNUe",
            "",
            ""
        )

    var getAllHosts: Flow<List<HostSettings>> = hostSettingsRepository.getAllHosts()

    init {
        viewModelScope.launch {
            hostSettingsRepository.addHost(duckDns)
            hostSettingsRepository.addHost(nsupdate)
        }
    }

    fun updateHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostSettingsRepository.updateHost(hostSettings)
        }
    }

    fun addHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostSettingsRepository.updateHost(hostSettings)
        }
    }

    fun deleteHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostSettingsRepository.deleteHost(hostSettings)
        }
    }

    fun updateIp(provider: HostSettings) {
        viewModelScope.launch {
            _mainState.value =
                _mainState.value.copy(
                    loading = true
                )
            try {
                val reply = RetrofitClient.create(provider).updateIp(buildUrl(provider))
                updateHost(provider.copy(status = reply))
                Log.d("updateIp", reply)
                Log.d("updateIp", provider.status)

                _mainState.value =
                    _mainState.value.copy(
                        loading = false,
                        error = null,
                        response = reply
                    )
            } catch (e: Exception) {
                _mainState.value =
                    _mainState.value.copy(
                        loading = false,
                        error = "${e.message}"
                    )
            }
        }
    }

    fun getCurrentIp(provider: HostSettings) {
        viewModelScope.launch {
            try {
                val reply = RetrofitClient.create(provider).getIp(buildUrl(provider))
            } catch (e: Exception) {
                _mainState.value =
                    _mainState.value.copy(
                        loading = false,
                        error = "${e.message}"
                    )
            }
        }
    }
}

data class MainState(
    val loading: Boolean = false,
    val error: String? = null,
    val response: String? = null,
)
