package xyz.philei.ddnsupdater.util

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import xyz.philei.ddnsupdater.data.repository.HostRepository

class UpdateWorkerFactory(
    private val hostRepository: HostRepository,
    private val updateService: UpdateService
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? {
        return when (workerClassName) {
            UpdateWorker::class.java.name -> {
                UpdateWorker(appContext, workerParameters, hostRepository, updateService)
            }
            else ->
                null
        }
    }
}