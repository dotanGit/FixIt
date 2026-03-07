package com.example.fixit.dao

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.fixit.model.post.Post

@Dao
interface PostDao {
    @Query("SELECT * FROM post ORDER BY timestamp DESC")
    fun getAllPosts(): LiveData<MutableList<Post>>

    @Query("SELECT * FROM post WHERE id = :id")
    fun getPostById(id: String): Post?

    @Query("SELECT * FROM post WHERE userId = :userId ORDER BY timestamp DESC")
    fun getPostsByUserId(userId: String): List<Post>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertPost(vararg post: Post)

    @Delete
    fun deletePost(post: Post)

    @Update
    fun updatePost(post: Post)

    @Query("UPDATE post SET commentCount = :commentCount WHERE id = :postId")
    fun updateCommentCount(postId: String, commentCount: Int)

    @Query("UPDATE post SET userName = :newUserName WHERE userId = :userId")
    fun updateUserNameForUser(userId: String, newUserName: String)

    @Query("UPDATE post SET profileImageUrl = :newProfileImageUrl WHERE userId = :userId")
    fun updateProfileImageForUser(userId: String, newProfileImageUrl: String?)
}

