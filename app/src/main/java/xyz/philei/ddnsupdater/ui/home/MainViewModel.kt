package xyz.philei.ddnsupdater.ui.home

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.Graph
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.repository.HostSettingsRepository
import xyz.philei.ddnsupdater.data.repository.HostStatusRepository
import xyz.philei.ddnsupdater.utils.RetrofitClient
import xyz.philei.ddnsupdater.utils.buildUrl
import xyz.philei.ddnsupdater.utils.resolveIpAddress
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainViewModel(
    private val hostSettingsRepository: HostSettingsRepository = Graph.hostSettingsRepository,
    private val hostStatusRepository: HostStatusRepository = Graph.hostStatusRepository,
) : ViewModel() {
    private val _mainState = mutableStateOf(MainState())
    val mainState: State<MainState> = _mainState

    private val _hostStatusById = MutableStateFlow<Map<Long, HostStatus>>(emptyMap())
    val hostStatusById: StateFlow<Map<Long, HostStatus>> = _hostStatusById

    // in-memory plaintext for testing
    val duckDns =
        HostSettings(
            1,
            "duckdns",
            "xyzphileiddnsupdater.duckdns.org",
            "fa15bdfb-eaed-4faf-8971-47c264392868",
            0
        )

    val nsupdate =
        HostSettings(
            2,
            "nsupdate",
            "xyzphileiddnsupdater.nsupdate.info",
            "rVMK3ZfNUe",
            0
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

    fun getHostStatusById(id: Long): Flow<HostStatus> {
        return _hostStatusById.map { it[id] ?: HostStatus(0) }
    }

    fun updateHostStatus(
        id: Long,
        newStatus: HostStatus,
    ) {
        viewModelScope.launch {
            hostStatusRepository.updateHostStatus(newStatus)
            _hostStatusById.value =
                _hostStatusById.value.toMutableMap().apply {
                    this[id] = newStatus
                }
        }
    }

    fun addHostStatus(hostStatus: HostStatus) {
        viewModelScope.launch {
            hostStatusRepository.addHostStatus(hostStatus)
        }
    }

    fun updateIp(host: HostSettings) {
        viewModelScope.launch {
            _mainState.value =
                _mainState.value.copy(
                    loading = true,
                    id = host.id
                )
            try {
                var status = hostStatusRepository.getHostStatusById(host.id).firstOrNull()
                val reply = RetrofitClient.create(host).updateIp(buildUrl(host))

                if (status == null) {
                    addHostStatus(
                        HostStatus(
                            id = host.id,
                            lastResponse = reply,
                            lastUpdate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        )
                    )
                    status = hostStatusRepository.getHostStatusById(host.id).first()
                    updateHost(host.copy(status = status.id))
                } else {
                    updateHostStatus(
                        host.id,
                        status.copy(
                            lastResponse = reply,
                            lastUpdate =
                                LocalDateTime.now()
                                    .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                        )
                    )
                }

                getCurrentIp(host)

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

    fun getCurrentIp(host: HostSettings) {
        viewModelScope.launch {
            try {
                val reply = resolveIpAddress(host.domain).first()
                val status = hostStatusRepository.getHostStatusById(host.id).first()
                updateHostStatus(
                    host.id,
                    status.copy(
                        currentIP = reply
                    )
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

    fun getCurrentDeviceIp() {
        viewModelScope.launch {
            try {
                val ip = RetrofitClient.create().getIp("https://api.ipify.org")
                _mainState.value =
                    _mainState.value.copy(
                        loading = false,
                        ip = ip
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
}

data class MainState(
    val loading: Boolean = false,
    val error: String? = null,
    val response: String? = null,
    val ip: String? = null,
    val id: Long = 0L,
)
