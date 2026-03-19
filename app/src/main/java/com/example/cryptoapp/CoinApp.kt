package com.example.cryptoapp

import android.app.Application
import androidx.work.Configuration
import com.example.cryptoapp.data.database.AppDatabase
import com.example.cryptoapp.data.mappers.CoinMapper
import com.example.cryptoapp.data.network.ApiFactory
import com.example.cryptoapp.data.workers.RefreshDataWorkerFactory
import com.example.cryptoapp.di.DaggerApplicationComponent

/*
Для возможности самостоятельно создавать класс Воркера нам нужно унаследоваться от Configuration.Provider и переопределить
геттер конфигурации workManagerConfiguration.
Но и это не всё. Надо запретить системе попытку создать Воркер самостоятельно.
Для этого танцы с бубном в манифесте (см. файл манифеста).
 */
class CoinApp : Application(), Configuration.Provider {

    val component by lazy {
        DaggerApplicationComponent.factory()
            .create(this)
    }

    /*
    Однако, в текущей версии (урок 11.17) это не совсем правильная реализация, поскольку в этом случае мы можем создавать ТОЛЬКО
    один единственный Воркер (фабрика возвращает только один класс). С этим разберемся позже.
     */
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(
                RefreshDataWorkerFactory(
                    AppDatabase.getInstance(this).coinInfoDao(),
                    ApiFactory.apiService,
                    CoinMapper()
                )
            ).build()
}
