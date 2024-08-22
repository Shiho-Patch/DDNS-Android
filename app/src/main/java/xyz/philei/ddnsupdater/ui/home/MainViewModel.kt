package xyz.philei.ddnsupdater.ui.home

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.data.model.CloudflareDnsRecord
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.util.RetrofitClient
import xyz.philei.ddnsupdater.util.buildUrl
import xyz.philei.ddnsupdater.util.resolveIpAddress
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class MainViewModel
    @Inject
    constructor(
        private val hostRepository: HostRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
    ) : ViewModel() {
    /*
     * Update State
     * This state holds information about the loading status, errors, and responses for updating IP addresses of hosts.
     * It uses a map to track the status of each host individually.
     */
        private val _updateState = mutableStateOf<Map<Long, UpdateState>>(emptyMap())
        val updateState: State<Map<Long, UpdateState>> = _updateState

    /*
     * Host Status State
     * This state holds the status of each host.
     */
        private val _hostStatusById = MutableStateFlow<Map<Long, HostStatus>>(emptyMap())
        val hostStatusById: StateFlow<Map<Long, HostStatus>> = _hostStatusById

    /*
     * Input State
     * This state holds the current input values for the host fields.
     */
        private val _inputState = MutableStateFlow(InputState())
        val inputState: StateFlow<InputState> = _inputState

    /*
     * Validation State
     * This state holds the validation state for the host fields.
     * It is used to update the UI accordingly.
     */
        private val _validationState = MutableStateFlow(ValidationState())
        val validationState: StateFlow<ValidationState> = _validationState

        val theme: StateFlow<Theme?> =
            getTheme().stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                Theme.FOLLOW_SYSTEM
            )

        val dynamicColor: StateFlow<Boolean?> =
            getDynamicColor().stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                true
            )

        fun validateInput() {
            val provider = Providers.valueOf(_inputState.value.name) // Get the selected provider

            _validationState.value =
                validationState.value.copy(
                    domain = if (provider.domainRequired) _inputState.value.domain.isNotEmpty() else true,
                    secret = if (provider.secretRequired) _inputState.value.secret.isNotEmpty() else true,
                    username = if (provider.usernameRequired) _inputState.value.username.isNotEmpty() else true,
                    url = if (provider.urlRequired) _inputState.value.url.isNotEmpty() else true,
                    zoneId = if (provider.zoneIdRequired) _inputState.value.zoneId.isNotEmpty() else true,
                    name = _inputState.value.name.isNotEmpty()
                )

            _validationState.value =
                _validationState.value.copy(
                    allRequired =
                        validationState.value.domain &&
                            validationState.value.secret &&
                            validationState.value.username &&
                            validationState.value.url &&
                            validationState.value.zoneId &&
                            validationState.value.name
                )
        }

        fun onHostNameChanged(newName: String) {
            _inputState.value = inputState.value.copy(name = newName)
        }

        fun onHostDomainChanged(newDomain: String) {
            _inputState.value = inputState.value.copy(domain = newDomain)
        }

        fun onHostSecretChanged(newSecret: String) {
            _inputState.value = inputState.value.copy(secret = newSecret)
        }

        fun onHostUsernameChanged(newUsername: String) {
            _inputState.value = inputState.value.copy(username = newUsername)
        }

        fun onHostUrlChanged(newUrl: String) {
            _inputState.value = inputState.value.copy(url = newUrl)
        }

        fun onHostZoneIdChanged(newZoneId: String) {
            _inputState.value = inputState.value.copy(zoneId = newZoneId)
        }

        fun changeTheme(newTheme: Theme) {
            viewModelScope.launch {
                userPreferencesRepository.changeTheme(newTheme) // Set the new theme directly
            }
        }

        private fun getTheme(): Flow<Theme?> = userPreferencesRepository.theme

        fun toggleDynamicColor(newValue: Boolean) {
            viewModelScope.launch {
                userPreferencesRepository.toggleDynamicColor(newValue)
            }
        }

        private fun getDynamicColor(): Flow<Boolean?> = userPreferencesRepository.dynamicColor

        init {
            Log.d("MainViewModel", "ViewModel initialized")
            viewModelScope.launch {
                try {
                    getCurrentDeviceIp()
                    loadHostStatusData()
                    Log.d("MainViewModel", "Initialization successful")
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error during initialization: ${e.message}")
                }
            }
        }

        private fun loadHostStatusData() {
            viewModelScope.launch {
                hostRepository.getAllHostStatus().collect { hostStatusList ->
                    _hostStatusById.value = hostStatusList.associateBy { it.id }
                }
            }
        }

        var getAllHosts: Flow<List<HostSettings>> = hostRepository.getAllHosts()

        fun updateHost(hostSettings: HostSettings) {
            viewModelScope.launch {
                hostRepository.updateHost(hostSettings)
            }
        }

        fun addHost(hostSettings: HostSettings) {
            viewModelScope.launch {
                hostRepository.addHost(hostSettings)
            }
        }

        fun deleteHost(hostSettings: HostSettings) {
            viewModelScope.launch {
                hostRepository.deleteHost(hostSettings)
            }
        }

        fun getHostById(id: Long): Flow<HostSettings> = hostRepository.getHostById(id)

        private fun updateHostStatus(
            id: Long,
            newStatus: HostStatus,
        ) {
            viewModelScope.launch {
                hostRepository.updateHostStatus(newStatus)
                _hostStatusById.value =
                    _hostStatusById.value.toMutableMap().apply {
                        this[id] = newStatus
                    }
            }
        }

        private fun addHostStatus(hostStatus: HostStatus) {
            viewModelScope.launch {
                hostRepository.addHostStatus(hostStatus)
            }
        }

        /*
         * IP Address Update and Retrieval
         */
        fun updateIp(host: HostSettings) {
            viewModelScope.launch {
                _updateState.value =
                    _updateState.value.toMutableMap().apply {
                        this[host.id] = UpdateState(loading = true, id = host.id)
                    }
                try {
                    var status = hostRepository.getHostStatusById(host.id).firstOrNull()
                    val reply =
                        if (host.name == Providers.CLOUDFLARE.toString()) {
                            val comment =
                                null // LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                            val dnsRecord =
                                CloudflareDnsRecord(content = RetrofitClient.create().getIp("https://api.ipify.org"), comment = comment)
                            RetrofitClient.create(host).updateIpCloudflare(buildUrl(host), dnsRecord)
                        } else {
                            RetrofitClient.create(host).updateIp(buildUrl(host))
                        }

                    Log.d("MainViewModel", "Reply: $reply")

                    if (status == null) {
                        addHostStatus(
                            HostStatus(
                                id = host.id,
                                lastResponse = reply,
                                lastUpdate =
                                    LocalDateTime
                                        .now()
                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                            )
                        )
                        status = hostRepository.getHostStatusById(host.id).first()
                        updateHost(host.copy(status = status.id))
                    } else {
                        updateHostStatus(
                            host.id,
                            status.copy(
                                lastResponse = reply,
                                lastUpdate =
                                    LocalDateTime
                                        .now()
                                        .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"))
                            )
                        )
                    }

                    getCurrentIp(host)

                    _updateState.value =
                        _updateState.value.toMutableMap().apply {
                            this[host.id] =
                                UpdateState(
                                    loading = false,
                                    id = host.id,
                                    error = null,
                                    response = reply
                                )
                        }
                } catch (e: Exception) {
                    _updateState.value =
                        _updateState.value.toMutableMap().apply {
                            this[host.id] =
                                UpdateState(
                                    loading = false,
                                    id = host.id,
                                    error = "${e.message}"
                                )
                        }
                }
            }
        }

        private fun getCurrentIp(host: HostSettings) {
            viewModelScope.launch {
                try {
                    val reply = resolveIpAddress(host.domain).first()
                    val status = hostRepository.getHostStatusById(host.id).first()
                    updateHostStatus(
                        host.id,
                        status.copy(
                            currentIP = reply
                        )
                    )
                } catch (e: Exception) {
                    _updateState.value =
                        _updateState.value.toMutableMap().apply {
                            this[host.id] =
                                UpdateState(
                                    loading = false,
                                    id = host.id,
                                    error = "${e.message}"
                                )
                        }
                }
            }
        }

        fun getCurrentDeviceIp() {
            viewModelScope.launch {
                try {
                    val ip = RetrofitClient.create().getIp("https://api.ipify.org")
                    _updateState.value =
                        _updateState.value.toMutableMap().apply {
                            this[0] =
                                UpdateState(
                                    loading = false,
                                    id = 0,
                                    ip = ip
                                )
                        }
                } catch (e: Exception) {
                    _updateState.value =
                        _updateState.value.toMutableMap().apply {
                            this[0] =
                                UpdateState(
                                    loading = false,
                                    id = 0,
                                    error = "${e.message}"
                                )
                        }
                }
            }
        }

        fun updateAllHosts() {
            viewModelScope.launch {
                try {
                    val hosts = getAllHosts.first()
                    hosts.forEach { host ->
                        updateIp(host = host)
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error updating all hosts: ${e.message}")
                }
            }
        }
    }

data class UpdateState(
    val loading: Boolean = false,
    val error: String? = null,
    val response: String? = null,
    val ip: String? = null,
    val id: Long = 0,
)

data class InputState(
    val name: String = "",
    val domain: String = "",
    val secret: String = "",
    val username: String = "",
    val url: String = "",
    val zoneId: String = "",
)

data class ValidationState(
    val name: Boolean = true,
    val domain: Boolean = true,
    val secret: Boolean = true,
    val username: Boolean = true,
    val url: Boolean = true,
    val zoneId: Boolean = true,
    val allRequired: Boolean = false,
)
