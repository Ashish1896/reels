package com.example.reelcounter

import android.content.Context
import android.os.Handler
import android.os.Looper
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ReelRecord(
    val date: String,
    val instagram_count: Int,
    val youtube_count: Int,
    val total_count: Int
)

object SupabaseManager {
    private val client = OkHttpClient()
    private val gson = Gson()
    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    fun autoSync(context: Context) {
        syncData(context, null)
    }

    fun syncData(context: Context, callback: ((Boolean, String) -> Unit)?) {
        val url = DataManager.supabaseUrl.trim().removeSuffix("/")
        val key = DataManager.supabaseKey.trim()

        if (url.isEmpty() || key.isEmpty()) {
            val msg = "Supabase URL/Key missing"
            DataManager.syncStatus = msg
            callback?.invoke(false, msg)
            return
        }

        DataManager.syncStatus = "Syncing..."
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val record = ReelRecord(
            date = today,
            instagram_count = DataManager.getInstagramCount(),
            youtube_count = DataManager.getYouTubeCount(),
            total_count = DataManager.getTotalTodayCount()
        )

        val jsonBody = gson.toJson(record)
        val endpoint = "$url/rest/v1/reel_counts"

        val request = Request.Builder()
            .url(endpoint)
            .addHeader("apikey", key)
            .addHeader("Authorization", "Bearer $key")
            .addHeader("Content-Type", "application/json")
            .addHeader("Prefer", "resolution=merge-duplicates")
            .post(jsonBody.toRequestBody(jsonMediaType))
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                val statusMsg = "Sync Failed: ${e.localizedMessage}"
                DataManager.syncStatus = statusMsg
                postCallback(callback, false, statusMsg)
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val statusMsg = "Synced at ${SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())}"
                    DataManager.syncStatus = statusMsg
                    postCallback(callback, true, statusMsg)
                } else {
                    val statusMsg = "Sync Error: ${response.code}"
                    DataManager.syncStatus = statusMsg
                    postCallback(callback, false, statusMsg)
                }
                response.close()
            }
        })
    }

    fun fetchHistory(callback: (List<ReelRecord>) -> Unit) {
        val url = DataManager.supabaseUrl.trim().removeSuffix("/")
        val key = DataManager.supabaseKey.trim()

        if (url.isEmpty() || key.isEmpty()) {
            callback(emptyList())
            return
        }

        val endpoint = "$url/rest/v1/reel_counts?select=*&order=date.desc&limit=30"
        val request = Request.Builder()
            .url(endpoint)
            .addHeader("apikey", key)
            .addHeader("Authorization", "Bearer $key")
            .get()
            .build()

        client.newCall(request).enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                postHistoryCallback(callback, emptyList())
            }

            override fun onResponse(call: Call, response: Response) {
                if (response.isSuccessful) {
                    val bodyStr = response.body?.string()
                    if (bodyStr != null) {
                        val type = object : TypeToken<List<ReelRecord>>() {}.type
                        val list: List<ReelRecord> = gson.fromJson(bodyStr, type)
                        postHistoryCallback(callback, list)
                    } else {
                        postHistoryCallback(callback, emptyList())
                    }
                } else {
                    postHistoryCallback(callback, emptyList())
                }
                response.close()
            }
        })
    }

    private fun postCallback(callback: ((Boolean, String) -> Unit)?, success: Boolean, msg: String) {
        Handler(Looper.getMainLooper()).post {
            callback?.invoke(success, msg)
        }
    }

    private fun postHistoryCallback(callback: (List<ReelRecord>) -> Unit, list: List<ReelRecord>) {
        Handler(Looper.getMainLooper()).post {
            callback(list)
        }
    }
}
