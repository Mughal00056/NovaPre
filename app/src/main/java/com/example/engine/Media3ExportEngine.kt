package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.provider.MediaStore
import androidx.annotation.OptIn
import androidx.media3.common.Effect
import androidx.media3.common.MediaItem
import androidx.media3.common.audio.AudioProcessor
import androidx.media3.common.audio.ChannelMixingAudioProcessor
import androidx.media3.common.audio.ChannelMixingMatrix
import androidx.media3.common.audio.SonicAudioProcessor
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BitmapOverlay
import androidx.media3.effect.Brightness
import androidx.media3.effect.Contrast
import androidx.media3.effect.Crop
import androidx.media3.effect.HslAdjustment
import androidx.media3.effect.OverlayEffect
import androidx.media3.effect.Presentation
import androidx.media3.effect.RgbFilter
import androidx.media3.effect.ScaleAndRotateTransformation
import androidx.media3.effect.SpeedChangeEffect
import androidx.media3.effect.TextureOverlay
import androidx.media3.transformer.Composition
import androidx.media3.transformer.DefaultEncoderFactory
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.EditedMediaItemSequence
import androidx.media3.transformer.Effects
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.ProgressHolder
import androidx.media3.transformer.Transformer
import androidx.media3.transformer.VideoEncoderSettings
import com.example.domain.model.ExportSettings
import com.example.domain.model.FilterPreset
import com.example.domain.model.LayerType
import com.example.domain.model.TimelineClip
import com.example.domain.model.VideoProject
import com.google.common.collect.ImmutableList
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

sealed interface ExportUiState {
    data object Idle : ExportUiState
    data class Exporting(val progressPercent: Int) : ExportUiState
    data class Completed(
        val outputUri: Uri,
        val filePath: String,
        val fileSizeBytes: Long
    ) : ExportUiState
    data class Error(val message: String) : ExportUiState
}

@OptIn(UnstableApi::class)
class Media3ExportEngine(private val context: Context) {

    private val _exportState = MutableStateFlow<ExportUiState>(ExportUiState.Idle)
    val exportState: StateFlow<ExportUiState> = _exportState.asStateFlow()

    private var activeTransformer: Transformer? = null
    private val mainHandler = Handler(Looper.getMainLooper())
    private val progressHolder = ProgressHolder()

    fun resetState() {
        _exportState.value = ExportUiState.Idle
    }

    fun cancelExport() {
        mainHandler.removeCallbacksAndMessages(null)
        activeTransformer?.cancel()
        activeTransformer = null
        _exportState.value = ExportUiState.Idle
    }

    fun startExport(project: VideoProject, settings: ExportSettings) {
        cancelExport()
        _exportState.value = ExportUiState.Exporting(0)

        val (outW, outH) = computeExportDimensions(project, settings)
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val tempOutputFile = File(exportDir, "NovaExport_${System.currentTimeMillis()}.mp4")

        val videoClips = project.clips
            .filter { it.isVisible && (it.type == LayerType.VIDEO || it.type == LayerType.IMAGE) && it.mediaUri != null }
            .sortedBy { it.timelineStartMs }

        val overlayBitmap = BitmapOverlayRenderer.renderOverlayBitmap(context, project, outW, outH)
        val compositionEffects = buildList<Effect> {
            add(Presentation.createForWidthAndHeight(outW, outH, Presentation.LAYOUT_SCALE_TO_FIT))
            if (overlayBitmap != null) {
                val bitmapOverlay = BitmapOverlay.createStaticBitmapOverlay(overlayBitmap)
                add(OverlayEffect(ImmutableList.of<TextureOverlay>(bitmapOverlay)))
            }
        }

        val primaryVideoItems: List<EditedMediaItem> = if (videoClips.isNotEmpty()) {
            videoClips.map { clip -> buildEditedVideoOrImageItem(clip, settings.includeAudio) }
        } else {
            // Synthesize base canvas background video item so pure text/shape/drawing compositions export cleanly
            val bgFile = File(exportDir, "bg_${System.currentTimeMillis()}.png")
            val bgBmp = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888).apply {
                eraseColor(project.config.backgroundOption.colorArgb.toInt())
            }
            FileOutputStream(bgBmp.let { bgFile }).use { out ->
                bgBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bgBmp.recycle()

            val mediaItem = MediaItem.Builder()
                .setUri(Uri.fromFile(bgFile))
                .setImageDurationMs(project.totalDurationMs.coerceAtLeast(2000L))
                .build()
            listOf(
                EditedMediaItem.Builder(mediaItem)
                    .setFrameRate(settings.fps)
                    .build()
            )
        }

        val hasAnyAudioInMain = videoClips.any { it.type == LayerType.VIDEO && !it.isMuted && settings.includeAudio }
        val mainSequence = if (hasAnyAudioInMain) {
            EditedMediaItemSequence.withAudioAndVideoFrom(primaryVideoItems)
        } else {
            EditedMediaItemSequence.withVideoFrom(primaryVideoItems)
        }

        val sequences = mutableListOf(mainSequence)

        if (settings.includeAudio) {
            val audioClips = project.clips
                .filter { it.isVisible && !it.isMuted && it.type == LayerType.AUDIO && it.mediaUri != null }
                .sortedBy { it.timelineStartMs }

            if (audioClips.isNotEmpty()) {
                val audioItems = audioClips.map { clip -> buildEditedAudioItem(clip) }
                sequences.add(EditedMediaItemSequence.withAudioFrom(audioItems))
            }
        }

        val composition = Composition.Builder(sequences)
            .setEffects(Effects(emptyList(), compositionEffects))
            .build()

        val encoderFactory = DefaultEncoderFactory.Builder(context)
            .setRequestedVideoEncoderSettings(
                VideoEncoderSettings.Builder()
                    .setBitrate(settings.quality.bitrateMbps * 1_000_000)
                    .build()
            )
            .build()

        val transformer = Transformer.Builder(context)
            .setVideoMimeType(settings.codec.mimeType)
            .setEncoderFactory(encoderFactory)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    mainHandler.removeCallbacksAndMessages(null)
                    activeTransformer = null
                    val savedUri = saveMp4ToGallery(tempOutputFile)
                    _exportState.value = ExportUiState.Completed(
                        outputUri = savedUri ?: Uri.fromFile(tempOutputFile),
                        filePath = tempOutputFile.absolutePath,
                        fileSizeBytes = tempOutputFile.length()
                    )
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    mainHandler.removeCallbacksAndMessages(null)
                    activeTransformer = null
                    _exportState.value = ExportUiState.Error(
                        exportException.localizedMessage ?: "Video export failed (${exportException.errorCodeName})"
                    )
                }
            })
            .build()

        activeTransformer = transformer
        try {
            transformer.start(composition, tempOutputFile.absolutePath)
            pollProgress(transformer)
        } catch (t: Throwable) {
            _exportState.value = ExportUiState.Error(t.localizedMessage ?: "Failed to start export")
        }
    }

    private fun pollProgress(transformer: Transformer) {
        mainHandler.postDelayed(object : Runnable {
            override fun run() {
                if (activeTransformer !== transformer) return
                val state = transformer.getProgress(progressHolder)
                if (state == Transformer.PROGRESS_STATE_AVAILABLE) {
                    _exportState.value = ExportUiState.Exporting(progressHolder.progress.coerceIn(0, 99))
                }
                if (state != Transformer.PROGRESS_STATE_NOT_STARTED) {
                    mainHandler.postDelayed(this, 250L)
                }
            }
        }, 250L)
    }

    private fun buildEditedVideoOrImageItem(clip: TimelineClip, includeAudio: Boolean): EditedMediaItem {
        val uri = Uri.parse(clip.mediaUri)
        val mediaBuilder = MediaItem.Builder().setUri(uri)
        if (clip.type == LayerType.IMAGE) {
            mediaBuilder.setImageDurationMs(clip.durationMs.coerceAtLeast(500L))
        } else {
            mediaBuilder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                    .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 250L))
                    .build()
            )
        }

        val videoEffects = buildVideoEffectsForClip(clip)
        val audioProcessors = buildAudioProcessorsForClip(clip)

        val itemBuilder = EditedMediaItem.Builder(mediaBuilder.build())
            .setEffects(Effects(audioProcessors, videoEffects))
            .setRemoveAudio(!includeAudio || clip.isMuted || clip.type == LayerType.IMAGE)

        if (clip.type == LayerType.IMAGE) {
            itemBuilder.setFrameRate(30)
        }
        return itemBuilder.build()
    }

    private fun buildEditedAudioItem(clip: TimelineClip): EditedMediaItem {
        val mediaItem = MediaItem.Builder()
            .setUri(Uri.parse(clip.mediaUri))
            .setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                    .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 250L))
                    .build()
            )
            .build()

        return EditedMediaItem.Builder(mediaItem)
            .setEffects(Effects(buildAudioProcessorsForClip(clip), emptyList()))
            .setRemoveVideo(true)
            .build()
    }

    private fun buildVideoEffectsForClip(clip: TimelineClip): List<Effect> {
        val list = mutableListOf<Effect>()

        // Crop in NDC (-1..1)
        if (clip.cropLeft > 0.01f || clip.cropTop > 0.01f || clip.cropRight < 0.99f || clip.cropBottom < 0.99f) {
            val ndcLeft = (clip.cropLeft * 2f - 1f).coerceIn(-1f, 0.8f)
            val ndcRight = (clip.cropRight * 2f - 1f).coerceIn(ndcLeft + 0.1f, 1f)
            val ndcBottom = ((1f - clip.cropBottom) * 2f - 1f).coerceIn(-1f, 0.8f)
            val ndcTop = ((1f - clip.cropTop) * 2f - 1f).coerceIn(ndcBottom + 0.1f, 1f)
            list.add(Crop(ndcLeft, ndcRight, ndcBottom, ndcTop))
        }

        // Rotation, Flip & Scale
        if (clip.rotationDegrees != 0f || clip.scale != 1f || clip.flipHorizontal || clip.flipVertical) {
            val sx = clip.scale * if (clip.flipHorizontal) -1f else 1f
            val sy = clip.scale * if (clip.flipVertical) -1f else 1f
            list.add(
                ScaleAndRotateTransformation.Builder()
                    .setRotationDegrees(-clip.rotationDegrees)
                    .setScale(sx, sy)
                    .build()
            )
        }

        // Speed
        if (kotlin.math.abs(clip.speed - 1f) > 0.05f) {
            list.add(SpeedChangeEffect(clip.speed.coerceIn(0.25f, 4f)))
        }

        // Color Filter Presets & Manual Adjustments
        when (clip.filterPreset) {
            FilterPreset.BW -> list.add(RgbFilter.createGrayscaleFilter())
            FilterPreset.DARK_CC -> {
                list.add(Brightness(-0.12f))
                list.add(Contrast(0.24f))
            }
            FilterPreset.NOIR -> {
                list.add(RgbFilter.createGrayscaleFilter())
                list.add(Contrast(0.35f))
            }
            FilterPreset.WARM -> {
                list.add(HslAdjustment.Builder().adjustHue(-12f).adjustSaturation(22f).build())
            }
            FilterPreset.COOL -> {
                list.add(HslAdjustment.Builder().adjustHue(18f).adjustSaturation(15f).build())
            }
            FilterPreset.VINTAGE -> {
                list.add(HslAdjustment.Builder().adjustHue(-8f).adjustSaturation(-25f).build())
                list.add(Contrast(-0.1f))
            }
            FilterPreset.CYBER -> {
                list.add(HslAdjustment.Builder().adjustHue(25f).adjustSaturation(45f).build())
                list.add(Contrast(0.2f))
            }
            FilterPreset.VIVID -> {
                list.add(HslAdjustment.Builder().adjustSaturation(40f).build())
                list.add(Contrast(0.15f))
            }
            FilterPreset.DREAMY -> {
                list.add(Brightness(0.12f))
                list.add(Contrast(-0.12f))
            }
            FilterPreset.NONE -> {}
        }

        if (kotlin.math.abs(clip.brightness) > 0.02f) {
            list.add(Brightness(clip.brightness.coerceIn(-0.8f, 0.8f)))
        }
        if (kotlin.math.abs(clip.contrast) > 0.02f) {
            list.add(Contrast(clip.contrast.coerceIn(-0.8f, 0.8f)))
        }
        if (kotlin.math.abs(clip.saturation) > 0.02f) {
            list.add(HslAdjustment.Builder().adjustSaturation((clip.saturation * 100f).coerceIn(-90f, 90f)).build())
        }

        return list
    }

    private fun buildAudioProcessorsForClip(clip: TimelineClip): List<AudioProcessor> {
        val processors = mutableListOf<AudioProcessor>()
        if (kotlin.math.abs(clip.speed - 1f) > 0.05f) {
            processors.add(
                SonicAudioProcessor().apply {
                    setSpeed(clip.speed.coerceIn(0.25f, 4f))
                }
            )
        }
        if (kotlin.math.abs(clip.volume - 1f) > 0.05f) {
            val mixer = ChannelMixingAudioProcessor()
            val gain = clip.volume.coerceIn(0f, 2f)
            mixer.putChannelMixingMatrix(
                ChannelMixingMatrix.createForConstantGain(2, 2).scaleBy(gain)
            )
            mixer.putChannelMixingMatrix(
                ChannelMixingMatrix.createForConstantGain(1, 2).scaleBy(gain)
            )
            processors.add(mixer)
        }
        return processors
    }

    private fun computeExportDimensions(project: VideoProject, settings: ExportSettings): Pair<Int, Int> {
        val ratioConfig = project.config.copy(resolution = settings.resolution)
        return ratioConfig.outputDimensions()
    }

    private fun saveMp4ToGallery(sourceFile: File): Uri? {
        if (!sourceFile.exists()) return null
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return Uri.fromFile(sourceFile)
        }
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, sourceFile.name)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/NovaEditor")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = context.contentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
                ?: return null
            context.contentResolver.openOutputStream(uri)?.use { out ->
                FileInputStream(sourceFile).use { input -> input.copyTo(out) }
            }
            values.clear()
            values.put(MediaStore.Video.Media.IS_PENDING, 0)
            context.contentResolver.update(uri, values, null, null)
            uri
        }.getOrNull()
    }
}
