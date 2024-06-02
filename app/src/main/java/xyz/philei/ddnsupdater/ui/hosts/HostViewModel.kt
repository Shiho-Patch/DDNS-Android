package xyz.philei.ddnsupdater.ui.hosts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.Graph
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.repository.HostSettingsRepository

class HostViewModel(
    private val hostSettingsRepository: HostSettingsRepository = Graph.hostSettingsRepository,
) : ViewModel() {
    var hostNameState by mutableStateOf("")
    var hostDomainState by mutableStateOf("")
    var hostSecretState by mutableStateOf("")

    fun onHostNameChanged(newName: String) {
        hostNameState = newName
    }

    fun onHostDomainChanged(newDomain: String) {
        hostDomainState = newDomain
    }

    fun onHostSecretChanged(newSecret: String) {
        hostSecretState = newSecret
    }

    fun updateHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostSettingsRepository.updateHost(hostSettings)
        }
    }

    fun addHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostSettingsRepository.addHost(hostSettings)
        }
    }

    fun deleteHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostSettingsRepository.deleteHost(hostSettings)
        }
    }

    fun getAllHosts(): Flow<List<HostSettings>> {
        return hostSettingsRepository.getAllHosts()
    }

    fun getHostById(id: Long): Flow<HostSettings> {
        return hostSettingsRepository.getHostById(id)
    }
}
