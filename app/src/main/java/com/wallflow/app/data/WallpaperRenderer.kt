package com.wallflow.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.net.Uri
import kotlin.math.sin
import kotlin.random.Random

/**
 * Renders either a built-in procedural wallpaper or decodes a user-selected gallery URI
 * at crisp phone screen resolution without needing network access.
 */
object WallpaperRenderer {

    fun loadBitmap(
        context: Context,
        item: WallpaperItem,
        width: Int = 1080,
        height: Int = 2400
    ): Bitmap? {
        return when (val src = item.source) {
            is WallpaperSource.BuiltIn -> renderBuiltIn(src, width, height, item.id.hashCode())
            is WallpaperSource.DrawableRes -> decodeResource(context, src.resId, width, height)
            is WallpaperSource.LocalUri -> decodeUri(context, Uri.parse(src.uriString), width, height)
        }
    }

    private fun decodeResource(context: Context, resId: Int, reqW: Int, reqH: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, resId, bounds)
            var sample = 1
            while ((bounds.outWidth / sample) > reqW * 2 || (bounds.outHeight / sample) > reqH * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeResource(context.resources, resId, opts)
        }.getOrNull()
    }

    private fun decodeUri(context: Context, uri: Uri, reqW: Int, reqH: Int): Bitmap? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while ((bounds.outWidth / sample) > reqW * 2 || (bounds.outHeight / sample) > reqH * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
        }.getOrNull()
    }

    private fun renderBuiltIn(
        src: WallpaperSource.BuiltIn,
        w: Int,
        h: Int,
        seed: Int
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        val c = src.colors.map { it.toInt() }
        val rng = Random(seed)

        // Base sky / background gradient
        paint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            c.take(3).toIntArray(),
            null,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        paint.shader = null

        when (src.styleKey) {
            "mountain" -> {
                drawStars(canvas, w, h, 80, rng)
                drawGlow(canvas, w * 0.5f, h * 0.52f, w * 0.45f, c.last(), 0x88)
                drawRidge(canvas, w, h, h * 0.60f, h * 0.045f, 0xCC3A4058.toInt(), rng)
                drawRidge(canvas, w, h, h * 0.69f, h * 0.05f, 0xE6262C40.toInt(), rng)
                drawRidge(canvas, w, h, h * 0.79f, h * 0.045f, 0xFF141824.toInt(), rng)
            }
            "dunes" -> {
                paint.color = 0xEEFFE8C0.toInt()
                canvas.drawCircle(w * 0.62f, h * 0.42f, w * 0.14f, paint)
                drawWave(canvas, w, h, 0.58f, 0.045f, c[2], 0.4f)
                drawWave(canvas, w, h, 0.69f, 0.055f, 0xFF8A4431.toInt(), 2.1f)
                drawWave(canvas, w, h, 0.80f, 0.048f, 0xFF50231A.toInt(), 4.0f)
            }
            "aurora" -> {
                drawStars(canvas, w, h, 140, rng)
                drawGlow(canvas, w * 0.28f, h * 0.34f, w * 0.55f, c[2], 0x77)
                drawGlow(canvas, w * 0.72f, h * 0.28f, w * 0.50f, c[3], 0x66)
                drawRidge(canvas, w, h, h * 0.77f, h * 0.055f, 0xFF050C14.toInt(), rng)
                drawRidge(canvas, w, h, h * 0.86f, h * 0.04f, 0xFF020508.toInt(), rng)
            }
            "eclipse" -> {
                val cx = w * 0.5f
                val cy = h * 0.44f
                val r = w * 0.24f
                drawGlow(canvas, cx, cy, r * 2.1f, c[2], 0xCC)
                paint.color = Color.BLACK
                canvas.drawCircle(cx, cy, r, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = w * 0.005f
                paint.color = c[3]
                canvas.drawArc(RectF(cx - r, cy - r, cx + r, cy + r), -150f, 190f, false, paint)
                paint.style = Paint.Style.FILL
            }
            "moon" -> {
                drawStars(canvas, w, h, 65, rng)
                val cx = w * 0.5f
                val cy = h * 0.42f
                val r = w * 0.2f
                drawGlow(canvas, cx, cy, r * 2.2f, c[2], 0x44)
                paint.color = c[2]
                canvas.drawCircle(cx, cy, r, paint)
                paint.color = Color.BLACK
                canvas.drawCircle(cx + r * 0.36f, cy - r * 0.14f, r * 0.92f, paint)
            }
            "rings" -> {
                paint.style = Paint.Style.STROKE
                for (i in 0 until 6) {
                    val r = w * (0.14f + i * 0.085f)
                    paint.color = Color.argb((210 - i * 32).coerceAtLeast(30), 16, 185, 129)
                    paint.strokeWidth = w * (0.008f - i * 0.0009f)
                    canvas.drawCircle(w * 0.5f, h * 0.5f, r, paint)
                }
                paint.style = Paint.Style.FILL
                drawGlow(canvas, w * 0.5f, h * 0.5f, w * 0.28f, c[3], 0x66)
            }
            "waves" -> {
                drawWave(canvas, w, h, 0.25f, 0.06f, c[2], 0.5f)
                drawWave(canvas, w, h, 0.44f, 0.055f, c[3], 2.0f)
                drawWave(canvas, w, h, 0.64f, 0.065f, c[1], 3.7f)
                drawWave(canvas, w, h, 0.80f, 0.05f, c[0], 5.1f)
            }
            "glow" -> {
                drawGlow(canvas, w * 0.26f, h * 0.28f, w * 0.65f, c[2], 0xAA)
                drawGlow(canvas, w * 0.78f, h * 0.52f, w * 0.68f, c[1], 0xAA)
                drawGlow(canvas, w * 0.40f, h * 0.78f, w * 0.58f, c[3], 0x99)
            }
            "circles" -> {
                paint.color = Color.argb(90, 94, 234, 212)
                canvas.drawCircle(w * 0.22f, h * 0.25f, w * 0.42f, paint)
                paint.color = Color.argb(80, 56, 189, 248)
                canvas.drawCircle(w * 0.82f, h * 0.42f, w * 0.46f, paint)
                paint.color = Color.argb(70, 16, 185, 129)
                canvas.drawCircle(w * 0.36f, h * 0.72f, w * 0.50f, paint)
            }
            "saturn" -> {
                drawStars(canvas, w, h, 160, rng)
                val cx = w * 0.5f
                val cy = h * 0.5f
                val r = w * 0.2f
                paint.shader = RadialGradient(
                    cx - r * 0.3f, cy - r * 0.3f, r * 1.4f,
                    intArrayOf(c[3], c[2], 0xFF3B2C1E.toInt()), null, Shader.TileMode.CLAMP
                )
                canvas.drawCircle(cx, cy, r, paint)
                paint.shader = null
                canvas.save()
                canvas.rotate(-16f, cx, cy)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = w * 0.042f
                paint.color = Color.argb(175, 243, 223, 193)
                canvas.drawArc(
                    RectF(cx - r * 2.1f, cy - r * 0.42f, cx + r * 2.1f, cy + r * 0.42f),
                    0f, 180f, false, paint
                )
                paint.style = Paint.Style.FILL
                canvas.restore()
            }
            "nebula" -> {
                drawGlow(canvas, w * 0.3f, h * 0.32f, w * 0.65f, c[1], 0x77)
                drawGlow(canvas, w * 0.74f, h * 0.56f, w * 0.65f, c[2], 0x66)
                drawGlow(canvas, w * 0.46f, h * 0.78f, w * 0.55f, c[3], 0x44)
                drawStars(canvas, w, h, 180, rng)
            }
            else -> {
                // Red planet horizon
                drawStars(canvas, w, h, 110, rng)
                val cx = w * 0.5f
                val cy = h * 1.12f
                val r = h * 0.58f
                drawGlow(canvas, cx, cy, r * 1.14f, c[3], 0x99)
                paint.color = c[2]
                canvas.drawCircle(cx, cy, r, paint)
            }
        }
        return bitmap
    }

    private fun drawStars(canvas: Canvas, w: Int, h: Int, count: Int, rng: Random) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            p.color = Color.argb(rng.nextInt(90, 220), 255, 255, 255)
            val r = rng.nextFloat() * (w / 420f) + 0.8f
            canvas.drawCircle(rng.nextFloat() * w, rng.nextFloat() * h * 0.82f, r, p)
        }
    }

    private fun drawGlow(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int, alpha: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val start = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))
        val end = Color.argb(0, Color.red(color), Color.green(color), Color.blue(color))
        p.shader = RadialGradient(cx, cy, radius, intArrayOf(start, end), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, radius, p)
    }

    private fun drawRidge(
        canvas: Canvas,
        w: Int,
        h: Int,
        baseY: Float,
        amp: Float,
        color: Int,
        rng: Random
    ) {
        val path = Path().apply { moveTo(0f, h.toFloat()) }
        val step = w / 28f
        var x = 0f
        while (x <= w + step) {
            val y = baseY + sin((x / w) * Math.PI * 2.4).toFloat() * amp + (rng.nextFloat() - 0.5f) * amp * 0.5f
            path.lineTo(x, y)
            x += step
        }
        path.lineTo(w.toFloat(), h.toFloat())
        path.close()
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawPath(path, p)
    }

    private fun drawWave(
        canvas: Canvas,
        w: Int,
        h: Int,
        baseFrac: Float,
        ampFrac: Float,
        color: Int,
        phase: Float
    ) {
        val path = Path().apply { moveTo(0f, h.toFloat()) }
        val step = w / 40f
        var x = 0f
        while (x <= w + step) {
            val y = h * baseFrac + sin((x / w) * Math.PI * 2.0 + phase).toFloat() * h * ampFrac
            path.lineTo(x, y)
            x += step
        }
        path.lineTo(w.toFloat(), h.toFloat())
        path.close()
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawPath(path, p)
    }
}
