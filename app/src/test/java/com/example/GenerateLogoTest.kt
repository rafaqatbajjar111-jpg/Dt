package com.example

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [36])
class GenerateLogoTest {

    @Test
    fun generate_png_logo() {
        val size = 512
        val bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // Background - Deep Black/Cyber Dark
        val bgPaint = Paint().apply {
            color = 0xFF0A0F1D.toInt()
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), bgPaint)
        
        // Glowing Neon Cyan circle boundary
        val strokePaint = Paint().apply {
            color = 0xFF00FFCC.toInt()
            strokeWidth = 10f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 24f, strokePaint)
        
        // Glowing Neon Circle accent (slightly thinner)
        val arcPaint = Paint().apply {
            color = 0xFF00FF66.toInt()
            strokeWidth = 4f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        canvas.drawCircle(size / 2f, size / 2f, size / 2f - 38f, arcPaint)

        // Draw the main stylized chunky letter "D" in bright Neon Green
        val dPaint = Paint().apply {
            color = 0xFF00FF66.toInt()
            strokeWidth = 16f
            style = Paint.Style.STROKE
            isAntiAlias = true
            strokeCap = Paint.Cap.ROUND
        }
        
        val dLeft = size * 0.26f
        val dTop = size * 0.18f
        val dRight = size * 0.64f
        val dBottom = size * 0.62f
        
        val path = Path().apply {
            moveTo(dLeft, dTop)
            lineTo(dRight - 70f, dTop)
            val rectF = RectF(dRight - 140f, dTop, dRight, dBottom)
            arcTo(rectF, -90f, 180f, false)
            lineTo(dLeft, dBottom)
            close()
        }
        canvas.drawPath(path, dPaint)
        
        // Draw vertical financial growth bar charts inside the "D"
        val barPaint = Paint().apply {
            color = 0xFF00FF66.toInt()
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        
        // Left Column of Bar Chart
        canvas.drawRect(size * 0.35f, size * 0.46f, size * 0.40f, size * 0.60f, barPaint)
        
        // Middle Column of Bar Chart
        canvas.drawRect(size * 0.43f, size * 0.39f, size * 0.48f, size * 0.60f, barPaint)
        
        // Right Column (Thicker data bar with upward arrow)
        canvas.drawRect(size * 0.51f, size * 0.30f, size * 0.56f, size * 0.60f, barPaint)
        
        // Arrowhead on top of Right Column (Upward pointing for high earnings)
        val arrowPath = Path().apply {
            moveTo(size * 0.46f, size * 0.30f)
            lineTo(size * 0.535f, size * 0.18f)
            lineTo(size * 0.61f, size * 0.30f)
            close()
        }
        canvas.drawPath(arrowPath, barPaint)
        
        // Draw small Neon circle on right for the Rupees symbol (₹)
        val rupeeCirclePaint = Paint().apply {
            color = 0xFF00FFCC.toInt()
            strokeWidth = 4f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        val ruX = size * 0.74f
        val ruY = size * 0.52f
        val ruR = 28f
        canvas.drawCircle(ruX, ruY, ruR, rupeeCirclePaint)
        
        // Rupees symbol (₹) text inside the small neon circle
        val rupeeTextPaint = Paint().apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 34f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        // Offset Y slightly for center alignment
        canvas.drawText("₹", ruX, ruY + 12f, rupeeTextPaint)
        
        // White futuristic Heading: "DATA SELL"
        val textPaint = Paint().apply {
            color = 0xFFFFFFFF.toInt()
            textSize = 44f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("DATA SELL", size / 2f, size * 0.77f, textPaint)
        
        // Subtitle slogan: "SELL DATA • EARN MONEY"
        val subPaint = Paint().apply {
            color = 0xFF00FF66.toInt()
            textSize = 20f
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("SELL DATA • EARN MONEY", size / 2f, size * 0.84f, subPaint)
        
        // Save to PNG file inside drawables
        val userDir = System.getProperty("user.dir") ?: ""
        val destFile = File(userDir, "src/main/res/drawable/app_logo.png")
        destFile.parentFile?.mkdirs()
        FileOutputStream(destFile).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        println("SUCCESSFULLY GENERATED PNG LOGO AT: " + destFile.absolutePath)
    }
}
