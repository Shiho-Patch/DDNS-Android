package xyz.philei.ddnsupdater.ui.tools

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import xyz.philei.ddnsupdater.Graph
import xyz.philei.ddnsupdater.data.model.HostStatus
import xyz.philei.ddnsupdater.data.repository.HostStatusDao

class ToolsViewModel(
    private val hostStatusDao: HostStatusDao = Graph.hostStatusDao,
) : ViewModel() {
    var getAllStatus: Flow<List<HostStatus>> = hostStatusDao.getAllHostStatus()

    suspend fun deleteStatus(status: HostStatus) = hostStatusDao.deleteHostStatus(status)
}
