package xyz.philei.ddnsupdater.di

import org.kodein.di.DI
import org.kodein.di.bindProvider
import org.kodein.di.instance
import xyz.philei.ddnsupdater.ui.home.MainViewModel

object ViewModelModule {
    val module =
        DI.Module("ViewModelModule") {
            bindProvider {
                MainViewModel(
                    instance(),
                    instance(),
                    instance(),
                    instance()
                )
            }
        }
}
