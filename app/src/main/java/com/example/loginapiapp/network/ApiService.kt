package com.example.loginapiapp.network

import com.example.loginapiapp.model.BaseResponse
import com.example.loginapiapp.model.EditPasienRequest // Import Baru
import com.example.loginapiapp.model.LoginRequest
import com.example.loginapiapp.model.LoginResponse
import com.example.loginapiapp.model.PasienRequest
import com.example.loginapiapp.model.PasienResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT // Import Baru
import retrofit2.http.Path

interface ApiService {
    @POST("login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("pasien")
    suspend fun getPasien(@Header("Authorization") token: String): Response<PasienResponse>

    @POST("pasien")
    suspend fun addPasien(
        @Header("Authorization") token: String,
        @Body request: PasienRequest
    ): Response<BaseResponse>

    @DELETE("pasien/{id}")
    suspend fun deletePasien(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<BaseResponse>

    @PUT("pasien/{id}")
    suspend fun updatePasien(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: EditPasienRequest
    ): Response<BaseResponse>
}