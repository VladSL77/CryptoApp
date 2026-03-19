package com.example.cryptoapp.di

import android.app.Application
import com.example.cryptoapp.CoinApp
import com.example.cryptoapp.presentation.CoinDetailFragment
import com.example.cryptoapp.presentation.CoinPriceListActivity
import dagger.BindsInstance
import dagger.Component

@ApplicationScope
@Component(modules = [DataModule::class, ViewModelModule::class, WorkerModule::class])
interface ApplicationComponent {

    fun inject(activity: CoinPriceListActivity)

    fun inject(fragment: CoinDetailFragment)

    /*
    этот inject необходим для создания собственного Воркера с дополнительными параметрами.
    Вызываем непосредственно в CoinApp.kt
     */
    fun inject(application: CoinApp)

    @Component.Factory
    interface ApplicationComponentFactory {

        fun create(
            @BindsInstance
            application: Application
        ): ApplicationComponent
    }
}