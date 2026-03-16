package xyz.philei.ddnsupdater.util

import android.graphics.drawable.Icon
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.kodein.di.DIAware
import org.kodein.di.android.closestDI
import org.kodein.di.instance
import xyz.philei.ddnsupdater.R
import xyz.philei.ddnsupdater.data.repository.HostRepository

class UpdateTileService :
    TileService(),
    DIAware {
    override val di by closestDI()
    private val hostRepository: HostRepository by instance()
    private val updateService: UpdateService by instance()

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    override fun onTileAdded() {
        super.onTileAdded()
        val tile = qsTile
        qsTile.subtitle = getString(R.string.qs_subtitle)
        qsTile.state = Tile.STATE_INACTIVE
    }

    override fun onClick() {
        super.onClick()

        val tile = qsTile
        // Indicate the update is in progress
        tile.state = Tile.STATE_ACTIVE
        tile.subtitle = getString(R.string.updating_ips)
        tile.updateTile()

        serviceScope.launch {
            try {
                val hosts = hostRepository.getAllHosts().first()
                if (hosts.isEmpty()) {
                    tile.state = Tile.STATE_INACTIVE
                    tile.updateTile()
                    return@launch
                }

                updateService.updateIp(hosts) { hostId, result ->
                    Log.d("UpdateTileService", "Updated host $hostId: ${result.isSuccess}")
                }

                // Revert to INACTIVE after a short delay to indicate completion
                delay(1000)
                tile.state = Tile.STATE_INACTIVE
                tile.subtitle = getString(R.string.qs_subtitle)
                tile.updateTile()
            } catch (e: Exception) {
                Log.e("UpdateTileService", "Failed to update IPs", e)
                tile.state = Tile.STATE_INACTIVE
                tile.updateTile()
            }
        }
    }
}
