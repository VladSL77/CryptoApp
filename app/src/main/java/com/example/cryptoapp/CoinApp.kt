package com.example.cryptoapp

import android.app.Application
import androidx.work.Configuration
import com.example.cryptoapp.data.workers.RefreshDataWorkerFactory
import com.example.cryptoapp.di.DaggerApplicationComponent
import javax.inject.Inject

/*
Для возможности самостоятельно создавать класс Воркера нам нужно унаследоваться от Configuration.Provider и переопределить
геттер конфигурации workManagerConfiguration.
Но и это не всё. Надо запретить системе попытку создать Воркер самостоятельно.
Для этого танцы с бубном в манифесте (см. файл манифеста).
 */
class CoinApp : Application(), Configuration.Provider {

    // Всё ради передачи дополнительных параметров в Воркер чз Даггер
    @Inject
    lateinit var refreshDataWorkerFactory: RefreshDataWorkerFactory

    val component by lazy {
        DaggerApplicationComponent.factory()
            .create(this)
    }

    /*
    Именно тут мы инжектим зависимости для нашего класса Воркера, используя при этом фабрику
     */
    override fun onCreate() {
        component.inject(this)
        super.onCreate()
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(refreshDataWorkerFactory)
            .build()
}
