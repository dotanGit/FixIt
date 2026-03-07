package com.example.fixit.data.repository.posts

import android.os.Handler
import android.os.Looper
import androidx.lifecycle.LiveData
import com.example.fixit.base.Completion
import com.example.fixit.base.PostCompletion
import com.example.fixit.dao.AppLocalDB
import com.example.fixit.dao.AppLocalDbRepository
import com.example.fixit.data.models.FirebasePostModel
import com.example.fixit.model.post.Post
import java.util.concurrent.Executors

class PostRepository private constructor(){
    private val postModel = FirebasePostModel()
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler.createAsync(Looper.getMainLooper())
    private val database: AppLocalDbRepository = AppLocalDB.db

    companion object {
        val shared = PostRepository()
    }

    fun getAllPosts(): LiveData<MutableList<Post>> {
        return database.postDao.getAllPosts()
    }

    fun refreshPosts() {
        val lastUpdated = Post.Companion.lastUpdated

        postModel.getAllPosts(lastUpdated) {
            executor.execute {
                var time = lastUpdated
                for (post in it) {
                    database.postDao.insertPost(post)
                    post.lastUpdated?.let { postLastUpdated ->
                        if (time < postLastUpdated) {
                            time = postLastUpdated
                        }
                    }
                    Post.lastUpdated = time
                }
            }
        }
    }

    fun addPost(post: Post, completion: Completion) {
        postModel.addPost(post) {
            executor.execute {
                database.postDao.insertPost(post)
                mainHandler.post {
                    completion()
                }
            }
        }
    }

    fun getPostById(postId: String, completion: PostCompletion) {
        // Check Room Database on background thread
        executor.execute {
            val localPost = database.postDao.getPostById(postId)

            if (localPost != null) {
                // Return local post on main thread
                mainHandler.post {
                    completion(localPost)
                }
            } else {
                // Not in Room, fetch from Firebase
                postModel.getPostById(postId) { post ->
                    post?.let {
                        executor.execute {
                            database.postDao.insertPost(it)
                        }
                    }
                    completion(post)
                }
            }
        }
    }

    fun deletePost(postId: String, completion: Completion) {
        postModel.deleteAllCommentsForPost(postId) {
            postModel.deletePost(postId) {
                executor.execute {
//                    database.commentDao.deleteCommentsForPost(postId)

                    val post = database.postDao.getPostById(postId)
                    post?.let {
                        database.postDao.deletePost(it)
                    }
                    mainHandler.post {
                        completion()
                    }
                }
            }
        }
    }

    fun updatePost(post: Post, completion: Completion) {
        postModel.updatePost(post) {
            executor.execute {
                database.postDao.updatePost(post)
                mainHandler.post {
                    completion()
                }
            }
        }
    }

    fun updatePostCommentCount(postId: String, newCount: Int, completion: Completion) {
        postModel.updatePostCommentCount(postId, newCount) {
            executor.execute {
                database.postDao.updateCommentCount(postId, newCount)
                mainHandler.post {
                    completion()
                }
            }
        }
    }

    fun getPostsByUserId(userId: String, completion: (List<Post>) -> Unit) {
        executor.execute {
            val posts = database.postDao.getPostsByUserId(userId)
            mainHandler.post {
                completion(posts)
            }
        }
    }

}