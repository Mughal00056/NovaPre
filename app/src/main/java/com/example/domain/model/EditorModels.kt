package com.example.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class AspectRatioOption(
    val label: String,
    val widthRatio: Float,
    val heightRatio: Float
) {
    RATIO_16_9("16:9", 16f, 9f),
    RATIO_9_16("9:16", 9f, 16f),
    RATIO_4_5("4:5", 4f, 5f),
    RATIO_1_1("1:1", 1f, 1f),
    RATIO_21_9("21:9", 21f, 9f),
    CUSTOM("Custom", 9f, 16f)
}

@Serializable
enum class ResolutionOption(
    val label: String,
    val shortName: String,
    val baseShortSide: Int
) {
    RES_480P("480p (SD)", "480p", 480),
    RES_720P("720p (HD)", "720p", 720),
    RES_1080P("1080p (FHD)", "1080p", 1080),
    RES_2K("1440p (2K)", "2K", 1440),
    RES_4K("2160p (4K)", "4K", 2160)
}

@Serializable
enum class BackgroundOption(val label: String, val colorArgb: Long) {
    BLACK("Black", 0xFF000000L),
    DARK_NAVY("Midnight", 0xFF0D0E1BL),
    WHITE("White", 0xFFFFFFFFL),
    TRANSPARENT("Transparent", 0xFF101218L),
    PURPLE("Cosmic", 0xFF1E1145L)
}

@Serializable
enum class LayerType {
    VIDEO,
    IMAGE,
    AUDIO,
    TEXT,
    SHAPE,
    STICKER,
    DRAWING,
    ADJUSTMENT
}

@Serializable
enum class TransitionType(val label: String) {
    NONE("None"),
    CROSSFADE("Crossfade"),
    SLIDE_LEFT("Slide Left"),
    SLIDE_RIGHT("Slide Right"),
    ZOOM_IN("Zoom In"),
    WIPE("Wipe"),
    FLASH("Flash"),
    GLITCH("Glitch")
}

@Serializable
enum class AnimationType(val label: String) {
    NONE("None"),
    FADE_IN("Fade In"),
    SLIDE_UP("Slide Up"),
    ZOOM_IN("Zoom In"),
    BOUNCE("Bounce"),
    SPIN("Spin"),
    PULSE("Pulse"),
    SHAKE("Shake")
}

@Serializable
enum class MotionLoopType(val label: String) {
    NONE("None"),
    WIGGLE("Wiggle"),
    OSCILLATE("Oscillate"),
    PULSE("Pulse"),
    BLINK("Blink"),
    EXAGGERATE("Exaggerate"),
    BOUNCE("Bounce")
}

@Serializable
enum class FilterPreset(val label: String) {
    NONE("Original"),
    DARK_CC("Dark CC"),
    WARM("Warm Sunset"),
    COOL("Arctic Cool"),
    VINTAGE("Vintage Film"),
    BW("Monochrome"),
    NOIR("High Contrast Noir"),
    CYBER("Cyber Neon"),
    VIVID("Vivid Pop"),
    DREAMY("Soft Glow")
}

@Serializable
enum class BlendCategory(val label: String) {
    NORMAL("Normal"),
    DARKEN("Darken"),
    LIGHTEN("Lighten"),
    CONTRAST("Contrast")
}

@Serializable
enum class BlendModeOption(val label: String, val category: BlendCategory) {
    NORMAL("Normal", BlendCategory.NORMAL),
    MULTIPLY("Multiply", BlendCategory.DARKEN),
    DARKEN("Darken", BlendCategory.DARKEN),
    DARKER_COLOR("Darker Color", BlendCategory.DARKEN),
    COLOR_BURN("Color Burn", BlendCategory.DARKEN),
    LINEAR_BURN("Linear Burn", BlendCategory.DARKEN),
    LIGHTEN("Lighten", BlendCategory.LIGHTEN),
    SCREEN("Screen", BlendCategory.LIGHTEN),
    COLOR_DODGE("Color Dodge", BlendCategory.LIGHTEN),
    ADD("Linear Dodge", BlendCategory.LIGHTEN),
    OVERLAY("Overlay", BlendCategory.CONTRAST),
    SOFT_LIGHT("Soft Light", BlendCategory.CONTRAST),
    HARD_LIGHT("Hard Light", BlendCategory.CONTRAST)
}

@Serializable
enum class FillMode(val label: String) {
    NO_FILL("No Fill"),
    SOLID("Solid Color"),
    GRADIENT("Gradient"),
    MEDIA("Media Fill")
}

@Serializable
enum class ShapeType(val label: String) {
    SQUARE("Square"),
    RECTANGLE("Rectangle"),
    ROUNDED_RECT("Rounded Card"),
    CIRCLE("Circle"),
    STAR("Star"),
    ARROW("Arrow"),
    HEART("Heart"),
    TRIANGLE("Triangle"),
    HEXAGON("Hexagon")
}

@Serializable
enum class ExportQuality(val label: String, val bitrateMbps: Int) {
    LOW("Low (Fast)", 4),
    MEDIUM("Medium", 8),
    HIGH("High", 16),
    ULTRA("Ultra (Studio)", 28)
}

@Serializable
enum class VideoCodecOption(val label: String, val mimeType: String) {
    H264("H.264 (AVC)", "video/avc"),
    H265("H.265 (HEVC)", "video/hevc")
}

@Serializable
enum class PreviewQuality(val label: String, val scaleFactor: Float) {
    FULL("1/1", 1.0f),
    HALF("1/2", 0.5f),
    QUARTER("1/4", 0.25f)
}

@Serializable
data class NormalizedPoint(
    val x: Float,
    val y: Float
)

@Serializable
data class DrawingStroke(
    val points: List<NormalizedPoint> = emptyList(),
    val colorArgb: Long = 0xFF00E676L,
    val strokeWidth: Float = 8f
)

@Serializable
data class LayerKeyframe(
    val id: String = UUID.randomUUID().toString(),
    val localTimeMs: Long = 0L,
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val zDepth: Float = 0f,
    val scaleX: Float = 1f,
    val scaleY: Float = 1f,
    val rotationDegrees: Float = 0f,
    val skewX: Float = 0f,
    val skewY: Float = 0f,
    val opacity: Float = 1f,
    val fillColorArgb: Long = 0xFFFFD140L,
    // Cubic bezier control points (p1x, p1y, p2x, p2y)
    val p1x: Float = 0.25f,
    val p1y: Float = 0.25f,
    val p2x: Float = 0.75f,
    val p2y: Float = 0.75f,
    val curvedPathEnabled: Boolean = false,
    val overshootEnabled: Boolean = false
)

@Serializable
data class ProjectConfig(
    val aspectRatio: AspectRatioOption = AspectRatioOption.RATIO_9_16,
    val resolution: ResolutionOption = ResolutionOption.RES_1080P,
    val customWidth: Int = 1080,
    val customHeight: Int = 1920,
    val fps: Int = 30,
    val backgroundOption: BackgroundOption = BackgroundOption.BLACK,
    val isElementProject: Boolean = false
) {
    fun outputDimensions(): Pair<Int, Int> {
        if (aspectRatio == AspectRatioOption.CUSTOM) {
            return makeEven(customWidth.coerceIn(240, 3840)) to makeEven(customHeight.coerceIn(240, 3840))
        }
        val base = resolution.baseShortSide
        val wRatio = aspectRatio.widthRatio
        val hRatio = aspectRatio.heightRatio
        return if (wRatio <= hRatio) {
            val w = base
            val h = (base * (hRatio / wRatio)).toInt()
            makeEven(w) to makeEven(h)
        } else {
            val h = base
            val w = (base * (wRatio / hRatio)).toInt()
            makeEven(w) to makeEven(h)
        }
    }

    private fun makeEven(v: Int): Int = if (v % 2 == 0) v else v - 1
}

@Serializable
data class TimelineClip(
    val id: String = UUID.randomUUID().toString(),
    val trackIndex: Int = 0,
    val type: LayerType = LayerType.VIDEO,
    val name: String = "Clip",
    val mediaUri: String? = null,
    val sourceDurationMs: Long = 5000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val timelineStartMs: Long = 0L,
    val durationMs: Long = 5000L,
    val speed: Float = 1.0f,
    val volume: Float = 1.0f,
    val isMuted: Boolean = false,
    val isVisible: Boolean = true,
    val isLocked: Boolean = false,
    val fadeInMs: Long = 0L,
    val fadeOutMs: Long = 0L,
    // Spatial transform (normalized -1..1 for offsets, 1.0 = fit)
    val offsetX: Float = 0f,
    val offsetY: Float = 0f,
    val zDepth: Float = 0f,
    val scale: Float = 1f,
    val scaleY: Float = 1f,
    val proportionalScale: Boolean = true,
    val rotationDegrees: Float = 0f,
    val skewX: Float = 0f,
    val skewY: Float = 0f,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    // Crop (0..1 normalized edges)
    val cropLeft: Float = 0f,
    val cropTop: Float = 0f,
    val cropRight: Float = 1f,
    val cropBottom: Float = 1f,
    // Style, Fill & Blending
    val opacity: Float = 1f,
    val blendMode: BlendModeOption = BlendModeOption.NORMAL,
    val fillMode: FillMode = FillMode.SOLID,
    val gradientEndColorArgb: Long = 0xFF6F4BFFL,
    val fillMediaUri: String? = null,
    val borderWidth: Float = 0f,
    val borderColorArgb: Long = 0xFFFFFFFFL,
    val cornerRadius: Float = 0f,
    val shadowRadius: Float = 0f,
    // Color & Effects
    val filterPreset: FilterPreset = FilterPreset.NONE,
    val brightness: Float = 0f,      // -1..1
    val contrast: Float = 0f,        // -1..1
    val saturation: Float = 0f,      // -1..1
    val vignette: Float = 0f,        // 0..1
    val blurAmount: Float = 0f,      // 0..25
    // Transitions & Animations
    val transitionIn: TransitionType = TransitionType.NONE,
    val transitionDurationMs: Long = 500L,
    val animationIn: AnimationType = AnimationType.NONE,
    val animationLoop: AnimationType = AnimationType.NONE,
    val motionLoop: MotionLoopType = MotionLoopType.NONE,
    // Keyframes & Easing
    val keyframes: List<LayerKeyframe> = emptyList(),
    // Text specific
    val textContent: String = "Nova Text",
    val textColorArgb: Long = 0xFFFFFFFFL,
    val textBgColorArgb: Long = 0x00000000L,
    val textSizeSp: Float = 36f,
    val textFontKey: String = "Space Grotesk",
    // Shape specific
    val shapeType: ShapeType = ShapeType.SQUARE,
    val fillColorArgb: Long = 0xFFFFD140L,
    // Sticker / Element specific
    val stickerSymbol: String = "✨",
    // Drawing strokes
    val drawingStrokes: List<DrawingStroke> = emptyList()
) {
    val timelineEndMs: Long
        get() = timelineStartMs + durationMs

    val effectiveDurationMs: Long
        get() = ((trimEndMs - trimStartMs).coerceAtLeast(250L) / speed.coerceIn(0.25f, 4f)).toLong()
}

@Serializable
data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "New project 1",
    val folderName: String = "All",
    val config: ProjectConfig = ProjectConfig(),
    val clips: List<TimelineClip> = emptyList(),
    val thumbnailPath: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val totalDurationMs: Long
        get() = clips.maxOfOrNull { it.timelineEndMs }?.coerceAtLeast(2000L) ?: 2000L
}

@Serializable
data class PresetItem(
    val id: String,
    val name: String,
    val category: String, // "Shakes", "Transitions", "Effects", "CCs", "Community"
    val description: String,
    val filterPreset: FilterPreset = FilterPreset.NONE,
    val animationType: AnimationType = AnimationType.NONE,
    val transitionType: TransitionType = TransitionType.NONE,
    val brightness: Float = 0f,
    val contrast: Float = 0f,
    val saturation: Float = 0f,
    val isSaved: Boolean = false,
    val isCustom: Boolean = false
)

@Serializable
data class ExportSettings(
    val resolution: ResolutionOption = ResolutionOption.RES_1080P,
    val fps: Int = 30,
    val quality: ExportQuality = ExportQuality.HIGH,
    val codec: VideoCodecOption = VideoCodecOption.H264,
    val includeAudio: Boolean = true
)

enum class EditorToolTab {
    MEDIA, AUDIO, SHAPE, ELEMENT, TEXT, DRAW, ADJUSTMENT, OBJECT
}

enum class MainNavTab {
    HOME, PROJECTS, PRESETS, PROFILE
}

enum class AiToolKind(
    val title: String,
    val description: String
) {
    REMOVE_BG("Remove background", "Isolates the subject and returns it with real transparency"),
    UPSCALE("Upscale", "Quadruples the size without turning into a blur"),
    COLORIZE("Colorize", "Black-and-white line art gets color"),
    SPLIT_LAYERS("Split into layers", "Splits the image into parts. Cost depends on size"),
    DEPTH_MAP("Depth map", "Creates a depth map ready for parallax and lens blur"),
    NORMAL_MAP("Normal map", "Creates a normal map so Anime Shadow's light follows the drawing's volume")
}
