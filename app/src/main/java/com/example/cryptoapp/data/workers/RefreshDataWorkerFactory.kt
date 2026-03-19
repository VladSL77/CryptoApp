package com.example.cryptoapp.data.workers

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.example.cryptoapp.data.database.CoinInfoDao
import com.example.cryptoapp.data.mappers.CoinMapper
import com.example.cryptoapp.data.network.ApiService
import javax.inject.Inject

/*
Экземпляр этого класса мы создаем сами, поэтому можем передать любые параметры. В переопределении createWorker мы вручную
создаем экземпляр класса RefreshDataWorker.
В классе CoinApp реализуем эту фабрику (см. файл CoinApp.kt)
Однако, в текущей версии (урок 11.17) это не совсем правильная реализация, поскольку в этом случае мы можем создавать ТОЛЬКО
один единственный Воркер (фабрика возвращает только один класс). С этим разберемся позже.
 */
class RefreshDataWorkerFactory @Inject constructor(
    private val coinInfoDao: CoinInfoDao,
    private val apiService: ApiService,
    private val mapper: CoinMapper
) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker {
        return RefreshDataWorker(
            appContext,
            workerParameters,
            coinInfoDao,
            apiService,
            mapper
        )
    }
}
