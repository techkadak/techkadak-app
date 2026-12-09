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
        HomePreset("01. Minimal Premium", CoreHome.MINIMAL, hero = "compact", chips = false, corner = 24, spacing = 1.35f),
        HomePreset("02. Liquid Glass", CoreHome.GLASS, glassOverlay = true, corner = 20),
        HomePreset("03. iOS Inspired", CoreHome.MINIMAL, hero = "compact", corner = 22, spacing = 1.2f),
        HomePreset("04. Material You", CoreHome.MINIMAL, hero = "compact", corner = 20),
        HomePreset("05. Neon Cyber", CoreHome.CYBER, glow = true, corner = 14),
        HomePreset("06. Dashboard Pro", CoreHome.DASHBOARD, hero = "compact", grid = true, corner = 12, dense = true),
        HomePreset("07. Editorial Magazine", CoreHome.MAGAZINE, hero = "full", chips = false, bigType = true, corner = 10),
        HomePreset("08. Bento Grid", CoreHome.BENTO, hero = "compact", grid = true, corner = 16, spacing = 1.1f),
        HomePreset("09. Floating Island", CoreHome.GLASS, hero = "compact", glassOverlay = true, corner = 26, spacing = 1.25f),
        HomePreset("10. Glassmorphism Pro", CoreHome.GLASS, glassOverlay = true, corner = 22),
        HomePreset("11. Black Luxury", CoreHome.MINIMAL, chips = false, corner = 20, spacing = 1.3f),
        HomePreset("12. Cyberpunk", CoreHome.CYBER, glow = true, bigType = true, corner = 12),
        HomePreset("13. Colorful Modern", CoreHome.DASHBOARD, grid = true, corner = 18),
        HomePreset("14. Ultra Minimal", CoreHome.MINIMAL, hero = "hidden", chips = false, corner = 12, spacing = 1.4f),
        HomePreset("15. 3D Depth UI", CoreHome.MAGAZINE, hero = "full", corner = 22, spacing = 1.15f),
        HomePreset("16. Gradient Flow", CoreHome.GLASS, corner = 18, spacing = 1.1f),
        HomePreset("17. Compact Explorer", CoreHome.COMPACT, hero = "hidden", grid = true, corner = 10, dense = true),
        HomePreset("18. Large App Showcase", CoreHome.MAGAZINE, hero = "full", chips = false, corner = 24, spacing = 1.2f),
        HomePreset("19. Asymmetric Modern", CoreHome.BENTO, hero = "full", grid = true, corner = 14),
        HomePreset("20. Organic Rounded", CoreHome.MINIMAL, hero = "compact", corner = 30, spacing = 1.2f),
        HomePreset("21. Holographic UI", CoreHome.CYBER, glow = true, glassOverlay = true, corner = 20),
        HomePreset("22. Transparent Layers", CoreHome.GLASS, glassOverlay = true, corner = 16, spacing = 1.05f),
        HomePreset("23. Gaming Dashboard", CoreHome.DASHBOARD, grid = true, bigType = true, corner = 10, dense = true),
        HomePreset("24. Tech Editorial", CoreHome.MAGAZINE, hero = "full", bigType = true, corner = 8),
        HomePreset("25. Aurora UI", CoreHome.GLASS, glow = true, corner = 22, spacing = 1.15f),
        HomePreset("26. Monochrome Studio", CoreHome.MINIMAL, chips = false, corner = 14),
        HomePreset("27. Dynamic Cards", CoreHome.BENTO, hero = "full", grid = true, corner = 18),
        HomePreset("28. Premium Search First", CoreHome.MINIMAL, hero = "hidden", chips = false, corner = 28, spacing = 1.3f),
        HomePreset("29. Modern Floating UI", CoreHome.GLASS, hero = "compact", glassOverlay = true, corner = 24),
        HomePreset("30. TECH KADAK Signature", CoreHome.SIGNATURE, corner = 18),
        HomePreset("31. Sky Glass", CoreHome.GLASS, hero = "compact", corner = 26, spacing = 1.2f, glow = true),
        HomePreset("32. Neon Grid", CoreHome.CYBER, grid = true, glow = true, corner = 12, dense = true),
        HomePreset("33. Soft Cards Bento", CoreHome.BENTO, hero = "compact", grid = true, corner = 22, spacing = 1.2f),
        HomePreset("34. Minimal Dark", CoreHome.MINIMAL, hero = "hidden", chips = false, corner = 16, spacing = 1.35f),
        HomePreset("35. Hologram Glass", CoreHome.CYBER, glassOverlay = true, glow = true, corner = 20)
    )
    fun byName(name: String): HomePreset = presets.firstOrNull { it.name == name } ?: presets.last()
}

// ── Navigation registry: 20 designs mapped to engines + params ────────────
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
        NavPreset("1. Floating Pill Navigation", NavEngine.PILL),
        NavPreset("2. Raised Circular Navigation", NavEngine.RAISED, bubble = true),
        NavPreset("3. Curved Wave Navigation", NavEngine.WAVE),
        NavPreset("4. Liquid Glass Navigation", NavEngine.GLASS, glow = true),
        NavPreset("5. iOS Floating Dock", NavEngine.DOCK),
        NavPreset("6. Animated Bubble Navigation", NavEngine.BUBBLE, bubble = true),
        NavPreset("7. Expanding Active Navigation", NavEngine.EXPAND),
        NavPreset("8. Floating Island Navigation", NavEngine.ISLAND),
        NavPreset("9. Minimal Icon Navigation", NavEngine.ICON, labels = false),
        NavPreset("10. Icon + Label Navigation", NavEngine.LABELED),
        NavPreset("11. Neon Glow Navigation", NavEngine.NEON, glow = true),
        NavPreset("12. Glass Dock Navigation", NavEngine.GLASS),
        NavPreset("13. Dynamic Sliding Indicator", NavEngine.SLIDE),
        NavPreset("14. Morphing Active Icon Navigation", NavEngine.MORPH, bubble = true),
        NavPreset("15. Bottom Floating Capsule", NavEngine.CAPSULE),
        NavPreset("16. Curved Center Navigation", NavEngine.CURVED),
        NavPreset("17. Premium Material Navigation", NavEngine.MATERIAL),
        NavPreset("18. Horizontal Scroll Navigation", NavEngine.SCROLL),
        NavPreset("19. Animated Elastic Navigation", NavEngine.ELASTIC, bubble = true),
        NavPreset("20. TECH KADAK Signature Navigation", NavEngine.SIGNATURE_NAV, bubble = true)
    )
    fun byName(name: String): NavPreset = presets.firstOrNull { it.name == name } ?: presets.first()
}

// ── UI Studio config ─────────────────────────────────────────────────────
data class UiStudioConfig(
    val homePreset: String = "30. TECH KADAK Signature",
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
            homePreset = p[K.HOME] ?: "30. TECH KADAK Signature",
            navPreset = p[K.NAV] ?: "2. Raised Circular Navigation",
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
