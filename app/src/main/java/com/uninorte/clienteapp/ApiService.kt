package com.uninorte.clienteapp

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface ApiService {

    // ====== requerimiento 1 ======
    @Multipart
    @POST(".")
    fun enviarClienteConFotos(
        @Part("cliente") clienteJson: RequestBody,
        @Part fotoCasa1: MultipartBody.Part,
        @Part fotoCasa2: MultipartBody.Part,
        @Part fotoCasa3: MultipartBody.Part
    ): Call<Void>

    // ====== requerimiento 2 (zip) ======
    @Multipart
    @POST(".")
    fun enviarZipCliente(
        @Part("ci") ci: RequestBody,
        @Part archivoZip: MultipartBody.Part
    ): Call<Void>

    @POST(".")
    fun enviarLogsAlServidor(
        @retrofit2.http.Body logsJson: RequestBody
    ): Call<Void>

}
