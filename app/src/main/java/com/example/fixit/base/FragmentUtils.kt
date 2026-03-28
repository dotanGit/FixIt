package com.example.fixit.base

import android.app.AlertDialog
import android.net.Uri
import androidx.activity.result.ActivityResultLauncher
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import java.io.File

object FragmentUtils {

    fun Fragment.createImageUri(filePrefix: String = "Image"): Uri {
        val dir = File(requireContext().cacheDir, "camera_photos")
        dir.mkdirs()
        val file = File(dir, "${filePrefix}_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
    }

    fun Fragment.showImageSourceDialog(
        cameraLauncher: ActivityResultLauncher<Uri>,
        cameraUri: Uri,
        imagePickerLauncher: ActivityResultLauncher<String>
    ) {
        val options = arrayOf("Take Photo", "Choose from Gallery")
        AlertDialog.Builder(requireContext())
            .setTitle("Select Image Source")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> cameraLauncher.launch(cameraUri)
                    1 -> imagePickerLauncher.launch("image/*")
                }
            }
            .show()
    }
}
