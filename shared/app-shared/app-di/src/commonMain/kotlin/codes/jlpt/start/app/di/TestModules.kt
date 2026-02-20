package codes.jlpt.start.app.di

import codes.jlpt.start.core.storage.TokenStore
import codes.jlpt.start.core.storage.impl.InMemoryTokenStore
import org.koin.core.module.Module
import org.koin.dsl.module

fun testModules(): List<Module> = listOf(
    module {
        single<TokenStore> { InMemoryTokenStore() }
    },
)
