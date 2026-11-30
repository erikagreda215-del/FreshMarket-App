package com.example.freshmarketapp.network

object ApiClient {
    // B sustituirá esto por Retrofit apuntando a http://10.0.2.2/freshmarket_api/
    val api: ApiService = FakeApiService()
}