package com.example.phoneagent

import android.content.Context
import android.content.Intent
import android.net.Uri
import okhttp3.OkHttpClient
import org.json.JSONArray
import org.json.JSONObject

data class ExecResult(val success: Boolean, val data: Map<String, Any?> = mapOf())

class Executor(private val ctx: Context, private val client: OkHttpClient, private val backend: String) {

    fun executeSteps(taskId: Int, steps: JSONArray?): ExecResult {
        if (steps == null) return ExecResult(false, mapOf("error" to "no steps"))
        val results = mutableListOf<Map<String,Any?>>()
        for (i in 0 until steps.length()) {
            val step = steps.getJSONObject(i)
            val action = step.optString("action")
            val args = step.optJSONObject("args") ?: JSONObject()
            val r = when (action) {
                "open_chrome" -> openChrome(args.optString("query"))
                "open_url" -> openUrl(args.optString("url"))
                "open_youtube_search" -> openYoutubeSearch(args.optString("query"))
                "take_screenshot" -> takeScreenshot() // placeholder - explanation below
                "open_calculator" -> openCalculator()
                else -> ExecResult(false, mapOf("action" to action, "error" to "unknown action"))
            }
            results.add(mapOf("step" to i, "action" to action, "result" to r.data, "success" to r.success))
            if (!r.success) return ExecResult(false, mapOf("steps" to results))
        }
        return ExecResult(true, mapOf("steps" to results))
    }

    private fun openUrl(url: String): ExecResult {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            ExecResult(true, mapOf("info" to "opened_url", "url" to url))
        } catch (e: Exception) {
            ExecResult(false, mapOf("error" to e.message))
        }
    }

    private fun openChrome(query: String): ExecResult {
        val q = Uri.encode(query)
        val url = "https://www.google.com/search?q=$q"
        return openUrl(url)
    }

    private fun openYoutubeSearch(query: String): ExecResult {
        val q = Uri.encode(query)
        val ytUrl = "vnd.youtube://www.youtube.com/results?search_query=$q"
        val webUrl = "https://www.youtube.com/results?search_query=$q"
        return try {
            // try to open YouTube app first
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(ytUrl))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ctx.startActivity(intent)
            ExecResult(true, mapOf("info" to "yt_app_opened"))
        } catch (e: Exception) {
            // fallback to web
            openUrl(webUrl)
        }
    }

    private fun openCalculator(): ExecResult {
        // try common calculator packages; this is best-effort and may vary per device
        val packages = listOf("com.android.calculator2", "com.sec.android.app.popupcalculator", "com.google.android.calculator")
        for (pkg in packages) {
            val intent = ctx.packageManager.getLaunchIntentForPackage(pkg)
            if (intent != null) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                ctx.startActivity(intent)
                return ExecResult(true, mapOf("opened_package" to pkg))
            }
        }
        return ExecResult(false, mapOf("error" to "no calculator found"))
    }

    private fun takeScreenshot(): ExecResult {
        // Taking a screenshot requires MediaProjection with user consent.
        // For this sample, we return requires_manual and the app can provide UI to start MediaProjection.
        return ExecResult(false, mapOf("error" to "screenshot_requires_user_consent"))
    }
}
