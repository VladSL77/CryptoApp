package com.example.cryptoapp.data.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkerParameters
import com.example.cryptoapp.data.database.CoinInfoDao
import com.example.cryptoapp.data.mappers.CoinMapper
import com.example.cryptoapp.data.network.ApiService
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import kotlinx.coroutines.delay

/*
В обычном случае система создает экземпляр класса Воркер сама, где по умолчанию используются только параметры context и params.
Но если нам необходимо передать больше параметров, то система его создать не сможет. В этом случае придется создавать вручную чз
RefreshDataWorkerFactory (см. класс)
UPD since lesson 11.19: теперь у нас нет класса RefreshDataWorkerFactory, поскольку у нас теперь универсальная фабрика для
создания различных воркеров. См.
 */

class RefreshDataWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val coinInfoDao: CoinInfoDao,
    private val apiService: ApiService,
    private val mapper: CoinMapper
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        // В комментариях: бесконечный цикл - плохая практика для фоновых сервисов.
        // Вроде, есть какой-то PeriodicWork. Разобраться.
        while (true) {
            try {
                val topCoins = apiService.getTopCoinsInfo(limit = 50)
                val fSyms = mapper.mapNamesListToString(topCoins)
                val jsonContainer = apiService.getFullPriceList(fSyms = fSyms)
                val coinInfoDtoList = mapper.mapJsonContainerToListCoinInfo(jsonContainer)
                val dbModelList = coinInfoDtoList.map {
                    mapper.mapDtoToDbModel(it)
                }
                coinInfoDao.insertCoinInfoList(dbModelList)
            } catch (_: Exception) {
                // это на случай, если у нас нет интернета, а мы туда лезем - получаем ошибку. Но обрабатывать её не обязательно.
                // За счет delay чз 10 сек мы снова попытаемся загрузить данные. И так бесконечно.
            }
            delay(DEFAULT_LOAD_DATA_DELAY)
        }
    }

    @AssistedFactory
    interface Factory: ChildWorkerFactory {
        override fun create(context: Context, workerParameters: WorkerParameters): RefreshDataWorker
    }

    companion object {
        private const val DEFAULT_LOAD_DATA_DELAY = 10000L
        const val NAME = "RefreshDataWorker"

        fun makeRequest(): OneTimeWorkRequest {
            return OneTimeWorkRequestBuilder<RefreshDataWorker>().build()
        }
    }
}
