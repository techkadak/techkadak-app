package com.techkadak.app.data

import org.json.JSONArray
import org.json.JSONObject

data class AppLink(val label: String, val url: String)
data class AppPost(val type: String, val url: String, val title: String)

data class AppItem(
    val slug: String,
    val name: String,
    val categories: List<String>,
    val what: String,
    val pricing: String,
    val priceNote: String?,
    val limit: String?,
    val platforms: String?,
    val replaces: String?,
    val links: List<AppLink>,
    val icon: String?,
    val posts: List<AppPost>,
    val added: String,
    val verified: String?,
    val aiAdded: Boolean,
    /** Optional (apps.json): "github:owner/repo" | "fdroid:pkg" | "url:https://…" — in-app install ka official source */
    val apkSource: String? = null,
    val packageName: String? = null,
    /** Optional (apps.json "videos": ["<YouTube id>"]) — Tech Kadak ka video jo is app pe hai. */
    val videoIds: List<String> = emptyList(),
    /** v1.5: apps.json "screenshots" — sirf https, max 6. Khali = carousel nahi dikhta. */
    val screenshots: List<String> = emptyList(),
    /** v2.13.9 catalog.json: lambi Hinglish detail (what = chhoti tagline). */
    val description: String = "",
    /** v2.13.9 catalog.json: step-by-step guide lines. */
    val guide: List<String> = emptyList(),
    val emoji: String? = null,
) {
    fun iconUrl(base: String): String? = icon?.let { if (it.startsWith("https://")) it else base.trimEnd('/') + "/" + it.trimStart('/') }
    fun pageUrl(base: String): String = base.trimEnd('/') + "/apps/$slug.html"
    val initials: String
        get() = name.split(' ', '-', '_').filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifEmpty { "?" }

    /** Download buttons: official store/source pehle (F-Droid, GitHub, Play Store), phir website. */
    val downloadLinks: List<AppLink>
        get() = links.sortedBy { linkRank(it.label) }

    val instagramPost: AppPost? get() = posts.firstOrNull { it.type.startsWith("instagram") }

    fun matches(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return true
        return q.split(Regex("\\s+")).all { t ->
            name.lowercase().contains(t) || what.lowercase().contains(t) ||
                (replaces?.lowercase()?.contains(t) == true) ||
                categories.any { it.lowercase().contains(t) } || pricing.lowercase().contains(t)
        }
    }

    companion object {
        fun linkRank(label: String): Int = when (label.lowercase().trim()) {
            "f-droid" -> 0
            "github", "github releases" -> 1
            "play store", "google play" -> 2
            "download" -> 3
            "website", "web app" -> 4
            else -> 5
        }
    }
}

object AppsParser {
    private fun JSONObject.str(key: String): String? =
        if (!has(key) || isNull(key)) null else optString(key).trim().takeIf { it.isNotEmpty() && it != "null" }

    private fun isSafeUrl(u: String) = u.startsWith("https://")

    /** apps.json (website ka format) ko parse karta hai. Naye apps pehle (added desc), same din = file ka order. */
    fun parse(json: String): List<AppItem> = parseCatalog(json).first

    /**
     * v2.13.9: website ka catalog.json (techkadak.co.in/catalog.json) + purana apps.json, dono chalte hain.
     * Catalog format: category ek string, tag/description/guide/iconUrl/link/source/dateAdded,
     * upar featured/headline/trendingTop3/trendingDate. Link se in-app install source banta hai:
     * GitHub repo -> github:owner/repo, F-Droid package -> fdroid:pkg, .apk link -> url:, Play -> Play link.
     */
    fun parseCatalog(json: String): Pair<List<AppItem>, CatalogMeta> {
        val root0 = JSONObject(json)
        if (root0.has("trendingTop3") || root0.has("totalApps")) return parseWebsiteCatalog(root0)
        return parseLegacy(root0) to CatalogMeta()
    }

    private fun parseWebsiteCatalog(root: JSONObject): Pair<List<AppItem>, CatalogMeta> {
        val arr = root.optJSONArray("apps") ?: JSONArray()
        val out = ArrayList<Pair<Int, AppItem>>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val slug = o.str("slug") ?: continue
            val name = o.str("name") ?: continue
            val link = o.str("link")?.takeIf { isSafeUrl(it) }
            val source = o.str("source")?.lowercase()
            val repo = o.str("repo")?.trim()?.trim('/')
            val apkSource = when {
                link != null && link.endsWith(".apk", true) -> "url:$link"
                source == "github" && !repo.isNullOrBlank() -> "github:$repo"
                link != null && link.contains("github.com/") -> {
                    val parts = link.substringAfter("github.com/").split('/').filter { it.isNotBlank() }
                    if (parts.size >= 2) "github:${parts[0]}/${parts[1].removeSuffix(".git")}" else null
                }
                link != null && link.contains("f-droid.org/packages/") -> {
                    val pkg = link.substringAfter("f-droid.org/packages/").trim('/').substringBefore('/')
                    if (pkg.contains('.')) "fdroid:$pkg" else null
                }
                else -> null
            }
            val label = when {
                apkSource?.startsWith("github:") == true -> "GitHub"
                apkSource?.startsWith("fdroid:") == true -> "F-Droid"
                link?.contains("play.google.com") == true -> "Play Store"
                else -> "Website"
            }
            out += i to AppItem(
                slug = slug, name = name,
                categories = listOfNotNull(o.str("category")),
                what = o.str("tag") ?: "",
                pricing = "Free",
                priceNote = if (source == "github" || source == "fdroid") "Free, open source" else null,
                limit = o.str("limit"), platforms = "Android", replaces = null,
                links = listOfNotNull(link?.let { AppLink(label, it) }),
                icon = o.str("iconUrl")?.takeIf { isSafeUrl(it) },
                posts = emptyList(),
                added = o.str("dateAdded") ?: "", verified = o.str("dateAdded"),
                aiAdded = false, apkSource = apkSource,
                description = o.str("description") ?: "",
                guide = o.optJSONArray("guide")?.let { a -> (0 until a.length()).mapNotNull { a.optString(it).trim().takeIf(String::isNotBlank) } } ?: emptyList(),
                emoji = o.str("emoji"),
            )
        }
        val apps = out.sortedWith(compareByDescending<Pair<Int, AppItem>> { it.second.added }.thenBy { it.first }).map { it.second }
        val today = java.time.LocalDate.now().toString()
        fun live(until: String?) = until.isNullOrBlank() || until >= today
        val f = root.optJSONObject("featured")
        val featured = f?.let {
            val n = it.str("name"); val l = it.str("link")?.takeIf { u -> isSafeUrl(u) }
            if (n != null && l != null && live(it.str("untilDate")))
                FeaturedApp(n, it.str("slug") ?: "", it.str("iconUrl")?.takeIf { u -> isSafeUrl(u) }, l, it.str("tagline") ?: "", it.str("untilDate") ?: "")
            else null
        }
        val h = root.optJSONObject("headline")
        val headline = h?.let {
            val t = it.str("text")
            if (t != null && live(it.str("untilDate"))) Headline(t, it.str("untilDate") ?: "") else null
        } ?: root.str("headline")?.let { Headline(it, "") }
        val trending = root.optJSONArray("trendingTop3")?.let { a ->
            (0 until a.length()).mapNotNull { j ->
                val t = a.optJSONObject(j) ?: return@mapNotNull null
                val slug = t.str("slug") ?: return@mapNotNull null
                TrendingEntry(t.optInt("rank", j + 1), slug, t.str("name") ?: slug)
            }.sortedBy { it.rank }
        } ?: emptyList()
        return apps to CatalogMeta(featured, headline, trending, root.str("trendingDate") ?: "")
    }

    private fun parseLegacy(root: JSONObject): List<AppItem> {
        val arr = root.optJSONArray("apps") ?: JSONArray()
        val out = ArrayList<Pair<Int, AppItem>>(arr.length())
        for (i in 0 until arr.length()) {
            val o = arr.optJSONObject(i) ?: continue
            val slug = o.str("slug") ?: continue
            val name = o.str("name") ?: continue
            val cats = o.optJSONArray("category")?.let { a -> (0 until a.length()).mapNotNull { a.optString(it).takeIf(String::isNotBlank) } }
                ?: listOfNotNull(o.str("category"))
            val links = o.optJSONArray("links")?.let { a ->
                (0 until a.length()).mapNotNull { j ->
                    val l = a.optJSONObject(j) ?: return@mapNotNull null
                    val url = l.str("url") ?: return@mapNotNull null
                    if (!isSafeUrl(url)) null else AppLink(l.str("label") ?: "Link", url)
                }
            } ?: emptyList()
            val posts = o.optJSONArray("posts")?.let { a ->
                (0 until a.length()).mapNotNull { j ->
                    val p = a.optJSONObject(j) ?: return@mapNotNull null
                    val url = p.str("url") ?: return@mapNotNull null
                    if (!isSafeUrl(url)) null else AppPost(p.str("type") ?: "link", url, p.str("title") ?: "")
                }
            } ?: emptyList()
            out += i to AppItem(
                slug = slug, name = name, categories = cats,
                what = o.str("what") ?: "",
                pricing = o.str("pricing") ?: "Free",
                priceNote = o.str("priceNote"), limit = o.str("limit"), platforms = o.str("platforms"),
                replaces = o.str("replaces"), links = links, icon = o.str("icon"), posts = posts,
                added = o.str("added") ?: "", verified = o.str("verified"),
                aiAdded = o.optBoolean("aiAdded", false),
                apkSource = o.str("apk_source"), packageName = o.str("package_name"),
                screenshots = o.optJSONArray("screenshots")?.let { a -> (0 until a.length()).mapNotNull { j -> a.optString(j).trim().takeIf { isSafeUrl(it) } }.take(6) } ?: emptyList(),
                videoIds = o.optJSONArray("videos")?.let { a -> (0 until a.length()).mapNotNull { a.optString(it).trim().takeIf { v -> Regex("^[A-Za-z0-9_-]{11}$").matches(v) } } } ?: emptyList(),
            )
        }
        return out.sortedWith(compareByDescending<Pair<Int, AppItem>> { it.second.added }.thenBy { it.first }).map { it.second }
    }
}

data class FeaturedApp(val name: String, val slug: String, val iconUrl: String?, val link: String, val tagline: String, val untilDate: String)
data class Headline(val text: String, val untilDate: String)
data class TrendingEntry(val rank: Int, val slug: String, val name: String)
data class CatalogMeta(
    val featured: FeaturedApp? = null,
    val headline: Headline? = null,
    val trendingTop3: List<TrendingEntry> = emptyList(),
    val trendingDate: String = "",
)

object Dates {
    private val months = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    /** "2026-11-03" -> "3 Nov 2026" */
    fun pretty(iso: String?): String {
        if (iso == null) return ""
        val p = iso.take(10).split("-")
        if (p.size != 3) return iso
        val m = p[1].toIntOrNull() ?: return iso
        val d = p[2].toIntOrNull() ?: return iso
        if (m !in 1..12) return iso
        return "$d ${months[m - 1]} ${p[0]}"
    }
}
