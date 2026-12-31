package com.personal.tiktokdl.data

import android.webkit.CookieManager
import com.personal.tiktokdl.domain.Platform
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class SessionStore {
    private class LoginSite(
        val loginUrl: String,
        val cookieUrl: String,
        val cookieDomain: String,
        val sessionCookies: Set<String>,
    )

    private val sites = linkedMapOf(
        Platform.INSTAGRAM to LoginSite("https://www.instagram.com/accounts/login/", "https://www.instagram.com/", ".instagram.com", setOf("sessionid")),
        Platform.FACEBOOK to LoginSite("https://m.facebook.com/login/", "https://www.facebook.com/", ".facebook.com", setOf("c_user", "xs")),
        Platform.X to LoginSite("https://x.com/i/flow/login", "https://x.com/", ".x.com", setOf("auth_token")),
        Platform.REDDIT to LoginSite("https://www.reddit.com/login/", "https://www.reddit.com/", ".reddit.com", setOf("reddit_session")),
        Platform.TIKTOK to LoginSite("https://www.tiktok.com/login", "https://www.tiktok.com/", ".tiktok.com", setOf("sessionid")),
        Platform.VIMEO to LoginSite("https://vimeo.com/log_in", "https://vimeo.com/", ".vimeo.com", setOf("vimeo")),
    )

    val platforms: Set<Platform> = sites.keys

    fun loginUrl(platform: Platform): String = sites.getValue(platform).loginUrl

    fun hasSession(platform: Platform): Boolean {
        val site = sites[platform] ?: return false
        return hasSession(site, cookies(site))
    }

    suspend fun cookieJar(platform: Platform): String? = withContext(Dispatchers.Main.immediate) {
        val site = sites[platform] ?: return@withContext null
        val cookies = cookies(site)
        if (!hasSession(site, cookies)) return@withContext null
        buildString {
            append("# Netscape HTTP Cookie File\n")
            cookies.forEach { (name, value) ->
                append("${site.cookieDomain}\tTRUE\t/\tTRUE\t0\t$name\t$value\n")
            }
        }
    }

    fun signOut(platform: Platform) {
        val site = sites[platform] ?: return
        val manager = CookieManager.getInstance()
        for (name in cookies(site).keys + site.sessionCookies) {
            val expired = "$name=; Max-Age=0; Path=/; Secure"
            manager.setCookie(site.cookieUrl, expired)
            manager.setCookie(site.cookieUrl, "$expired; Domain=${site.cookieDomain}")
        }
        persist()
    }

    // The WebView writes cookies to disk late: without this, closing the app right after signing in loses the session.
    fun persist() {
        CookieManager.getInstance().flush()
    }

    private fun hasSession(site: LoginSite, cookies: Map<String, String>): Boolean =
        site.sessionCookies.all { !cookies[it].isNullOrBlank() }

    private fun cookies(site: LoginSite): Map<String, String> =
        CookieManager.getInstance().getCookie(site.cookieUrl).orEmpty()
            .split(';')
            .mapNotNull { cookie ->
                val pair = cookie.trim().split('=', limit = 2)
                if (pair.size == 2 && pair[0].isNotBlank()) pair[0] to pair[1] else null
            }
            .toMap()
}
