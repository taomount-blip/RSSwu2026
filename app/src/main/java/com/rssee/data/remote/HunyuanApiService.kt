package com.rssee.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class HunyuanTranslationRequest(
    val model: String,
    val messages: List<HunyuanMessage>,
    val temperature: Double = 0.3
)

data class HunyuanMessage(
    val role: String,
    val content: String
)

data class HunyuanTranslationResponse(
    val choices: List<HunyuanChoice>? = null,
    val error: HunyuanError? = null
)

data class HunyuanChoice(
    val message: HunyuanMessage? = null
)

data class HunyuanError(
    val code: Int? = null,
    val message: String? = null
)

data class TranslationResult(
    val success: Boolean,
    val translatedText: String = "",
    val errorMessage: String = ""
)

@Singleton
class HunyuanApiService @Inject constructor() {

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    companion object {
        private const val BASE_URL = "https://api.hunyuan.cloud.tencent.com/v1/chat/completions"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }

    /**
     * 翻译文章内容
     * @param apiKey 混元大模型 API Key
     * @param model 模型名称（默认 hunyuan-lite）
     * @param content 要翻译的文章原文（可以是中文或英文）
     * @param targetLang 目标语言：zh→中文，en→英文
     */
    suspend fun translate(
        apiKey: String,
        model: String = "hunyuan-lite",
        content: String,
        targetLang: String = "zh"
    ): TranslationResult {
        return try {
            val directionPrompt = if (targetLang == "zh") {
                "将以下英文文章逐段翻译为中文。保持原文段落结构，每段先输出原文（用【原文】标记），再输出译文（用【译文】标记），中间用分隔线隔开。不要添加任何额外评论。"
            } else {
                "将以下中文文章逐段翻译为英文。保持原文段落结构，每段先输出原文（用【原文】标记），再输出译文（用【译文】标记），中间用分隔线隔开。不要添加任何额外评论。"
            }

            val requestBody = HunyuanTranslationRequest(
                model = model,
                messages = listOf(
                    HunyuanMessage(
                        role = "system",
                        content = "你是一个专业的中英互译助手。$directionPrompt"
                    ),
                    HunyuanMessage(
                        role = "user",
                        content = content
                    )
                ),
                temperature = 0.3
            )

            val json = com.google.gson.Gson().toJson(requestBody)
            val body = json.toRequestBody(JSON_MEDIA_TYPE)

            val request = Request.Builder()
                .url(BASE_URL)
                .addHeader("Authorization", "Bearer $apiKey")
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build()

            val response = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                client.newCall(request).execute()
            }

            val responseBody = response.body?.string() ?: ""
            val parsedResponse = com.google.gson.Gson().fromJson(
                responseBody,
                HunyuanTranslationResponse::class.java
            )

            if (response.isSuccessful && parsedResponse.error == null) {
                val translatedText = parsedResponse.choices
                    ?.firstOrNull()
                    ?.message
                    ?.content
                    ?: ""

                TranslationResult(
                    success = translatedText.isNotBlank(),
                    translatedText = translatedText,
                    errorMessage = if (translatedText.isBlank()) "翻译返回为空" else ""
                )
            } else {
                val errMsg = parsedResponse.error?.message
                    ?: "翻译服务异常 (HTTP ${response.code})"
                TranslationResult(
                    success = false,
                    errorMessage = errMsg
                )
            }
        } catch (e: java.net.SocketTimeoutException) {
            TranslationResult(
                success = false,
                errorMessage = "翻译请求超时，请检查网络后重试"
            )
        } catch (e: java.net.UnknownHostException) {
            TranslationResult(
                success = false,
                errorMessage = "无法连接到翻译服务，请检查网络连接"
            )
        } catch (e: Exception) {
            TranslationResult(
                success = false,
                errorMessage = "翻译失败：${e.localizedMessage ?: "未知错误"}"
            )
        }
    }
}
