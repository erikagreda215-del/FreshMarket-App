package com.example.freshmarketapp.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // Conexión con el XAMPP del PC a través de adb (no depende del firewall ni de la VPN).
    // Antes de ejecutar la app, en la terminal:  adb reverse tcp:8080 tcp:80
    // Alternativa sin adb: "http://10.0.2.2/freshmarket_api/" (emulador) o la IP local del PC (móvil real).
    private const val BASE_URL = "http://localhost:8080/freshmarket_api/"

    // true = datos de prueba sin servidor (FakeApiService); false = API PHP real
    private const val USAR_API_FALSA = false

    val api: ApiService =
        if (USAR_API_FALSA) {
            FakeApiService()
        } else {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create()) // JSON <-> clases de model
                .build()
                .create(ApiService::class.java)
        }
}
