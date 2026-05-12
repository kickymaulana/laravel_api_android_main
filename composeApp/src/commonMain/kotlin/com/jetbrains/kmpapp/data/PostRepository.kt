package com.jetbrains.kmpapp.data

import kotlinx.coroutines.flow.Flow

class PostRepository(
    private val postApi: PostApi,
    private val postStorage: PostStorage
) {
    private var currentPage = 1
    private val limit = 10

    fun getPosts(): Flow<List<Post>> = postStorage.getPosts()

    suspend fun loadNextPage() {
        val newPosts = postApi.getPosts(currentPage, limit)
        if (newPosts.isNotEmpty()) {
            postStorage.appendPosts(newPosts)
            currentPage++
        }
    }

    suspend fun refresh() {
        currentPage = 1
        postStorage.clear()
        loadNextPage()
    }
}
