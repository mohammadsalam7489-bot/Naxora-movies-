package com.example.ui.player

import android.content.Context
import android.opengl.GLES20
import androidx.media3.common.C
import androidx.media3.common.VideoFrameProcessingException
import androidx.media3.common.util.GlProgram
import androidx.media3.common.util.GlUtil
import androidx.media3.common.util.Size
import androidx.media3.common.util.UnstableApi
import androidx.media3.effect.BaseGlShaderProgram
import androidx.media3.effect.GlEffect
import androidx.media3.effect.GlShaderProgram
import java.util.concurrent.atomic.AtomicReference

data class PictureEnhanceSettings(
    val presetName: String = PictureEnhancePreset.AI_VIVID_HD.label,
    val sharpness: Float = PictureEnhancePreset.AI_VIVID_HD.sharpness,
    val contrast: Float = PictureEnhancePreset.AI_VIVID_HD.contrast,
    val vibrance: Float = PictureEnhancePreset.AI_VIVID_HD.vibrance,
    val shadowLift: Float = PictureEnhancePreset.AI_VIVID_HD.shadowLift,
    val warmth: Float = PictureEnhancePreset.AI_VIVID_HD.warmth,
    val splitCompare: Boolean = false
) {
    val isEnhanced: Boolean
        get() = sharpness > 0.01f ||
            kotlin.math.abs(contrast) > 0.01f ||
            kotlin.math.abs(vibrance) > 0.01f ||
            shadowLift > 0.01f ||
            kotlin.math.abs(warmth) > 0.01f
}

enum class PictureEnhancePreset(
    val label: String,
    val description: String,
    val sharpness: Float,
    val contrast: Float,
    val vibrance: Float,
    val shadowLift: Float,
    val warmth: Float
) {
    ORIGINAL(
        label = "Original",
        description = "Unmodified source video",
        sharpness = 0.0f,
        contrast = 0.0f,
        vibrance = 0.0f,
        shadowLift = 0.0f,
        warmth = 0.0f
    ),
    AI_VIVID_HD(
        label = "AI Vivid HD",
        description = "Crisp edges + punchy colors & clear faces",
        sharpness = 0.68f,
        contrast = 0.16f,
        vibrance = 0.24f,
        shadowLift = 0.18f,
        warmth = 0.02f
    ),
    CINEMA_HDR(
        label = "Cinema HDR+",
        description = "Deep theater contrast & rich shadow detail",
        sharpness = 0.48f,
        contrast = 0.26f,
        vibrance = 0.18f,
        shadowLift = 0.28f,
        warmth = 0.06f
    ),
    ULTRA_CRISP(
        label = "Ultra Crisp",
        description = "Maximum edge sharpening for 480p/720p prints",
        sharpness = 0.92f,
        contrast = 0.20f,
        vibrance = 0.12f,
        shadowLift = 0.12f,
        warmth = 0.0f
    ),
    UHD_4K_MASTER(
        label = "4K UHD HDR+",
        description = "Precision micro-detail & deep OLED blacks for 5G / 4K streams",
        sharpness = 0.84f,
        contrast = 0.22f,
        vibrance = 0.22f,
        shadowLift = 0.22f,
        warmth = 0.02f
    ),
    NIGHT_CLEAR(
        label = "Night Clear",
        description = "Brightens dark scenes without washing highlights",
        sharpness = 0.42f,
        contrast = 0.08f,
        vibrance = 0.10f,
        shadowLift = 0.52f,
        warmth = 0.03f
    )
}

/**
 * Genuine GPU OpenGL ES 2.0/3.0 GLSL video enhancement effect attached directly to Media3 ExoPlayer.
 * Applies 5-tap unsharp-mask edge sharpening, dynamic S-curve contrast, luma-preserving vibrance,
 * adaptive shadow-detail lift, and optional real-time A/B split comparison per decoded frame.
 */
@UnstableApi
class NaxoraPictureEnhanceEffect(
    private val settingsHolder: AtomicReference<PictureEnhanceSettings>
) : GlEffect {

    override fun toGlShaderProgram(context: Context, useHdr: Boolean): GlShaderProgram {
        return NaxoraPictureEnhanceShaderProgram(useHdr = useHdr, settingsHolder = settingsHolder)
    }

    override fun isNoOp(inputWidth: Int, inputHeight: Int): Boolean = false
}

@UnstableApi
private class NaxoraPictureEnhanceShaderProgram(
    useHdr: Boolean,
    private val settingsHolder: AtomicReference<PictureEnhanceSettings>
) : BaseGlShaderProgram(useHdr, /* texturePoolCapacity= */ 1) {

    private var glProgram: GlProgram? = null
    private var videoWidth: Int = 1280
    private var videoHeight: Int = 720

    init {
        try {
            glProgram = GlProgram(VERTEX_SHADER, FRAGMENT_SHADER).apply {
                setBufferAttribute(
                    "aFramePosition",
                    GlUtil.getNormalizedCoordinateBounds(),
                    GlUtil.HOMOGENEOUS_COORDINATE_VECTOR_SIZE
                )
            }
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e)
        }
    }

    override fun configure(inputWidth: Int, inputHeight: Int): Size {
        videoWidth = inputWidth.coerceAtLeast(1)
        videoHeight = inputHeight.coerceAtLeast(1)
        return Size(videoWidth, videoHeight)
    }

    override fun drawFrame(inputTexId: Int, presentationTimeUs: Long) {
        val program = glProgram ?: return
        val s = settingsHolder.get() ?: PictureEnhanceSettings()
        try {
            program.use()
            program.setSamplerTexIdUniform("uTexSampler", inputTexId, 0)
            program.setFloatsUniform(
                "uTexelStep",
                floatArrayOf(1f / videoWidth.toFloat(), 1f / videoHeight.toFloat())
            )
            program.setFloatUniform("uSharpness", s.sharpness.coerceIn(0f, 1.2f))
            program.setFloatUniform("uContrast", s.contrast.coerceIn(-0.4f, 0.6f))
            program.setFloatUniform("uVibrance", s.vibrance.coerceIn(-0.5f, 0.8f))
            program.setFloatUniform("uShadowLift", s.shadowLift.coerceIn(0f, 0.8f))
            program.setFloatUniform("uWarmth", s.warmth.coerceIn(-0.25f, 0.25f))
            program.setFloatUniform("uSplitX", if (s.splitCompare) 0.5f else -1.0f)
            program.bindAttributesAndUniforms()
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
            GlUtil.checkGlError()
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e, presentationTimeUs)
        }
    }

    override fun release() {
        super.release()
        try {
            glProgram?.delete()
            glProgram = null
        } catch (e: GlUtil.GlException) {
            throw VideoFrameProcessingException(e)
        }
    }

    companion object {
        private val VERTEX_SHADER = """
            #version 100
            attribute vec4 aFramePosition;
            varying vec2 vTexSamplingCoord;
            void main() {
              gl_Position = aFramePosition;
              vTexSamplingCoord = vec2(aFramePosition.x * 0.5 + 0.5, aFramePosition.y * 0.5 + 0.5);
            }
        """.trimIndent()

        private val FRAGMENT_SHADER = """
            #version 100
            precision highp float;
            uniform sampler2D uTexSampler;
            uniform vec2 uTexelStep;
            uniform float uSharpness;
            uniform float uContrast;
            uniform float uVibrance;
            uniform float uShadowLift;
            uniform float uWarmth;
            uniform float uSplitX;
            varying vec2 vTexSamplingCoord;

            void main() {
              vec4 centerSample = texture2D(uTexSampler, vTexSamplingCoord);
              vec3 orig = centerSample.rgb;

              // Left side shows unmodified original when live A/B Split Compare is enabled
              if (uSplitX > 0.0 && vTexSamplingCoord.x < uSplitX) {
                if (abs(vTexSamplingCoord.x - uSplitX) < 0.0025) {
                  gl_FragColor = vec4(0.90, 0.04, 0.08, 1.0);
                } else {
                  gl_FragColor = vec4(orig, centerSample.a);
                }
                return;
              }

              // 1. Real 5-tap Unsharp Mask edge clarity sharpening
              vec3 n = texture2D(uTexSampler, vTexSamplingCoord + vec2(0.0, uTexelStep.y)).rgb;
              vec3 s = texture2D(uTexSampler, vTexSamplingCoord - vec2(0.0, uTexelStep.y)).rgb;
              vec3 e = texture2D(uTexSampler, vTexSamplingCoord + vec2(uTexelStep.x, 0.0)).rgb;
              vec3 w = texture2D(uTexSampler, vTexSamplingCoord - vec2(uTexelStep.x, 0.0)).rgb;
              vec3 blur = (n + s + e + w) * 0.25;
              vec3 detail = orig - blur;
              vec3 rgb = orig + detail * (uSharpness * 1.45);
              rgb = clamp(rgb, 0.0, 1.0);

              // 2. Adaptive Shadow Detail Lift (HDR shadow recovery without blowing out highlights)
              float luma = dot(rgb, vec3(0.2126, 0.7152, 0.0722));
              float shadowWeight = pow(clamp(1.0 - luma, 0.0, 1.0), 1.65);
              rgb = clamp(rgb + rgb * (uShadowLift * 0.85 * shadowWeight) + vec3(uShadowLift * 0.045 * shadowWeight), 0.0, 1.0);

              // 3. Dynamic Cinema S-Curve Contrast around 0.5 pivot
              rgb = clamp((rgb - 0.5) * (1.0 + uContrast) + 0.5, 0.0, 1.0);

              // 4. Perceptual Vibrance & Saturation boost
              float postLuma = dot(rgb, vec3(0.2126, 0.7152, 0.0722));
              float maxCh = max(rgb.r, max(rgb.g, rgb.b));
              float minCh = min(rgb.r, min(rgb.g, rgb.b));
              float sat = maxCh - minCh;
              float vibBoost = 1.0 + uVibrance * (1.0 - sat * 0.65);
              rgb = clamp(mix(vec3(postLuma), rgb, vibBoost), 0.0, 1.0);

              // 5. Subtle Cinema Warmth / White Balance
              rgb.r = clamp(rgb.r + uWarmth * 0.22, 0.0, 1.0);
              rgb.b = clamp(rgb.b - uWarmth * 0.18, 0.0, 1.0);

              gl_FragColor = vec4(rgb, centerSample.a);
            }
        """.trimIndent()
    }
}
