package com.example.world3d

import android.opengl.GLES20
import android.opengl.Matrix
import android.util.Log
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * GPU VBO-backed triangle mesh containing interleaved [x, y, z, nx, ny, nz] vertex attributes.
 */
class MeshData(val vboId: Int, val vertexCount: Int)

/**
 * Physically-inspired surface presets driving procedural micro-bump, roughness,
 * metallic reflectance, subsurface scattering, and shader grain patterns.
 */
enum class MaterialPreset(
    val roughness: Float,
    val metallic: Float,
    val bumpStrength: Float,
    val patternId: Float
) {
    STANDARD(0.55f, 0.04f, 0.14f, 0f),
    SKIN(0.48f, 0.00f, 0.08f, 1f),
    CLOTH(0.78f, 0.00f, 0.28f, 2f),
    SILK_ROBE(0.46f, 0.05f, 0.20f, 2f),
    LEATHER(0.42f, 0.04f, 0.24f, 2f),
    STONE(0.84f, 0.00f, 0.48f, 3f),
    MARBLE(0.28f, 0.02f, 0.22f, 3f),
    METAL_GOLD(0.22f, 0.92f, 0.14f, 4f),
    METAL_STEEL(0.26f, 0.88f, 0.16f, 4f),
    METAL_BRASS(0.30f, 0.86f, 0.20f, 4f),
    METAL_OBSIDIAN(0.18f, 0.72f, 0.28f, 3f),
    WOOD_BARK(0.86f, 0.00f, 0.44f, 5f),
    WOOD_POLISHED(0.36f, 0.02f, 0.20f, 5f),
    FOLIAGE(0.70f, 0.00f, 0.34f, 6f),
    GRASS_GROUND(0.88f, 0.00f, 0.36f, 6f),
    WATER(0.08f, 0.12f, 0.26f, 7f),
    ICE_CRYSTAL(0.14f, 0.18f, 0.22f, 7f),
    MAGIC_CRYSTAL(0.12f, 0.25f, 0.18f, 7f),
    LAVA(0.38f, 0.05f, 0.32f, 8f),
    SCALES_BONE(0.52f, 0.04f, 0.36f, 9f),
    FUR(0.88f, 0.00f, 0.42f, 9f),
    SHADOW(0.95f, 0.00f, 0.00f, 0f)
}

class WorldRenderContext {
    var programId = 0
    var aPositionLoc = 0
    var aNormalLoc = 0
    var aVertColorLoc = 0
    var uMvpMatrixLoc = 0
    var uModelMatrixLoc = 0
    var uColorLoc = 0
    var uSecondaryColorLoc = 0
    var uLightDirLoc = 0
    var uCameraPosLoc = 0
    var uEmissiveLoc = 0
    var uFogColorLoc = 0
    var uPlayerCutoutLoc = 0
    var uCameraForwardLoc = 0
    var uMaterialParamsLoc = 0
    var uTimeLoc = 0
    var uGraphicsQualityLoc = 0

    // Atmospheric Sky Dome Shader
    var skyProgramId = 0
    var skyAPosLoc = 0
    var skyUMvpLoc = 0
    var skyUTopColorLoc = 0
    var skyUBottomColorLoc = 0
    var skyUSunDirLoc = 0
    var skyUTimeLoc = 0
    var skyUStarIntensityLoc = 0
    var skyUGraphicsQualityLoc = 0

    @Volatile var graphicsQuality: Int = 2
    @Volatile var shadowsEnabled: Boolean = true
    @Volatile var horizonDetail: Int = 2

    val projMatrix = FloatArray(16)
    val viewMatrix = FloatArray(16)
    val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    // Backwards-compatible core meshes (upgraded to smooth sculpted VBO geometry)
    lateinit var boxMesh: MeshData
    lateinit var cylinderMesh: MeshData
    lateinit var skirtMesh: MeshData
    lateinit var coneMesh: MeshData
    lateinit var sphereMesh: MeshData
    lateinit var ringMesh: MeshData
    lateinit var diamondMesh: MeshData

    // AAA sculpted organic & architectural meshes
    lateinit var capsuleMesh: MeshData
    lateinit var torsoMesh: MeshData
    lateinit var headMesh: MeshData
    lateinit var capeMesh: MeshData
    lateinit var wingMesh: MeshData
    lateinit var hornMesh: MeshData
    lateinit var bladeMesh: MeshData
    lateinit var columnMesh: MeshData
    lateinit var archMesh: MeshData
    lateinit var rockMesh: MeshData
    lateinit var canopyMesh: MeshData
    lateinit var trunkMesh: MeshData
    lateinit var torusMesh: MeshData
    lateinit var gearMesh: MeshData
    lateinit var grassTuftMesh: MeshData
    lateinit var mountainRingMesh: MeshData
    lateinit var groundDiscMesh: MeshData

    // Sculpted seamless human meshes
    lateinit var humanHeadMesh: MeshData
    lateinit var femaleHumanHeadMesh: MeshData
    lateinit var humanEyeMesh: MeshData
    lateinit var humanUpperArmMesh: MeshData
    lateinit var humanForearmMesh: MeshData
    lateinit var humanHandMesh: MeshData
    lateinit var humanThighMesh: MeshData
    lateinit var humanShinBootMesh: MeshData
    lateinit var humanBootFootMesh: MeshData
    lateinit var humanTorsoMesh: MeshData
    lateinit var femaleHumanTorsoMesh: MeshData
    lateinit var humanCoatSkirtMesh: MeshData
    lateinit var femaleHumanCoatSkirtMesh: MeshData
    lateinit var hairStyleMeshes: List<MeshData>
    lateinit var hairTuckedStyleMeshes: List<MeshData>
    lateinit var beardMesh: MeshData
    lateinit var wizardHatMesh: MeshData
    lateinit var tricorneHatMesh: MeshData
    lateinit var hoodCowlMesh: MeshData
    lateinit var beretHatMesh: MeshData

    // Sculpted creature & monster anatomy meshes
    lateinit var quadrupedBodyMesh: MeshData
    lateinit var animalLegMesh: MeshData
    lateinit var canineHeadMesh: MeshData
    lateinit var felineHeadMesh: MeshData
    lateinit var dragonHeadMesh: MeshData
    lateinit var serpentBodyMesh: MeshData
    lateinit var tentacleMesh: MeshData
    lateinit var scarabShellMesh: MeshData
    lateinit var skullMesh: MeshData
    lateinit var ribcageMesh: MeshData
    lateinit var featheredWingMesh: MeshData
    lateinit var dragonWingMesh: MeshData
    lateinit var birdBodyMesh: MeshData
    lateinit var owlHeadMesh: MeshData
    lateinit var vortexWispMesh: MeshData
    lateinit var impHeadMesh: MeshData
    lateinit var pharaohNemesMesh: MeshData

    private var currentTimeSec = 0f

    fun initGl() {
        val vertexShaderCode = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            attribute vec3 aVertColor;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying vec3 vLocalPos;
            varying vec4 vClipPos;
            varying vec3 vVertColor;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
                vNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz + vec3(0.0, 0.0001, 0.0));
                vWorldPos = worldPos.xyz;
                vLocalPos = aPosition;
                vClipPos = gl_Position;
                vVertColor = aVertColor;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            #ifdef GL_FRAGMENT_PRECISION_HIGH
            precision highp float;
            #else
            precision mediump float;
            #endif
            uniform vec4 uColor;
            uniform vec3 uSecondaryColor;
            uniform vec3 uLightDir;
            uniform vec3 uCameraPos;
            uniform float uEmissive;
            uniform vec3 uFogColor;
            uniform vec4 uPlayerCutout;
            uniform vec3 uCameraForward;
            uniform vec4 uMaterialParams; // x=roughness, y=metallic, z=bumpStrength, w=patternId
            uniform float uTime;
            uniform float uGraphicsQuality; // 0=Low, 1=Medium, 2=High/Ultra
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying vec3 vLocalPos;
            varying vec4 vClipPos;
            varying vec3 vVertColor;

            float hash31(vec3 p) {
                return fract(sin(dot(p, vec3(127.1, 311.7, 74.7))) * 43758.5453);
            }

            float noise3(vec3 p) {
                vec3 i = floor(p);
                vec3 f = fract(p);
                vec3 u = f * f * (3.0 - 2.0 * f);
                float n000 = hash31(i + vec3(0.0, 0.0, 0.0));
                float n100 = hash31(i + vec3(1.0, 0.0, 0.0));
                float n010 = hash31(i + vec3(0.0, 1.0, 0.0));
                float n110 = hash31(i + vec3(1.0, 1.0, 0.0));
                float n001 = hash31(i + vec3(0.0, 0.0, 1.0));
                float n101 = hash31(i + vec3(1.0, 0.0, 1.0));
                float n011 = hash31(i + vec3(0.0, 1.0, 1.0));
                float n111 = hash31(i + vec3(1.0, 1.0, 1.0));
                float nx00 = mix(n000, n100, u.x);
                float nx10 = mix(n010, n110, u.x);
                float nx01 = mix(n001, n101, u.x);
                float nx11 = mix(n011, n111, u.x);
                float nxy0 = mix(nx00, nx10, u.y);
                float nxy1 = mix(nx01, nx11, u.y);
                return mix(nxy0, nxy1, u.z);
            }

            float fbm3(vec3 p) {
                float v = 0.0;
                v += 0.55 * noise3(p);
                v += 0.30 * noise3(p * 2.13 + vec3(1.7, 4.2, 0.9));
                v += 0.15 * noise3(p * 4.41 + vec3(5.1, 1.3, 3.8));
                return v;
            }

            void main() {
                vec3 N = normalize(vNormal + vec3(0.0, 0.0001, 0.0));
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCameraPos - vWorldPos + vec3(0.0, 0.0, 0.0001));

                float rough = clamp(uMaterialParams.x, 0.06, 0.98);
                float metal = clamp(uMaterialParams.y, 0.0, 0.98);
                float bumpStr = uMaterialParams.z;
                float pat = uMaterialParams.w;

                vec3 albedo = uColor.rgb * vVertColor;
                vec3 secCol = uSecondaryColor * vVertColor;
                float localEmissive = uEmissive;

                // Procedural surface pattern & bump perturbation (bypassed on Low quality for speed)
                float patVal = 0.5;
                vec3 bumpVec = vec3(0.0);

                if (uGraphicsQuality < 0.5) {
                    if (pat >= 7.5 && pat < 8.5) {
                        float pulse = sin(vWorldPos.x * 2.2 + uTime * 1.4) * cos(vWorldPos.z * 2.2 - uTime * 1.1) * 0.5 + 0.5;
                        albedo = mix(vec3(0.18, 0.08, 0.06), albedo, pulse);
                        localEmissive += pulse * 0.65;
                    }
                } else if (pat > 0.5 && pat < 1.5) {
                    // 1: Skin - subtle warm pores & micro-variation
                    float n = noise3(vLocalPos * 24.0);
                    patVal = 0.96 + 0.06 * n;
                    albedo *= patVal;
                } else if (pat >= 1.5 && pat < 2.5) {
                    // 2: Woven Cloth / Leather
                    float weave = sin(vLocalPos.x * 46.0) * sin(vLocalPos.y * 46.0) + cos(vLocalPos.z * 42.0) * 0.5;
                    float fold = uGraphicsQuality > 1.5 ? fbm3(vLocalPos * 5.0) : noise3(vLocalPos * 5.0);
                    albedo = mix(albedo * 0.88, mix(albedo, secCol, 0.18), fold * 0.65 + 0.25);
                    bumpVec = vec3(sin(vLocalPos.x * 46.0), weave * 0.5, cos(vLocalPos.z * 42.0)) * bumpStr * 0.25;
                } else if (pat >= 2.5 && pat < 3.5) {
                    // 3: Stone / Marble / Masonry
                    float marble = uGraphicsQuality > 1.5 ? fbm3(vWorldPos * 1.45) : noise3(vWorldPos * 1.45);
                    float fine = noise3(vWorldPos * 8.5);
                    float blockX = abs(fract(vWorldPos.x * 0.75) - 0.5);
                    float blockY = abs(fract(vWorldPos.y * 1.15) - 0.5);
                    float mortar = smoothstep(0.44, 0.495, max(blockX, blockY)) * 0.22;
                    albedo = mix(albedo, secCol, clamp(marble * 0.65, 0.0, 0.75));
                    albedo *= (1.0 - mortar) * (0.90 + 0.20 * fine);
                    bumpVec = vec3(fine - 0.5, marble - 0.5, (fine + marble) * 0.5 - 0.5) * bumpStr;
                } else if (pat >= 3.5 && pat < 4.5) {
                    // 4: Brushed / Forged Metal
                    float brush = noise3(vec3(vLocalPos.x * 28.0, vLocalPos.y * 6.0, vLocalPos.z * 28.0));
                    albedo = mix(albedo * 0.92, albedo * 1.08, brush);
                    bumpVec = vec3(brush - 0.5, 0.0, 0.5 - brush) * bumpStr * 0.35;
                } else if (pat >= 4.5 && pat < 5.5) {
                    // 5: Wood / Bark
                    float woodNoise = uGraphicsQuality > 1.5 ? fbm3(vWorldPos * 3.8) : noise3(vWorldPos * 3.8);
                    float grain = sin(vWorldPos.y * 5.5 + woodNoise * 9.0) * 0.5 + 0.5;
                    albedo = mix(albedo * 0.72, mix(albedo, secCol, 0.35), grain);
                    bumpVec = vec3(grain - 0.5, 0.0, 0.5 - grain) * bumpStr;
                } else if (pat >= 5.5 && pat < 6.5) {
                    // 6: Foliage / Grass Ground
                    float cluster = uGraphicsQuality > 1.5 ? fbm3(vWorldPos * 1.9) : noise3(vWorldPos * 1.9);
                    float blade = noise3(vWorldPos * 11.0);
                    albedo = mix(albedo * 0.80, secCol, clamp(cluster * 0.85, 0.0, 0.85));
                    albedo *= (0.88 + 0.24 * blade);
                    bumpVec = vec3(blade - 0.5, cluster - 0.5, 0.5 - blade) * bumpStr;
                } else if (pat >= 6.5 && pat < 7.5) {
                    // 7: Animated Water / Crystal / Ice Caustics
                    float w1 = sin(vWorldPos.x * 2.6 + uTime * 2.2) * cos(vWorldPos.z * 2.4 - uTime * 1.7);
                    float w2 = noise3(vWorldPos * 3.5 + vec3(uTime * 0.55, 0.0, -uTime * 0.45));
                    float caustic = smoothstep(0.55, 0.95, w1 * 0.4 + w2 * 0.75);
                    albedo = mix(albedo, secCol, caustic * 0.55);
                    bumpVec = vec3(w1, 0.0, w2 - 0.5) * bumpStr;
                } else if (pat >= 7.5 && pat < 8.5) {
                    // 8: Magma / Lava Glow Cracks
                    float flow = uGraphicsQuality > 1.5 ? fbm3(vWorldPos * 2.1 + vec3(0.0, uTime * 0.25, uTime * 0.18)) : noise3(vWorldPos * 2.1);
                    float crack = smoothstep(0.42, 0.68, flow);
                    albedo = mix(vec3(0.14, 0.06, 0.05), albedo, crack);
                    localEmissive += crack * 0.85;
                } else if (pat >= 8.5) {
                    // 9: Scales / Fur / Bone
                    float sc = abs(sin(vLocalPos.x * 26.0 + vLocalPos.y * 18.0) * sin(vLocalPos.z * 26.0 - vLocalPos.y * 18.0));
                    albedo = mix(albedo * 0.82, mix(albedo, secCol, 0.25), sc);
                    bumpVec = vec3(sc - 0.5, 0.2 * (sc - 0.5), 0.5 - sc) * bumpStr;
                } else {
                    float micro = noise3(vWorldPos * 5.0);
                    albedo *= (0.95 + 0.10 * micro);
                }

                N = normalize(N + bumpVec);
                vec3 H = normalize(L + V);

                float NdotL = max(dot(N, L), 0.0);
                float NdotV = max(dot(N, V), 0.001);
                float NdotH = max(dot(N, H), 0.0);
                float hemi = N.y * 0.5 + 0.5;
                vec3 skyAmbient = mix(uFogColor * 0.65 + vec3(0.10, 0.12, 0.18), uFogColor * 0.85 + vec3(0.38, 0.42, 0.52), hemi);
                vec3 keyLight = vec3(1.06, 1.01, 0.94);

                vec3 lit;
                if (uGraphicsQuality < 0.5) {
                    // Fast Blinn-Phong shader path for Low Graphics
                    float shininess = mix(40.0, 6.0, rough);
                    float specFast = pow(max(NdotH, 0.0001), shininess) * (1.0 - rough * 0.7) * (0.25 + metal * 0.65);
                    lit = albedo * (skyAmbient * 0.92 + NdotL * 0.90 * keyLight + localEmissive)
                        + mix(vec3(0.35), albedo, metal) * specFast * NdotL;
                } else {
                    // PBR-inspired Cook-Torrance / GGX Specular + Schlick Fresnel
                    float VdotH = max(dot(V, H), 0.0);

                    float alpha = rough * rough;
                    float a2 = alpha * alpha;
                    float denom = (NdotH * NdotH * (a2 - 1.0) + 1.0);
                    float D = a2 / (3.14159 * max(denom * denom, 0.0001));

                    vec3 F0 = mix(vec3(0.04), albedo, metal);
                    float fPow = pow(max(1.0 - VdotH, 0.0001), 5.0);
                    vec3 F = F0 + (vec3(1.0) - F0) * fPow;

                    float k = (rough + 1.0) * (rough + 1.0) * 0.125;
                    float G = (NdotV / (NdotV * (1.0 - k) + k)) * (NdotL / (max(NdotL, 0.001) * (1.0 - k) + k));
                    vec3 specular = (D * G * F) / max(4.0 * NdotV * max(NdotL, 0.05), 0.05);
                    specular = min(specular, vec3(2.4));

                    vec3 fillDir = normalize(vec3(-0.62, 0.36, -0.68));
                    float fillDiff = max(dot(N, fillDir), 0.0) * 0.30;
                    float bounceDiff = max(dot(N, vec3(0.0, -1.0, 0.0)), 0.0) * 0.14;

                    // Subsurface scatter wrap for skin & foliage
                    float sss = 0.0;
                    vec3 sssTint = vec3(0.0);
                    if (pat > 0.5 && pat < 1.5) {
                        sss = max(0.0, (dot(N, L) + 0.45) / 1.45) * 0.24;
                        sssTint = vec3(0.88, 0.32, 0.22);
                    } else if (pat >= 5.5 && pat < 6.5) {
                        sss = pow(max(dot(V, -L), 0.001), 2.5) * 0.28;
                        sssTint = albedo * 1.2;
                    }

                    float fresnelRim = pow(max(1.0 - NdotV, 0.0001), 3.4);
                    vec3 rimCol = mix(uFogColor + vec3(0.25), albedo * 1.15, metal);

                    float aoGround = mix(0.76, 1.0, clamp(vWorldPos.y * 0.95, 0.0, 1.0));
                    vec3 kD = (vec3(1.0) - F) * (1.0 - metal);

                    vec3 directDiffuse = kD * albedo * (NdotL * 0.92 * keyLight + fillDiff * vec3(0.84, 0.90, 1.04) + bounceDiff * 0.85);
                    vec3 indirect = kD * albedo * skyAmbient * aoGround + sss * sssTint;
                    vec3 metallicEnv = metal * albedo * skyAmbient * (0.45 + 0.55 * fresnelRim);
                    lit = indirect + directDiffuse + specular * NdotL * 0.95 * keyLight + metallicEnv
                        + rimCol * fresnelRim * (0.18 + 0.22 * metal)
                        + albedo * localEmissive;
                }

                // Atmospheric distance & height fog
                float dist = length(uCameraPos - vWorldPos);
                float distFog = clamp((dist - 24.0) / 72.0, 0.0, 0.72);
                float heightFog = clamp((1.2 - vWorldPos.y) * 0.12, 0.0, 0.18) * distFog;
                float fogFactor = clamp(distFog + heightFog, 0.0, 0.78);
                float outAlpha = uColor.a;

                if (uPlayerCutout.w > 0.0 && vClipPos.w > 0.01 && vWorldPos.y > 0.14) {
                    float fragForwardDist = dot(vWorldPos - uCameraPos, uCameraForward);
                    if (fragForwardDist < uPlayerCutout.z - 0.35) {
                        vec2 fragNdc = vClipPos.xy / vClipPos.w;
                        vec2 delta = fragNdc - uPlayerCutout.xy;
                        delta.x *= uPlayerCutout.w;
                        float screenDist = length(delta);
                        float fade = smoothstep(0.18, 0.52, screenDist);
                        outAlpha *= mix(0.08, 1.0, fade);
                    }
                }

                // Soft Reinhard-style highlight rolloff so metallic specular never clips flat white
                lit = lit / (vec3(1.0) + lit * 0.16);
                gl_FragColor = vec4(mix(lit, uFogColor, fogFactor), outAlpha);
            }
        """.trimIndent()

        val skyVertexShader = """
            uniform mat4 uMVPMatrix;
            attribute vec3 aPosition;
            varying vec3 vDir;
            void main() {
                vDir = normalize(aPosition);
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
            }
        """.trimIndent()

        val skyFragmentShader = """
            #ifdef GL_FRAGMENT_PRECISION_HIGH
            precision highp float;
            #else
            precision mediump float;
            #endif
            uniform vec3 uTopColor;
            uniform vec3 uBottomColor;
            uniform vec3 uSunDir;
            uniform float uTime;
            uniform float uStarIntensity;
            uniform float uGraphicsQuality;
            varying vec3 vDir;

            float hash21(vec2 p) {
                return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453);
            }

            float noise2(vec2 p) {
                vec2 i = floor(p);
                vec2 f = fract(p);
                vec2 u = f * f * (3.0 - 2.0 * f);
                float a = hash21(i);
                float b = hash21(i + vec2(1.0, 0.0));
                float c = hash21(i + vec2(0.0, 1.0));
                float d = hash21(i + vec2(1.0, 1.0));
                return mix(mix(a, b, u.x), mix(c, d, u.x), u.y);
            }

            float fbm2(vec2 p) {
                float v = 0.0;
                v += 0.55 * noise2(p);
                v += 0.30 * noise2(p * 2.1 + vec2(3.4, 1.8));
                v += 0.15 * noise2(p * 4.3 + vec2(1.2, 5.7));
                return v;
            }

            void main() {
                vec3 dir = normalize(vDir);
                float h = clamp(dir.y * 0.88 + 0.08, 0.0, 1.0);
                vec3 skyCol = mix(uBottomColor, uTopColor, pow(max(h, 0.0001), 0.72));

                // Horizon atmospheric scattering glow
                float horizonGlow = exp(-abs(dir.y) * 7.5);
                vec3 sunL = normalize(uSunDir);
                float sunDot = max(dot(dir, sunL), 0.0);
                vec3 sunWarm = mix(uBottomColor * 1.45 + vec3(0.28, 0.20, 0.12), vec3(1.0, 0.86, 0.62), 0.45);
                skyCol += sunWarm * horizonGlow * 0.32;

                // Glowing sun / moon / astral orb & corona
                float orb = smoothstep(0.9965, 0.9992, sunDot);
                float corona = pow(max(sunDot, 0.0001), 22.0) * 0.55 + pow(max(sunDot, 0.0001), 6.0) * 0.18;
                skyCol += vec3(1.0, 0.94, 0.78) * (orb * 0.95 + corona);

                // Twinkling stars & faint astral nebula band in night/mystic zones (Medium+)
                if (uGraphicsQuality >= 0.5 && uStarIntensity > 0.02 && dir.y > 0.04) {
                    vec2 starUv = dir.xz / (dir.y + 0.45) * 42.0;
                    vec2 cell = floor(starUv);
                    float rnd = hash21(cell);
                    if (rnd > 0.968) {
                        vec2 f = fract(starUv) - 0.5;
                        float d = length(f);
                        float twinkle = 0.65 + 0.35 * sin(uTime * 2.8 + rnd * 90.0);
                        float star = smoothstep(0.22, 0.02, d) * twinkle * smoothstep(0.04, 0.32, dir.y);
                        skyCol += vec3(0.85, 0.92, 1.0) * star * uStarIntensity;
                    }
                }

                // Volumetric-style drifting cloud decks (High / Ultra)
                if (uGraphicsQuality >= 1.5 && dir.y > 0.02) {
                    vec2 cloudUv = dir.xz / (dir.y + 0.24) * 1.35 + vec2(uTime * 0.014, uTime * 0.008);
                    float c1 = fbm2(cloudUv);
                    float c2 = fbm2(cloudUv * 1.8 - vec2(uTime * 0.009, 0.0));
                    float cloudDensity = smoothstep(0.50, 0.84, c1 * 0.7 + c2 * 0.35) * smoothstep(0.02, 0.20, dir.y);
                    vec3 cloudLit = mix(uBottomColor * 0.85 + vec3(0.18, 0.20, 0.28), vec3(0.98, 0.92, 0.86), 0.35 + 0.5 * pow(max(sunDot, 0.0001), 3.0));
                    skyCol = mix(skyCol, cloudLit, cloudDensity * 0.52);
                }

                gl_FragColor = vec4(skyCol, 1.0);
            }
        """.trimIndent()

        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode, "MainVS")
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode, "MainFS")
        programId = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }

        aPositionLoc = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(programId, "aNormal")
        aVertColorLoc = GLES20.glGetAttribLocation(programId, "aVertColor")
        uMvpMatrixLoc = GLES20.glGetUniformLocation(programId, "uMVPMatrix")
        uModelMatrixLoc = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uColorLoc = GLES20.glGetUniformLocation(programId, "uColor")
        uSecondaryColorLoc = GLES20.glGetUniformLocation(programId, "uSecondaryColor")
        uLightDirLoc = GLES20.glGetUniformLocation(programId, "uLightDir")
        uCameraPosLoc = GLES20.glGetUniformLocation(programId, "uCameraPos")
        uEmissiveLoc = GLES20.glGetUniformLocation(programId, "uEmissive")
        uFogColorLoc = GLES20.glGetUniformLocation(programId, "uFogColor")
        uPlayerCutoutLoc = GLES20.glGetUniformLocation(programId, "uPlayerCutout")
        uCameraForwardLoc = GLES20.glGetUniformLocation(programId, "uCameraForward")
        uMaterialParamsLoc = GLES20.glGetUniformLocation(programId, "uMaterialParams")
        uTimeLoc = GLES20.glGetUniformLocation(programId, "uTime")
        uGraphicsQualityLoc = GLES20.glGetUniformLocation(programId, "uGraphicsQuality")

        val svs = compileShader(GLES20.GL_VERTEX_SHADER, skyVertexShader, "SkyVS")
        val sfs = compileShader(GLES20.GL_FRAGMENT_SHADER, skyFragmentShader, "SkyFS")
        skyProgramId = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, svs)
            GLES20.glAttachShader(it, sfs)
            GLES20.glLinkProgram(it)
        }
        skyAPosLoc = GLES20.glGetAttribLocation(skyProgramId, "aPosition")
        skyUMvpLoc = GLES20.glGetUniformLocation(skyProgramId, "uMVPMatrix")
        skyUTopColorLoc = GLES20.glGetUniformLocation(skyProgramId, "uTopColor")
        skyUBottomColorLoc = GLES20.glGetUniformLocation(skyProgramId, "uBottomColor")
        skyUSunDirLoc = GLES20.glGetUniformLocation(skyProgramId, "uSunDir")
        skyUTimeLoc = GLES20.glGetUniformLocation(skyProgramId, "uTime")
        skyUStarIntensityLoc = GLES20.glGetUniformLocation(skyProgramId, "uStarIntensity")
        skyUGraphicsQualityLoc = GLES20.glGetUniformLocation(skyProgramId, "uGraphicsQuality")

        // Build all VBO meshes once on GL thread
        boxMesh = createBeveledBoxMesh(0.065f)
        cylinderMesh = createTaperedCylinderMesh(28, 1.0f, 1.0f)
        skirtMesh = createPleatedSkirtMesh(32, 0.56f, 1.0f, folds = 8)
        coneMesh = createConeMesh(28)
        sphereMesh = createSphereMesh(28, 18)
        ringMesh = createTorusMesh(44, 12, majorRadius = 0.89f, minorRadius = 0.11f, verticalSquash = 0.28f)
        diamondMesh = createCrystalGemMesh(8)

        capsuleMesh = createCapsuleMesh(22, 6, 0.5f)
        torsoMesh = createSculptedTorsoMesh(28, 10)
        headMesh = createSculptedHeadMesh(28, 18)
        capeMesh = createSculptedCapeMesh(10, 12)
        wingMesh = createSculptedWingMesh()
        hornMesh = createCurvedHornMesh(14, 10)
        bladeMesh = createBeveledBladeMesh()
        columnMesh = createFlutedColumnMesh(20)
        archMesh = createStoneArchMesh(14)
        rockMesh = createBoulderMesh(14, 10)
        canopyMesh = createOrganicCanopyMesh()
        trunkMesh = createGnarledTrunkMesh(16, 8)
        torusMesh = createTorusMesh(36, 14, majorRadius = 0.84f, minorRadius = 0.16f, verticalSquash = 1.0f)
        gearMesh = createGearMesh(12)
        grassTuftMesh = createGrassTuftMesh()
        mountainRingMesh = createMountainRingMesh(64)
        groundDiscMesh = createCylinderDiscMesh(48)

        humanHeadMesh = toMeshArray(HumanMeshes3D.createNaturalHumanHead())
        femaleHumanHeadMesh = toMeshArray(HumanMeshes3D.createFemaleHumanHead())
        humanEyeMesh = toMeshArray(HumanMeshes3D.createAlmondEyeMesh())
        humanUpperArmMesh = toMeshArray(HumanMeshes3D.createHumanUpperArm())
        humanForearmMesh = toMeshArray(HumanMeshes3D.createHumanForearmSleeve())
        humanHandMesh = toMeshArray(HumanMeshes3D.createSculptedHand())
        humanThighMesh = toMeshArray(HumanMeshes3D.createHumanThigh())
        humanShinBootMesh = toMeshArray(HumanMeshes3D.createHumanShinBoot())
        humanBootFootMesh = toMeshArray(HumanMeshes3D.createSculptedBootFoot())
        humanTorsoMesh = toMeshArray(HumanMeshes3D.createHumanTorsoGarment())
        femaleHumanTorsoMesh = toMeshArray(HumanMeshes3D.createFemaleHumanTorsoGarment())
        humanCoatSkirtMesh = toMeshArray(HumanMeshes3D.createHumanCoatSkirt())
        femaleHumanCoatSkirtMesh = toMeshArray(HumanMeshes3D.createFemaleHumanCoatSkirt())
        hairStyleMeshes = (0..4).map { style -> toMeshArray(HumanMeshes3D.createHairStyle(style, tuckedUnderHat = false)) }
        hairTuckedStyleMeshes = (0..4).map { style -> toMeshArray(HumanMeshes3D.createHairStyle(style, tuckedUnderHat = true)) }
        beardMesh = toMeshArray(HumanMeshes3D.createSculptedBeard())
        wizardHatMesh = toMeshArray(HumanMeshes3D.createPointedWizardHat())
        tricorneHatMesh = toMeshArray(HumanMeshes3D.createTricorneHat())
        hoodCowlMesh = toMeshArray(HumanMeshes3D.createHoodCowl())
        beretHatMesh = toMeshArray(HumanMeshes3D.createScholarBeret())

        quadrupedBodyMesh = toMeshArray(CreatureMeshes3D.createQuadrupedBody())
        animalLegMesh = toMeshArray(CreatureMeshes3D.createAnimalLeg())
        canineHeadMesh = toMeshArray(CreatureMeshes3D.createCanineHead())
        felineHeadMesh = toMeshArray(CreatureMeshes3D.createFelineHead())
        dragonHeadMesh = toMeshArray(CreatureMeshes3D.createDragonHead())
        serpentBodyMesh = toMeshArray(CreatureMeshes3D.createCoiledSerpentBody())
        tentacleMesh = toMeshArray(CreatureMeshes3D.createCurvedTentacle())
        scarabShellMesh = toMeshArray(CreatureMeshes3D.createScarabCarapace())
        skullMesh = toMeshArray(CreatureMeshes3D.createAnatomicalSkull())
        ribcageMesh = toMeshArray(CreatureMeshes3D.createSkeletonRibcage())
        featheredWingMesh = toMeshArray(CreatureMeshes3D.createFeatheredWing())
        dragonWingMesh = toMeshArray(CreatureMeshes3D.createDragonMembraneWing())
        birdBodyMesh = toMeshArray(CreatureMeshes3D.createBirdBody())
        owlHeadMesh = toMeshArray(CreatureMeshes3D.createOwlHead())
        vortexWispMesh = toMeshArray(CreatureMeshes3D.createVortexWisp())
        impHeadMesh = toMeshArray(CreatureMeshes3D.createImpGoblinHead())
        pharaohNemesMesh = toMeshArray(CreatureMeshes3D.createPharaohNemes())
    }

    fun applyGraphicsSettings(shaderQuality: Int, shadows: Boolean, horizon: Int) {
        graphicsQuality = shaderQuality.coerceIn(0, 2)
        shadowsEnabled = shadows
        horizonDetail = horizon.coerceIn(0, 2)
    }

    fun setFrameTime(timeSec: Float) {
        currentTimeSec = timeSec
        GLES20.glUniform1f(uTimeLoc, timeSec)
        GLES20.glUniform1f(uGraphicsQualityLoc, graphicsQuality.toFloat())
    }

    fun drawSkyDome(
        camX: Float,
        camY: Float,
        camZ: Float,
        topColor: Triple<Float, Float, Float>,
        bottomColor: Triple<Float, Float, Float>,
        sunDirX: Float,
        sunDirY: Float,
        sunDirZ: Float,
        starIntensity: Float,
        timeSec: Float
    ) {
        GLES20.glDepthMask(false)
        GLES20.glUseProgram(skyProgramId)

        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, camX, camY, camZ)
        Matrix.scaleM(modelMatrix, 0, 120f, 120f, 120f)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(skyUMvpLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniform3f(skyUTopColorLoc, topColor.first, topColor.second, topColor.third)
        GLES20.glUniform3f(skyUBottomColorLoc, bottomColor.first, bottomColor.second, bottomColor.third)
        GLES20.glUniform3f(skyUSunDirLoc, sunDirX, sunDirY, sunDirZ)
        GLES20.glUniform1f(skyUTimeLoc, timeSec)
        GLES20.glUniform1f(skyUStarIntensityLoc, starIntensity)
        GLES20.glUniform1f(skyUGraphicsQualityLoc, graphicsQuality.toFloat())

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, sphereMesh.vboId)
        GLES20.glEnableVertexAttribArray(skyAPosLoc)
        GLES20.glVertexAttribPointer(skyAPosLoc, 3, GLES20.GL_FLOAT, false, 36, 0)
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, sphereMesh.vertexCount)
        GLES20.glDisableVertexAttribArray(skyAPosLoc)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)

        GLES20.glUseProgram(programId)
        GLES20.glDepthMask(true)
    }

    fun setPlayerCutout(
        ndcX: Float,
        ndcY: Float,
        forwardDist: Float,
        aspect: Float,
        fwdX: Float,
        fwdY: Float,
        fwdZ: Float
    ) {
        GLES20.glUniform4f(uPlayerCutoutLoc, ndcX, ndcY, forwardDist, aspect.coerceAtLeast(0.1f))
        GLES20.glUniform3f(uCameraForwardLoc, fwdX, fwdY, fwdZ)
    }

    fun disablePlayerCutout() {
        GLES20.glUniform4f(uPlayerCutoutLoc, 0f, 0f, 0f, 0f)
        GLES20.glUniform3f(uCameraForwardLoc, 0f, 0f, -1f)
    }

    fun drawMesh(
        mesh: MeshData,
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotY: Float = 0f,
        rotX: Float = 0f,
        rotZ: Float = 0f,
        r: Float,
        g: Float,
        b: Float,
        a: Float = 1f,
        emissive: Float = 0f,
        mat: MaterialPreset = MaterialPreset.STANDARD,
        secR: Float = r * 0.72f,
        secG: Float = g * 0.72f,
        secB: Float = b * 0.72f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (rotY != 0f) Matrix.rotateM(modelMatrix, 0, rotY, 0f, 1f, 0f)
        if (rotX != 0f) Matrix.rotateM(modelMatrix, 0, rotX, 1f, 0f, 0f)
        if (rotZ != 0f) Matrix.rotateM(modelMatrix, 0, rotZ, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        commitDraw(mesh, r, g, b, a, emissive, mat, secR, secG, secB)
    }

    fun drawLocalPivoted(
        mesh: MeshData,
        originX: Float,
        originY: Float,
        originZ: Float,
        entityYaw: Float,
        entityScale: Float,
        pivotX: Float,
        pivotY: Float,
        pivotZ: Float,
        jointRotY: Float = 0f,
        jointRotX: Float = 0f,
        jointRotZ: Float = 0f,
        offsetX: Float = 0f,
        offsetY: Float = 0f,
        offsetZ: Float = 0f,
        sx: Float,
        sy: Float,
        sz: Float,
        r: Float,
        g: Float,
        b: Float,
        a: Float = 1f,
        emissive: Float = 0f,
        mat: MaterialPreset = MaterialPreset.STANDARD,
        secR: Float = r * 0.72f,
        secG: Float = g * 0.72f,
        secB: Float = b * 0.72f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, originX, originY, originZ)
        if (entityYaw != 0f) Matrix.rotateM(modelMatrix, 0, entityYaw, 0f, 1f, 0f)
        if (entityScale != 1f) Matrix.scaleM(modelMatrix, 0, entityScale, entityScale, entityScale)
        if (pivotX != 0f || pivotY != 0f || pivotZ != 0f) {
            Matrix.translateM(modelMatrix, 0, pivotX, pivotY, pivotZ)
        }
        if (jointRotY != 0f) Matrix.rotateM(modelMatrix, 0, jointRotY, 0f, 1f, 0f)
        if (jointRotX != 0f) Matrix.rotateM(modelMatrix, 0, jointRotX, 1f, 0f, 0f)
        if (jointRotZ != 0f) Matrix.rotateM(modelMatrix, 0, jointRotZ, 0f, 0f, 1f)
        if (offsetX != 0f || offsetY != 0f || offsetZ != 0f) {
            Matrix.translateM(modelMatrix, 0, offsetX, offsetY, offsetZ)
        }
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        commitDraw(mesh, r, g, b, a, emissive, mat, secR, secG, secB)
    }

    fun drawLocal(
        mesh: MeshData,
        originX: Float,
        originY: Float,
        originZ: Float,
        entityYaw: Float,
        entityScale: Float,
        lx: Float,
        ly: Float,
        lz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotY: Float = 0f,
        rotX: Float = 0f,
        rotZ: Float = 0f,
        r: Float,
        g: Float,
        b: Float,
        a: Float = 1f,
        emissive: Float = 0f,
        mat: MaterialPreset = MaterialPreset.STANDARD,
        secR: Float = r * 0.72f,
        secG: Float = g * 0.72f,
        secB: Float = b * 0.72f
    ) {
        drawLocalPivoted(
            mesh = mesh,
            originX = originX, originY = originY, originZ = originZ,
            entityYaw = entityYaw, entityScale = entityScale,
            pivotX = lx, pivotY = ly, pivotZ = lz,
            jointRotY = rotY, jointRotX = rotX, jointRotZ = rotZ,
            offsetX = 0f, offsetY = 0f, offsetZ = 0f,
            sx = sx, sy = sy, sz = sz,
            r = r, g = g, b = b, a = a, emissive = emissive,
            mat = mat, secR = secR, secG = secG, secB = secB
        )
    }

    fun drawGroundShadow(x: Float, z: Float, radius: Float, alpha: Float = 0.34f) {
        if (!shadowsEnabled) return
        if (graphicsQuality >= 2) {
            drawMesh(
                groundDiscMesh,
                x = x, y = 0.012f, z = z,
                sx = radius * 1.18f, sy = 0.012f, sz = radius * 1.18f,
                r = 0.02f, g = 0.02f, b = 0.05f, a = alpha * 0.42f,
                mat = MaterialPreset.SHADOW
            )
        }
        drawMesh(
            groundDiscMesh,
            x = x, y = 0.016f, z = z,
            sx = radius * 0.78f, sy = 0.014f, sz = radius * 0.78f,
            r = 0.01f, g = 0.01f, b = 0.04f, a = alpha * 0.78f,
            mat = MaterialPreset.SHADOW
        )
    }

    private fun commitDraw(
        mesh: MeshData,
        r: Float,
        g: Float,
        b: Float,
        a: Float,
        emissive: Float,
        mat: MaterialPreset,
        secR: Float,
        secG: Float,
        secB: Float
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorLoc, r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), a)
        GLES20.glUniform3f(uSecondaryColorLoc, secR.coerceIn(0f, 1f), secG.coerceIn(0f, 1f), secB.coerceIn(0f, 1f))
        GLES20.glUniform1f(uEmissiveLoc, emissive)
        GLES20.glUniform4f(uMaterialParamsLoc, mat.roughness, mat.metallic, mat.bumpStrength, mat.patternId)

        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, mesh.vboId)
        GLES20.glEnableVertexAttribArray(aPositionLoc)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 36, 0)

        GLES20.glEnableVertexAttribArray(aNormalLoc)
        GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 36, 12)

        GLES20.glEnableVertexAttribArray(aVertColorLoc)
        GLES20.glVertexAttribPointer(aVertColorLoc, 3, GLES20.GL_FLOAT, false, 36, 24)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
        GLES20.glDisableVertexAttribArray(aPositionLoc)
        GLES20.glDisableVertexAttribArray(aNormalLoc)
        GLES20.glDisableVertexAttribArray(aVertColorLoc)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
    }

    private fun compileShader(type: Int, code: String, label: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, code)
            GLES20.glCompileShader(shader)
            val status = IntArray(1)
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0)
            if (status[0] == 0) {
                Log.e("WorldRenderContext", "Shader compile failed ($label): ${GLES20.glGetShaderInfoLog(shader)}")
            }
        }
    }

    private fun toMesh(floats: List<Float>): MeshData = toMeshArray(floats.toFloatArray())

    private fun toMeshArray(arr: FloatArray): MeshData {
        val buf = ByteBuffer.allocateDirect(arr.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(arr)
        buf.position(0)
        val vboIds = IntArray(1)
        GLES20.glGenBuffers(1, vboIds, 0)
        val vboId = vboIds[0]
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, vboId)
        GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER, arr.size * 4, buf, GLES20.GL_STATIC_DRAW)
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER, 0)
        return MeshData(vboId, arr.size / 9)
    }

    private fun MutableList<Float>.addTri(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        nx: Float, ny: Float, nz: Float
    ) {
        addAll(
            listOf(
                x1, y1, z1, nx, ny, nz, 1f, 1f, 1f,
                x2, y2, z2, nx, ny, nz, 1f, 1f, 1f,
                x3, y3, z3, nx, ny, nz, 1f, 1f, 1f
            )
        )
    }

    private fun MutableList<Float>.addSmoothTri(
        x1: Float, y1: Float, z1: Float, nx1: Float, ny1: Float, nz1: Float,
        x2: Float, y2: Float, z2: Float, nx2: Float, ny2: Float, nz2: Float,
        x3: Float, y3: Float, z3: Float, nx3: Float, ny3: Float, nz3: Float
    ) {
        addAll(
            listOf(
                x1, y1, z1, nx1, ny1, nz1, 1f, 1f, 1f,
                x2, y2, z2, nx2, ny2, nz2, 1f, 1f, 1f,
                x3, y3, z3, nx3, ny3, nz3, 1f, 1f, 1f
            )
        )
    }

    private fun MutableList<Float>.addFacetedTri(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float
    ) {
        val ux = x2 - x1; val uy = y2 - y1; val uz = z2 - z1
        val vx = x3 - x1; val vy = y3 - y1; val vz = z3 - z1
        var nx = uy * vz - uz * vy
        var ny = uz * vx - ux * vz
        var nz = ux * vy - uy * vx
        val len = sqrt(nx * nx + ny * ny + nz * nz).coerceAtLeast(0.0001f)
        nx /= len; ny /= len; nz /= len
        addTri(x1, y1, z1, x2, y2, z2, x3, y3, z3, nx, ny, nz)
    }

    private fun MutableList<Float>.addQuad(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        x4: Float, y4: Float, z4: Float
    ) {
        addFacetedTri(x1, y1, z1, x2, y2, z2, x3, y3, z3)
        addFacetedTri(x1, y1, z1, x3, y3, z3, x4, y4, z4)
    }

    private fun createBeveledBoxMesh(bevel: Float): MeshData {
        val v = mutableListOf<Float>()
        val o = 0.5f
        val i = o - bevel

        // 6 outer main faces
        v.addTri(-i, -i, o, i, -i, o, i, i, o, 0f, 0f, 1f)
        v.addTri(-i, -i, o, i, i, o, -i, i, o, 0f, 0f, 1f)
        v.addTri(i, -i, -o, -i, -i, -o, -i, i, -o, 0f, 0f, -1f)
        v.addTri(i, -i, -o, -i, i, -o, i, i, -o, 0f, 0f, -1f)
        v.addTri(-i, o, i, i, o, i, i, o, -i, 0f, 1f, 0f)
        v.addTri(-i, o, i, i, o, -i, -i, o, -i, 0f, 1f, 0f)
        v.addTri(-i, -o, -i, i, -o, -i, i, -o, i, 0f, -1f, 0f)
        v.addTri(-i, -o, -i, i, -o, i, -i, -o, i, 0f, -1f, 0f)
        v.addTri(o, -i, i, o, -i, -i, o, i, -i, 1f, 0f, 0f)
        v.addTri(o, -i, i, o, i, -i, o, i, i, 1f, 0f, 0f)
        v.addTri(-o, -i, -i, -o, -i, i, -o, i, i, -1f, 0f, 0f)
        v.addTri(-o, -i, -i, -o, i, i, -o, i, -i, -1f, 0f, 0f)

        // 12 beveled edges catching specular highlights
        v.addQuad(-i, i, o, i, i, o, i, o, i, -i, o, i)     // top-front
        v.addQuad(i, i, -o, -i, i, -o, -i, o, -i, i, o, -i)  // top-back
        v.addQuad(o, i, i, o, i, -i, i, o, -i, i, o, i)      // top-right
        v.addQuad(-o, i, -i, -o, i, i, -i, o, i, -i, o, -i)  // top-left

        v.addQuad(-i, -o, i, i, -o, i, i, -i, o, -i, -i, o)  // bot-front
        v.addQuad(i, -o, -i, -i, -o, -i, -i, -i, -o, i, -i, -o) // bot-back
        v.addQuad(i, -o, i, i, -o, -i, o, -i, -i, o, -i, i)  // bot-right
        v.addQuad(-i, -o, -i, -i, -o, i, -o, -i, i, -o, -i, -i) // bot-left

        v.addQuad(i, -i, o, o, -i, i, o, i, i, i, i, o)      // front-right
        v.addQuad(-o, -i, i, -i, -i, o, -i, i, o, -o, i, i)  // front-left
        v.addQuad(-i, -i, -o, -o, -i, -i, -o, i, -i, -i, i, -o) // back-left
        v.addQuad(o, -i, -i, i, -i, -o, i, i, -o, o, i, -i)  // back-right

        // 8 corner bevel triangles
        v.addFacetedTri(i, i, o, o, i, i, i, o, i)
        v.addFacetedTri(-o, i, i, -i, i, o, -i, o, i)
        v.addFacetedTri(-i, i, -o, -o, i, -i, -i, o, -i)
        v.addFacetedTri(o, i, -i, i, i, -o, i, o, -i)

        v.addFacetedTri(o, -i, i, i, -i, o, i, -o, i)
        v.addFacetedTri(-i, -i, o, -o, -i, i, -i, -o, i)
        v.addFacetedTri(-o, -i, -i, -i, -i, -o, -i, -o, -i)
        v.addFacetedTri(i, -i, -o, o, -i, -i, i, -o, -i)

        return toMesh(v)
    }

    private fun createTaperedCylinderMesh(segments: Int, topRadius: Float, bottomRadius: Float): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val c1 = cos(a1); val s1 = sin(a1)
            val c2 = cos(a2); val s2 = sin(a2)
            val bx1 = c1 * bottomRadius; val bz1 = s1 * bottomRadius
            val bx2 = c2 * bottomRadius; val bz2 = s2 * bottomRadius
            val tx1 = c1 * topRadius; val tz1 = s1 * topRadius
            val tx2 = c2 * topRadius; val tz2 = s2 * topRadius
            val ny = (bottomRadius - topRadius) * 0.45f
            v.addSmoothTri(
                bx2, -0.5f, bz2, c2, ny, s2,
                bx1, -0.5f, bz1, c1, ny, s1,
                tx1, 0.5f, tz1, c1, ny, s1
            )
            v.addSmoothTri(
                bx2, -0.5f, bz2, c2, ny, s2,
                tx1, 0.5f, tz1, c1, ny, s1,
                tx2, 0.5f, tz2, c2, ny, s2
            )
            v.addTri(0f, 0.5f, 0f, tx2, 0.5f, tz2, tx1, 0.5f, tz1, 0f, 1f, 0f)
            v.addTri(0f, -0.5f, 0f, bx1, -0.5f, bz1, bx2, -0.5f, bz2, 0f, -1f, 0f)
        }
        return toMesh(v)
    }

    private fun createCylinderDiscMesh(segments: Int): MeshData =
        createTaperedCylinderMesh(segments, 1.0f, 1.0f)

    private fun createPleatedSkirtMesh(segments: Int, topRadius: Float, bottomRadius: Float, folds: Int): MeshData {
        val v = mutableListOf<Float>()
        val stacks = 6
        val step = (2.0 * PI / segments).toFloat()
        for (st in 0 until stacks) {
            val f0 = st / stacks.toFloat()
            val f1 = (st + 1) / stacks.toFloat()
            val y0 = 0.5f - f0
            val y1 = 0.5f - f1
            val r0Base = topRadius + (bottomRadius - topRadius) * (f0 * 0.85f + f0 * f0 * 0.15f)
            val r1Base = topRadius + (bottomRadius - topRadius) * (f1 * 0.85f + f1 * f1 * 0.15f)

            for (i in 0 until segments) {
                val a1 = i * step
                val a2 = (i + 1) * step
                val pleat1 = sin(a1 * folds)
                val pleat2 = sin(a2 * folds)
                val r01 = r0Base * (1f + f0 * 0.085f * pleat1)
                val r02 = r0Base * (1f + f0 * 0.085f * pleat2)
                val r11 = r1Base * (1f + f1 * 0.085f * pleat1)
                val r12 = r1Base * (1f + f1 * 0.085f * pleat2)

                val c1 = cos(a1); val s1 = sin(a1)
                val c2 = cos(a2); val s2 = sin(a2)
                val nrmX1 = cos(a1 + pleat1 * 0.18f); val nrmZ1 = sin(a1 + pleat1 * 0.18f)
                val nrmX2 = cos(a2 + pleat2 * 0.18f); val nrmZ2 = sin(a2 + pleat2 * 0.18f)

                v.addSmoothTri(
                    c2 * r12, y1, s2 * r12, nrmX2, 0.18f, nrmZ2,
                    c1 * r11, y1, s1 * r11, nrmX1, 0.18f, nrmZ1,
                    c1 * r01, y0, s1 * r01, nrmX1, 0.18f, nrmZ1
                )
                v.addSmoothTri(
                    c2 * r12, y1, s2 * r12, nrmX2, 0.18f, nrmZ2,
                    c1 * r01, y0, s1 * r01, nrmX1, 0.18f, nrmZ1,
                    c2 * r02, y0, s2 * r02, nrmX2, 0.18f, nrmZ2
                )
            }
        }
        return toMesh(v)
    }

    private fun createConeMesh(segments: Int): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val x1 = cos(a1); val z1 = sin(a1)
            val x2 = cos(a2); val z2 = sin(a2)
            v.addSmoothTri(
                x2, -0.5f, z2, x2, 0.45f, z2,
                x1, -0.5f, z1, x1, 0.45f, z1,
                0f, 0.5f, 0f, (x1 + x2) * 0.5f, 0.65f, (z1 + z2) * 0.5f
            )
            v.addTri(0f, -0.5f, 0f, x1, -0.5f, z1, x2, -0.5f, z2, 0f, -1f, 0f)
        }
        return toMesh(v)
    }

    private fun createSphereMesh(slices: Int, stacks: Int): MeshData {
        val v = mutableListOf<Float>()
        for (stack in 0 until stacks) {
            val phi1 = (PI * stack / stacks).toFloat()
            val phi2 = (PI * (stack + 1) / stacks).toFloat()
            val y1 = cos(phi1); val r1 = sin(phi1)
            val y2 = cos(phi2); val r2 = sin(phi2)
            for (slice in 0 until slices) {
                val th1 = (2.0 * PI * slice / slices).toFloat()
                val th2 = (2.0 * PI * (slice + 1) / slices).toFloat()

                val trX = r1 * cos(th1); val trY = y1; val trZ = r1 * sin(th1)
                val tlX = r1 * cos(th2); val tlY = y1; val tlZ = r1 * sin(th2)
                val brX = r2 * cos(th1); val brY = y2; val brZ = r2 * sin(th1)
                val blX = r2 * cos(th2); val blY = y2; val blZ = r2 * sin(th2)

                if (stack > 0) {
                    v.addSmoothTri(
                        blX, blY, blZ, blX, blY, blZ,
                        trX, trY, trZ, trX, trY, trZ,
                        tlX, tlY, tlZ, tlX, tlY, tlZ
                    )
                }
                if (stack < stacks - 1) {
                    v.addSmoothTri(
                        blX, blY, blZ, blX, blY, blZ,
                        brX, brY, brZ, brX, brY, brZ,
                        trX, trY, trZ, trX, trY, trZ
                    )
                }
            }
        }
        return toMesh(v)
    }

    private fun createCapsuleMesh(slices: Int, hemiStacks: Int, halfShaft: Float): MeshData {
        val v = mutableListOf<Float>()
        val totalStacks = hemiStacks * 2 + 1
        val capR = 1.0f
        val shaftHalf = (0.5f - 0.16f).coerceAtLeast(0.18f)
        val capH = 0.5f - shaftHalf

        fun ringPoint(stackIdx: Int, sliceIdx: Int): FloatArray {
            val th = (2.0 * PI * sliceIdx / slices).toFloat()
            val c = cos(th); val s = sin(th)
            return when {
                stackIdx <= hemiStacks -> {
                    val phi = (PI * 0.5 * stackIdx / hemiStacks).toFloat()
                    val r = sin(phi) * capR
                    val y = shaftHalf + cos(phi) * capH
                    floatArrayOf(r * c, y, r * s, r * c, cos(phi), r * s)
                }
                else -> {
                    val botIdx = stackIdx - hemiStacks - 1
                    val phi = (PI * 0.5 + PI * 0.5 * botIdx / hemiStacks).toFloat()
                    val r = sin(phi) * capR
                    val y = -shaftHalf + cos(phi) * capH
                    floatArrayOf(r * c, y, r * s, r * c, cos(phi), r * s)
                }
            }
        }

        for (st in 0 until totalStacks) {
            for (sl in 0 until slices) {
                val p00 = ringPoint(st, sl)
                val p01 = ringPoint(st, sl + 1)
                val p10 = ringPoint(st + 1, sl)
                val p11 = ringPoint(st + 1, sl + 1)
                if (st > 0) {
                    v.addSmoothTri(
                        p11[0], p11[1], p11[2], p11[3], p11[4], p11[5],
                        p00[0], p00[1], p00[2], p00[3], p00[4], p00[5],
                        p01[0], p01[1], p01[2], p01[3], p01[4], p01[5]
                    )
                }
                if (st < totalStacks - 1) {
                    v.addSmoothTri(
                        p11[0], p11[1], p11[2], p11[3], p11[4], p11[5],
                        p10[0], p10[1], p10[2], p10[3], p10[4], p10[5],
                        p00[0], p00[1], p00[2], p00[3], p00[4], p00[5]
                    )
                }
            }
        }
        return toMesh(v)
    }

    private fun createSculptedTorsoMesh(slices: Int, stacks: Int): MeshData {
        val v = mutableListOf<Float>()
        fun torsoProfile(t: Float, th: Float): FloatArray {
            // t from 0 (top collar y=0.5) to 1 (waist y=-0.5)
            val y = 0.5f - t
            val chestCurve = sin(t * PI).toFloat()
            val shoulderFlare = (1f - t) * 0.34f + 0.78f
            val waistTaper = 0.74f + 0.34f * (1f - sin(t * PI * 0.72f).toFloat())
            val rx = (shoulderFlare * 0.94f + chestCurve * 0.14f).coerceIn(0.68f, 1.18f)
            val rz = (waistTaper * 0.85f + chestCurve * 0.22f + max(0f, cos(th)) * chestCurve * 0.12f).coerceIn(0.62f, 1.12f)
            val c = sin(th) // lateral X
            val s = cos(th) // front/back Z
            val x = c * rx
            val z = s * rz
            return floatArrayOf(x, y, z, c, (0.5f - t) * 0.22f, s)
        }
        for (st in 0 until stacks) {
            val t0 = st / stacks.toFloat()
            val t1 = (st + 1) / stacks.toFloat()
            for (sl in 0 until slices) {
                val a0 = (2.0 * PI * sl / slices).toFloat()
                val a1 = (2.0 * PI * (sl + 1) / slices).toFloat()
                val p00 = torsoProfile(t0, a0)
                val p01 = torsoProfile(t0, a1)
                val p10 = torsoProfile(t1, a0)
                val p11 = torsoProfile(t1, a1)
                v.addSmoothTri(p11[0], p11[1], p11[2], p11[3], p11[4], p11[5], p00[0], p00[1], p00[2], p00[3], p00[4], p00[5], p01[0], p01[1], p01[2], p01[3], p01[4], p01[5])
                v.addSmoothTri(p11[0], p11[1], p11[2], p11[3], p11[4], p11[5], p10[0], p10[1], p10[2], p10[3], p10[4], p10[5], p00[0], p00[1], p00[2], p00[3], p00[4], p00[5])
            }
        }
        for (sl in 0 until slices) {
            val a0 = (2.0 * PI * sl / slices).toFloat()
            val a1 = (2.0 * PI * (sl + 1) / slices).toFloat()
            val t0 = torsoProfile(0f, a0); val t1 = torsoProfile(0f, a1)
            val b0 = torsoProfile(1f, a0); val b1 = torsoProfile(1f, a1)
            v.addTri(0f, 0.5f, 0f, t1[0], t1[1], t1[2], t0[0], t0[1], t0[2], 0f, 1f, 0f)
            v.addTri(0f, -0.5f, 0f, b0[0], b0[1], b0[2], b1[0], b1[1], b1[2], 0f, -1f, 0f)
        }
        return toMesh(v)
    }

    private fun createSculptedHeadMesh(slices: Int, stacks: Int): MeshData {
        val v = mutableListOf<Float>()
        for (st in 0 until stacks) {
            val phi1 = (PI * st / stacks).toFloat()
            val phi2 = (PI * (st + 1) / stacks).toFloat()
            fun headVertex(phi: Float, th: Float): FloatArray {
                val y = cos(phi)
                val r = sin(phi)
                val front = cos(th) // +Z is face front
                val side = sin(th)
                // Taper lower jaw & chin gently while keeping upper cranium full
                val lowerMask = ((-y).coerceIn(0f, 1f))
                val jawTaper = 1f - lowerMask * 0.24f
                val cheek = if (y in -0.25f..0.25f && front > 0.2f) 0.05f * front else 0f
                val brow = if (y in 0.16f..0.42f && front > 0.55f) 0.045f * (front - 0.55f) else 0f
                val chin = if (y < -0.55f && front > 0.2f) 0.07f * front * lowerMask else 0f
                val x = side * r * jawTaper + side * cheek
                val z = front * r * (0.96f - lowerMask * 0.08f) + brow + chin
                return floatArrayOf(x, y, z, side * r, y, front * r)
            }
            for (sl in 0 until slices) {
                val th1 = (2.0 * PI * sl / slices).toFloat()
                val th2 = (2.0 * PI * (sl + 1) / slices).toFloat()
                val tr = headVertex(phi1, th1)
                val tl = headVertex(phi1, th2)
                val br = headVertex(phi2, th1)
                val bl = headVertex(phi2, th2)
                if (st > 0) {
                    v.addSmoothTri(bl[0], bl[1], bl[2], bl[3], bl[4], bl[5], tr[0], tr[1], tr[2], tr[3], tr[4], tr[5], tl[0], tl[1], tl[2], tl[3], tl[4], tl[5])
                }
                if (st < stacks - 1) {
                    v.addSmoothTri(bl[0], bl[1], bl[2], bl[3], bl[4], bl[5], br[0], br[1], br[2], br[3], br[4], br[5], tr[0], tr[1], tr[2], tr[3], tr[4], tr[5])
                }
            }
        }
        return toMesh(v)
    }

    private fun createSculptedCapeMesh(cols: Int, rows: Int): MeshData {
        val v = mutableListOf<Float>()
        val thick = 0.032f
        fun capePt(cIdx: Int, rIdx: Int, backOffset: Float): FloatArray {
            val u = (cIdx / cols.toFloat()) * 2f - 1f // -1..1
            val f = rIdx / rows.toFloat() // 0 top .. 1 bottom
            val widthScale = 0.62f + 0.38f * f
            val x = u * 0.5f * widthScale
            val archZ = -(u * u) * 0.14f * (1f - 0.3f * f) + sin(u * PI * 2.5).toFloat() * 0.06f * f
            val sweepZ = -f * 0.14f
            val y = 0.5f - f
            val z = archZ + sweepZ + backOffset
            return floatArrayOf(x, y, z)
        }
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val f00 = capePt(c, r, thick)
                val f01 = capePt(c + 1, r, thick)
                val f10 = capePt(c, r + 1, thick)
                val f11 = capePt(c + 1, r + 1, thick)
                v.addQuad(f00[0], f00[1], f00[2], f10[0], f10[1], f10[2], f11[0], f11[1], f11[2], f01[0], f01[1], f01[2])

                val b00 = capePt(c, r, -thick)
                val b01 = capePt(c + 1, r, -thick)
                val b10 = capePt(c, r + 1, -thick)
                val b11 = capePt(c + 1, r + 1, -thick)
                v.addQuad(b01[0], b01[1], b01[2], b11[0], b11[1], b11[2], b10[0], b10[1], b10[2], b00[0], b00[1], b00[2])
            }
        }
        return toMesh(v)
    }

    private fun createSculptedWingMesh(): MeshData {
        // Wing spans x from 0.0 to +1.0 (anchor at shoulder x=0), sculpted arch + feathered trailing tips
        val v = mutableListOf<Float>()
        val segs = 10
        val thick = 0.032f
        for (i in 0 until segs) {
            val u0 = i / segs.toFloat()
            val u1 = (i + 1) / segs.toFloat()
            fun topY(u: Float) = 0.36f * sin(u * PI * 0.78).toFloat() + 0.14f * (1f - u)
            fun botY(u: Float): Float {
                val featherScallop = abs(sin(u * PI * 4.0)).toFloat() * 0.14f
                return -0.45f * (1f - u * 0.65f) + featherScallop
            }
            fun zBow(u: Float) = -0.14f * sin(u * PI).toFloat()

            val x0 = u0 - 0.5f * 0f // 0..1 anchored at 0
            val x1 = u1
            val ty0 = topY(u0); val by0 = botY(u0); val z0 = zBow(u0)
            val ty1 = topY(u1); val by1 = botY(u1); val z1 = zBow(u1)

            // Front & back membrane faces
            v.addQuad(x0, ty0, z0 + thick, x0, by0, z0 + thick, x1, by1, z1 + thick, x1, ty1, z1 + thick)
            v.addQuad(x1, ty1, z1 - thick, x1, by1, z1 - thick, x0, by0, z0 - thick, x0, ty0, z0 - thick)
            // Top wingbone thickness
            v.addQuad(x0, ty0, z0 - thick, x0, ty0, z0 + thick, x1, ty1, z1 + thick, x1, ty1, z1 - thick)
        }
        return toMesh(v)
    }

    private fun createCurvedHornMesh(rings: Int, slices: Int): MeshData {
        val v = mutableListOf<Float>()
        for (r in 0 until rings) {
            val t0 = r / rings.toFloat()
            val t1 = (r + 1) / rings.toFloat()
            fun hornCenter(t: Float): Triple<Float, Float, Float> {
                val y = -0.5f + t
                val z = -0.32f * t * t
                return Triple(0f, y, z)
            }
            val (cx0, cy0, cz0) = hornCenter(t0)
            val (cx1, cy1, cz1) = hornCenter(t1)
            val rad0 = (1f - t0 * 0.92f).coerceAtLeast(0.05f)
            val rad1 = (1f - t1 * 0.92f).coerceAtLeast(0.03f)
            for (sl in 0 until slices) {
                val a0 = (2.0 * PI * sl / slices).toFloat()
                val a1 = (2.0 * PI * (sl + 1) / slices).toFloat()
                val c0 = cos(a0); val s0 = sin(a0)
                val c1 = cos(a1); val s1 = sin(a1)
                v.addSmoothTri(
                    cx1 + c1 * rad1, cy1, cz1 + s1 * rad1, c1, 0.25f, s1,
                    cx0 + c1 * rad0, cy0, cz0 + s1 * rad0, c1, 0.25f, s1,
                    cx0 + c0 * rad0, cy0, cz0 + s0 * rad0, c0, 0.25f, s0
                )
                v.addSmoothTri(
                    cx1 + c1 * rad1, cy1, cz1 + s1 * rad1, c1, 0.25f, s1,
                    cx0 + c0 * rad0, cy0, cz0 + s0 * rad0, c0, 0.25f, s0,
                    cx1 + c0 * rad1, cy1, cz1 + s0 * rad1, c0, 0.25f, s0
                )
            }
        }
        return toMesh(v)
    }

    private fun createBeveledBladeMesh(): MeshData {
        val v = mutableListOf<Float>()
        // Sharp 4-faceted beveled sword/scythe blade (-0.5..0.5 Y)
        val w = 0.5f
        val d = 0.5f
        val tipY = 0.5f
        val baseY = -0.5f
        val shY = 0.24f
        // Lower diamond-cross-section shaft -> shoulder
        v.addFacetedTri(-w * 0.5f, baseY, 0f, 0f, baseY, d, 0f, shY, d)
        v.addFacetedTri(-w * 0.5f, baseY, 0f, 0f, shY, d, -w * 0.42f, shY, 0f)
        v.addFacetedTri(0f, baseY, d, w * 0.5f, baseY, 0f, w * 0.42f, shY, 0f)
        v.addFacetedTri(0f, baseY, d, w * 0.42f, shY, 0f, 0f, shY, d)

        v.addFacetedTri(w * 0.5f, baseY, 0f, 0f, baseY, -d, 0f, shY, -d)
        v.addFacetedTri(w * 0.5f, baseY, 0f, 0f, shY, -d, w * 0.42f, shY, 0f)
        v.addFacetedTri(0f, baseY, -d, -w * 0.5f, baseY, 0f, -w * 0.42f, shY, 0f)
        v.addFacetedTri(0f, baseY, -d, -w * 0.42f, shY, 0f, 0f, shY, -d)

        // Tapered sharp point
        v.addFacetedTri(-w * 0.42f, shY, 0f, 0f, shY, d, 0f, tipY, 0f)
        v.addFacetedTri(0f, shY, d, w * 0.42f, shY, 0f, 0f, tipY, 0f)
        v.addFacetedTri(w * 0.42f, shY, 0f, 0f, shY, -d, 0f, tipY, 0f)
        v.addFacetedTri(0f, shY, -d, -w * 0.42f, shY, 0f, 0f, tipY, 0f)
        return toMesh(v)
    }

    private fun createFlutedColumnMesh(segments: Int): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        fun addRingSection(y0: Float, y1: Float, r0: Float, r1: Float, fluteAmp: Float) {
            for (i in 0 until segments) {
                val a1 = i * step; val a2 = (i + 1) * step
                val f1 = 1f - abs(sin(a1 * 6f)) * fluteAmp
                val f2 = 1f - abs(sin(a2 * 6f)) * fluteAmp
                val c1 = cos(a1); val s1 = sin(a1)
                val c2 = cos(a2); val s2 = sin(a2)
                v.addSmoothTri(c2 * r0 * f2, y0, s2 * r0 * f2, c2, 0f, s2, c1 * r0 * f1, y0, s1 * r0 * f1, c1, 0f, s1, c1 * r1 * f1, y1, s1 * r1 * f1, c1, 0f, s1)
                v.addSmoothTri(c2 * r0 * f2, y0, s2 * r0 * f2, c2, 0f, s2, c1 * r1 * f1, y1, s1 * r1 * f1, c1, 0f, s1, c2 * r1 * f2, y1, s2 * r1 * f2, c2, 0f, s2)
            }
        }
        addRingSection(-0.5f, -0.40f, 1.32f, 1.15f, 0f) // plinth
        addRingSection(-0.40f, 0.38f, 1.0f, 0.88f, 0.12f) // fluted shaft
        addRingSection(0.38f, 0.50f, 1.12f, 1.34f, 0f) // capital
        for (i in 0 until segments) {
            val a1 = i * step; val a2 = (i + 1) * step
            v.addTri(0f, 0.50f, 0f, cos(a2) * 1.34f, 0.50f, sin(a2) * 1.34f, cos(a1) * 1.34f, 0.50f, sin(a1) * 1.34f, 0f, 1f, 0f)
        }
        return toMesh(v)
    }

    private fun createStoneArchMesh(segs: Int): MeshData {
        val v = mutableListOf<Float>()
        val outerR = 0.5f
        val innerR = 0.34f
        val depth = 0.22f
        for (i in 0 until segs) {
            val a0 = (PI * i / segs).toFloat()
            val a1 = (PI * (i + 1) / segs).toFloat()
            val x0i = cos(a0) * innerR; val y0i = sin(a0) * innerR
            val x0o = cos(a0) * outerR; val y0o = sin(a0) * outerR
            val x1i = cos(a1) * innerR; val y1i = sin(a1) * innerR
            val x1o = cos(a1) * outerR; val y1o = sin(a1) * outerR
            v.addQuad(x0i, y0i, depth, x0o, y0o, depth, x1o, y1o, depth, x1i, y1i, depth)
            v.addQuad(x1i, y1i, -depth, x1o, y1o, -depth, x0o, y0o, -depth, x0i, y0i, -depth)
            v.addQuad(x0o, y0o, -depth, x0o, y0o, depth, x1o, y1o, depth, x1o, y1o, -depth)
            v.addQuad(x1i, y1i, -depth, x1i, y1i, depth, x0i, y0i, depth, x0i, y0i, -depth)
        }
        return toMesh(v)
    }

    private fun createBoulderMesh(slices: Int, stacks: Int): MeshData {
        val v = mutableListOf<Float>()
        fun disp(phi: Float, th: Float): FloatArray {
            val y = cos(phi); val r = sin(phi)
            val x = r * cos(th); val z = r * sin(th)
            val bump = 0.85f + 0.18f * sin(x * 4.2f + y * 3.1f) + 0.12f * cos(z * 5.1f - x * 2.7f)
            val px = x * bump
            val py = y * bump * 0.78f
            val pz = z * bump
            return floatArrayOf(px, py, pz)
        }
        for (st in 0 until stacks) {
            val phi1 = (PI * st / stacks).toFloat()
            val phi2 = (PI * (st + 1) / stacks).toFloat()
            for (sl in 0 until slices) {
                val th1 = (2.0 * PI * sl / slices).toFloat()
                val th2 = (2.0 * PI * (sl + 1) / slices).toFloat()
                val tr = disp(phi1, th1); val tl = disp(phi1, th2)
                val br = disp(phi2, th1); val bl = disp(phi2, th2)
                if (st > 0) v.addFacetedTri(bl[0], bl[1], bl[2], tr[0], tr[1], tr[2], tl[0], tl[1], tl[2])
                if (st < stacks - 1) v.addFacetedTri(bl[0], bl[1], bl[2], br[0], br[1], br[2], tr[0], tr[1], tr[2])
            }
        }
        return toMesh(v)
    }

    private fun createOrganicCanopyMesh(): MeshData {
        val v = mutableListOf<Float>()
        val lobes = listOf(
            floatArrayOf(0f, 0.14f, 0f, 0.72f),
            floatArrayOf(0.42f, -0.02f, 0.18f, 0.56f),
            floatArrayOf(-0.44f, 0.02f, -0.14f, 0.54f),
            floatArrayOf(0.14f, -0.04f, -0.45f, 0.55f),
            floatArrayOf(-0.18f, -0.06f, 0.42f, 0.52f),
            floatArrayOf(0.06f, 0.38f, 0.04f, 0.50f)
        )
        val slices = 10
        val stacks = 7
        for (lobe in lobes) {
            val ox = lobe[0]; val oy = lobe[1]; val oz = lobe[2]; val rad = lobe[3]
            for (st in 0 until stacks) {
                val phi1 = (PI * st / stacks).toFloat()
                val phi2 = (PI * (st + 1) / stacks).toFloat()
                val y1 = cos(phi1); val r1 = sin(phi1)
                val y2 = cos(phi2); val r2 = sin(phi2)
                for (sl in 0 until slices) {
                    val th1 = (2.0 * PI * sl / slices).toFloat()
                    val th2 = (2.0 * PI * (sl + 1) / slices).toFloat()
                    val trX = r1 * cos(th1); val trY = y1; val trZ = r1 * sin(th1)
                    val tlX = r1 * cos(th2); val tlY = y1; val tlZ = r1 * sin(th2)
                    val brX = r2 * cos(th1); val brY = y2; val brZ = r2 * sin(th1)
                    val blX = r2 * cos(th2); val blY = y2; val blZ = r2 * sin(th2)
                    if (st > 0) {
                        v.addSmoothTri(
                            ox + blX * rad, oy + blY * rad * 0.84f, oz + blZ * rad, blX, blY, blZ,
                            ox + trX * rad, oy + trY * rad * 0.84f, oz + trZ * rad, trX, trY, trZ,
                            ox + tlX * rad, oy + tlY * rad * 0.84f, oz + tlZ * rad, tlX, tlY, tlZ
                        )
                    }
                    if (st < stacks - 1) {
                        v.addSmoothTri(
                            ox + blX * rad, oy + blY * rad * 0.84f, oz + blZ * rad, blX, blY, blZ,
                            ox + brX * rad, oy + brY * rad * 0.84f, oz + brZ * rad, brX, brY, brZ,
                            ox + trX * rad, oy + trY * rad * 0.84f, oz + trZ * rad, trX, trY, trZ
                        )
                    }
                }
            }
        }
        return toMesh(v)
    }

    private fun createGnarledTrunkMesh(segments: Int, stacks: Int): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (st in 0 until stacks) {
            val f0 = st / stacks.toFloat()
            val f1 = (st + 1) / stacks.toFloat()
            val y0 = -0.5f + f0
            val y1 = -0.5f + f1
            val sway0 = sin(f0 * 4.2f) * 0.14f
            val sway1 = sin(f1 * 4.2f) * 0.14f
            for (i in 0 until segments) {
                val a1 = i * step; val a2 = (i + 1) * step
                val root0 = 1f + (1f - f0) * (1f - f0) * 0.72f * (0.6f + 0.4f * abs(sin(a1 * 3f)))
                val root1 = 1f + (1f - f1) * (1f - f1) * 0.72f * (0.6f + 0.4f * abs(sin(a1 * 3f)))
                val r0 = (1.05f - f0 * 0.45f) * root0
                val r1 = (1.05f - f1 * 0.45f) * root1
                val c1 = cos(a1); val s1 = sin(a1)
                val c2 = cos(a2); val s2 = sin(a2)
                v.addSmoothTri(sway0 + c2 * r0, y0, s2 * r0, c2, 0.15f, s2, sway0 + c1 * r0, y0, s1 * r0, c1, 0.15f, s1, sway1 + c1 * r1, y1, s1 * r1, c1, 0.15f, s1)
                v.addSmoothTri(sway0 + c2 * r0, y0, s2 * r0, c2, 0.15f, s2, sway1 + c1 * r1, y1, s1 * r1, c1, 0.15f, s1, sway1 + c2 * r1, y1, s2 * r1, c2, 0.15f, s2)
            }
        }
        return toMesh(v)
    }

    private fun createTorusMesh(
        majorSegs: Int,
        minorSegs: Int,
        majorRadius: Float,
        minorRadius: Float,
        verticalSquash: Float
    ): MeshData {
        val v = mutableListOf<Float>()
        for (i in 0 until majorSegs) {
            val u0 = (2.0 * PI * i / majorSegs).toFloat()
            val u1 = (2.0 * PI * (i + 1) / majorSegs).toFloat()
            val cu0 = cos(u0); val su0 = sin(u0)
            val cu1 = cos(u1); val su1 = sin(u1)

            for (j in 0 until minorSegs) {
                val v0 = (2.0 * PI * j / minorSegs).toFloat()
                val v1 = (2.0 * PI * (j + 1) / minorSegs).toFloat()
                val cv0 = cos(v0); val sv0 = sin(v0)
                val cv1 = cos(v1); val sv1 = sin(v1)

                fun pt(cu: Float, su: Float, cv: Float, sv: Float): FloatArray {
                    val rr = majorRadius + minorRadius * cv
                    val x = rr * cu
                    val z = rr * su
                    val y = minorRadius * sv * verticalSquash
                    return floatArrayOf(x, y, z, cv * cu, sv, cv * su)
                }
                val p00 = pt(cu0, su0, cv0, sv0)
                val p10 = pt(cu1, su1, cv0, sv0)
                val p01 = pt(cu0, su0, cv1, sv1)
                val p11 = pt(cu1, su1, cv1, sv1)
                v.addSmoothTri(p11[0], p11[1], p11[2], p11[3], p11[4], p11[5], p00[0], p00[1], p00[2], p00[3], p00[4], p00[5], p10[0], p10[1], p10[2], p10[3], p10[4], p10[5])
                v.addSmoothTri(p11[0], p11[1], p11[2], p11[3], p11[4], p11[5], p01[0], p01[1], p01[2], p01[3], p01[4], p01[5], p00[0], p00[1], p00[2], p00[3], p00[4], p00[5])
            }
        }
        return toMesh(v)
    }

    private fun createCrystalGemMesh(sides: Int): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / sides).toFloat()
        val bodyH = 0.45f
        for (i in 0 until sides) {
            val a1 = i * step; val a2 = (i + 1) * step
            val c1 = cos(a1); val s1 = sin(a1)
            val c2 = cos(a2); val s2 = sin(a2)
            v.addFacetedTri(c2, -bodyH, s2, c1, -bodyH, s1, c1 * 0.92f, bodyH, s1 * 0.92f)
            v.addFacetedTri(c2, -bodyH, s2, c1 * 0.92f, bodyH, s1 * 0.92f, c2 * 0.92f, bodyH, s2 * 0.92f)
            v.addFacetedTri(c2 * 0.92f, bodyH, s2 * 0.92f, c1 * 0.92f, bodyH, s1 * 0.92f, 0f, 1.0f, 0f)
            v.addFacetedTri(c1, -bodyH, s1, c2, -bodyH, s2, 0f, -1.0f, 0f)
        }
        return toMesh(v)
    }

    private fun createGearMesh(teeth: Int): MeshData {
        val v = mutableListOf<Float>()
        val innerR = 0.56f
        val rootR = 0.80f
        val tipR = 1.0f
        val halfH = 0.14f
        val segs = teeth * 2
        val step = (2.0 * PI / segs).toFloat()
        for (i in 0 until segs) {
            val a0 = i * step
            val a1 = (i + 1) * step
            val r0 = if (i % 2 == 0) tipR else rootR
            val r1 = if (i % 2 == 0) tipR else rootR
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            // Outer tooth rim
            v.addQuad(c0 * r0, -halfH, s0 * r0, c1 * r1, -halfH, s1 * r1, c1 * r1, halfH, s1 * r1, c0 * r0, halfH, s0 * r0)
            // Top & bottom annulus
            v.addTri(c0 * innerR, halfH, s0 * innerR, c1 * r1, halfH, s1 * r1, c0 * r0, halfH, s0 * r0, 0f, 1f, 0f)
            v.addTri(c0 * innerR, halfH, s0 * innerR, c1 * innerR, halfH, s1 * innerR, c1 * r1, halfH, s1 * r1, 0f, 1f, 0f)
            v.addTri(c0 * innerR, -halfH, s0 * innerR, c0 * r0, -halfH, s0 * r0, c1 * r1, -halfH, s1 * r1, 0f, -1f, 0f)
            v.addTri(c0 * innerR, -halfH, s0 * innerR, c1 * r1, -halfH, s1 * r1, c1 * innerR, -halfH, s1 * innerR, 0f, -1f, 0f)
            // Transition step to next tooth
            val nextR = if ((i + 1) % 2 == 0) tipR else rootR
            v.addQuad(c1 * r1, -halfH, s1 * r1, c1 * nextR, -halfH, s1 * nextR, c1 * nextR, halfH, s1 * nextR, c1 * r1, halfH, s1 * r1)
        }
        return toMesh(v)
    }

    private fun createGrassTuftMesh(): MeshData {
        val v = mutableListOf<Float>()
        for (b in 0 until 5) {
            val ang = (b * 36.0 * PI / 180.0).toFloat()
            val c = cos(ang); val s = sin(ang)
            val ox = (b - 2) * 0.08f
            val lean = (b - 2) * 0.14f
            v.addFacetedTri(ox - c * 0.09f, 0f, -s * 0.09f, ox + c * 0.09f, 0f, s * 0.09f, ox + lean, 1.0f, s * 0.12f)
            v.addFacetedTri(ox + c * 0.09f, 0f, s * 0.09f, ox - c * 0.09f, 0f, -s * 0.09f, ox + lean, 1.0f, s * 0.12f)
        }
        return toMesh(v)
    }

    private fun createMountainRingMesh(segments: Int): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (i in 0 until segments) {
            val a0 = i * step; val a1 = (i + 1) * step
            val c0 = cos(a0); val s0 = sin(a0)
            val c1 = cos(a1); val s1 = sin(a1)
            val h0 = 0.25f + 0.55f * abs(sin(a0 * 5f + 0.4f)) + 0.25f * abs(cos(a0 * 11f))
            val h1 = 0.25f + 0.55f * abs(sin(a1 * 5f + 0.4f)) + 0.25f * abs(cos(a1 * 11f))
            val innerR = 0.78f
            val outerR = 1.02f
            val midA = (a0 + a1) * 0.5f
            val peakH = max(h0, h1) + 0.18f * abs(sin(midA * 7f))
            v.addFacetedTri(c0 * innerR, 0f, s0 * innerR, c1 * innerR, 0f, s1 * innerR, cos(midA) * 0.90f, peakH, sin(midA) * 0.90f)
            v.addFacetedTri(c0 * innerR, 0f, s0 * innerR, cos(midA) * 0.90f, peakH, sin(midA) * 0.90f, c0 * outerR, h0 * 0.4f, s0 * outerR)
            v.addFacetedTri(cos(midA) * 0.90f, peakH, sin(midA) * 0.90f, c1 * innerR, 0f, s1 * innerR, c1 * outerR, h1 * 0.4f, s1 * outerR)
        }
        return toMesh(v)
    }
}
