package com.graphees.statspos.data.remote.main

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ClientsApi {
    @POST("clients/clientLogin")
    suspend fun clientLogin(@Body body: JsonObject): Response<JsonObject>

    @POST("clients/clientSignup")
    suspend fun clientSignup(@Body body: JsonObject): Response<JsonObject>

    @POST("clients/isClientContactExists")
    suspend fun isClientContactExists(@Body body: JsonObject): Response<JsonObject>

    @POST("clients/getBranches")
    suspend fun getBranches(@Body body: JsonObject): Response<JsonObject>

    @POST("clients/getClientData")
    suspend fun getClientData(@Body body: JsonObject): Response<JsonObject>

    @POST("clients/updateFCMToken")
    suspend fun updateFCMToken(@Body body: JsonObject): Response<JsonObject>

    @POST("clients/cancelAppSubscription")
    suspend fun cancelAppSubscription(@Body body: JsonObject): Response<JsonObject>
}