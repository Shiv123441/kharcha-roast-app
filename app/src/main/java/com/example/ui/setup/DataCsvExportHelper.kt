package com.example.ui.setup

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.R
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface CsvExportOutcome {
  data class SavedToPickedFile(val recordCount: Int) : CsvExportOutcome

  data object SharedSheet : CsvExportOutcome

  data object SavedToDownloads : CsvExportOutcome

  data object Failed : CsvExportOutcome
}

object DataCsvExportHelper {

  suspend fun writeCsvToUri(
    context: Context,
    uri: Uri,
    csvContent: String,
  ): Boolean =
    withContext(Dispatchers.IO) {
      runCatching {
        context.contentResolver.openOutputStream(uri)?.use { out ->
          out.write(csvContent.toByteArray(Charsets.UTF_8))
          out.flush()
        } ?: return@runCatching false
        true
      }.getOrDefault(false)
    }

  suspend fun shareOrSaveCsvFallback(
    context: Context,
    csvContent: String,
    fileName: String,
  ): CsvExportOutcome {
    return try {
      val cacheFile =
        withContext(Dispatchers.IO) {
          val dir = File(context.cacheDir, "exports").apply { mkdirs() }
          val target = File(dir, fileName)
          FileOutputStream(target).use { out ->
            out.write(csvContent.toByteArray(Charsets.UTF_8))
            out.flush()
          }
          target
        }

      val uri =
        FileProvider.getUriForFile(
          context,
          "${context.packageName}.fileprovider",
          cacheFile,
        )

      val sendIntent =
        Intent(Intent.ACTION_SEND).apply {
          type = "text/csv"
          putExtra(Intent.EXTRA_STREAM, uri)
          putExtra(Intent.EXTRA_SUBJECT, fileName)
          clipData = ClipData.newRawUri(fileName, uri)
          addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

      if (sendIntent.resolveActivity(context.packageManager) != null) {
        val chooser =
          Intent.createChooser(
            sendIntent,
            context.getString(R.string.setup_export_csv),
          ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
          }
        context.startActivity(chooser)
        CsvExportOutcome.SharedSheet
      } else {
        if (saveCsvToDownloads(context, csvContent, fileName)) {
          CsvExportOutcome.SavedToDownloads
        } else {
          CsvExportOutcome.Failed
        }
      }
    } catch (_: ActivityNotFoundException) {
      if (saveCsvToDownloads(context, csvContent, fileName)) {
        CsvExportOutcome.SavedToDownloads
      } else {
        CsvExportOutcome.Failed
      }
    } catch (_: Exception) {
      if (saveCsvToDownloads(context, csvContent, fileName)) {
        CsvExportOutcome.SavedToDownloads
      } else {
        CsvExportOutcome.Failed
      }
    }
  }

  private suspend fun saveCsvToDownloads(
    context: Context,
    csvContent: String,
    fileName: String,
  ): Boolean =
    withContext(Dispatchers.IO) {
      runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
          val values =
            ContentValues().apply {
              put(MediaStore.Downloads.DISPLAY_NAME, fileName)
              put(MediaStore.Downloads.MIME_TYPE, "text/csv")
              put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/KharchaRoast")
              put(MediaStore.Downloads.IS_PENDING, 1)
            }
          val resolver = context.contentResolver
          val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: return@runCatching false
          resolver.openOutputStream(uri)?.use { out ->
            out.write(csvContent.toByteArray(Charsets.UTF_8))
            out.flush()
          } ?: return@runCatching false
          values.clear()
          values.put(MediaStore.Downloads.IS_PENDING, 0)
          resolver.update(uri, values, null, null)
          true
        } else {
          val downloadsDir =
            context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir
          val dir = File(downloadsDir, "KharchaRoast").apply { mkdirs() }
          val target = File(dir, fileName)
          FileOutputStream(target).use { out ->
            out.write(csvContent.toByteArray(Charsets.UTF_8))
            out.flush()
          }
          true
        }
      }.getOrDefault(false)
    }
}
