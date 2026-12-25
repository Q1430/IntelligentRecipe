package com.prictice.intelligentrecipe.data.remote.api

import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AdminIngredientUpsertRequest
import com.prictice.intelligentrecipe.data.remote.dto.AdminOverviewStatsDto
import com.prictice.intelligentrecipe.data.remote.dto.AdminReportDto
import com.prictice.intelligentrecipe.data.remote.dto.AdminUserDto
import com.prictice.intelligentrecipe.data.remote.dto.CreateSensitiveWordRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.HandleReportRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import com.prictice.intelligentrecipe.data.remote.dto.PageResponse
import com.prictice.intelligentrecipe.data.remote.dto.SensitiveWordDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * 管理后台模块（/api/admin 全 12 个接口，服务端受 PreAuthorize hasRole('ADMIN') 保护）
 */
interface AdminApi {

    // 19.1 数据与 AI 消耗总览看板
    @GET("api/admin/stats/overview")
    suspend fun getOverviewStats(): ApiResponse<AdminOverviewStatsDto>

    // 19.2 分页查询用户列表
    @GET("api/admin/users")
    suspend fun getUsers(
        @Query("keyword") keyword: String? = null,
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<AdminUserDto>>

    // 19.3 封禁或解封用户账号
    @PUT("api/admin/users/{id}/status")
    suspend fun updateUserStatus(
        @Path("id") userId: Long,
        @Query("status") status: String
    ): ApiResponse<Unit?>

    // 19.4 审核或下架菜谱
    @PUT("api/admin/recipes/{id}/status")
    suspend fun updateRecipeStatus(
        @Path("id") recipeId: Long,
        @Query("status") status: String
    ): ApiResponse<Unit?>

    // 19.5 新增食材字典条目
    @POST("api/admin/ingredients")
    suspend fun createIngredient(
        @Body request: AdminIngredientUpsertRequest
    ): ApiResponse<IngredientDto>

    // 19.6 修改食材字典条目
    @PUT("api/admin/ingredients/{id}")
    suspend fun updateIngredient(
        @Path("id") ingredientId: Long,
        @Body request: AdminIngredientUpsertRequest
    ): ApiResponse<Unit?>

    // 19.7 删除食材字典条目
    @DELETE("api/admin/ingredients/{id}")
    suspend fun deleteIngredient(
        @Path("id") ingredientId: Long
    ): ApiResponse<Unit?>

    // 19.8 分页查看举报工单列表
    @GET("api/admin/reports")
    suspend fun getReports(
        @Query("status") status: String? = null,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 20
    ): ApiResponse<PageResponse<AdminReportDto>>

    // 19.9 审核处理举报工单
    @PUT("api/admin/reports/{id}/handle")
    suspend fun handleReport(
        @Path("id") reportId: Long,
        @Body request: HandleReportRequestDto
    ): ApiResponse<Unit?>

    // 19.10 获取全部敏感词词库
    @GET("api/admin/sensitive-words")
    suspend fun getSensitiveWords(): ApiResponse<List<SensitiveWordDto>>

    // 19.11 新增敏感词
    @POST("api/admin/sensitive-words")
    suspend fun createSensitiveWord(
        @Body request: CreateSensitiveWordRequestDto
    ): ApiResponse<SensitiveWordDto>

    // 19.12 删除敏感词
    @DELETE("api/admin/sensitive-words/{id}")
    suspend fun deleteSensitiveWord(
        @Path("id") wordId: Long
    ): ApiResponse<Unit?>
}
