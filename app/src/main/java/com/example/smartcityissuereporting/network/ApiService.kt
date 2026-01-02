package com.example.smartcityissuereporting.network

import com.example.smartcityissuereporting.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ✅ ADMIN LOGIN
    @POST("/api/admin/login")
    suspend fun adminLogin(
        @Body body: LoginRequest
    ): Response<LoginResponse>


    // ✅ ADD ISSUE (USER)
    @POST("/api/issues")
    suspend fun addIssue(
        @Body issue: Issue
    ): Response<ApiResponse>


    // ✅ GET ALL ISSUES
    @GET("/api/issues/all")
    suspend fun getAllIssues(): Response<List<Issue>>


    // ✅ UPDATE ISSUE STATUS (ADMIN)
    @PUT("/api/issues/status")
    suspend fun updateStatus(
        @Body body: UpdateStatusRequest
    ): Response<ApiResponse>



    // ✅ DELETE ISSUE (ADMIN)
    @DELETE("/api/issues/delete")
    suspend fun deleteIssue(
        @Query("id") issueId: String
    ): Response<ApiResponse>
}
