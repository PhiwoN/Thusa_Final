package com.example.thusa_final

import retrofit2.Call
import retrofit2.http.*

interface UserApi {
    @POST("user")
    fun registerUser(@Body user: User): Call<Void>

    @GET("user/{uid}")
    fun getUser(@Path("uid") uid: String): Call<User>

    @PUT("user/{uid}")
    fun updateUser(@Path("uid") uid: String, @Body user: User): Call<Void>

    @POST("login")
    fun loginUser(@Body loginRequest: LoginRequest): Call<LoginResponse>
}