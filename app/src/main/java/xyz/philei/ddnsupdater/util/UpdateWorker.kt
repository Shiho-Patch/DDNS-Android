package xyz.philei.ddnsupdater.util

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import xyz.philei.ddnsupdater.data.repository.HostRepository
import kotlin.getValue

class UpdateWorker(
    context: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(context, workerParams),
    KoinComponent {
    private val updateService: UpdateService by inject()
    private val hostRepository: HostRepository by inject()

    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            Log.d("UpdateWorker", "Starting background IP update")
            try {
                val hosts = hostRepository.getAllHosts().first()
                updateService.updateIp(hosts) { result, hostId ->
                    when (result.isSuccess) {
                        true -> Log.d("UpdateWorker", "Successfully updated IP for host $hostId: ${result.getOrNull()}")
                        false -> Log.e("UpdateWorker", "Error updating IP for host $hostId: ${result.exceptionOrNull()?.message}")
                    }
                }
                Log.d("UpdateWorker", "Background IP update completed")
                Result.success()
            } catch (e: Exception) {
                Log.e("UpdateWorker", "Error during background IP update: ${e.message}")
                Result.failure()
            }
        }
}
