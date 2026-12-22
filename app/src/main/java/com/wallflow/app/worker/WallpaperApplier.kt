package com.wallflow.app.worker

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.os.Build
import com.wallflow.app.data.BuiltInWallpapers
import com.wallflow.app.data.WallpaperCategory
import com.wallflow.app.data.WallpaperItem
import com.wallflow.app.data.WallpaperRenderer
import com.wallflow.app.data.WallpaperSource
import com.wallflow.app.data.WallpaperTarget

object WallpaperApplier {

    fun allAvailable(customUris: Set<String>): List<WallpaperItem> {
        val localItems = customUris.mapIndexed { index, uri ->
            WallpaperItem(
                id = "uri:$uri",
                title = "My Photo ${index + 1}",
                category = WallpaperCategory.GALLERY,
                source = WallpaperSource.LocalUri(uri)
            )
        }
        return localItems + BuiltInWallpapers.items
    }

    fun apply(context: Context, item: WallpaperItem, target: WallpaperTarget): Boolean {
        val metrics = context.resources.displayMetrics
        val width = metrics.widthPixels.coerceAtLeast(1080)
        val height = metrics.heightPixels.coerceAtLeast(1920)
        val raw = WallpaperRenderer.loadBitmap(context, item, width, height) ?: return false
        val scaled = centerCrop(raw, width, height)

        return runCatching {
            val wm = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                val flags = when (target) {
                    WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                    WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                    WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                }
                wm.setBitmap(scaled, null, true, flags)
            } else {
                wm.setBitmap(scaled)
            }
            true
        }.getOrDefault(false)
    }

    private fun centerCrop(source: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val srcRatio = source.width.toFloat() / source.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()

        val cropW: Int
        val cropH: Int
        if (srcRatio > dstRatio) {
            cropH = source.height
            cropW = (cropH * dstRatio).toInt()
        } else {
            cropW = source.width
            cropH = (cropW / dstRatio).toInt()
        }
        val x = ((source.width - cropW) / 2).coerceAtLeast(0)
        val y = ((source.height - cropH) / 2).coerceAtLeast(0)
        val cropped = Bitmap.createBitmap(source, x, y, cropW, cropH)
        return if (cropped.width == targetW && cropped.height == targetH) {
            cropped
        } else {
            Bitmap.createScaledBitmap(cropped, targetW, targetH, true)
        }
    }
}
