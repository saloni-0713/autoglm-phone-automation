package com.example.phoneagent

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

class AgentWorker(appContext: Context, workerParams: WorkerParameters) : CoroutineWorker(appContext, workerParams) {
    companion object {
        const val BACKEND = "http://192.168.1.100:5000" // change to your backend host
        val client = OkHttpClient()

        fun registerDevice(context: Context, deviceId: String) {
            val json = JSONObject().put("device_id", deviceId).put("name", "Android Agent")
            val req = Request.Builder()
                .url("$BACKEND/api/register_device")
                .post(json.toString().toRequestBody("application/json".toMediaTypeOrNull()))
                .build()
            Thread {
                try {
                    client.newCall(req).execute().use { resp ->
                        // ignore response; for visibility, you might want to persist status
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }.start()
        }
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val deviceId = inputData.getString("device_id") ?: return@withContext Result.failure()
        // heartbeat
        try {
            val hb = JSONObject().put("device_id", deviceId).put("status", "online")
            val hbReq = Request.Builder().url("$BACKEND/api/heartbeat").post(hb.toString().toRequestBody("application/json".toMediaTypeOrNull())).build()
            client.newCall(hbReq).execute().close()
        } catch (e: Exception) { /* ignore */ }

        // poll
        try {
            val req = Request.Builder().url("$BACKEND/api/device/$deviceId/poll").get().build()
            client.newCall(req).execute().use { resp ->
                if (resp.code == 200) {
                    val body = resp.body?.string() ?: ""
                    val job = JSONObject(body)
                    // Execute task
                    val taskId = job.getInt("id")
                    val autoglm = job.optJSONObject("autoglm_output") ?: JSONObject()
                    val steps = autoglm.optJSONArray("steps")
                    val executor = Executor(applicationContext, client, BACKEND)
                    val result = executor.executeSteps(taskId, steps)
                    // report
                    val report = JSONObject()
                    report.put("status", if (result.success) "SUCCESS" else "FAILED")
                    report.put("result", JSONObject(result.data))
                    val repReq = Request.Builder()
                        .url("$BACKEND/api/tasks/$taskId/report")
                        .post(report.toString().toRequestBody("application/json".toMediaTypeOrNull()))
                        .build()
                    client.newCall(repReq).execute().close()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return@withContext Result.success()
    }
}
