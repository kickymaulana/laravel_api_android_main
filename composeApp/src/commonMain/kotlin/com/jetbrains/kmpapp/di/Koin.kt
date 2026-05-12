package com.jetbrains.kmpapp.di

import com.russhwolf.settings.Settings
import com.jetbrains.kmpapp.data.*
import com.jetbrains.kmpapp.screens.detail.DetailViewModel
import com.jetbrains.kmpapp.screens.list.ListViewModel
import com.jetbrains.kmpapp.screens.login.LoginViewModel
import com.jetbrains.kmpapp.screens.post.PostViewModel
import com.jetbrains.kmpapp.screens.user.UserViewModel
import io.ktor.client.HttpClient
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.koin.core.context.startKoin
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val dataModule = module {
    single { Settings() }

    single {
        val json = Json { 
            ignoreUnknownKeys = true
            encodeDefaults = true
            isLenient = true
        }
        HttpClient {
            install(ContentNegotiation) {
                json(json)
            }
        }
    }

    single<MuseumApi> { KtorMuseumApi(get()) }
    single<MuseumStorage> { InMemoryMuseumStorage() }
    single {
        MuseumRepository(get(), get()).apply {
            initialize()
        }
    }

    single { AuthApi(get()) }
    single { UserApi(get(), get()) }
    single { UserRepository(get()) }

    single<PostApi> { KtorPostApi(get()) }
    single<PostStorage> { InMemoryPostStorage() }
    single { PostRepository(get(), get()) }
}

val viewModelModule = module {
    factoryOf(::ListViewModel)
    factoryOf(::DetailViewModel)
    factoryOf(::PostViewModel)
    factoryOf(::LoginViewModel)
    factoryOf(::UserViewModel)
}

fun initKoin() {
    startKoin {
        modules(dataModule, viewModelModule)
    }
}
