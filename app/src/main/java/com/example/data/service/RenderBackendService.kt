package com.example.data.service

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.*

data class RenderHealthResponse(
    val status: String?,
    val message: String?
)

data class RenderTicketPayload(
    val ticketId: String,
    val orderId: String,
    val requesterName: String,
    val status: String,
    val category: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String?,
    val success: Boolean?,
    val message: String?,
    val agentName: String?,
    val role: String?
)

interface RenderBackendApi {
    @GET("/")
    suspend fun checkHealth(): RenderHealthResponse

    @POST("/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @POST("/api/login")
    suspend fun apiLogin(@Body request: LoginRequest): LoginResponse

    @GET("/tickets")
    suspend fun getTickets(): List<RenderTicketPayload>

    @POST("/tickets")
    suspend fun createTicket(@Body payload: RenderTicketPayload): RenderTicketPayload
}

object RenderNetworkClient {
    private const val BASE_URL = "https://r4-r729.onrender.com/"

    private val logger = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logger)
        .build()

    val api: RenderBackendApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
            .create(RenderBackendApi::class.java)
    }
}
