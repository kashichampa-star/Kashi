package com.example.camera

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.CapturedPhoto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PhotoStorage {

    suspend fun savePhotoToDisk(
        context: Context,
        bitmap: Bitmap,
        photo: CapturedPhoto
    ): String = withContext(Dispatchers.IO) {
        val fileName = "Realme12Pro_${System.currentTimeMillis()}.jpg"

        // Save to internal app files directory for instant access
        val internalDir = File(context.filesDir, "photos").apply { mkdirs() }
        val targetFile = File(internalDir, fileName)

        FileOutputStream(targetFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out)
        }

        // Also save to Public MediaStore Pictures/RealmeCamera so device gallery can see it
        try {
            val contentValues = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(
                        MediaStore.Images.Media.RELATIVE_PATH,
                        Environment.DIRECTORY_PICTURES + "/RealmeCamera"
                    )
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
            }

            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out: OutputStream ->
                    bitmap.compress(Bitmap.CompressFormat.JPEG, 96, out)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
                    resolver.update(uri, contentValues, null, null)
                }
            }
        } catch (_: Exception) {
            // MediaStore optional on sandboxed environments
        }

        targetFile.absolutePath
    }

    suspend fun loadSavedPhotos(context: Context): List<CapturedPhoto> = withContext(Dispatchers.IO) {
        val internalDir = File(context.filesDir, "photos")
        if (!internalDir.exists()) return@withContext emptyList()

        val files = internalDir.listFiles { f -> f.extension.equals("jpg", ignoreCase = true) }
            ?: return@withContext emptyList()

        files.sortedByDescending { it.lastModified() }.map { file ->
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, opts)
            CapturedPhoto(
                id = file.name,
                filePath = file.absolutePath,
                timestamp = file.lastModified(),
                width = opts.outWidth,
                height = opts.outHeight
            )
        }
    }

    suspend fun deletePhoto(filePath: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val file = File(filePath)
            if (file.exists()) file.delete() else false
        } catch (_: Exception) {
            false
        }
    }

    fun sharePhoto(context: Context, filePath: String) {
        try {
            val file = File(filePath)
            if (!file.exists()) return

            val authority = "${context.packageName}.fileprovider"
            val uri: Uri = try {
                FileProvider.getUriForFile(context, authority, file)
            } catch (_: Exception) {
                Uri.fromFile(file)
            }

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share Realme 12 Pro Photo"))
        } catch (_: Exception) {
            // Fallback
        }
    }
}
