package com.example.mam_jetz.sipeka.data.api

import com.example.mam_jetz.sipeka.data.model.PanenModel
import com.example.mam_jetz.sipeka.data.model.PremiApiModel
import com.example.mam_jetz.sipeka.data.model.UserModel
import retrofit2.Response
import retrofit2.http.*

interface SupabaseApiService {

    // ==================== 1. USERS (REGISTER & LOGIN) ====================
    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @POST("users")
    suspend fun registerUser(@Body user: UserModel): Response<List<UserModel>>

    @Headers("Accept-Profile: mobile")
    @GET("users")
    suspend fun loginUser(
        @Query("email") emailFilter: String,       // format: "eq.email@domain.com"
        @Query("password") passwordFilter: String  // format: "eq.123456"
    ): Response<List<UserModel>>

    // ==================== 2. PANEN (CRUD LENGKAP 1) ====================
    @Headers("Accept-Profile: mobile")
    @GET("panen?order=id.desc")
    suspend fun getAllPanen(): Response<List<PanenModel>>

    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @POST("panen")
    suspend fun insertPanen(@Body panen: PanenModel): Response<List<PanenModel>>

    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @PATCH("panen")
    suspend fun updatePanen(
        @Query("id") idFilter: String,             // format: "eq.1"
        @Body panen: PanenModel
    ): Response<List<PanenModel>>

    @Headers("Content-Profile: mobile")
    @DELETE("panen")
    suspend fun deletePanen(
        @Query("id") idFilter: String              // format: "eq.1"
    ): Response<Unit>

    // ==================== 3. PREMI (CRUD LENGKAP 2) ====================
    @Headers("Accept-Profile: mobile")
    @GET("premi?order=id.desc")
    suspend fun getAllPremi(): Response<List<PremiApiModel>>

    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @POST("premi")
    suspend fun insertPremi(@Body premi: PremiApiModel): Response<List<PremiApiModel>>

    @Headers("Content-Profile: mobile", "Prefer: return=representation")
    @PATCH("premi")
    suspend fun updatePremi(
        @Query("id") idFilter: String,             // format: "eq.1"
        @Body premi: PremiApiModel
    ): Response<List<PremiApiModel>>

    @Headers("Content-Profile: mobile")
    @DELETE("premi")
    suspend fun deletePremi(
        @Query("id") idFilter: String              // format: "eq.1"
    ): Response<Unit>
}