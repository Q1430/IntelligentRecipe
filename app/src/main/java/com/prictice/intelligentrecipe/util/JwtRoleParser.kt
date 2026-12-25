package com.prictice.intelligentrecipe.util

import com.google.gson.JsonElement
import com.google.gson.JsonParser
import java.nio.charset.StandardCharsets
import java.util.Base64

enum class JwtRoleCheckResult {
    ADMIN,
    NON_ADMIN,
    UNKNOWN
}

/**
 * 解析 JWT Access Token 的 Payload 声明以判定是否为管理员角色（ADMIN / ROLE_ADMIN）。
 * 兼容 Spring Security 常见的 `role`、`roles`、`authorities`、`scope` 声明格式。
 */
object JwtRoleParser {

    fun parseRole(accessToken: String?): JwtRoleCheckResult {
        if (accessToken.isNullOrBlank()) return JwtRoleCheckResult.UNKNOWN
        val parts = accessToken.trim().split(".")
        if (parts.size < 2) return JwtRoleCheckResult.UNKNOWN

        return runCatching {
            val payloadBytes = Base64.getUrlDecoder().decode(padBase64(parts[1]))
            val json = String(payloadBytes, StandardCharsets.UTF_8)
            val obj = JsonParser.parseString(json).asJsonObject

            val extractedRoles = mutableListOf<String>()
            var hasExplicitRoleClaim = false

            listOf("role", "roles", "authorities", "authority", "scope", "scp").forEach { key ->
                val elem = obj.get(key)
                if (elem != null && !elem.isJsonNull) {
                    hasExplicitRoleClaim = true
                    collectRoles(elem, extractedRoles)
                }
            }

            if (!hasExplicitRoleClaim) {
                JwtRoleCheckResult.UNKNOWN
            } else if (extractedRoles.any { isAdminString(it) }) {
                JwtRoleCheckResult.ADMIN
            } else {
                JwtRoleCheckResult.NON_ADMIN
            }
        }.getOrDefault(JwtRoleCheckResult.UNKNOWN)
    }

    fun isAdminString(role: String?): Boolean {
        val normalized = role?.trim()?.uppercase() ?: return false
        return normalized == "ADMIN" || normalized == "ROLE_ADMIN"
    }

    private fun collectRoles(element: JsonElement, out: MutableList<String>) {
        when {
            element.isJsonPrimitive -> {
                element.asString
                    .split(",", " ", ";")
                    .map { it.trim() }
                    .filter { it.isNotEmpty() }
                    .forEach { out.add(it) }
            }
            element.isJsonArray -> {
                element.asJsonArray.forEach { item -> collectRoles(item, out) }
            }
            element.isJsonObject -> {
                val obj = element.asJsonObject
                obj.get("authority")?.takeIf { it.isJsonPrimitive }?.asString?.let { out.add(it) }
                obj.get("role")?.takeIf { it.isJsonPrimitive }?.asString?.let { out.add(it) }
            }
        }
    }

    private fun padBase64(input: String): String {
        val rem = input.length % 4
        return if (rem == 0) input else input + "=".repeat(4 - rem)
    }
}
