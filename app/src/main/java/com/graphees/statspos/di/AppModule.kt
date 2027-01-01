package com.graphees.statspos.di

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import com.graphees.statspos.utils.DB
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Qualifier
import javax.inject.Singleton


@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class MainApi

@Module
@InstallIn(SingletonComponent::class)
object AppModule{

    val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            val shop = DB.API.toHttpUrlOrNull()

            // The token belongs to the server of the shop.
            // An offline shop also uses the main server, which does not know this token
            val isShopServer = request.url.host == shop?.host && request.url.port == shop.port

            if (DB.token.isNotEmpty() && isShopServer)
                chain.proceed(
                    request.newBuilder()
                        .header("Authorization", "Bearer ${DB.token}")
                        .build()
                )
            else
                chain.proceed(request)
        }
        .build()

    @MainApi
    @Provides
    @Singleton
    fun provideRetrofitMainApi(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(DB.MAIN_HOST+"/api/")
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(): Retrofit {
        return Retrofit.Builder()
            .baseUrl(DB.API)
            .addConverterFactory(GsonConverterFactory.create())
            .client(client)
            .build()
    }

    @Singleton
    @Provides
    fun providePreferencesDataStore(@ApplicationContext context: Context): DataStore<Preferences> {
        return PreferenceDataStoreFactory.create(
            scope = CoroutineScope(Dispatchers.IO + SupervisorJob()), // Optional: provide a custom scope
            produceFile = { context.preferencesDataStoreFile("prefs") }
        )
    }
}