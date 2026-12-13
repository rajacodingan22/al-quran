package com.example.data.remote

import com.example.data.model.EquranSurahDetailResponse
import com.example.data.model.EquranSurahListResponse
import com.example.data.model.EquranTafsirResponse
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

interface EquranApiService {
    @GET("surat")
    suspend fun getAllSurahs(): EquranSurahListResponse

    @GET("surat/{nomor}")
    suspend fun getSurahDetail(@Path("nomor") surahNumber: Int): EquranSurahDetailResponse

    @GET("tafsir/{nomor}")
    suspend fun getSurahTafsir(@Path("nomor") surahNumber: Int): EquranTafsirResponse

    companion object {
        private const val BASE_URL = "https://equran.id/api/v2/"

        fun create(): EquranApiService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build()

            val moshi = Moshi.Builder()
                .addLast(KotlinJsonAdapterFactory())
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(EquranApiService::class.java)
        }
    }
}
