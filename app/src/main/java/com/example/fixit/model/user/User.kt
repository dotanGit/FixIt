package com.example.fixit.model.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.fixit.base.PostUtils
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue


@Entity
data class User(
    @PrimaryKey
    var id: String,
    var email: String,
    var displayName: String,
    var profileImageUrl: String? = null,
    var createdAt: Long,
    var userType: String = "CUSTOMER",
    val lastUpdated: Long? = null
) {

    companion object {

        var lastUpdated: Long
            get() = PostUtils.getCachedLong(LAST_UPDATED_KEY)
            set(value) = PostUtils.setCachedLong(LAST_UPDATED_KEY, value)

        const val ID_KEY = "id"
        const val EMAIL_KEY = "email"
        const val DISPLAY_NAME_KEY = "displayName"
        const val PROFILE_IMAGE_URL_KEY = "profileImageUrl"
        const val CREATED_AT_KEY = "createdAt"
        const val USER_TYPE_KEY = "userType"
        const val LAST_UPDATED_KEY = "userLastUpdated"

        fun fromJson(json: Map<String, Any?>): User {
            val id = json[ID_KEY] as String
            val email = json[EMAIL_KEY] as String
            val displayName = json[DISPLAY_NAME_KEY] as String
            val profileImageUrl = json[PROFILE_IMAGE_URL_KEY] as String?
            val createdAt = json[CREATED_AT_KEY] as Long
            val userType = json[USER_TYPE_KEY] as String

            val lastUpdatedTimestamp = json[LAST_UPDATED_KEY] as? Timestamp
            val lastUpdatedLong = lastUpdatedTimestamp?.toDate()?.time

            return User(
                id = id,
                email = email,
                displayName = displayName,
                profileImageUrl = profileImageUrl,
                createdAt = createdAt,
                userType = userType,
                lastUpdated = lastUpdatedLong
            )

        }

    }

    val toJson: Map<String, Any?>
        get() = hashMapOf(
            ID_KEY to id,
            EMAIL_KEY to email,
            DISPLAY_NAME_KEY to displayName,
            PROFILE_IMAGE_URL_KEY to profileImageUrl,
            CREATED_AT_KEY to createdAt,
            USER_TYPE_KEY to userType,
            LAST_UPDATED_KEY to FieldValue.serverTimestamp()
        )
}

