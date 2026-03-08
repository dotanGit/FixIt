package com.example.fixit.model.post

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fixit.base.PostUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

@Entity
data class Post(
    @PrimaryKey
    var id: String,
    var userId: String,
    var userName: String,
    var content: String,
    var imageUrl: String? = null,
    var timestamp: Long,
    var commentCount: Int = 0,
    var userType: String = "CUSTOMER",
    val lastUpdated: Long?,
    var profileImageUrl: String? = null,
    var status: String = "WAITING",
    var category: String = "GENERAL"
) {
    companion object {

        var lastUpdated: Long
            get() = PostUtils.getCachedLong(LAST_UPDATED_KEY)
            set(value) = PostUtils.setCachedLong(LAST_UPDATED_KEY, value)

        const val ID_KEY = "id"
        const val USER_ID_KEY = "userId"
        const val USER_NAME_KEY = "userName"
        const val CONTENT_KEY = "content"
        const val IMAGE_URL_KEY = "imageUrl"
        const val TIMESTAMP_KEY = "timestamp"
        const val COMMENT_COUNT_KEY = "commentCount"
        const val USER_TYPE_KEY = "userType"
        const val LAST_UPDATED_KEY = "lastUpdated"
        const val PROFILE_IMAGE_URL_KEY = "profileImageUrl"
        const val STATUS_KEY = "status"
        const val CATEGORY_KEY = "category"


        fun fromJson(json: Map<String, Any?>): Post {
            val id = json[ID_KEY] as String
            val userId = json[USER_ID_KEY] as String
            val userName = json[USER_NAME_KEY] as String
            val content = json[CONTENT_KEY] as String
            val imageUrl = json[IMAGE_URL_KEY] as String?
            val timestamp = json[TIMESTAMP_KEY] as Long
            val commentCount = (json[COMMENT_COUNT_KEY] as Long).toInt()
            val userType = json[USER_TYPE_KEY] as String

            val lastUpdatedTimestamp = json[LAST_UPDATED_KEY] as? Timestamp
            val lastUpdatedLong = lastUpdatedTimestamp?.toDate()?.time

            val profileImageUrl = json[PROFILE_IMAGE_URL_KEY] as String?
            val status = json[STATUS_KEY] as? String ?: "WAITING"
            val category = json[CATEGORY_KEY] as? String ?: "GENERAL"

            return Post(
                id = id,
                userId = userId,
                userName = userName,
                content = content,
                imageUrl = imageUrl,
                timestamp = timestamp,
                commentCount = commentCount,
                userType = userType,
                lastUpdated = lastUpdatedLong,
                profileImageUrl = profileImageUrl,
                status = status,
                category = category
            )
        }

    }

    val toJson: Map<String, Any?>
        get() = hashMapOf(
            ID_KEY to id,
            USER_ID_KEY to userId,
            USER_NAME_KEY to userName,
            CONTENT_KEY to content,
            IMAGE_URL_KEY to imageUrl,
            TIMESTAMP_KEY to timestamp,
            COMMENT_COUNT_KEY to commentCount,
            USER_TYPE_KEY to userType,
            LAST_UPDATED_KEY to FieldValue.serverTimestamp(),
            PROFILE_IMAGE_URL_KEY to profileImageUrl,
            STATUS_KEY to status,
            CATEGORY_KEY to category
        )
}



