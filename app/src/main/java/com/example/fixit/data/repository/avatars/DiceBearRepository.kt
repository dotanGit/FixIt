package com.example.fixit.data.repository.avatars

import com.example.fixit.data.networking.NetworkClient
import java.util.UUID

class DiceBearRepository {

    companion object {
        val shared = DiceBearRepository()

        private const val STYLE = "adventurer"
        private const val BASE_URL = "https://api.dicebear.com/9.x/$STYLE/png"
    }

    fun getAvatarUrl(seed: String = UUID.randomUUID().toString()): String {
        return try {
            val request = NetworkClient.diceBearClient.getAvatar(
                style = STYLE,
                seed = seed
            )
            val response = request.execute()

            if (response.isSuccessful) {
                "$BASE_URL?seed=$seed"
            } else {
                "$BASE_URL?seed=$seed"
            }
        } catch (e: Exception) {
            "$BASE_URL?seed=$seed"
        }
    }
}

