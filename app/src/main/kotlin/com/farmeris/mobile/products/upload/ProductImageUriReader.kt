package com.farmeris.mobile.products.upload

import android.content.ContentResolver
import android.net.Uri
import android.provider.OpenableColumns
import com.farmeris.mobile.products.model.ProductUploadImage

class ProductImageUriReader(
    private val contentResolver: ContentResolver,
) {
    fun read(uri: Uri): ProductUploadImage? {
        val bytes = runCatching {
            contentResolver.openInputStream(uri)?.use { inputStream ->
                inputStream.readBytes()
            }
        }.getOrNull() ?: return null

        val mimeType = contentResolver.getType(uri).orEmpty().ifBlank { "application/octet-stream" }
        val fileName = queryDisplayName(uri).ifBlank { "upload_${System.currentTimeMillis()}" }

        return ProductUploadImage(
            fileName = fileName,
            mimeType = mimeType,
            bytes = bytes,
        )
    }

    private fun queryDisplayName(uri: Uri): String {
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME)
        return runCatching {
            contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex == -1 || !cursor.moveToFirst()) {
                    ""
                } else {
                    cursor.getString(nameIndex).orEmpty()
                }
            }.orEmpty()
        }.getOrDefault("")
    }
}
