package com.prictice.intelligentrecipe.data.remote.interceptor

import com.prictice.intelligentrecipe.data.remote.api.AuthRefreshApi
import dagger.Lazy
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 服务端时钟校准管理器：
 * - 通过免签公开接口 GET /api/auth/server-time 计算本机与服务端的时钟偏移量（含半 RTT 补偿）
 * - 使用 dagger.Lazy<AuthRefreshApi> 避免与 BaseOkHttpClient 产生循环依赖
 */
@Singleton
class ServerClockManager internal constructor(
    private val serverTimeFetcher: () -> Long?,
    private val localTimeProvider: () -> Long
) {
    @Inject
    constructor(authRefreshApiLazy: Lazy<AuthRefreshApi>) : this(
        serverTimeFetcher = {
            try {
                val resp = authRefreshApiLazy.get().getServerTimeCall().execute()
                val body = resp.body()
                if (resp.isSuccessful && body?.code == 200) body.data?.timestampMs else null
            } catch (_: Exception) {
                null
            }
        },
        localTimeProvider = { System.currentTimeMillis() }
    )

    private val clockOffsetMs = AtomicLong(0L)
    private val synced = AtomicBoolean(false)
    private val syncLock = Any()

    fun currentTimestampMs(): Long = localTimeProvider() + clockOffsetMs.get()

    fun currentOffsetMs(): Long = clockOffsetMs.get()

    fun isSynced(): Boolean = synced.get()

    /**
     * 首次签名请求前懒加载校时；若服务端暂时不可达不抛出异常，降级使用本地 UTC 时间
     */
    fun ensureSyncedIfNeeded() {
        if (synced.get()) return
        synchronized(syncLock) {
            if (synced.get()) return
            syncInternal()
        }
    }

    /**
     * 强制重新与服务端校时（如检测到 403 时间戳漂移时）
     */
    fun forceSync(): Boolean {
        synchronized(syncLock) {
            return syncInternal()
        }
    }

    private fun syncInternal(): Boolean {
        val beforeMs = localTimeProvider()
        val serverMs = runCatching { serverTimeFetcher() }.getOrNull() ?: return false
        val afterMs = localTimeProvider()
        val midpointMs = beforeMs + ((afterMs - beforeMs).coerceAtLeast(0L) / 2L)
        clockOffsetMs.set(serverMs - midpointMs)
        synced.set(true)
        return true
    }
}
