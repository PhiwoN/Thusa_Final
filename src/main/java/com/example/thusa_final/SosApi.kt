package com.example.thusa_final

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.POST

interface SosApi {
    @POST("sos")
    fun sendSOS(@Body sosRequest: SOSTransmitRequest): Call<Void>
}