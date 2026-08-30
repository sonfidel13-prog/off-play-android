package com.offplay.data.remote

import org.schabi.newpipe.extractor.downloader.Downloader
import org.schabi.newpipe.extractor.downloader.Request
import org.schabi.newpipe.extractor.downloader.Response
import org.schabi.newpipe.extractor.exceptions.ReCaptchaException
import java.util.concurrent.TimeUnit

class DownloaderImpl private constructor() : Downloader() {

    companion object {
        private const val USER_AGENT = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
        private const val TIMEOUT = 30
        
        @Volatile
        private var instance: DownloaderImpl? = null

        fun getInstance(): DownloaderImpl {
            return instance ?: synchronized(this) {
                val newInstance = DownloaderImpl()
                instance = newInstance
                newInstance
            }
        }
    }

    override fun execute(request: Request): Response {
        val httpUrl = okhttp3.HttpUrl.parse(request.url())
            ?: throw IllegalArgumentException("URL is invalid: ${request.url()}")

        val requestBuilder = okhttp3.Request.Builder()
            .url(httpUrl)
            .header("User-Agent", USER_AGENT)

        // Add headers from the request
        for ((headerName, headerValueList) in request.headers()) {
            if (headerValueList.isNotEmpty()) {
                requestBuilder.header(headerName, headerValueList[0])
            }
        }

        // Set request method and body
        when (val dataToSend = request.dataToSend()) {
            null -> requestBuilder.method(request.httpMethod(), null)
            else -> requestBuilder.method(request.httpMethod(), okhttp3.RequestBody.create(null, dataToSend))
        }

        val response = okhttp3.OkHttpClient.Builder()
            .readTimeout(TIMEOUT.toLong(), TimeUnit.SECONDS)
            .connectTimeout(TIMEOUT.toLong(), TimeUnit.SECONDS)
            .build()
            .newCall(requestBuilder.build())
            .execute()

        // Check for ReCaptcha
        if (response.code == 403) {
            throw ReCaptchaException("ReCaptcha Challenge requested", request.url())
        }

        val body = response.body?.string() ?: ""
        
        // Get response headers
        val latestHeader = mutableMapOf<String, List<String>>()
        for ((name, value) in response.headers) {
            val values = latestHeader.getOrDefault(name, emptyList())
            latestHeader[name] = values + value
        }

        return Response(
            response.code,
            response.message,
            response.headers.toMultimap(),
            body,
            request.url()
        )
    }
}
