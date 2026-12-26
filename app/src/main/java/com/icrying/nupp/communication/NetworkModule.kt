package com.icrying.nupp.communication

import android.content.Context
import com.icrying.nupp.communication.auth.AuthInterceptor
import com.icrying.nupp.communication.auth.StudentApi
import com.icrying.nupp.communication.auth.TokenManager
import com.icrying.nupp.communication.storage.ProfileStorage
import com.icrying.nupp.communication.storage.ScheduleStorage
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.util.concurrent.TimeUnit

object NetworkModule {
    private const val BASE_URL = "https://api.portal.nupp.edu.ua/"

    lateinit var tokenManager: TokenManager
    lateinit var profileStorage: ProfileStorage
    lateinit var scheduleStorage: ScheduleStorage
    fun init(context: Context) {
        if (!::tokenManager.isInitialized) {
            val prefs =
                context.applicationContext.getSharedPreferences("auth_token", Context.MODE_PRIVATE)
            tokenManager = TokenManager(prefs)
        }
        if (!::profileStorage.isInitialized) {
            profileStorage = ProfileStorage(context)
        }
        if (!::scheduleStorage.isInitialized) {
            scheduleStorage = ScheduleStorage(context)
        }

    }

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val loggingInterceptor = HttpLoggingInterceptor().apply {
        // BODY покаже все: метод, URL, заголовки, JSON-запит і JSON-відповідь
        level = HttpLoggingInterceptor.Level.BODY
    }

    val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .addInterceptor(AuthInterceptor(tokenProvider = { tokenManager.getAccessToken() }, appKey = "434fd4g45ggf4yh5u906723dsf4"))
        .addInterceptor(loggingInterceptor)
        .build()
    val retrofit: Retrofit by lazy {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    val studentApi: StudentApi by lazy {
        createApi(StudentApi::class.java)
    }
    val scheduleApi: ScheduleApi by lazy {
        createApi(ScheduleApi::class.java)
    }

    fun <T> createApi(service: Class<T>): T = retrofit.create(service)
}