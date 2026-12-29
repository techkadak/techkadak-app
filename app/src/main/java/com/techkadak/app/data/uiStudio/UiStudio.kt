package com.techkadak.app.data.uiStudio

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.uiStudioDataStore by preferencesDataStore(name = "tk_ui_studio")

// ── Core engines (each genuinely different) ───────────────────────────────
enum class CoreHome(val id: String, val label: String) {
    MINIMAL("minimal", "Minimal Premium"),
    GLASS("glass", "Liquid Glass"),
    DASHBOARD("dashboard", "Dashboard Pro"),
    MAGAZINE("magazine", "Editorial Magazine"),
    BENTO("bento", "Bento Grid"),
    CYBER("cyber", "Neon Cyber"),
    COMPACT("compact", "Compact Explorer"),
    SIGNATURE("signature", "TECH KADAK Signature")
}

enum class NavEngine(val id: String, val label: String) {
    PILL("pill", "Floating Pill"),
    RAISED("raised", "Raised Circular"),
    WAVE("wave", "Curved Wave"),
    GLASS("glassdoc", "Liquid Glass"),
    DOCK("dock", "iOS Floating Dock"),
    BUBBLE("bubble", "Animated Bubble"),
    EXPAND("expand", "Expanding Active"),
    ISLAND("island", "Floating Island"),
    ICON("icon", "Minimal Icon"),
    LABELED("labeled", "Icon + Label"),
    NEON("neon", "Neon Glow"),
    SLIDE("slide", "Dynamic Sliding Indicator"),
    MORPH("morph", "Morphing Active Icon"),
    CAPSULE("capsule", "Bottom Floating Capsule"),
    CURVED("curved", "Curved Center"),
    MATERIAL("material", "Premium Material"),
    SCROLL("scroll", "Horizontal Scroll"),
    ELASTIC("elastic", "Animated Elastic"),
    SIGNATURE_NAV("sig_nav", "TECH KADAK Signature Navigation"),
    CAP_GLASS("cap_glass", "Glass Dock")
}

enum class AppearanceKind(val id: String, val label: String) {
    DARK_CINE("dark_cine", "Dark Cinematic"),
    LIGHT_MIN("light_min", "Light Minimal"),
    LIQUID("liquid", "Liquid Glass"),
    FROSTED("frosted", "Frosted Glass"),
    NEON_FUT("neon_fut", "Neon Futuristic"),
    AMOLED("amoled", "AMOLED Black"),
    PASTEL("pastel", "Soft Pastel"),
    MATERIAL_DYN("material_dyn", "Material Dynamic"),
    METALLIC("metallic", "Metallic Premium"),
    AURORA("aurora", "Aurora Gradient"),
    HOLO("holo", "Holographic"),
    MONO("mono", "Monochrome"),
    CYBER_TECH("cyber_tech", "Cyber Tech"),
    SOFT_SHADOW("soft_shadow", "Soft Shadow"),
    SIGNATURE_APP("sig_app", "TECH KADAK Signature")
}

enum class PalettePreset(val id: String, val label: String, val accent: Long) {
    NEON_LIME("neon_lime", "Neon Lime", 0xFF9BFF2E),
    ELECTRIC_BLUE("electric_blue", "Electric Blue", 0xFF35BDF5),
    PURPLE_GALAXY("purple_galaxy", "Purple Galaxy", 0xFFA66BFF),
    CRIMSON_RED("crimson_red", "Crimson Red", 0xFFFF3B30),
    EMERALD_GREEN("emerald_green", "Emerald Green", 0xFF2EFFB0),
    OCEAN_BLUE("ocean_blue", "Ocean Blue", 0xFF0A84FF),
    SUNSET_ORANGE("sunset_orange", "Sunset Orange", 0xFFFF7628),
    ROSE_GOLD("rose_gold", "Rose Gold", 0xFFE8B4B8),
    ARCTIC_WHITE("arctic_white", "Arctic White", 0xFFEAF2F8),
    MIDNIGHT_BLACK("midnight_black", "Midnight Black", 0xFFC8CCD4),
    CYBER_PURPLE("cyber_purple", "Cyber Purple", 0xFFBF5AF2),
    TITANIUM_GREY("titanium_grey", "Titanium Grey", 0xFF8E8E93),
    AQUA_GLOW("aqua_glow", "Aqua Glow", 0xFF64D2FF),
    AMBER_GOLD("amber_gold", "Amber Gold", 0xFFFFBE55),
    LAVENDER("lavender", "Lavender", 0xFFB8A6FF),
    CHERRY_PINK("cherry_pink", "Cherry Pink", 0xFFFF4FA0),
    DEEP_TEAL("deep_teal", "Deep Teal", 0xFF00CBA5),
    SILVER_CHROME("silver_chrome", "Silver Chrome", 0xFFC7C7CC),
    AURORA("aurora", "Aurora", 0xFF7CFF9B),
    MONOCHROME("monochrome", "Monochrome", 0xFFD0D0D6)
}

enum class CardLook(val id: String, val label: String) {
    ROUNDED("rounded", "Rounded"),
    CIRCULAR("circular", "Fully Circular"),
    SQUIRCLE("squircle", "Squircle"),
    SHARP("sharp", "Sharp Rectangular"),
    GLASS("glass", "Glass"),
    FLOATING("floating", "Floating"),
    GRADIENT("gradient", "Gradient")
}

enum class MotionStyle(val id: String, val label: String) {
    SPRING("spring", "Smooth Spring"),
    ELASTIC("elastic", "Elastic Motion"),
    FADE_SLIDE("fade", "Fade & Slide"),
    LIQUID_MORPH("morph", "Liquid Morph"),
    BOUNCE("bounce", "Bounce Motion"),
    GLASS_TRANSITION("glass_t", "Glass Transition"),
    SCALE_REVEAL("scale", "Scale & Reveal"),
    PARALLAX("parallax", "Parallax Motion"),
    FLUID("fluid", "Fluid Navigation"),
    MINIMAL_MOTION("minimal", "Minimal Motion")
}

// ── Home layout registry: 35+ genuinely named presets ────────────────────
data class HomePreset(
    val name: String,
    val core: CoreHome,
    val hero: String = "full",      // full | compact | hidden
    val chips: Boolean = true,
    val grid: Boolean = false,       // grid cards vs row list
    val corner: Int = 18,            // card corner radius
    val spacing: Float = 1f,         // 0.8f..1.4f
    val glassOverlay: Boolean = false,
    val glow: Boolean = false,
    val bigType: Boolean = false,
    val dense: Boolean = false
)

object HomeRegistry {
    /** v2.14.0: sirf 10 professional themes (purane journal themes hata diye). Naam ThemeMode se match. */
    val presets: List<HomePreset> = listOf(
        HomePreset("App Store Light", CoreHome.MINIMAL, hero = "full", chips = true, corner = 22, spacing = 1.05f, bigType = true),
        HomePreset("Netflix Dark", CoreHome.DASHBOARD, hero = "full", chips = false, corner = 10, spacing = 1.0f, bigType = true),
        HomePreset("Play Store Clean", CoreHome.COMPACT, hero = "compact", chips = true, grid = true, corner = 16, spacing = 1.0f),
        HomePreset("iOS Glass", CoreHome.GLASS, hero = "full", chips = true, corner = 26, spacing = 1.08f, glassOverlay = true),
        HomePreset("Spotify Black-Green", CoreHome.BENTO, hero = "compact", chips = true, grid = true, corner = 14, spacing = 1.0f),
        HomePreset("YouTube Dark", CoreHome.DASHBOARD, hero = "full", chips = true, corner = 12, spacing = 1.0f),
        HomePreset("Prime Video", CoreHome.DASHBOARD, hero = "full", chips = false, corner = 10, spacing = 1.0f),
        HomePreset("Disney Hotstar", CoreHome.DASHBOARD, hero = "full", chips = false, corner = 12, spacing = 1.02f),
        HomePreset("Apple Music", CoreHome.MINIMAL, hero = "full", chips = true, corner = 22, spacing = 1.05f, bigType = true),
        HomePreset("Material You", CoreHome.BENTO, hero = "compact", chips = true, grid = true, corner = 24, spacing = 1.08f)
    )
    fun byName(name: String): HomePreset = presets.firstOrNull { it.name == name } ?: presets.first()
}

// ── Navigation registry: v2.14.0 sirf 10 iOS glass bars (purane 32 hata diye) ──
data class NavPreset(
    val name: String,
    val engine: NavEngine,
    val labels: Boolean = true,
    val glow: Boolean = false,
    val bubble: Boolean = false,
    val height: Int = 76,
    /** Glass tint ARGB; null = theme ke hisaab se safed/kala frosted. */
    val tint: Long? = null,
    /** Glass kitna transparent (0..1 alpha). */
    val alpha: Float = 0.55f,
    /** Selected indicator: pill | bubble | dot | expand */
    val indicator: String = "pill",
    /** Beech wala Search bada glass button. */
    val centerSearch: Boolean = false,
    /** Main capsule + alag search island (iOS 26 style). */
    val duo: Boolean = false,
    /** Sirf selected tab ka label dikhe. */
    val selectedLabelOnly: Boolean = false,
    /** Full-width dock (floating capsule nahi). */
    val fullWidth: Boolean = false
)

object NavRegistry {
    val presets: List<NavPreset> = listOf(
        NavPreset("1. Frosted Capsule", NavEngine.CAPSULE, height = 72, alpha = 0.55f, indicator = "pill"),
        NavPreset("2. Glass Bubble Lens", NavEngine.BUBBLE, bubble = true, height = 78, alpha = 0.45f, indicator = "bubble"),
        NavPreset("3. Translucent Dock", NavEngine.DOCK, height = 74, alpha = 0.50f, indicator = "pill", fullWidth = true),
        NavPreset("4. Liquid Glass", NavEngine.GLASS, glow = true, height = 76, alpha = 0.35f, indicator = "pill"),
        NavPreset("5. Dark Glass", NavEngine.GLASS, height = 74, tint = 0xFF101014, alpha = 0.68f, indicator = "dot"),
        NavPreset("6. Light Glass Minimal", NavEngine.ICON, labels = false, height = 66, tint = 0xFFFFFFFF, alpha = 0.60f, indicator = "dot"),
        NavPreset("7. Center Search Glass", NavEngine.GLASS, height = 78, alpha = 0.50f, indicator = "pill", centerSearch = true),
        NavPreset("8. Expanding Label Glass", NavEngine.EXPAND, height = 72, alpha = 0.55f, indicator = "expand", selectedLabelOnly = true),
        NavPreset("9. Gradient Glass", NavEngine.GLASS, glow = true, height = 76, tint = 0xFF5B4BC4, alpha = 0.50f, indicator = "pill"),
        NavPreset("10. Floating Island Duo", NavEngine.ISLAND, height = 72, alpha = 0.55f, indicator = "pill", duo = true)
    )
    fun byName(name: String): NavPreset = presets.firstOrNull { it.name == name } ?: presets.first()
}

// ── UI Studio config ─────────────────────────────────────────────────────
data class UiStudioConfig(
    val homePreset: String = "App Store Light",
    val navPreset: String = "1. Frosted Capsule",
    val appearance: String = AppearanceKind.SIGNATURE_APP.id,
    val palette: String = PalettePreset.NEON_LIME.id,
    val card: String = CardLook.ROUNDED.id,
    val motion: String = MotionStyle.SPRING.id,
    val speed: Float = 1f,          // 0.5..2
    val intensity: Float = 1f,      // 0.5..2
    val reducedMotion: Boolean = false
)

data class SavedDesign(val name: String, val config: UiStudioConfig)

object UiStudioPrefs {
    private object K {
        val HOME = stringPreferencesKey("home_preset")
        val NAV = stringPreferencesKey("nav_preset")
        val APPEARANCE = stringPreferencesKey("appearance")
        val PALETTE = stringPreferencesKey("palette")
        val CARD = stringPreferencesKey("card")
        val MOTION = stringPreferencesKey("motion")
        val SPEED = floatPreferencesKey("speed")
        val INTENSITY = floatPreferencesKey("intensity")
        val REDUCED = stringPreferencesKey("reduced")
        val SAVED = stringPreferencesKey("saved_designs")
    }

    fun config(context: Context): Flow<UiStudioConfig> = context.uiStudioDataStore.data.map { p ->
        val storedHome = p[K.HOME]
        val validHome = HomeRegistry.presets.any { it.name == storedHome }
        val storedNav = p[K.NAV]
        val validNav = NavRegistry.presets.any { it.name == storedNav }
        UiStudioConfig(
            // v2.14.0: purana theme/nav naam save ho toh naye default par aa jao (migration safe)
            homePreset = storedHome?.takeIf { validHome } ?: "App Store Light",
            navPreset = storedNav?.takeIf { validNav } ?: "1. Frosted Capsule",
            appearance = if (validHome) p[K.APPEARANCE] ?: AppearanceKind.SIGNATURE_APP.id else AppearanceKind.SIGNATURE_APP.id,
            palette = if (validHome) p[K.PALETTE] ?: PalettePreset.NEON_LIME.id else PalettePreset.NEON_LIME.id,
            card = p[K.CARD] ?: CardLook.ROUNDED.id,
            motion = p[K.MOTION] ?: MotionStyle.SPRING.id,
            speed = p[K.SPEED] ?: 1f,
            intensity = p[K.INTENSITY] ?: 1f,
            reducedMotion = p[K.REDUCED] == "1"
        )
    }

    suspend fun save(context: Context, c: UiStudioConfig) {
        context.uiStudioDataStore.edit { p ->
            p[K.HOME] = c.homePreset
            p[K.NAV] = c.navPreset
            p[K.APPEARANCE] = c.appearance
            p[K.PALETTE] = c.palette
            p[K.CARD] = c.card
            p[K.MOTION] = c.motion
            p[K.SPEED] = c.speed
            p[K.INTENSITY] = c.intensity
            p[K.REDUCED] = if (c.reducedMotion) "1" else "0"
        }
    }

    fun savedDesigns(context: Context): Flow<List<SavedDesign>> = context.uiStudioDataStore.data.map { p ->
        val raw = p[K.SAVED] ?: "[]"
        try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                val cfg = o.getJSONObject("config")
                SavedDesign(
                    name = o.optString("name"),
                    config = UiStudioConfig(
                        homePreset = cfg.optString("home", "App Store Light"),
                        navPreset = cfg.optString("nav", "1. Frosted Capsule"),
                        appearance = cfg.optString("appearance", AppearanceKind.SIGNATURE_APP.id),
                        palette = cfg.optString("palette", PalettePreset.NEON_LIME.id),
                        card = cfg.optString("card", CardLook.ROUNDED.id),
                        motion = cfg.optString("motion", MotionStyle.SPRING.id),
                        speed = cfg.optDouble("speed", 1.0).toFloat(),
                        intensity = cfg.optDouble("intensity", 1.0).toFloat(),
                        reducedMotion = cfg.optBoolean("reduced")
                    )
                )
            }
        } catch (_: Exception) { emptyList() }
    }

    suspend fun saveDesigns(context: Context, list: List<SavedDesign>) {
        val arr = JSONArray()
        list.forEach { d ->
            val cfg = JSONObject()
                .put("home", d.config.homePreset).put("nav", d.config.navPreset)
                .put("appearance", d.config.appearance).put("palette", d.config.palette)
                .put("card", d.config.card).put("motion", d.config.motion)
                .put("speed", d.config.speed).put("intensity", d.config.intensity)
                .put("reduced", d.config.reducedMotion)
            arr.put(JSONObject().put("name", d.name).put("config", cfg))
        }
        context.uiStudioDataStore.edit { it[K.SAVED] = arr.toString() }
    }

    suspend fun reset(context: Context) {
        context.uiStudioDataStore.edit { p ->
            p.remove(K.HOME); p.remove(K.NAV); p.remove(K.APPEARANCE); p.remove(K.PALETTE)
            p.remove(K.CARD); p.remove(K.MOTION); p.remove(K.SPEED); p.remove(K.INTENSITY); p.remove(K.REDUCED)
        }
    }
}
