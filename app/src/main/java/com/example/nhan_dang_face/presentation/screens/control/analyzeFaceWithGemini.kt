package com.example.nhan_dang_face.presentation.screens.control

import android.graphics.Bitmap
import android.util.Base64
import com.example.nhan_dang_face.presentation.screens.camera.API_URL
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.util.concurrent.TimeUnit

fun analyzeFaceWithGemini(bitmap: Bitmap): Pair<String, List<String>> {
    val base64Image = encodeBitmapToBase64(bitmap)

    // Build JSON
    val json = JSONObject().apply {
        put("contents", JSONArray().apply {
            put(JSONObject().apply {
                put("parts", JSONArray().apply {
                    // 🟡 Prompt tiếng Việt trước
                    put(JSONObject().apply {
                        put("text", "Hãy phân tích khuôn mặt người dùng và trả lời bằng tiếng Việt. Đưa ra nhận xét làn da, tình trạng da , các yếu tố trên khuôn mặt cần phân tích , tỷ lệ vàng khuôn mặt , hình dáng khuôn mặt và cấu trúc xương , đặc điểm dáng mũi , đặc điểm mắt , đặt điểm môi , cấu trúc cằm và đường viền hàm  và gợi ý các sản phẩm chăm sóc da phù hợp.") //, các yếu tố trên khuôn mặt cần phân tích , tỷ lệ vàng khuôn mặt
                    })
                    // 🔵 Sau đó là ảnh Base64
                    put(JSONObject().apply {
                        put("inlineData", JSONObject().apply {
                            put("mimeType", "image/jpeg")
                            put("data", base64Image)
                        })
                    })
                })
            })
        })
    }


    val mediaType = "application/json; charset=utf-8".toMediaType()
    val requestBody = json.toString().toRequestBody(mediaType)

    val request = Request.Builder()
        .url(API_URL)
        .post(requestBody)
        .build()

    val client = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val response = client.newCall(request).execute()

    return if (response.isSuccessful) {
        val jsonResponse = response.body?.string() ?: return "Không có phản hồi từ AI" to emptyList()
        parseGeminiResponse(jsonResponse)
    } else {
        "Lỗi AI: ${response.code}" to emptyList()
    }
}

fun encodeBitmapToBase64(bitmap: Bitmap): String {
    val outputStream = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 90, outputStream)
    return Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
}