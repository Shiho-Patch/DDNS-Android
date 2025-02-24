package xyz.philei.ddnsupdater.ui.tools

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import org.koin.android.annotation.KoinViewModel
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.repository.HostRepository

@KoinViewModel
class ToolsViewModel
    constructor(
        private val hostRepository: HostRepository,
    ) : ViewModel() {
        var getAllStatus: Flow<List<HostStatus>> = hostRepository.getAllHostStatus()

        suspend fun deleteStatus(status: HostStatus) = hostRepository.deleteHostStatus(status)
    }
