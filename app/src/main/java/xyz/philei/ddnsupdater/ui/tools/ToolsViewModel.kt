package xyz.philei.ddnsupdater.ui.tools

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.Graph
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.repository.HostStatusRepository

class ToolsViewModel(
    private val hostStatusRepository: HostStatusRepository = Graph.hostStatusRepository,
) : ViewModel() {
    var getAllStatus: Flow<List<HostStatus>> = hostStatusRepository.getAllHostStatus()

    suspend fun deleteStatus(status: HostStatus) = hostStatusRepository.deleteHostStatus(status)
}
