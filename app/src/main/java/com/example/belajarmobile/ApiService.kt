package com.example.belajarmobile

import retrofit2.http.GET

interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<User>

    @GET("quotes")
    suspend fun getQuotes(): QuotesResponse
}