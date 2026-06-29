package com.rafalgutkowski.rawcamera.utils

import java.io.File
import kotlin.math.sqrt

object FocalLengthUtils {

    private fun readSystemFile(path: String): String? {
        return try {
            File(path).takeIf { it.exists() }?.readText()?.trim()
        } catch (e: Exception) {
            null
        }
    }

    private fun runGetProp(prop: String): String? {
        return try {
            val process = Runtime.getRuntime().exec("getprop $prop")
            process.inputStream.bufferedReader().use { it.readLine() }
        } catch (e: Exception) {
            null
        }
    }

    // ───── XML ─────

    fun getSensorSizeFromXml(): Pair<Double, Double>? {
        val paths = listOf(
            "/vendor/etc/camera/camera_config.xml",
            "/system/etc/camera/camera_config.xml",
            "/vendor/etc/camera/camera_profiles.xml"
        )

        for (path in paths) {
            val content = readSystemFile(path) ?: continue
            val sensorRegex = Regex("""SensorSize[^>]*width="([\d.]+)"[^>]*height="([\d.]+)"""")
            val match = sensorRegex.find(content)
            if (match != null) {
                val w = match.groupValues[1].toDoubleOrNull()
                val h = match.groupValues[2].toDoubleOrNull()
                if (w != null && h != null) return w to h
            }
        }
        return null
    }

    fun getFocalLengthFromXml(): Double? {
        val paths = listOf(
            "/vendor/etc/camera/camera_config.xml",
            "/system/etc/camera/camera_config.xml",
            "/vendor/etc/camera/camera_profiles.xml"
        )

        for (path in paths) {
            val content = readSystemFile(path) ?: continue
            val regex = Regex("""FocalLength[^>]*value="([\d.]+)"""")
            val match = regex.find(content)
            if (match != null) return match.groupValues[1].toDoubleOrNull()
        }
        return null
    }

    // ───── /sys ─────

    fun getSensorSizeFromSys(): Pair<Double, Double>? {
        val baseDir = File("/sys/class/video4linux")
        if (!baseDir.exists()) return null

        val entries = baseDir.listFiles() ?: return null

        for (entry in entries) {
            val sensorFile = File(entry, "device/sensor_size")
            if (!sensorFile.exists()) continue

            val text = readSystemFile(sensorFile.absolutePath)
            val match = Regex("""([\d.]+)x([\d.]+)""").find(text ?: continue)
            if (match != null) {
                val w = match.groupValues[1].toDoubleOrNull()
                val h = match.groupValues[2].toDoubleOrNull()
                if (w != null && h != null) return w to h
            }
        }
        return null
    }

    fun getFocalLengthFromSys(): Double? {
        val baseDir = File("/sys/class/video4linux")
        if (!baseDir.exists()) return null

        val entries = baseDir.listFiles() ?: return null

        for (entry in entries) {
            val focalFile = File(entry, "device/focal_length")
            if (!focalFile.exists()) continue

            val value = readSystemFile(focalFile.absolutePath)?.toDoubleOrNull()
            if (value != null) return value
        }
        return null
    }

    // ───── getprop ─────

    fun getFocalLengthFromGetProp(): Double? {
        val keys = listOf(
            "ro.camera.focal.length",
            "persist.vendor.camera.focal.length",
            "persist.camera.focal.length"
        )
        for (key in keys) {
            val result = runGetProp(key)?.toDoubleOrNull()
            if (result != null) return result
        }
        return null
    }

    // ───── Final decision ─────

    fun getBestFocalLength(): Double? {
        return getFocalLengthFromXml()
            ?: getFocalLengthFromSys()
            ?: getFocalLengthFromGetProp()
    }

    fun getBestSensorSize(): Pair<Double, Double>? {
        return getSensorSizeFromXml()
            ?: getSensorSizeFromSys()
    }

    fun getCurrentFocalLengthString(zoom: Double = 1.0): String {
        val focal = getBestFocalLength()
        val sensor = getBestSensorSize()
        if (focal == null || sensor == null) return "– mm"

        val (w, h) = sensor
        val diagonal = sqrt(w * w + h * h)
        val crop = 43.3 / diagonal
        val eqFocal = focal * crop * zoom

        return "%.1f mm".format(eqFocal)
    }
}
