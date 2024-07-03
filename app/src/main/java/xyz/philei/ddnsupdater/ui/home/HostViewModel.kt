package xyz.philei.ddnsupdater.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.repository.HostSettingsDao
import javax.inject.Inject

@HiltViewModel
class HostViewModel
    @Inject
    constructor(
        private val hostSettingsDao: HostSettingsDao,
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
                hostSettingsDao.updateHost(hostSettings)
            }
        }

        fun addHost(hostSettings: HostSettings) {
            viewModelScope.launch {
                hostSettingsDao.addHost(hostSettings)
            }
        }

        fun deleteHost(hostSettings: HostSettings) {
            viewModelScope.launch {
                hostSettingsDao.deleteHost(hostSettings)
            }
        }

        fun getAllHosts(): Flow<List<HostSettings>> = hostSettingsDao.getAllHosts()

        fun getHostById(id: Long): Flow<HostSettings> = hostSettingsDao.getHostById(id)
    }
