package com.rafalgutkowski.rawcamera.util

import android.content.Context
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

object FileUtils {
    fun generateFile(context: Context, extension: String): File {
        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(context.getExternalFilesDir(null), "IMG_$timestamp.$extension")
    }
}
