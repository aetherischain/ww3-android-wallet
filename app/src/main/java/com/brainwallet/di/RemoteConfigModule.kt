package com.brainwallet.di

import com.brainwallet.data.repository.FirebaseRemoteConfigRepository
import com.brainwallet.data.repository.HubContentRepository
import com.brainwallet.data.repository.HubContentRepositoryImpl
import com.brainwallet.data.repository.ShopProxyRepository
import com.brainwallet.data.repository.ShopProxyRepositoryImpl
import com.brainwallet.data.source.RemoteConfigSource
import org.koin.dsl.module

val remoteConfigModule = module {
    single<RemoteConfigSource> { FirebaseRemoteConfigRepository(get()) }
    single<HubContentRepository> { HubContentRepositoryImpl(get(), get()) }
    single<ShopProxyRepository> { ShopProxyRepositoryImpl(get(), get()) }
}
