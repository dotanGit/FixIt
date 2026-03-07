package com.example.fixit.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.fixit.model.comment.Comment

@Dao
interface CommentDao {
    @Query("SELECT * FROM comment WHERE postId = :postId ORDER BY timestamp ASC")
    fun getCommentsByPostId(postId: String): List<Comment>

    @Query("SELECT * FROM comment WHERE userId = :userId ORDER BY timestamp DESC")
    fun getCommentsByUserId(userId: String): List<Comment>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertComment(vararg comment: Comment)


    @Query("DELETE FROM comment WHERE postId = :postId")
    fun deleteCommentsForPost(postId: String)

    @Query("UPDATE comment SET userName = :newUserName WHERE userId = :userId")
    fun updateUserNameForUser(userId: String, newUserName: String)

    @Query("UPDATE comment SET profileImageUrl = :newProfileImageUrl WHERE userId = :userId")
    fun updateProfileImageForUser(userId: String, newProfileImageUrl: String?)
}

