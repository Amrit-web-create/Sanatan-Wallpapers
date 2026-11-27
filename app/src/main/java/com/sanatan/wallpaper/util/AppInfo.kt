package com.sanatan.wallpaper.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.sanatan.wallpaper.data.model.Wallpaper

object AppInfo {
    /** Link that is sent when a user shares. Works once the app is on Play Store. */
    /** Page hosted on your Cloudflare Pages (file: cloudflare/share.html). Shared links open this page. */
    const val SHARE_PAGE = "https://wallpaper-assets-5l7.pages.dev/share.html"
    const val APP_LINK = "https://play.google.com/store/apps/details?id=com.sanatan.wallpaper"
    /** Change your email here. It is used by Contact Us. */
    const val CONTACT_EMAIL = "theunkhownman999@gmail.com"
    /** Change your name / role here. Shown in Settings and About Us. */
    const val DEVELOPER_NAME = "Amrit Bhardwaj"
    const val DEVELOPER_ROLE = "Software Developer"
}

object ShareUtil {
    private fun message(): String =
        "Beautiful Sanatan wallpapers \uD83D\uDE4F\nDownload the app: " + AppInfo.APP_LINK

    private fun sendIntent(): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, message())
    }

    /** pkg = specific app (WhatsApp / Telegram); null = system share sheet. Falls back to share sheet. */
    fun share(ctx: Context, pkg: String?) {
        try {
            if (pkg != null) {
                ctx.startActivity(sendIntent().setPackage(pkg))
                return
            }
        } catch (e: Exception) {
            // app not installed -> fall through to chooser
        }
        try {
            ctx.startActivity(Intent.createChooser(sendIntent(), "Share via"))
        } catch (e: Exception) {
            Toast.makeText(ctx, "Unable to share", Toast.LENGTH_SHORT).show()
        }
    }

    fun copyLink(ctx: Context) {
        val cm = ctx.getSystemService(ClipboardManager::class.java)
        cm.setPrimaryClip(ClipData.newPlainText("Sanatan Wallpaper", AppInfo.APP_LINK))
        Toast.makeText(ctx, "Link copied", Toast.LENGTH_SHORT).show()
    }

    // ---------- direct image download link sharing ----------

    /** The direct image link; local (bundled) wallpapers have none, so they share the app link. */
    fun linkFor(w: Wallpaper): String =
        if (w.url.startsWith("http", ignoreCase = true)) w.url else AppInfo.APP_LINK

    /** One link for one or many wallpapers: opens a page with the image(s) and a Download button. */
    fun shareLinkFor(ws: List<Wallpaper>): String {
        val urls = ws.map { it.url }.filter { it.startsWith("http", ignoreCase = true) }
        if (urls.isEmpty()) return AppInfo.APP_LINK
        val q = urls.joinToString("&") { "i=" + java.net.URLEncoder.encode(it, "UTF-8") }
        return AppInfo.SHARE_PAGE + "?" + q
    }

    private fun textIntent(text: String): Intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }

    /** Tries each package in order; falls back to the system chooser when none is installed. */
    fun shareText(ctx: Context, text: String, pkgs: List<String>) {
        for (p in pkgs) {
            try {
                ctx.startActivity(textIntent(text).setPackage(p).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                return
            } catch (e: Exception) {
                // not installed, try next
            }
        }
        chooser(ctx, text)
    }

    fun chooser(ctx: Context, text: String) {
        try {
            ctx.startActivity(Intent.createChooser(textIntent(text), "Share via").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (e: Exception) {
            Toast.makeText(ctx, "Unable to share", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareSms(ctx: Context, text: String) {
        try {
            val i = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:")).apply {
                putExtra("sms_body", text)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            ctx.startActivity(i)
        } catch (e: Exception) {
            chooser(ctx, text)
        }
    }

    fun copyText(ctx: Context, text: String) {
        val cm = ctx.getSystemService(ClipboardManager::class.java)
        cm.setPrimaryClip(ClipData.newPlainText("Wallpaper link", text))
        Toast.makeText(ctx, "Link copied", Toast.LENGTH_SHORT).show()
    }
}
