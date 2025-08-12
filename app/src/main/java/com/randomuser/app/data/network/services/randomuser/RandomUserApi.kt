package com.randomuser.app.data.network.services.randomuser

import com.randomuser.app.core.constants.ApiConstants
import com.randomuser.app.data.network.services.randomuser.models.RandomUserResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface RandomUserApi {

    @GET("api/")
    suspend fun getUsers(
        @Query("results") results: Int = ApiConstants.DEFAULT_PAGE_SIZE,
        @Query("page") page: Int = ApiConstants.INITIAL_PAGE,
        @Query("seed") seed: String = ApiConstants.DEFAULT_SEED
    ): RandomUserResponse
}
