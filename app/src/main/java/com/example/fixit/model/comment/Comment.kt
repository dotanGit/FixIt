package com.example.fixit.model.comment

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fixit.base.PostUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue

@Entity
data class Comment(
    @PrimaryKey
    var id: String,
    var postId: String,
    var userId: String,
    var userName: String,
    var content: String,
    var timestamp: Long,
    var profileImageUrl: String? = null,
    var userType: String = "CUSTOMER",
    val lastUpdated: Long? = null
) {

    companion object {

        var lastUpdated: Long
            get() = PostUtils.getCachedLong(LAST_UPDATED_KEY)
            set(value) = PostUtils.setCachedLong(LAST_UPDATED_KEY, value)

        const val ID_KEY = "id"
        const val POST_ID_KEY = "postId"
        const val USER_ID_KEY = "userId"
        const val USER_NAME_KEY = "userName"
        const val CONTENT_KEY = "content"
        const val TIMESTAMP_KEY = "timestamp"
        const val PROFILE_IMAGE_URL_KEY = "profileImageUrl"
        const val USER_TYPE_KEY = "userType"
        const val LAST_UPDATED_KEY = "commentLastUpdated"

        fun fromJson(json: Map<String, Any?>): Comment {
            val id = json[ID_KEY] as String
            val postId = json[POST_ID_KEY] as String
            val userId = json[USER_ID_KEY] as String
            val userName = json[USER_NAME_KEY] as String
            val content = json[CONTENT_KEY] as String
            val timestamp = json[TIMESTAMP_KEY] as Long
            val profileImageUrl = json[PROFILE_IMAGE_URL_KEY] as String?
            val userType = json[USER_TYPE_KEY] as? String ?: "CUSTOMER"

            val lastUpdatedTimestamp = json[LAST_UPDATED_KEY] as? Timestamp
            val lastUpdatedLong = lastUpdatedTimestamp?.toDate()?.time

            return Comment(id, postId, userId, userName, content, timestamp, profileImageUrl, userType, lastUpdatedLong)
        }
    }

    val toJson: Map<String, Any?>
        get() = hashMapOf(
            ID_KEY to id,
            POST_ID_KEY to postId,
            USER_ID_KEY to userId,
            USER_NAME_KEY to userName,
            CONTENT_KEY to content,
            TIMESTAMP_KEY to timestamp,
            PROFILE_IMAGE_URL_KEY to profileImageUrl,
            USER_TYPE_KEY to userType,
            LAST_UPDATED_KEY to FieldValue.serverTimestamp()
        )
}

