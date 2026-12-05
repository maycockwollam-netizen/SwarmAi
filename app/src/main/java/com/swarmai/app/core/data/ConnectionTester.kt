package com.swarmai.app.core.data

import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Kết quả kiểm tra kết nối tới một Base URL của nhà cung cấp AI. */
data class ConnectionTestResult(val ok: Boolean, val message: String)

/**
 * Kiểm tra kết nối mạng một cách thật sự (không giả lập):
 * gọi HTTP tới Base URL và báo cáo trung thực khả năng phản hồi.
 */
object ConnectionTester {

    private const val TIMEOUT_MS = 8_000

    suspend fun test(baseUrl: String): ConnectionTestResult = withContext(Dispatchers.IO) {
        val url = baseUrl.trim()
        if (url.isBlank()) {
            return@withContext ConnectionTestResult(false, "Base URL đang trống.")
        }
        val parsed = runCatching { URL(url) }.getOrNull()
        if (parsed == null) {
            return@withContext ConnectionTestResult(false, "Base URL không hợp lệ.")
        }
        runCatching {
            val connection = (parsed.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
                instanceFollowRedirects = true
            }
            try {
                val code = connection.responseCode
                if (code in 200..399) {
                    ConnectionTestResult(true, "Kết nối thành công (HTTP $code). Cần API key hợp lệ để gọi mô hình.")
                } else {
                    ConnectionTestResult(true, "Server phản hồi (HTTP $code). Cần API key hợp lệ để gọi mô hình.")
                }
            } finally {
                connection.disconnect()
            }
        }.getOrElse { error ->
            ConnectionTestResult(false, "Không thể kết nối tới server: ${error.message ?: "lỗi mạng"}")
        }
    }
}