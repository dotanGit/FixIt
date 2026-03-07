package com.example.fixit.dao

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.fixit.model.comment.Comment
import com.example.fixit.model.post.Post
import com.example.fixit.model.user.User

@Database(entities = [Post::class, Comment::class, User::class], version = 12)
abstract class AppLocalDbRepository: RoomDatabase() {
    abstract val postDao: PostDao
//    abstract val commentDao: CommentDao
//    abstract val userDao: UserDao
}