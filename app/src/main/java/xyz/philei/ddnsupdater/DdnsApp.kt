package xyz.philei.ddnsupdater

import android.app.Application
import org.kodein.di.DI
import org.kodein.di.DIAware
import xyz.philei.ddnsupdater.di.DatabaseModule
import xyz.philei.ddnsupdater.di.RepositoryModule
import xyz.philei.ddnsupdater.di.ViewModelModule

class DdnsApp :
    Application(),
    DIAware {
    override val di by DI.lazy {
        import(DatabaseModule.module)
        import(RepositoryModule.module)
        import(ViewModelModule.module)
    }

    override fun onCreate() {
        super.onCreate()
    }
}
