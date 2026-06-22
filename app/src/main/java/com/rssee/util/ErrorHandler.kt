package com.rssee.util

sealed class AppError(val userMessage: String, val technicalMessage: String = "") {
    // Network errors
    data class NoNetwork(val detail: String = "") :
        AppError("当前无网络连接，请检查网络设置", detail)

    data class Timeout(val detail: String = "") :
        AppError("请求超时，请稍后重试", detail)

    data class DnsFailure(val detail: String = "") :
        AppError("无法解析服务器地址，请检查链接是否正确", detail)

    data class ServerError(val code: Int, val detail: String = "") :
        AppError("服务器返回异常（状态码：$code）", detail)

    // RSS errors
    data class InvalidRssFormat(val detail: String = "") :
        AppError("暂不支持此订阅格式，请确认是 RSS/Atom 订阅源", detail)

    data class FeedAlreadyExists(val detail: String = "") :
        AppError("该订阅源已存在", detail)

    // Translation errors
    data class ApiKeyMissing(val detail: String = "") :
        AppError("请先在设置中配置 API Key", detail)

    data class TranslationFailed(val detail: String = "") :
        AppError("翻译失败，请稍后重试", detail)

    data class QuotaExceeded(val detail: String = "") :
        AppError("翻译服务配额不足，请稍后再试", detail)

    // General
    data class Unknown(val detail: String = "") :
        AppError("发生未知错误，请稍后重试", detail)
}

/**
 * 将异常转换为用户友好的 AppError
 */
fun Throwable.toAppError(): AppError {
    return when (this) {
        is java.net.UnknownHostException -> AppError.DnsFailure(this.message ?: "")
        is java.net.SocketTimeoutException -> AppError.Timeout(this.message ?: "")
        is java.net.ConnectException -> AppError.NoNetwork(this.message ?: "")
        is javax.net.ssl.SSLException -> AppError.ServerError(0, this.message ?: "")
        else -> {
            val msg = this.message ?: ""
            when {
                msg.contains("No address associated") -> AppError.DnsFailure(msg)
                msg.contains("Unable to resolve host") -> AppError.DnsFailure(msg)
                msg.contains("timeout") || msg.contains("timed out") -> AppError.Timeout(msg)
                msg.contains("Unable to parse") || msg.contains("FeedException") ->
                    AppError.InvalidRssFormat(msg)
                else -> AppError.Unknown(msg)
            }
        }
    }
}
