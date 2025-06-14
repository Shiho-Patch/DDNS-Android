package xyz.philei.ddnsupdater.util

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import xyz.philei.ddnsupdater.data.repository.HostRepository

class UpdateWorker(
    context: Context,
    workerParams: WorkerParameters,
    private val hostRepository: HostRepository,
    private val updateService: UpdateService,
) : CoroutineWorker(context, workerParams) {
    override suspend fun doWork(): Result =
        withContext(Dispatchers.IO) {
            Log.d("UpdateWorker", "Starting background IP update")
            try {
                val hosts = hostRepository.getAllHosts().first()
                updateService.updateIp(hosts) { hostId, overallResult ->
                    when (overallResult.isSuccess) {
                        true -> Log.d("UpdateWorker",
                            "Successfully updated IP for host $hostId: ${overallResult.getOrNull()}")
                        false -> Log.e("UpdateWorker",
                            "Error updating IP for host $hostId: ${overallResult.exceptionOrNull()?.message}")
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
