package com.example.expencetracker

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// 1. Data class
data class Expense(val item: String, val amount: Int)

// 2. API interface
interface ApiService {
    @POST("expenses/")   // 👈 change "expenses/" to your Django endpoint
    suspend fun addExpense(@Body expense: Expense): Expense
}

// 3. Retrofit client
object ApiClient {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://veg-tracker-backend.onrender.com/")  // 👈 replace with your actual backend URL
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: ApiService = retrofit.create(ApiService::class.java)
}
