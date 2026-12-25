package com.prictice.intelligentrecipe.data.repository

import com.prictice.intelligentrecipe.data.local.TokenManager
import com.prictice.intelligentrecipe.data.local.dao.IngredientDao
import com.prictice.intelligentrecipe.data.local.entity.IngredientEntity
import com.prictice.intelligentrecipe.data.remote.api.AdminApi
import com.prictice.intelligentrecipe.data.remote.api.IngredientApi
import com.prictice.intelligentrecipe.data.remote.common.ApiResponse
import com.prictice.intelligentrecipe.data.remote.dto.AdminOverviewStatsDto
import com.prictice.intelligentrecipe.data.remote.dto.HandleReportRequestDto
import com.prictice.intelligentrecipe.data.remote.dto.IngredientDto
import com.prictice.intelligentrecipe.data.remote.dto.SensitiveWordDto
import com.prictice.intelligentrecipe.util.JwtRoleCheckResult
import com.prictice.intelligentrecipe.util.JwtRoleParser
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.nio.charset.StandardCharsets
import java.util.Base64

class M4AdminAndCacheTest {

    private fun buildFakeJwt(payloadJson: String): String {
        val enc = Base64.getUrlEncoder().withoutPadding()
        val header = enc.encodeToString("""{"alg":"HS256","typ":"JWT"}""".toByteArray(StandardCharsets.UTF_8))
        val payload = enc.encodeToString(payloadJson.toByteArray(StandardCharsets.UTF_8))
        return "$header.$payload.signature"
    }

    @Test
    fun `JwtRoleParser accurately identifies admin, non-admin, and unknown payloads`() {
        val adminJwt = buildFakeJwt("""{"sub":"admin","role":"ROLE_ADMIN"}""")
        val rolesArrayJwt = buildFakeJwt("""{"sub":"admin2","authorities":["ROLE_USER","ADMIN"]}""")
        val userJwt = buildFakeJwt("""{"sub":"chef","role":"USER"}""")
        val noRoleJwt = buildFakeJwt("""{"sub":"chef","type":"access"}""")

        assertEquals(JwtRoleCheckResult.ADMIN, JwtRoleParser.parseRole(adminJwt))
        assertEquals(JwtRoleCheckResult.ADMIN, JwtRoleParser.parseRole(rolesArrayJwt))
        assertEquals(JwtRoleCheckResult.NON_ADMIN, JwtRoleParser.parseRole(userJwt))
        assertEquals(JwtRoleCheckResult.UNKNOWN, JwtRoleParser.parseRole(noRoleJwt))
        assertEquals(JwtRoleCheckResult.UNKNOWN, JwtRoleParser.parseRole("not-a-jwt"))
        assertEquals(JwtRoleCheckResult.UNKNOWN, JwtRoleParser.parseRole(null))
    }

    @Test
    fun `AdminRepository checkIsAdmin enforces strict admin-only gating across all 3 tiers`() = runTest {
        val adminApi = mockk<AdminApi>()
        val tokenManager = mockk<TokenManager>()
        val ingredientDao = mockk<IngredientDao>(relaxed = true)
        val repo = AdminRepositoryImpl(adminApi, tokenManager, ingredientDao)

        // 1. 游客（无会话）必定返回 false，且不请求接口
        every { tokenManager.hasSessionSync() } returns false
        assertFalse(repo.checkIsAdmin(profileRole = "ADMIN"))

        // 2. 登录用户：profileRole 显式返回 USER -> false
        every { tokenManager.hasSessionSync() } returns true
        assertFalse(repo.checkIsAdmin(profileRole = "USER"))
        assertTrue(repo.checkIsAdmin(profileRole = "ROLE_ADMIN"))

        // 3. profileRole 为空时解析 JWT：USER -> 直接返回 false，不触发服务端探测
        every { tokenManager.getAccessTokenSync() } returns buildFakeJwt("""{"sub":"u1","role":"USER"}""")
        assertFalse(repo.checkIsAdmin(profileRole = null))
        coVerify(exactly = 0) { adminApi.getOverviewStats() }

        // 4. JWT 也不含 role 字段时，向服务端 /api/admin/stats/overview 权威探测
        every { tokenManager.getAccessTokenSync() } returns buildFakeJwt("""{"sub":"u2","type":"access"}""")
        coEvery { adminApi.getOverviewStats() } returns ApiResponse(code = 403, message = "权限不足", data = null)
        assertFalse(repo.checkIsAdmin(profileRole = null))

        coEvery { adminApi.getOverviewStats() } returns ApiResponse(code = 200, data = AdminOverviewStatsDto(totalUsers = 10))
        assertTrue(repo.checkIsAdmin(profileRole = null))
    }

    @Test
    fun `AdminRepository handles report cascade, sensitive words, and clears Room ingredient cache`() = runTest {
        val adminApi = mockk<AdminApi>()
        val tokenManager = mockk<TokenManager>()
        val ingredientDao = mockk<IngredientDao>(relaxed = true)
        val repo = AdminRepositoryImpl(adminApi, tokenManager, ingredientDao)

        val handleSlot = slot<HandleReportRequestDto>()
        coEvery { adminApi.handleReport(15L, capture(handleSlot)) } returns ApiResponse(code = 200, data = null)
        coEvery { adminApi.createSensitiveWord(any()) } returns ApiResponse(
            code = 200,
            data = SensitiveWordDto(id = 3L, word = "违规广告", category = "SPAM", createdAt = "2026-12-25T10:00:00")
        )
        coEvery { adminApi.createIngredient(any()) } returns ApiResponse(
            code = 200,
            data = IngredientDto(id = 201L, name = "迷迭香", category = "香料", imageUrl = null, createdAt = null)
        )

        assertTrue(repo.handleReport(15L, "RESOLVED", "确认违规", removeTarget = true).isSuccess)
        assertEquals("RESOLVED", handleSlot.captured.status)
        assertTrue(handleSlot.captured.removeTarget)

        val word = repo.createSensitiveWord("违规广告", "SPAM").getOrThrow()
        assertEquals("违规广告", word.word)
        assertEquals("SPAM", word.category)

        val createdIng = repo.createIngredient("迷迭香", "香料", null).getOrThrow()
        assertEquals("迷迭香", createdIng.name)
        coVerify(exactly = 1) { ingredientDao.clearAll() }
    }

    @Test
    fun `IngredientRepository uses 24h Room cache and falls back to Room when offline`() = runTest {
        val ingredientApi = mockk<IngredientApi>()
        val ingredientDao = mockk<IngredientDao>(relaxed = true)
        val repo = IngredientRepositoryImpl(ingredientApi, ingredientDao)

        val now = System.currentTimeMillis()
        // 1. 新鲜缓存命中：不触发网络请求
        coEvery { ingredientDao.getLastCachedAt() } returns now - 60_000L
        coEvery { ingredientDao.getAll() } returns listOf(
            IngredientEntity(1L, "番茄", "蔬菜", null, now - 60_000L)
        )

        val cachedRes = repo.getAllIngredients().first()
        assertTrue(cachedRes.isSuccess)
        assertEquals(1, cachedRes.getOrThrow().size)
        assertEquals("番茄", cachedRes.getOrThrow().first().name)
        coVerify(exactly = 0) { ingredientApi.getAllIngredients() }

        // 2. 缓存过期且网络异常：降级兜底返回本地 Room 旧缓存
        coEvery { ingredientDao.getLastCachedAt() } returns now - (IngredientRepositoryImpl.CACHE_TTL_MS + 5_000L)
        coEvery { ingredientApi.getAllIngredients() } throws RuntimeException("offline")

        val offlineRes = repo.getAllIngredients().first()
        assertTrue(offlineRes.isSuccess)
        assertEquals("番茄", offlineRes.getOrThrow().first().name)
    }
}
