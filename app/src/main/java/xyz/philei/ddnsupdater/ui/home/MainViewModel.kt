package xyz.philei.ddnsupdater.ui.home

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import xyz.philei.ddnsupdater.data.model.DnsRecord
import xyz.philei.ddnsupdater.data.model.HostSettings
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.model.HostStatusLog
import xyz.philei.ddnsupdater.data.model.Providers
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.data.repository.HostRepository
import xyz.philei.ddnsupdater.data.repository.UserPreferencesRepository
import xyz.philei.ddnsupdater.ui.settings.DnsLookup
import xyz.philei.ddnsupdater.ui.settings.IpLookup
import xyz.philei.ddnsupdater.ui.settings.Ipv6Lookup
import xyz.philei.ddnsupdater.util.DnsRecordJson
import xyz.philei.ddnsupdater.util.RetrofitClient
import xyz.philei.ddnsupdater.util.UpdateService

private const val A = "A"
private const val AAAA = "AAAA"
private const val TXT = "TXT"

/**
 * MainViewModel is the main view model for the app.
 * @param hostRepository The repository for host data.
 * @param userPreferencesRepository The repository for user preferences.
 */
class MainViewModel(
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

    val ignoreBatteryOptimizationDialog: StateFlow<Boolean?> =
        userPreferencesRepository.ignoreBatteryOptimizationDialog.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            false
        )

    val ipv4Api: StateFlow<Long?> =
        userPreferencesRepository.ipV4Api.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            1
        )

    val ipv6Api: StateFlow<Long?> =
        userPreferencesRepository.ipV6Api.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            1
        )

    val dnsApi: StateFlow<Long?> =
        userPreferencesRepository.dnsApi.stateIn(
            viewModelScope,
            SharingStarted.Eagerly,
            1
        )

    /**
     * Validates the input fields based on the selected provider.
     */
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

    /**
     * Updates the input state with the new name of the host.
     * @param newName The new name for the host.
     */
    fun onHostNameChanged(newName: String) {
        _inputState.value = inputState.value.copy(name = newName)
    }

    /**
     * Updates the input state with the new domain of the host.
     * @param newDomain The new domain for the host.
     */
    fun onHostDomainChanged(newDomain: String) {
        _inputState.value = inputState.value.copy(domain = newDomain)
    }

    /**
     * Updates the input state with the new secret of the host.
     * @param newSecret The new secret for the host.
     */
    fun onHostSecretChanged(newSecret: String) {
        _inputState.value = inputState.value.copy(secret = newSecret)
    }

    /**
     * Updates the input state with the new username of the host.
     * @param newUsername The new username for the host.
     */
    fun onHostUsernameChanged(newUsername: String) {
        _inputState.value = inputState.value.copy(username = newUsername)
    }

    /**
     * Updates the input state with the new URL of the host.
     * @param newUrl The new URL for the host.
     */
    fun onHostUrlChanged(newUrl: String) {
        _inputState.value = inputState.value.copy(url = newUrl)
    }

    fun setUseIPv4(newValue: Boolean) {
        _inputState.value = inputState.value.copy(ipv4 = newValue)
    }

    fun setUseIPv6(newValue: Boolean) {
        _inputState.value = inputState.value.copy(ipv6 = newValue)
    }

    /**
     * Changes the theme of the application.
     * @param newTheme The new theme to set.
     */
    fun changeTheme(newTheme: Theme) {
        viewModelScope.launch {
            userPreferencesRepository.changeTheme(newTheme) // Set the new theme directly
        }
    }

    /**
     * Retrieves the current theme of the application.
     */
    private fun getTheme(): Flow<Theme?> = userPreferencesRepository.theme

    /**
     * Changes the dynamic color setting of the application.
     * @param newValue The new dynamic color setting to set.
     */
    fun toggleDynamicColor(newValue: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.toggleDynamicColor(newValue)
        }
    }

    /**
     * Retrieves the current dynamic color setting of the application.
     */
    private fun getDynamicColor(): Flow<Boolean?> = userPreferencesRepository.dynamicColor

    /**
     * Retrieves the current logging setting of the application.
     */
    private fun loggingEnabled(): Flow<Boolean?> = userPreferencesRepository.loggingEnabled

    /**
     * Changes the logging setting of the application.
     * @param newValue The new logging setting to set.
     */
    fun toggleLogging(newValue: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.toggleLogging(newValue)
        }
    }

    /**
     * Retrieves the current worker setting of the application.
     */
    private fun workerEnabled(): Flow<Boolean?> = userPreferencesRepository.workerEnabled

    /**
     * Changes the worker setting of the application.
     * @param newValue
     */
    fun toggleWorker(newValue: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.toggleWorker(newValue)
        }
    }

    /**
     * Retrieves the current worker interval setting of the application.
     */
    private fun getUpdateWorkerInterval(): Flow<Long?> = userPreferencesRepository.updateWorkerInterval

    /**
     * Changes the worker interval setting of the application.
     * @param newInterval
     */
    fun setUpdateWorkerInterval(newInterval: Long) {
        viewModelScope.launch {
            userPreferencesRepository.setUpdateWorkerInterval(newInterval)
        }
    }

    /**
     * Changes the ignore battery optimization dialog setting of the application.
     * @param newValue
     */
    fun toggleIgnoreBatteryOptimizationDialog(newValue: Boolean) {
        viewModelScope.launch {
            userPreferencesRepository.toggleIgnoreBatteryOptimizationDialog(newValue)
        }
    }

    fun setIpV4Api(newValue: Long) {
        viewModelScope.launch {
            userPreferencesRepository.setIpV4Api(newValue)
        }
    }

    fun setIpV6Api(newValue: Long) {
        viewModelScope.launch {
            userPreferencesRepository.setIpV6Api(newValue)
        }
    }

    fun setDnsApi(newValue: Long) {
        viewModelScope.launch {
            userPreferencesRepository.setDnsApi(newValue)
        }
    }

    init {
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

    // ---------------------------------------------------------
    // Host Data
    // ---------------------------------------------------------

    /**
     * Retrieves all hosts from the repository.
     */
    var getAllHosts: Flow<List<HostSettings>> = hostRepository.getAllHosts()

    /**
     * Updates the host settings in the repository.
     * @param hostSettings The host settings to update.
     */
    fun updateHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostRepository.updateHost(hostSettings)
        }
    }

    /**
     * Adds a new host to the repository.
     * @param hostSettings The host settings to add.
     */
    fun addHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostRepository.addHost(hostSettings)
        }
    }

    /**
     * Deletes a host from the repository.
     * @param hostSettings The host settings to delete.
     */
    fun deleteHost(hostSettings: HostSettings) {
        viewModelScope.launch {
            hostRepository.deleteHost(hostSettings)
        }
    }

    /**
     * Retrieves a host by its ID from the repository.
     * @param id The ID of the host to retrieve.
     */
    fun getHostById(id: Long): Flow<HostSettings> = hostRepository.getHostById(id)

    /**
     * Updates the status of a host in the repository.
     * @param id The ID of the host to update.
     * @param newStatus The new status to set.
     */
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

    // ---------------------------------------------------------
    // Host Status data
    // ---------------------------------------------------------

    /**
     * Adds a new host status to the repository.
     * @param hostStatus The host status to add.
     */
    private fun addHostStatus(hostStatus: HostStatus) {
        viewModelScope.launch {
            hostRepository.addHostStatus(hostStatus)
        }
    }

    /**
     * Loads all host status data from the repository.
     */
    private fun loadHostStatusData() {
        viewModelScope.launch {
            hostRepository.getAllHostStatus().collect { hostStatusList ->
                _hostStatusById.value = hostStatusList.associateBy { it.id }
            }
        }
    }

    // ---------------------------------------------------------
    // Host status logging
    // ---------------------------------------------------------

    /**
     * Adds a new host status log to the repository.
     * @param hostStatusLog The host status log to add.
     */
    private suspend fun logHostStatus(hostStatusLog: HostStatusLog) {
        hostRepository.addHostStatusLog(hostStatusLog)
    }

    /**
     * Retrieves all host status logs for a specific host.
     * @param id The ID of the host to retrieve logs for.
     */
    fun getHostStatusLogById(id: Long): Flow<List<HostStatusLog>> = hostRepository.getHostStatusLogByHostId(id)

    // ---------------------------------------------------------
    // IP Address Update and Retrieval
    // ---------------------------------------------------------

    /**
     * Updates the IP address of a host.
     * @param host The host to update.
     */
    fun updateIp(host: HostSettings) {
        viewModelScope.launch {
            _updateState.value =
                _updateState.value.toMutableMap().apply {
                    this[host.id] = UpdateState(loading = true, id = host.id)
                }

            updateService.updateIp(listOf(host)) { hostId, overallResult ->
                _updateState.value =
                    _updateState.value.toMutableMap().apply {
                        this[hostId] =
                            when {
                                overallResult.isSuccess -> {
                                    val responses = overallResult.getOrNull() ?: emptyList()
                                    UpdateState(
                                        loading = false,
                                        id = hostId,
                                        // Join responses
                                        response = responses.joinToString(separator = " | "),
                                        error = null // Clear previous errors
                                    )
                                }
                                overallResult.isFailure -> {
                                    val exception = overallResult.exceptionOrNull()
                                    UpdateState(
                                        loading = false,
                                        id = hostId,
                                        response = exception?.message ?: "Unknown error",
                                        error = exception?.message ?: "Unknown error"
                                    )
                                }
                                // Should not happen with Result type, but as a fallback:
                                else -> UpdateState(loading = false, id = hostId, error = "Unexpected state")
                            }
                    }
            }
        }
    }

    /**
     * Updates the IP address of all configured hosts.
     */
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

    /**
     * Retrieves the current IP address of a host.
     * @param host The host to retrieve the IP address for.
     */
    fun getCurrentIp(host: HostSettings) {
        viewModelScope.launch {
            try {
                getDnsRecords(host.domain, host.id)
                val ipv4 =
                    dnsRecordState.value.hostDnsRecords[host.id]
                        ?.aRecords
                        ?.first()
                        ?.record
                val ipv6 =
                    dnsRecordState.value.hostDnsRecords[host.id]
                        ?.aaaaRecords
                        ?.first()
                        ?.record

                val status = hostStatusById.value[host.id] ?: HostStatus(id = host.id)
                updateHostStatus(
                    host.id,
                    status.copy(
                        currentIP = ipv4,
                        currentIPv6 = ipv6
                    )
                )
                val updatedStatus = hostStatusById.value[host.id]
                Log.d("MainViewModel", "After updateHostStatus: $updatedStatus")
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

    /**
     * Retrieves the current IP address of the device.
     */
    fun getCurrentDeviceIp() {
        viewModelScope.launch {
            try {
                // Wait for preferences to load
                val currentIpv4ApiId = ipv4Api.first() ?: IpLookup.IPINFOv4.id
                val currentIpv6ApiId = ipv6Api.first() ?: Ipv6Lookup.IPINFOv6.id

                val ipv4Api = IpLookup.entries.find { it.id == currentIpv4ApiId }?.url
                val ipv6Api = Ipv6Lookup.entries.find { it.id == currentIpv6ApiId }?.url

                val ipRegex = Regex("""(\d{1,3}\.\d{1,3}\.\d{1,3}\.\d{1,3})""")
                val ipv6Regex = Regex("""(\w{1,4}:\w{1,4}:\w{1,4}:\w{1,4})""")

                var ip = RetrofitClient.create().getIp(ipv4Api.toString())
                var ipv6 = RetrofitClient.create().getIp(ipv6Api.toString())

                ipRegex.find(ip)?.value?.let { ip = it }
                ipv6Regex.find(ipv6)?.value?.let { ipv6 = it }

                _updateState.value =
                    _updateState.value.toMutableMap().apply {
                        this[0] =
                            UpdateState(
                                loading = false,
                                id = 0,
                                ip = ip,
                                ipv6 = ipv6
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

    /**
     * Converts a DnsRecordJson object to a DnsRecord object.
     */
    private fun DnsRecordJson.toDnsRecord(): DnsRecord = DnsRecord(type, record, ttl)

    /**
     * Retrieves the DNS records for a specific hostname.
     * @param hostname The hostname to retrieve DNS records for.
     * @param hostId The ID of the host to retrieve DNS records for.
     */
    fun getDnsRecords(
        hostname: String,
        hostId: Long,
    ) {
        viewModelScope.launch {
            try {
                _dnsUpdateState.value = true
                val currentDnsApi = dnsApi.first()
                val dnsApiUrl = DnsLookup.entries.find { it.id == currentDnsApi }?.url ?: DnsLookup.CLOUDFLARE.url

                // Fetch records concurrently using async
                val aRecordsDeferred =
                    async {
                        val response = RetrofitClient.createDnsRecordApiService().getDnsRecords(dnsApiUrl, hostname, A)
                        if (response.answer != null) {
                            response.answer.filter { it.type == 1 }.map { it.toDnsRecord() }
                        } else {
                            emptyList()
                        }
                    }
                val aaaaRecordsDeferred =
                    async {
                        val response = RetrofitClient.createDnsRecordApiService().getDnsRecords(dnsApiUrl, hostname, AAAA)
                        if (response.answer != null) {
                            response.answer.filter { it.type == 28 }.map { it.toDnsRecord() }
                        } else {
                            emptyList()
                        }
                    }
                val txtRecordsDeferred =
                    async {
                        val response = RetrofitClient.createDnsRecordApiService().getDnsRecords(dnsApiUrl, hostname, TXT)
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
                _dnsUpdateState.value = false
            } catch (uhe: java.net.UnknownHostException) {
                Log.e("MainViewModel", "Network error - Unable to resolve host: ${uhe.message}", uhe)
                _dnsRecordState.value =
                    dnsRecordState.value.copy(
                        hostDnsRecords = dnsRecordState.value.hostDnsRecords - hostId
                    )
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error getting DNS records: ${e.message}", e)

                _dnsRecordState.value =
                    DnsRecordState()
                // _dnsFetchErrorEvent.value = "An unexpected error occurred."
            } finally {
                _dnsUpdateState.value = false // Ensure loading state is always reset
            }
        }
    }

    /**
     * Clears all logs for a specific host.
     * @param lng The ID of the host to clear logs for.
     */
    fun clearLogsForHost(lng: Long) {
        viewModelScope.launch {
            Log.d("MainViewModel", "Clearing logs for host: $lng")
            val logToClear = hostRepository.getAllHostStatusLog()
            logToClear.collect { logs ->
                logs.forEach { log ->
                    if (log.hostId == lng) {
                        hostRepository.deleteHostStatusLog(log)
                    }
                }
            }
        }
    }

    /**
     * Function to check whether network is available
     */
    fun isNetworkAvailable(context: Context): Boolean {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val activeNetwork =
            connectivityManager.getNetworkCapabilities(network) ?: return false
        return when {
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            activeNetwork.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    // TODO: move to separate ViewModel
    private val _logPageSize = MutableStateFlow(10)
    val logPageSize: StateFlow<Int> = _logPageSize

    fun loadMoreLogs() {
        _logPageSize.value += 10
    }

    fun resetLogPageSize() {
        _logPageSize.value = 10
    }

    fun getHostStatusById(id: Long): StateFlow<HostStatus> =
        hostStatusById
            .map { it[id] ?: HostStatus(id = id) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                HostStatus(id = id)
            )
}

data class UpdateState(
    val loading: Boolean = false,
    val error: String? = null,
    val response: String? = null,
    val ip: String? = null,
    val ipv6: String? = null,
    val id: Long = 0,
)

data class InputState(
    val name: String = "",
    val domain: String = "",
    val secret: String = "",
    val username: String = "",
    val url: String = "",
    val ipv4: Boolean = true,
    val ipv6: Boolean = false,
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
