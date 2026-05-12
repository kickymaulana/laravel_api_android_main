package com.jetbrains.kmpapp.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

interface PostStorage {
    suspend fun appendPosts(newPosts: List<Post>)
    fun getPosts(): Flow<List<Post>>
    fun clear()
}

class InMemoryPostStorage : PostStorage {
    private val storedPosts = MutableStateFlow(emptyList<Post>())

    override suspend fun appendPosts(newPosts: List<Post>) {
        // Gabungkan data lama dengan data baru (untuk pagination)
        storedPosts.value = storedPosts.value + newPosts
    }

    override fun getPosts(): Flow<List<Post>> = storedPosts

    override fun clear() {
        storedPosts.value = emptyList()
    }
}
