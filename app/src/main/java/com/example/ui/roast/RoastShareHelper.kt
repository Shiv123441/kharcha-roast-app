package com.example.ui.roast

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.RoastVerdict
import java.io.File
import java.io.FileOutputStream
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface ShareRoastOutcome {
  data object Shared : ShareRoastOutcome

  data object DownloadedFallback : ShareRoastOutcome

  data object Failed : ShareRoastOutcome
}

object RoastShareHelper {

  private const val CARD_WIDTH = 1080
  private const val CARD_HEIGHT = 1920

  suspend fun shareOrDownloadRoastCard(
    context: Context,
    verdict: RoastVerdict,
  ): ShareRoastOutcome {
    val bitmap =
      withContext(Dispatchers.Default) {
        renderRoastCardBitmap(context, verdict)
      }

    return try {
      val cacheFile =
        withContext(Dispatchers.IO) {
          val dir = File(context.cacheDir, "roasts").apply { mkdirs() }
          val file = File(dir, "kharcha_roast_${verdict.dateKey}.png")
          FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          }
          file
        }

      val uri =
        FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          cacheFile,
        )

      val sendIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "image/png"
          putExtra(Intent.EXTRA_STREAM, uri)
          clipData = ClipData.newRawUri("Kharcha Roast Verdict", uri)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

      val canShare = sendIntent.resolveActivity(context.packageManager) != null
      if (canShare) {
        val chooser =
          Intent.createChooser(
            sendIntent,
            context.getString(R.string.roast_share_chooser_title),
          ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        context.startActivity(chooser)
        ShareRoastOutcome.Shared
      } else {
        val saved = saveBitmapToPictures(context, bitmap, verdict.dateKey)
        if (saved) ShareRoastOutcome.DownloadedFallback else ShareRoastOutcome.Failed
      }
    } catch (_: ActivityNotFoundException) {
      val saved = saveBitmapToPictures(context, bitmap, verdict.dateKey)
      if (saved) ShareRoastOutcome.DownloadedFallback else ShareRoastOutcome.Failed
    } catch (_: Exception) {
      val saved = saveBitmapToPictures(context, bitmap, verdict.dateKey)
      if (saved) ShareRoastOutcome.DownloadedFallback else ShareRoastOutcome.Failed
    } finally {
      bitmap.recycle()
    }
  }

  private suspend fun saveBitmapToPictures(
    context: Context,
    bitmap: Bitmap,
    dateKey: String,
  ): Boolean =
    withContext(Dispatchers.IO) {
      val fileName = "KharchaRoast_${dateKey}_${System.currentTimeMillis()}.png"
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values =
            ContentValues().apply {
              put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
              put(MediaStore.Images.Media.MIME_TYPE, "image/png")
              put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/KharchaRoast")
              put(MediaStore.Images.Media.IS_PENDING, 1)
            }
          val resolver = context.contentResolver
          val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@runCatching false
          resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          } ?: return@runCatching false
          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
          true
        } else {
          val picturesDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
            ?: context.filesDir
          val dir = File(picturesDir, "KharchaRoast").apply { mkdirs() }
          val target = File(dir, fileName)
          FileOutputStream(target).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
          }
          true
        }
      }.getOrDefault(false)
    }

  private fun renderRoastCardBitmap(context: Context, verdict: RoastVerdict): Bitmap {
    val bitmap = Bitmap.createBitmap(CARD_WIDTH, CARD_HEIGHT, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val voidBg = Color.parseColor("#0B0B14")
    val cardSurface = Color.parseColor("#13131F")
    val cardBorder = Color.parseColor("#2A2A3F")
    val neonLime = Color.parseColor("#00FF66")
    val roastRed = Color.parseColor("#FF4D5E")
    val purpleGlow = Color.parseColor("#7C3AED")
    val lightPurple = Color.parseColor("#C3B5FF")
    val whiteText = Color.parseColor("#F4F4FA")
    val mutedText = Color.parseColor("#9A9AB4")

    val unboundedTypeface =
      ResourcesCompat.getFont(context, R.font.unbounded) ?: Typeface.DEFAULT_BOLD
    val figtreeTypeface =
      ResourcesCompat.getFont(context, R.font.figtree) ?: Typeface.SANS_SERIF

    // 1. Background #0B0B14 + soft purple & lime ambient radial glows
    canvas.drawColor(voidBg)

    val topGlowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          RadialGradient(
            CARD_WIDTH * 0.5f,
            260f,
            720f,
            Color.argb(68, 124, 58, 237),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), topGlowPaint)

    val bottomLimeGlowPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader =
          RadialGradient(
            CARD_WIDTH * 0.5f,
            CARD_HEIGHT - 220f,
            640f,
            Color.argb(38, 0, 255, 102),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRect(0f, 0f, CARD_WIDTH.toFloat(), CARD_HEIGHT.toFloat(), bottomLimeGlowPaint)

    // 2. Main 9:16 inner card container with lime accent bar
    val cardRect = RectF(72f, 150f, CARD_WIDTH - 72f, CARD_HEIGHT - 280f)
    val cardFillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cardSurface
        style = Paint.Style.FILL
      }
    canvas.drawRoundRect(cardRect, 48f, 48f, cardFillPaint)

    val cardBorderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        shader =
          LinearGradient(
            cardRect.left,
            cardRect.top,
            cardRect.right,
            cardRect.bottom,
            intArrayOf(
              Color.argb(140, 0, 255, 102),
              cardBorder,
              Color.argb(120, 124, 58, 237),
            ),
            null,
            Shader.TileMode.CLAMP,
          )
      }
    canvas.drawRoundRect(cardRect, 48f, 48f, cardBorderPaint)

    // Top lime accent strip inside card
    val accentBarPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = neonLime
      }
    canvas.drawRoundRect(
      RectF(cardRect.centerX() - 90f, cardRect.top + 36f, cardRect.centerX() + 90f, cardRect.top + 46f),
      5f,
      5f,
      accentBarPaint,
    )

    // 3. Top pill: NIGHTLY ROAST · DATE · TONE
    val toneLabel = context.getString(verdict.tone.labelRes).uppercase(Locale.getDefault())
    val headerLabel = "NIGHTLY ROAST  ·  ${verdict.displayDate.uppercase(Locale.getDefault())}  ·  $toneLabel"
    val pillPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#211A44")
      }
    val pillBorderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = purpleGlow
      }
    val headerTextPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(figtreeTypeface, Typeface.BOLD)
        textSize = 26f
        letterSpacing = 0.08f
        color = lightPurple
        textAlign = Paint.Align.CENTER
      }
    val pillWidth = headerTextPaint.measureText(headerLabel) + 72f
    val pillRect =
      RectF(
        cardRect.centerX() - pillWidth / 2f,
        cardRect.top + 96f,
        cardRect.centerX() + pillWidth / 2f,
        cardRect.top + 162f,
      )
    canvas.drawRoundRect(pillRect, 33f, 33f, pillPaint)
    canvas.drawRoundRect(pillRect, 33f, 33f, pillBorderPaint)
    canvas.drawText(headerLabel, cardRect.centerX(), pillRect.centerY() + 9f, headerTextPaint)

    // 4. Emoji badge
    val emoji = if (verdict.isOverBudget) "\uD83E\uDD26" else "\uD83C\uDF89"
    val accentColor = if (verdict.isOverBudget) roastRed else neonLime
    val emojiCircleCenterY = cardRect.top + 330f

    val emojiBgPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(34, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
      }
    val emojiRingPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.argb(140, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
      }
    canvas.drawCircle(cardRect.centerX(), emojiCircleCenterY, 96f, emojiBgPaint)
    canvas.drawCircle(cardRect.centerX(), emojiCircleCenterY, 96f, emojiRingPaint)

    val emojiPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 96f
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(emoji, cardRect.centerX(), emojiCircleCenterY + 34f, emojiPaint)

    // 5. "Budget ₹3,333 · Spent ₹4,200"
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("en-IN"))
    val statsLine =
      context.getString(
        R.string.roast_share_stats,
        formatter.format(verdict.dailyBudget),
        formatter.format(verdict.spent),
      )
    val statsPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(figtreeTypeface, Typeface.BOLD)
        textSize = 36f
        color = neonLime
        textAlign = Paint.Align.CENTER
        fontFeatureSettings = "tnum"
      }
    canvas.drawText(statsLine, cardRect.centerX(), emojiCircleCenterY + 188f, statsPaint)

    // Subtle divider line
    val dividerPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = cardBorder
        strokeWidth = 2f
      }
    canvas.drawLine(
      cardRect.left + 84f,
      emojiCircleCenterY + 236f,
      cardRect.right - 84f,
      emojiCircleCenterY + 236f,
      dividerPaint,
    )

    // 6. Verdict text via StaticLayout
    val textWidth = (cardRect.width() - 144f).toInt()
    val verdictPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = figtreeTypeface
        textSize = 44f
        color = whiteText
      }
    val staticLayout =
      StaticLayout.Builder.obtain(
        verdict.message,
        0,
        verdict.message.length,
        verdictPaint,
        textWidth,
      )
        .setAlignment(Layout.Alignment.ALIGN_CENTER)
        .setLineSpacing(14f, 1.12f)
        .build()

    val textTop = emojiCircleCenterY + 300f
    canvas.save()
    canvas.translate(cardRect.left + 72f, textTop)
    staticLayout.draw(canvas)
    canvas.restore()

    // 7. Bottom app branding
    val brandY = CARD_HEIGHT - 160f
    val prefix = "Kharcha "
    val suffix = "Roast"
    val brandPrefixPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(unboundedTypeface, Typeface.BOLD)
        textSize = 44f
        color = whiteText
      }
    val brandSuffixPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = Typeface.create(unboundedTypeface, Typeface.BOLD)
        textSize = 44f
        color = neonLime
      }
    val prefixWidth = brandPrefixPaint.measureText(prefix)
    val suffixWidth = brandSuffixPaint.measureText(suffix)
    val startX = CARD_WIDTH / 2f - (prefixWidth + suffixWidth) / 2f
    canvas.drawText(prefix, startX, brandY, brandPrefixPaint)
    canvas.drawText(suffix, startX + prefixWidth, brandY, brandSuffixPaint)

    val taglinePaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = figtreeTypeface
        textSize = 26f
        color = mutedText
        textAlign = Paint.Align.CENTER
      }
    canvas.drawText(
      context.getString(R.string.roast_share_tagline),
      CARD_WIDTH / 2f,
      brandY + 46f,
      taglinePaint,
    )

    return bitmap
  }
}
