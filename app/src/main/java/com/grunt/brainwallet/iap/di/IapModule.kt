package com.grunt.brainwallet.iap.di

import com.grunt.brainwallet.iap.domain.usecase.CheckTrustedLTCNodeEntitlementUseCase
import org.koin.dsl.module

object IapModule {
    val module = module {
        single { CheckTrustedLTCNodeEntitlementUseCase() }
    }
}
