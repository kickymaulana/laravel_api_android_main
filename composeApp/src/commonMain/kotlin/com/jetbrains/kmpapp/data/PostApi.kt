package com.jetbrains.kmpapp.data

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.utils.io.CancellationException

interface PostApi {
    suspend fun getPosts(page: Int, limit: Int): List<Post>
}

class KtorPostApi(private val client: HttpClient) : PostApi {
    override suspend fun getPosts(page: Int, limit: Int): List<Post> {
        return try {
            client.get("https://jsonplaceholder.typicode.com/posts") {
                parameter("_page", page)
                parameter("_limit", limit)
            }.body()
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            e.printStackTrace()
            emptyList()
        }
    }
}
