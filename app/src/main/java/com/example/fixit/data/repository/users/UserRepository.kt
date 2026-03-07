package com.example.fixit.data.repository.users

import android.os.Handler
import android.os.Looper
import com.example.fixit.base.Completion
import com.example.fixit.base.UserProfileCompletion
import com.example.fixit.dao.AppLocalDB
import com.example.fixit.dao.AppLocalDbRepository
import com.example.fixit.data.models.FirebaseUserModel
import com.example.fixit.model.user.User
import java.util.concurrent.Executors
import kotlin.let

class UserRepository private constructor(){
    private val userModel = FirebaseUserModel()
    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler.createAsync(Looper.getMainLooper())
    private val database: AppLocalDbRepository = AppLocalDB.db


    companion object {
        val shared = UserRepository()
    }

    fun refreshUsers() {
        val lastUpdated = User.lastUpdated

        userModel.getAllUsers(lastUpdated) {
            executor.execute {
                var time = lastUpdated
                for (user in it) {
                    database.userDao.insertUser(user)
                    user.lastUpdated?.let { userLastUpdated ->
                        if (time < userLastUpdated) {
                            time = userLastUpdated
                        }
                    }
                }
                User.lastUpdated = time
            }
        }
    }

    // 1. Get user (Room first, Firebase fallback)
    fun getUserById(userId: String, completion: UserProfileCompletion) {
        executor.execute {
            val localUser = database.userDao.getUserById(userId)

            if (localUser != null) {
                mainHandler.post {
                    completion(localUser)
                }
            } else {
                userModel.getUserById(userId) { firebaseUser ->
                    firebaseUser?.let {
                        executor.execute {
                            database.userDao.insertUser(it)  // Cache to Room
                        }
                    }
                    completion(firebaseUser)
                }
            }
        }
    }


    fun createUserProfile(user: User, completion: Completion) {
        userModel.createUserProfile(user) {
            executor.execute {
                database.userDao.insertUser(user)  // Cache to Room
                mainHandler.post {
                    completion()
                }
            }
        }
    }


    fun updateUserProfile(user: User, completion: Completion) {
        userModel.updateUserProfile(user) {
            executor.execute {
                database.userDao.updateUser(user)
                database.commentDao.updateUserNameForUser(user.id, user.displayName)
                database.postDao.updateUserNameForUser(user.id, user.displayName)
                database.postDao.updateProfileImageForUser(user.id, user.profileImageUrl)
                database.commentDao.updateProfileImageForUser(user.id, user.profileImageUrl)
                mainHandler.post {
                    completion()
                }
            }
        }
    }

}