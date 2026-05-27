package com.example.nhan_dang_face.presentation.screens.control

import org.json.JSONObject

fun parseGeminiResponse(jsonString: String): Pair<String, List<String>> {
    try {
        val json = JSONObject(jsonString)
        val candidates = json.getJSONArray("candidates")
        if (candidates.length() == 0) return "Không có phản hồi" to emptyList()

        val first = candidates.getJSONObject(0)
        val content = first.getJSONObject("content")
        val parts = content.getJSONArray("parts")
        if (parts.length() == 0) return "Không có phản hồi" to emptyList()

        val fullText = parts.getJSONObject(0).getString("text")

        // Tách comment & sản phẩm từ đoạn văn bản
        val splitIndex = fullText.indexOf("Gợi ý sản phẩm:")
        val comment = if (splitIndex != -1) fullText.substring(0, splitIndex).trim() else fullText.trim()
        val productList = if (splitIndex != -1) {
            fullText.substring(splitIndex)
                .split("\n")
                .drop(1)
                .map { it.trim().removePrefix("-").trim() }
                .filter { it.isNotEmpty() }
        } else emptyList()

        return comment to productList
    } catch (e: Exception) {
        return "Lỗi phân tích JSON: ${e.message}" to emptyList()
    }
}

