package com.techkadak.app.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/** v2.14.0: sirf 10 professional themes (purane saare hata diye). Naam = Settings/HomeRegistry wala naam. */
enum class ThemeMode(val hi: String, val en: String) {
    APP_STORE_LIGHT("App Store Light", "App Store Light"),
    NETFLIX_DARK("Netflix Dark", "Netflix Dark"),
    PLAY_STORE_CLEAN("Play Store Clean", "Play Store Clean"),
    IOS_GLASS("iOS Glass", "iOS Glass"),
    SPOTIFY_BLACK_GREEN("Spotify Black-Green", "Spotify Black-Green"),
    YOUTUBE_DARK("YouTube Dark", "YouTube Dark"),
    PRIME_VIDEO("Prime Video", "Prime Video"),
    DISNEY_HOTSTAR("Disney Hotstar", "Disney Hotstar"),
    APPLE_MUSIC("Apple Music", "Apple Music"),
    MATERIAL_YOU("Material You", "Material You");

    /** Light background wali looks: text/ink dark side se, Palette.isLight yahin se padhta hai. */
    val isLightLook: Boolean get() = this in LIGHT_LOOKS
    companion object {
        private val LIGHT_LOOKS = setOf(APP_STORE_LIGHT, PLAY_STORE_CLEAN, APPLE_MUSIC, MATERIAL_YOU)
    }
}
enum class CardStyle(val hi: String, val en: String) { GRID("Grid", "Grid"), LIST("List", "List"), COMPACT("Compact", "Compact") }

/** v2.13.9 KadakStore wale selectable card animations. */
enum class CardAnim(val hi: String, val en: String) {
    RAINBOW_SNAKE("Rainbow Snake 🐍", "Rainbow Snake 🐍"),
    RAINBOW_BORDER("Rainbow Border", "Rainbow Border"),
    CARD_SNOW("Card Snow ❄️", "Card Snow ❄️"),
    LIGHT_SWEEP("Light Sweep", "Light Sweep"),
    NEON_GLOW("Neon Glow", "Neon Glow"),
    SPARKLE("Sparkle ✨", "Sparkle ✨"),
    GRADIENT_WAVE("Gradient Wave", "Gradient Wave"),
    NONE("Band (None)", "Off (None)"),
}
enum class SortMode(val hi: String, val en: String) { NEW("Naya pehle", "Newest"), AZ("A-Z", "A-Z") }

/** Home page ke sections — order + on/off Settings me, default order Remote Config se bhi aa sakta hai. */
enum class HomeSection(val id: String, val hi: String, val en: String) {
    FEATURED("featured", "Aaj ka App (banner)", "App of the day (banner)"),
    DISCOVERIES("discoveries", "Aaj ki Discoveries", "Today's Discoveries"),
    NEW("new", "Naye Apps", "New apps"),
    KITS("kits", "Kits 🎒", "Kits 🎒"),
    VIDEOS("videos", "Tech Kadak Videos ▶️", "Tech Kadak Videos ▶️"),
    FAVOURITES("favourites", "Meri Pasand ❤️", "My favourites ❤️"),
    RECENT("recent", "Haal me dekhe", "Recently viewed"),
    TOP("top", "Top picks", "Top picks"),
    CATEGORIES("categories", "Category rows", "Category rows"),
    CHART("chart", "Sabse zyada kaam ke", "Most useful chart");

    companion object {
        val DEFAULT = listOf(FEATURED, DISCOVERIES, NEW, KITS, VIDEOS, FAVOURITES, RECENT, TOP, CATEGORIES, CHART)
        fun byId(id: String) = entries.firstOrNull { it.id == id.trim().lowercase() }

        /** "featured,new,top" -> order; jo naam nahi aaye wo baad me apne default order me. */
        fun parseOrder(csv: String?): List<HomeSection> {
            val given = csv.orEmpty().split(',').mapNotNull { byId(it) }.distinct()
            return given + DEFAULT.filter { it !in given }
        }
    }
}

data class SectionPref(val section: HomeSection, val visible: Boolean)

enum class AutoUpdateMode { OFF, WIFI, ALWAYS }

data class UserSettings(
    val theme: ThemeMode = ThemeMode.APP_STORE_LIGHT,
    /** null = default (Remote Config ka default_accent, warna lime). ARGB. */
    val accent: Long? = null,
    val fontScale: Float = 1f,
    val cardStyle: CardStyle = CardStyle.GRID,
    /** null = user ne kabhi order nahi badla -> Remote Config / default order. */
    val sections: List<SectionPref>? = null,
    val english: Boolean = false,
    val inAppBrowser: Boolean = true,
    val onboarded: Boolean = false,
    /** Login screen ek baar dikh gaya (login kiya ya skip). */
    val loginSeen: Boolean = false,
    val sort: SortMode = SortMode.NEW,
    /** Apps auto-update: OFF / WIFI (sirf Wi-Fi pe) / ALWAYS */
    val autoUpdate: AutoUpdateMode = AutoUpdateMode.WIFI,
    /** v1.3: pull-to-refresh with the mascot hand (off = plain Material pull-to-refresh). */
    val refreshAnim: Boolean = true,
    /** v1.5: logo intro when the app opens (tap = skip). Off = straight to the app. */
    val openingAnim: Boolean = true,
    /** v1.9: selected download animation id (DownloadAnimationType.id). */
    val downloadAnim: String = "circular_ring",
    /** v2.13.9: KadakStore card animation (persist hota hai). */
    val cardAnim: CardAnim = CardAnim.RAINBOW_SNAKE,
) {
    fun sectionPrefs(remoteOrder: String?): List<SectionPref> =
        sections ?: HomeSection.parseOrder(remoteOrder).map { SectionPref(it, true) }

    companion object {
        fun encodeSections(list: List<SectionPref>): String = list.joinToString(",") { it.section.id + ":" + (if (it.visible) 1 else 0) }
        fun decodeSections(s: String?): List<SectionPref>? {
            if (s.isNullOrBlank()) return null
            val parsed = s.split(',').mapNotNull { part ->
                val (id, v) = (part.split(':') + "1").take(2)
                HomeSection.byId(id)?.let { SectionPref(it, v != "0") }
            }.distinctBy { it.section }
            return parsed + HomeSection.DEFAULT.filter { d -> parsed.none { it.section == d } }.map { SectionPref(it, true) }
        }
    }
}

private val Context.tkStore: DataStore<Preferences> by preferencesDataStore(name = "tk_settings")

/** DataStore: settings + favourites + recently viewed. */
class SettingsStore(context: Context) {
    private val ds = context.applicationContext.tkStore

    private object K {
        val theme = stringPreferencesKey("theme")
        val accent = longPreferencesKey("accent")
        val font = floatPreferencesKey("font_scale")
        val card = stringPreferencesKey("card_style")
        val sections = stringPreferencesKey("home_sections")
        val english = booleanPreferencesKey("english")
        val inApp = booleanPreferencesKey("in_app_browser")
        val onboarded = booleanPreferencesKey("onboarded")
        val loginSeen = booleanPreferencesKey("login_seen")
        val sort = stringPreferencesKey("sort")
        val autoUpdate = stringPreferencesKey("auto_update")
        val refreshAnim = booleanPreferencesKey("refresh_anim")
        val openingAnim = booleanPreferencesKey("opening_anim")
        val downloadAnim = stringPreferencesKey("download_anim")
        val cardAnim = stringPreferencesKey("card_anim")
        val favs = stringPreferencesKey("favourites")
        val recent = stringPreferencesKey("recent_viewed")
    }

    val settings: Flow<UserSettings> = ds.data.map { p ->
        val savedTheme = p[K.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
        // v2.14.0: purana theme naam save ho toh valueOf fail -> default App Store Light (migration safe)
        val theme = savedTheme ?: ThemeMode.APP_STORE_LIGHT
        UserSettings(
            theme = theme,
            accent = p[K.accent],
            fontScale = (p[K.font] ?: 1f).coerceIn(0.8f, 1.4f),
            cardStyle = p[K.card]?.let { runCatching { CardStyle.valueOf(it) }.getOrNull() } ?: CardStyle.GRID,
            sections = UserSettings.decodeSections(p[K.sections]),
            english = p[K.english] ?: false,
            inAppBrowser = p[K.inApp] ?: true,
            onboarded = p[K.onboarded] ?: false,
            loginSeen = p[K.loginSeen] ?: false,
            sort = p[K.sort]?.let { runCatching { SortMode.valueOf(it) }.getOrNull() } ?: SortMode.NEW,
            autoUpdate = p[K.autoUpdate]?.let { runCatching { AutoUpdateMode.valueOf(it) }.getOrNull() } ?: AutoUpdateMode.WIFI,
            refreshAnim = p[K.refreshAnim] ?: true,
            openingAnim = p[K.openingAnim] ?: true,
            downloadAnim = p[K.downloadAnim] ?: "circular_ring",
            cardAnim = p[K.cardAnim]?.let { runCatching { CardAnim.valueOf(it) }.getOrNull() } ?: CardAnim.RAINBOW_SNAKE,
        )
    }

    /** Favourites: naya pehle. */
    val favourites: Flow<List<String>> = ds.data.map { split(it[K.favs]) }
    val recent: Flow<List<String>> = ds.data.map { split(it[K.recent]) }

    suspend fun setAutoUpdate(v: AutoUpdateMode) { ds.edit { it[K.autoUpdate] = v.name } }

    suspend fun current(): UserSettings = settings.first()
    suspend fun favouritesNow(): List<String> = favourites.first()

    suspend fun setTheme(v: ThemeMode) = ds.edit { it[K.theme] = v.name }
    suspend fun setAccent(v: Long?) = ds.edit { if (v == null) it.remove(K.accent) else it[K.accent] = v }
    suspend fun setFontScale(v: Float) = ds.edit { it[K.font] = v.coerceIn(0.8f, 1.4f) }
    suspend fun setCardStyle(v: CardStyle) = ds.edit { it[K.card] = v.name }
    suspend fun setSections(v: List<SectionPref>?) = ds.edit { if (v == null) it.remove(K.sections) else it[K.sections] = UserSettings.encodeSections(v) }
    suspend fun setEnglish(v: Boolean) = ds.edit { it[K.english] = v }
    suspend fun setInAppBrowser(v: Boolean) = ds.edit { it[K.inApp] = v }
    suspend fun setRefreshAnim(v: Boolean) = ds.edit { it[K.refreshAnim] = v }
    suspend fun setOpeningAnim(v: Boolean) = ds.edit { it[K.openingAnim] = v }
    suspend fun setDownloadAnim(v: String) = ds.edit { it[K.downloadAnim] = v }
    suspend fun setCardAnim(v: CardAnim) = ds.edit { it[K.cardAnim] = v.name }
    suspend fun setOnboarded(v: Boolean) = ds.edit { it[K.onboarded] = v }
    suspend fun setLoginSeen(v: Boolean) = ds.edit { it[K.loginSeen] = v }
    suspend fun setSort(v: SortMode) = ds.edit { it[K.sort] = v.name }

    suspend fun toggleFavourite(slug: String) = ds.edit {
        val cur = split(it[K.favs])
        it[K.favs] = join(if (slug in cur) cur - slug else listOf(slug) + cur)
    }

    suspend fun addRecent(slug: String) = ds.edit {
        it[K.recent] = join((listOf(slug) + split(it[K.recent]).filter { s -> s != slug }).take(MAX_RECENT))
    }

    suspend fun clearRecent() = ds.edit { it.remove(K.recent) }

    /** Saari customise settings default pe (favourites nahi hatate). */
    suspend fun resetLook() = ds.edit {
        listOf(K.theme, K.accent, K.font, K.card, K.sections, K.english, K.sort, K.cardAnim).forEach { k -> it.remove(k) }
    }

    companion object {
        const val MAX_RECENT = 20
        fun split(s: String?): List<String> = s.orEmpty().split('\n').filter { it.isNotBlank() }
        fun join(l: List<String>): String = l.joinToString("\n")
    }
}
