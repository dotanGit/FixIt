package com.example.students_dynamic_list.data.models

import android.content.ContentValues.TAG
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.google.firebase.storage.FirebaseStorage
import java.io.ByteArrayOutputStream
import java.util.UUID

class FirebaseStorageModel {

    private val storage = FirebaseStorage.getInstance()

    fun uploadImage(
        context: Context,
        uri: Uri,
        folder: String,
        filename: String? = null,
        quality: Int = 70,
        callback: (String?) -> Unit
    ) {
        try {
            // Read and compress the image
            val inputStream = context.contentResolver.openInputStream(uri)
            val bitmap = BitmapFactory.decodeStream(inputStream)
            inputStream?.close()

            if (bitmap == null) {
                Log.e(TAG, "Failed to decode bitmap from URI")
                callback(null)
                return
            }

            // Compress bitmap
            val baos = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
            val imageData = baos.toByteArray()

            // Create unique filename
            val finalFilename = filename ?: "${UUID.randomUUID()}.jpg"
            val path = "$folder/$finalFilename"
            val storageRef = storage.reference.child(path)

            Log.i(TAG, "Uploading image to: $path")

            // Upload to Firebase Storage
            storageRef.putBytes(imageData)
                .addOnSuccessListener {
                    Log.i(TAG, "Image uploaded successfully to: $path")
                    // Get download URL
                    storageRef.downloadUrl.addOnSuccessListener { downloadUri ->
                        Log.i(TAG, "Download URL retrieved: ${downloadUri}")
                        callback(downloadUri.toString())
                    }.addOnFailureListener { e ->
                        Log.e(TAG, "Failed to get download URL", e)
                        callback(null)
                    }
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to upload image", e)
                    callback(null)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Exception while uploading image", e)
            callback(null)
        }
    }

    fun uploadPostImage(context: Context, uri: Uri, callback: (String?) -> Unit) {
        uploadImage(context, uri, "posts", callback = callback)
    }

    fun uploadProfileImage(context: Context, uri: Uri, userId: String, callback: (String?) -> Unit) {
        uploadImage(context, uri, "profiles", filename = "$userId.jpg", callback = callback)
    }
}

