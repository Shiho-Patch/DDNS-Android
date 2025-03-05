package xyz.philei.ddnsupdater.ui.home

import android.util.Log
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.annotation.KoinViewModel
import xyz.philei.ddnsupdater.data.model.DnsRecord
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.HostStatusLog
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.util.DnsRecordJson
import xyz.philei.ddnsupdater.util.RetrofitClient
import xyz.philei.ddnsupdater.util.UpdateService
import xyz.philei.ddnsupdater.util.resolveIpAddress
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class MainViewModel(
    private val hostRepository: HostRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) : ViewModel() {
@KoinViewModel
class MainViewModel
    constructor(
        private val hostRepository: HostRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val updateService: UpdateService,
    ) : ViewModel() {
        /*
         * Update State
         * This state holds information about the loading status, errors, and responses for updating IP addresses of hosts.
         * It uses a map to track the status of each host individually.
         */
    private val _updateState = mutableStateOf<Map<Long, UpdateState>>(emptyMap())
    val updateState: State<Map<Long, UpdateState>> = _updateState

    private val _dnsUpdateState = mutableStateOf<Boolean>(false)
    val dnsUpdateState: State<Boolean> = _dnsUpdateState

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

    /*
     * DNS Record State
     * This state holds the DNS record for the host.
     * It is used to update the UI accordingly.
     */
        private val _dnsRecordState = MutableStateFlow(DnsRecordState(emptyMap()))
        val dnsRecordState: StateFlow<DnsRecordState> = _dnsRecordState

    /*
        Theme State
     */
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

    /*
        Logging
     */
        val loggingEnabled: StateFlow<Boolean?> =
            loggingEnabled().stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                false
            )

    /*
        Periodic update worker
     */
        val workerEnabled: StateFlow<Boolean?> =
            workerEnabled().stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                false
            )

        val workerInterval: StateFlow<Long?> =
            getUpdateWorkerInterval().stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                15
            )

        fun validateInput() {
            val provider = Providers.valueOf(_inputState.value.name) // Get the selected provider

            _validationState.value =
                validationState.value.copy(
                    domain = if (provider.domainRequired) _inputState.value.domain.isNotEmpty() else true,
                    secret = if (provider.secretRequired) _inputState.value.secret.isNotEmpty() else true,
                    username = if (provider.usernameRequired) _inputState.value.username.isNotEmpty() else true,
                    url = if (provider.urlRequired) _inputState.value.url.isNotEmpty() else true,
                    name = _inputState.value.name.isNotEmpty()
                )

            _validationState.value =
                _validationState.value.copy(
                    allRequired =
                        validationState.value.domain &&
                            validationState.value.secret &&
                            validationState.value.username &&
                            validationState.value.url &&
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

        private fun loggingEnabled(): Flow<Boolean?> = userPreferencesRepository.loggingEnabled

        fun toggleLogging(newValue: Boolean) {
            viewModelScope.launch {
                userPreferencesRepository.toggleLogging(newValue)
            }
        }

        private fun workerEnabled(): Flow<Boolean?> = userPreferencesRepository.workerEnabled

        fun toggleWorker(newValue: Boolean) {
            viewModelScope.launch {
                userPreferencesRepository.toggleWorker(newValue)
            }
        }

        private fun getUpdateWorkerInterval(): Flow<Long?> = userPreferencesRepository.updateWorkerInterval

        fun setUpdateWorkerInterval(newInterval: Long) {
            viewModelScope.launch {
                userPreferencesRepository.setUpdateWorkerInterval(newInterval)
            }
        }

        init {
            Log.d("MainViewModel", "ViewModel initialized")
            viewModelScope.launch {
                try {
                    getCurrentDeviceIp()
                    loadHostStatusData()
                    hostRepository.observeAllHostStatus().collect { hostStatusList ->
                        _hostStatusById.value = hostStatusList.associateBy { it.id }
                    }
                    Log.d("MainViewModel", "Initialization successful")
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error during initialization: ${e.message}")
                }
            }
        }

    /* ---------------------------------------------------------
     * Host Data
     --------------------------------------------------------- */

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

        /* ---------------------------------------------------------
         * Host Status data
         --------------------------------------------------------- */
        private fun addHostStatus(hostStatus: HostStatus) {
            viewModelScope.launch {
                hostRepository.addHostStatus(hostStatus)
            }
        }

        private fun loadHostStatusData() {
            viewModelScope.launch {
                hostRepository.getAllHostStatus().collect { hostStatusList ->
                    _hostStatusById.value = hostStatusList.associateBy { it.id }
                }
            }
        }

        /* ---------------------------------------------------------
         * Host status logging
         --------------------------------------------------------- */
        private suspend fun logHostStatus(hostStatusLog: HostStatusLog) {
            hostRepository.addHostStatusLog(hostStatusLog)
        }

        fun getHostStatusLogById(id: Long): Flow<List<HostStatusLog>> = hostRepository.getHostStatusLogByHostId(id)

        /* ---------------------------------------------------------
         * IP Address Update and Retrieval
         --------------------------------------------------------- */
        fun updateIp(host: HostSettings) {
            viewModelScope.launch {
                _updateState.value =
                    _updateState.value.toMutableMap().apply {
                        this[host.id] = UpdateState(loading = true, id = host.id)
                    }
                updateService.updateIp(listOf(host)) { result, hostId ->
                    viewModelScope.launch {
                        _updateState.value =
                            _updateState.value.toMutableMap().apply {
                                this[hostId] =
                                    when (result.isSuccess) {
                                        true ->
                                            UpdateState(
                                                loading = false,
                                                id = hostId,
                                                response = result.getOrNull()
                                            )

                                        false ->
                                            UpdateState(
                                                loading = false,
                                                id = hostId,
                                                error = result.exceptionOrNull()?.message ?: "Unknown error"
                                            )
                                    }
                            }
                    }
                }
            }
        }

        fun updateAllHosts() {
            viewModelScope.launch {
                try {
                    val hosts = getAllHosts.first()
                    _updateState.value =
                        _updateState.value.toMutableMap().apply {
                            hosts.forEach { host ->
                                this[host.id] = UpdateState(loading = true, id = host.id)
                            }
                        }
                    updateService.updateIp(hosts) { result, hostId ->
                        viewModelScope.launch {
                            _updateState.value =
                                _updateState.value.toMutableMap().apply {
                                    this[hostId] =
                                        when (result.isSuccess) {
                                            true ->
                                                UpdateState(
                                                    loading = false,
                                                    id = hostId,
                                                    response = result.getOrNull()
                                                )

                                            false ->
                                                UpdateState(
                                                    loading = false,
                                                    id = hostId,
                                                    error = result.exceptionOrNull()?.message ?: "Unknown error"
                                                )
                                        }
                                }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("MainViewModel", "Error updating all hosts: ${e.message}")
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

        // Extension function to convert DnsRecordJson to DnsRecord
        private fun DnsRecordJson.toDnsRecord(): DnsRecord = DnsRecord(type, record, ttl)

        // Query DNS records
        fun getDnsRecords(
            hostname: String,
            hostId: Long,
        ) {
            viewModelScope.launch {
                try {
                    // Fetch records concurrently using async
                    val aRecordsDeferred =
                        async {
                            val response = RetrofitClient.createDnsRecordApiService().getDnsRecords(hostname, "A")
                            if (response.answer != null) {
                                response.answer.filter { it.type == 1 }.map { it.toDnsRecord() }
                            } else {
                                emptyList()
                            }
                        }
                    val aaaaRecordsDeferred =
                        async {
                            val response = RetrofitClient.createDnsRecordApiService().getDnsRecords(hostname, "AAAA")
                            if (response.answer != null) {
                                response.answer.filter { it.type == 28 }.map { it.toDnsRecord() }
                            } else {
                                emptyList()
                            }
                        }
                    val txtRecordsDeferred =
                        async {
                            val response = RetrofitClient.createDnsRecordApiService().getDnsRecords(hostname, "TXT")
                            if (response.answer != null) {
                                response.answer.filter { it.type == 16 }.map { it.toDnsRecord() }
                            } else {
                                emptyList()
                            }
                        }

                    // Await results and update state
                    val aRecords = aRecordsDeferred.await()
                    val aaaaRecords = aaaaRecordsDeferred.await()
                    val txtRecords = txtRecordsDeferred.await()

                    val hostDnsRecords = HostDnsRecords(hostId, aRecords, aaaaRecords, txtRecords)
                    _dnsRecordState.value =
                        DnsRecordState(
                            hostDnsRecords = dnsRecordState.value.hostDnsRecords + (hostId to hostDnsRecords)
                        )
                } catch (e: Exception) {
                    // Handle error
                    Log.e("MainViewModel", "Error getting DNS records: ${e.message}")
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
)

data class ValidationState(
    val name: Boolean = true,
    val domain: Boolean = true,
    val secret: Boolean = true,
    val username: Boolean = true,
    val url: Boolean = true,
    val allRequired: Boolean = false,
)

data class HostDnsRecords(
    val hostId: Long,
    val aRecords: List<DnsRecord> = emptyList(),
    val aaaaRecords: List<DnsRecord> = emptyList(),
    val txtRecords: List<DnsRecord> = emptyList(),
)

data class DnsRecordState(
    val hostDnsRecords: Map<Long, HostDnsRecords> = emptyMap(),
)
