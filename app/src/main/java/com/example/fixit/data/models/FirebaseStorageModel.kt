package com.example.fixit.data.models

import android.content.ContentValues.TAG
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.util.Log
import androidx.exifinterface.media.ExifInterface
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

            // Fix rotation based on EXIF data
            val correctedBitmap = fixImageRotation(context, uri, bitmap)

            // Compress bitmap
            val baos = ByteArrayOutputStream()
            correctedBitmap.compress(Bitmap.CompressFormat.JPEG, quality, baos)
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

    private fun fixImageRotation(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return bitmap
            val exif = ExifInterface(inputStream)
            inputStream.close()

            val orientation = exif.getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )

            val degrees = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> return bitmap
            }

            val matrix = Matrix()
            matrix.postRotate(degrees)
            Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to fix image rotation", e)
            bitmap
        }
    }

    fun uploadPostImage(context: Context, uri: Uri, callback: (String?) -> Unit) {
        uploadImage(context, uri, "posts", callback = callback)
    }

    fun uploadProfileImage(context: Context, uri: Uri, userId: String, callback: (String?) -> Unit) {
        uploadImage(context, uri, "profiles", filename = "$userId.jpg", callback = callback)
    }
}

