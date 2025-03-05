package xyz.philei.ddnsupdater

import android.app.Application
import android.content.Context
import org.kodein.di.DI
import org.kodein.di.DIAware
import org.kodein.di.bindSingleton
import xyz.philei.ddnsupdater.di.DatabaseModule
import xyz.philei.ddnsupdater.di.RepositoryModule
import xyz.philei.ddnsupdater.di.UpdateServiceModule
import xyz.philei.ddnsupdater.di.ViewModelModule
import xyz.philei.ddnsupdater.util.scheduleIpUpdateWorker

class DdnsApp :
    Application(),
    DIAware {
    override val di by DI.lazy {
        bindSingleton<Context> { this@DdnsApp }
        import(DatabaseModule.module)
        import(RepositoryModule.module)
        import(ViewModelModule.module)
        import(UpdateServiceModule.module)
    }

    override fun onCreate() {
        super.onCreate()
        scheduleIpUpdateWorker(this)
    }
}
