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
    val presets: List<HomePreset> = listOf(
        // ── Store / platform UI themes ──
        HomePreset("01. Google Play Store", CoreHome.DASHBOARD, hero = "compact", grid = true, corner = 14, spacing = 1.0f),
        HomePreset("02. Apple App Store", CoreHome.MAGAZINE, hero = "full", chips = false, bigType = true, corner = 22, spacing = 1.2f),
        HomePreset("03. Samsung Galaxy Store", CoreHome.MINIMAL, hero = "compact", chips = true, corner = 16, spacing = 1.05f),
        HomePreset("04. Xiaomi GetApps", CoreHome.DASHBOARD, hero = "full", grid = true, corner = 12, spacing = 0.95f, dense = true, glow = true),
        HomePreset("05. F-Droid", CoreHome.COMPACT, hero = "hidden", chips = false, grid = false, corner = 10, spacing = 0.9f, dense = true),
        HomePreset("06. Microsoft Store", CoreHome.DASHBOARD, hero = "hidden", grid = false, corner = 6, spacing = 0.9f, dense = true),
        HomePreset("07. Amazon Appstore", CoreHome.BENTO, hero = "full", grid = true, corner = 12, spacing = 1.0f, glow = true),
        HomePreset("08. Netflix-style", CoreHome.MAGAZINE, hero = "full", chips = false, bigType = true, corner = 8, spacing = 0.9f),
        HomePreset("09. Spotify-style", CoreHome.BENTO, hero = "compact", grid = true, corner = 20, spacing = 0.95f, glow = true),
        HomePreset("10. YouTube-style", CoreHome.COMPACT, hero = "compact", chips = true, grid = false, corner = 8, spacing = 0.9f, dense = true),
        // ── Premium dark UI themes ──
        HomePreset("11. Liquid Glass Pro", CoreHome.GLASS, glassOverlay = true, corner = 24, spacing = 1.1f),
        HomePreset("12. Neon Cyberpunk", CoreHome.CYBER, grid = true, glow = true, corner = 12, spacing = 1.0f),
        HomePreset("13. AMOLED Pure Black", CoreHome.MINIMAL, hero = "compact", chips = false, corner = 16, spacing = 1.3f),
        HomePreset("14. Holographic 3D", CoreHome.CYBER, grid = true, glassOverlay = true, glow = true, corner = 20, spacing = 1.05f),
        HomePreset("15. Gaming Dashboard", CoreHome.DASHBOARD, grid = true, bigType = true, corner = 10, spacing = 0.95f, dense = true),
        // ── Light / minimal / pastel UI themes ──
        HomePreset("16. Light Minimal", CoreHome.MINIMAL, hero = "hidden", chips = false, corner = 20, spacing = 1.4f),
        HomePreset("17. Pastel Dream", CoreHome.MINIMAL, hero = "compact", chips = true, corner = 28, spacing = 1.2f),
        HomePreset("18. Paper & Ink", CoreHome.MAGAZINE, hero = "compact", chips = false, bigType = true, corner = 14, spacing = 1.2f),
        HomePreset("19. Mint Fresh", CoreHome.MINIMAL, hero = "full", chips = true, corner = 24, spacing = 1.25f),
        HomePreset("20. Lavender Cloud", CoreHome.GLASS, hero = "compact", chips = true, corner = 26, spacing = 1.15f),
        // ── Video-inspired and editorial additions ──
        HomePreset("21. Aurora Flow", CoreHome.GLASS, hero = "full", chips = true, grid = true, corner = 26, spacing = 1.12f, glassOverlay = true, glow = true),
        HomePreset("22. Midnight Studio", CoreHome.CYBER, hero = "compact", chips = false, grid = true, corner = 14, spacing = 1.0f, glow = true),
        HomePreset("23. Nordic Calm", CoreHome.MINIMAL, hero = "compact", chips = true, corner = 24, spacing = 1.25f),
        HomePreset("24. Sunset Boulevard", CoreHome.MAGAZINE, hero = "full", chips = false, bigType = true, corner = 22, spacing = 1.18f),
        HomePreset("25. Ocean Depths", CoreHome.GLASS, hero = "compact", chips = true, grid = true, corner = 20, spacing = 1.08f, glassOverlay = true),
        HomePreset("26. Forest Canopy", CoreHome.MINIMAL, hero = "full", chips = true, corner = 22, spacing = 1.22f),
        HomePreset("27. Sakura Bloom", CoreHome.MAGAZINE, hero = "compact", chips = false, bigType = true, corner = 28, spacing = 1.2f),
        HomePreset("28. Retro Terminal", CoreHome.COMPACT, hero = "hidden", chips = true, grid = false, corner = 6, spacing = 0.88f, dense = true),
        HomePreset("29. Warm Espresso", CoreHome.DASHBOARD, hero = "compact", chips = true, grid = true, corner = 16, spacing = 1.0f),
        HomePreset("30. Arctic Glass", CoreHome.GLASS, hero = "full", chips = false, grid = true, corner = 24, spacing = 1.16f, glassOverlay = true),
        HomePreset("31. Pixel Arcade", CoreHome.CYBER, hero = "compact", chips = true, grid = true, corner = 8, spacing = 0.92f, glow = true, dense = true),
        HomePreset("32. Terracotta Paper", CoreHome.MAGAZINE, hero = "compact", chips = false, bigType = true, corner = 12, spacing = 1.12f)
    )
    fun byName(name: String): HomePreset = presets.firstOrNull { it.name == name } ?: presets.last()
}

// ── Navigation registry: 32 designs mapped to engines + params ────────────
data class NavPreset(
    val name: String,
    val engine: NavEngine,
    val labels: Boolean = true,
    val glow: Boolean = false,
    val bubble: Boolean = false,
    val height: Int = 92
)

object NavRegistry {
    val presets: List<NavPreset> = listOf(
        NavPreset("1. Floating Pill Navigation", NavEngine.PILL, height = 82),
        NavPreset("2. Raised Circular Navigation", NavEngine.RAISED, bubble = true, height = 92),
        NavPreset("3. Curved Wave Navigation", NavEngine.WAVE, height = 84),
        NavPreset("4. Liquid Glass Navigation", NavEngine.GLASS, glow = true, height = 88),
        NavPreset("5. iOS Floating Dock", NavEngine.DOCK, height = 78),
        NavPreset("6. Animated Bubble Navigation", NavEngine.BUBBLE, bubble = true, height = 92),
        NavPreset("7. Expanding Active Navigation", NavEngine.EXPAND, height = 82),
        NavPreset("8. Floating Island Navigation", NavEngine.ISLAND, height = 76),
        NavPreset("9. Minimal Icon Navigation", NavEngine.ICON, labels = false, height = 68),
        NavPreset("10. Icon + Label Navigation", NavEngine.LABELED, height = 88),
        NavPreset("11. Neon Glow Navigation", NavEngine.NEON, glow = true, height = 86),
        NavPreset("12. Glass Dock Navigation", NavEngine.GLASS, height = 78),
        NavPreset("13. Dynamic Sliding Indicator", NavEngine.SLIDE, height = 80),
        NavPreset("14. Morphing Active Icon Navigation", NavEngine.MORPH, bubble = true, height = 90),
        NavPreset("15. Bottom Floating Capsule", NavEngine.CAPSULE, height = 72),
        NavPreset("16. Curved Center Navigation", NavEngine.CURVED, bubble = true, height = 96),
        NavPreset("17. Premium Material Navigation", NavEngine.MATERIAL, height = 76),
        NavPreset("18. Horizontal Scroll Navigation", NavEngine.SCROLL, height = 84),
        NavPreset("19. Animated Elastic Navigation", NavEngine.ELASTIC, bubble = true, height = 90),
        NavPreset("20. TECH KADAK Signature Navigation", NavEngine.SIGNATURE_NAV, bubble = true, height = 92),
        NavPreset("21. Aurora Spectrum Dock", NavEngine.GLASS, glow = true, labels = false, height = 82),
        NavPreset("22. Soft Spring Tabs", NavEngine.ELASTIC, bubble = true, height = 96),
        NavPreset("23. Floating Minimal Rail", NavEngine.ICON, labels = false, height = 72),
        NavPreset("24. Frosted Capsule", NavEngine.CAPSULE, glow = true, height = 78),
        NavPreset("25. Neon Pulse Bar", NavEngine.NEON, glow = true, labels = false, height = 88),
        NavPreset("26. Editorial Underline", NavEngine.SLIDE, height = 74),
        NavPreset("27. Liquid Morph Dock", NavEngine.MORPH, bubble = true, glow = true, height = 98),
        NavPreset("28. Compact Material Rail", NavEngine.MATERIAL, labels = false, height = 68),
        NavPreset("29. Center Stage Bubble", NavEngine.RAISED, bubble = true, height = 100),
        NavPreset("30. Glass Island Mini", NavEngine.ISLAND, labels = false, glow = true, height = 70),
        NavPreset("31. Curved Wave Labels", NavEngine.WAVE, labels = true, height = 94),
        NavPreset("32. Signature Glass Dock", NavEngine.DOCK, glow = true, height = 86)
    )
    fun byName(name: String): NavPreset = presets.firstOrNull { it.name == name } ?: presets.first()
}

// ── UI Studio config ─────────────────────────────────────────────────────
data class UiStudioConfig(
    val homePreset: String = "19. Mint Fresh",
    val navPreset: String = "2. Raised Circular Navigation",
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
        UiStudioConfig(
            homePreset = when (p[K.HOME]) {
                null, "01. Google Play Store" -> "19. Mint Fresh"
                else -> p[K.HOME]!!
            },
            navPreset = when (p[K.NAV]) {
                null, "1. Floating Pill Navigation" -> "2. Raised Circular Navigation"
                else -> p[K.NAV]!!
            },
            appearance = p[K.APPEARANCE] ?: AppearanceKind.SIGNATURE_APP.id,
            palette = p[K.PALETTE] ?: PalettePreset.NEON_LIME.id,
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
                        homePreset = cfg.optString("home", "30. TECH KADAK Signature"),
                        navPreset = cfg.optString("nav", "2. Raised Circular Navigation"),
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
