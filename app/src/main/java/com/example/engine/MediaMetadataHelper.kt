package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaCodecList
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class ImportedMediaMetadata(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val displayName: String,
    val thumbnailPath: String?
)

data class CodecSummary(
    val name: String,
    val mimeTypes: String,
    val isEncoder: Boolean,
    val isHardwareAccelerated: Boolean
)

object MediaMetadataHelper {
    // 16 MB LRU cache optimized for 4GB RAM devices
    private val thumbnailCache = object : LruCache<String, Bitmap>(16 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    fun getCachedThumbnail(key: String): Bitmap? = thumbnailCache.get(key)

    suspend fun inspectMedia(
        context: Context,
        uri: Uri,
        isVideo: Boolean,
        isAudio: Boolean
    ): ImportedMediaMetadata = withContext(Dispatchers.IO) {
        val displayName = resolveDisplayName(context, uri)
        if (isAudio) {
            val retriever = MediaMetadataRetriever()
            var duration = 5000L
            try {
                retriever.setDataSource(context, uri)
                duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(500L) ?: 5000L
            } catch (_: Exception) {
            } finally {
                runCatching { retriever.release() }
            }
            return@withContext ImportedMediaMetadata(
                durationMs = duration,
                width = 0,
                height = 0,
                displayName = displayName,
                thumbnailPath = null
            )
        }

        if (!isVideo) {
            // Image inspection with bounded decode for 4GB RAM safety
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            runCatching {
                context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
            }
            val thumbPath = saveImageThumbnail(context, uri)
            return@withContext ImportedMediaMetadata(
                durationMs = 4000L,
                width = options.outWidth.coerceAtLeast(720),
                height = options.outHeight.coerceAtLeast(720),
                displayName = displayName,
                thumbnailPath = thumbPath
            )
        }

        val retriever = MediaMetadataRetriever()
        var duration = 5000L
        var width = 1080
        var height = 1920
        var thumbPath: String? = null
        try {
            retriever.setDataSource(context, uri)
            duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.coerceAtLeast(500L) ?: 5000L
            width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                ?.toIntOrNull() ?: 1080
            height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull() ?: 1920
            val frame = retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            if (frame != null) {
                val scaled = scaleBitmapDown(frame, 320)
                if (scaled !== frame) frame.recycle()
                thumbPath = persistThumbnailBitmap(context, scaled, "vid_${System.currentTimeMillis()}.jpg")
                thumbnailCache.put("${uri}_0", scaled)
            }
        } catch (_: Exception) {
        } finally {
            runCatching { retriever.release() }
        }
        ImportedMediaMetadata(
            durationMs = duration,
            width = width,
            height = height,
            displayName = displayName,
            thumbnailPath = thumbPath
        )
    }

    suspend fun getVideoFrameThumbnail(
        context: Context,
        uriString: String,
        timeMs: Long,
        targetHeightPx: Int = 96
    ): Bitmap? = withContext(Dispatchers.IO) {
        val cacheKey = "${uriString}_${timeMs / 500}_${targetHeightPx}"
        thumbnailCache.get(cacheKey)?.let { return@withContext it }

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, Uri.parse(uriString))
            val bmp = retriever.getFrameAtTime(
                timeMs * 1000L,
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            ) ?: return@withContext null
            val scaled = scaleBitmapDown(bmp, targetHeightPx)
            if (scaled !== bmp) bmp.recycle()
            thumbnailCache.put(cacheKey, scaled)
            scaled
        } catch (_: Exception) {
            null
        } finally {
            runCatching { retriever.release() }
        }
    }

    private fun saveImageThumbnail(context: Context, uri: Uri): String? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > 480 || bounds.outHeight / sample > 480) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val bmp = context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return null
            val scaled = scaleBitmapDown(bmp, 320)
            if (scaled !== bmp) bmp.recycle()
            persistThumbnailBitmap(context, scaled, "img_${System.currentTimeMillis()}.jpg")
        }.getOrNull()
    }

    private fun persistThumbnailBitmap(context: Context, bitmap: Bitmap, filename: String): String {
        val dir = File(context.cacheDir, "thumbnails").apply { mkdirs() }
        val file = File(dir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 82, out)
        }
        return file.absolutePath
    }

    private fun scaleBitmapDown(source: Bitmap, maxDimension: Int): Bitmap {
        val w = source.width
        val h = source.height
        if (w <= maxDimension && h <= maxDimension) return source
        val ratio = maxDimension.toFloat() / maxOf(w, h).toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(16)
        val newH = (h * ratio).toInt().coerceAtLeast(16)
        return Bitmap.createScaledBitmap(source, newW, newH, true)
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val name = cursor.getString(0)
                    if (!name.isNullOrBlank()) return name
                }
            }
        }
        return uri.lastPathSegment?.substringAfterLast('/') ?: "Media clip"
    }

    fun getDeviceCodecsInfo(): List<CodecSummary> {
        return runCatching {
            val list = MediaCodecList(MediaCodecList.REGULAR_CODECS)
            list.codecInfos
                .filter { info ->
                    info.supportedTypes.any {
                        it.startsWith("video/") || it.startsWith("audio/")
                    }
                }
                .take(24)
                .map { info ->
                    val hw = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                        info.isHardwareAccelerated
                    } else {
                        !info.name.contains("OMX.google", ignoreCase = true)
                    }
                    CodecSummary(
                        name = info.name,
                        mimeTypes = info.supportedTypes.joinToString(", "),
                        isEncoder = info.isEncoder,
                        isHardwareAccelerated = hw
                    )
                }
        }.getOrDefault(emptyList())
    }

    fun calculateCacheSizeBytes(context: Context): Long {
        fun dirSize(dir: File?): Long {
            if (dir == null || !dir.exists()) return 0L
            return dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        }
        return dirSize(context.cacheDir)
    }

    fun clearAppCache(context: Context) {
        thumbnailCache.evictAll()
        context.cacheDir.listFiles()?.forEach { child ->
            if (child.name != "sfx") {
                child.deleteRecursively()
            }
        }
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            else -> String.format("%.1f MB", bytes / (1024f * 1024f))
        }
    }
}
