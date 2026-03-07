package com.example.fixit.dao

import androidx.room.Room
import com.example.fixit.base.MyApplication

object AppLocalDB {

    val context = MyApplication.appContext ?: throw IllegalStateException("Context not initialized")

    val db: AppLocalDbRepository by lazy {
        Room.databaseBuilder(
            context,
            AppLocalDbRepository::class.java,
            "app_local_db"
        ).fallbackToDestructiveMigration(true).build()

    }
}