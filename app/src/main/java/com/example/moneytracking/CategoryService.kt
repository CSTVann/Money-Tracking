package com.example.moneytracking

import retrofit2.Call
import retrofit2.http.GET
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.DELETE
import retrofit2.Response




interface CategoryService {
    @GET("categories.php")
    fun getCategories(): Call<List<Category>>

    @POST("categories.php")
    fun createCategory(@Body category: Category): Call<Void>

    @DELETE("categories.php")
    suspend fun deleteCategory(@Query("id") categoryId: Int): Response<Void>

    @PUT("categories.php")
    suspend fun updateCategory(
        @Query("id") id: Int, // Use @Query for the `id` query parameter
        @Body updatedCategory: Map<String, String> // Include the updated data in the body
    ): Response<Unit>

}
