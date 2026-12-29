package com.techkadak.app

import com.techkadak.app.data.AppsParser
import com.techkadak.app.data.Catalog
import com.techkadak.app.update.ReleaseParser
import com.techkadak.app.update.Versions
import org.junit.Assert.*
import org.junit.Assume
import org.junit.Test
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

class DataTest {
    private fun bundled() = File("src/main/assets/apps.json").readText()

    @Test fun parsesBundledCopy() {
        val apps = AppsParser.parse(bundled())
        assertTrue("apps: ${apps.size}", apps.size >= 300)
        apps.forEach { a ->
            assertTrue(a.slug, a.name.isNotBlank())
            assertTrue(a.slug, a.categories.isNotEmpty())
            assertTrue("${a.slug} has non-https link", a.links.all { it.url.startsWith("https://") })
        }
        // catalog ke zyadatar apps ke paas official link + in-app install source hai
        assertTrue(apps.count { it.links.isNotEmpty() } >= 300)
        assertTrue(apps.count { it.apkSource != null } >= 200)
        // naye pehle
        assertEquals(apps.map { it.added }.sortedDescending(), apps.map { it.added })
    }

    @Test fun parsesLiveWebsiteJson() {
        val text = runCatching {
            val c = URL("https://techkadak.co.in/catalog.json").openConnection() as HttpURLConnection
            c.connectTimeout = 10000; c.readTimeout = 15000
            c.inputStream.bufferedReader().use { it.readText() }
        }.getOrNull()
        Assume.assumeTrue("offline", text != null)
        val apps = AppsParser.parse(text!!)
        println("LIVE apps.json: ${apps.size} apps, newest=${apps.first().name} (${apps.first().added})")
        assertTrue(apps.size >= 300)
        val cats = Catalog.categories(apps, Config.CATEGORIES)
        println("LIVE categories: $cats")
        assertTrue(cats.size >= 20)
        assertTrue(apps.count { it.icon != null } >= 300)
    }

    @Test fun downloadPrefersOfficialStores() {
        val apps = AppsParser.parse(bundled())
        val fdroid = apps.first { it.apkSource?.startsWith("fdroid:") == true }
        assertEquals("F-Droid", fdroid.downloadLinks.first().label)
        val gh = apps.first { it.apkSource?.startsWith("github:") == true }
        assertEquals("GitHub", gh.downloadLinks.first().label)
        assertTrue(Catalog.developer(gh).startsWith("github.com/"))
    }

    @Test fun parsesWebsiteCatalogMeta() {
        val json = """{"totalApps":2,"featured":{"name":"Feat","slug":"feat","iconUrl":"https://x/i.png","link":"https://github.com/a/feat","tagline":"tag","untilDate":"2999-01-01"},
          "headline":{"text":"Hello","untilDate":"2999-01-01"},
          "trendingTop3":[{"rank":1,"slug":"a1","name":"A1"}],"trendingDate":"2026-12-29",
          "apps":[{"slug":"a1","name":"A1","category":"Tools","tag":"t","description":"d","link":"https://f-droid.org/packages/org.a1/","iconUrl":"https://x/a.png","limit":"l","dateAdded":"2026-12-29","guide":["step"],"source":"fdroid"},
                  {"slug":"a2","name":"A2","category":"AI","tag":"t2","description":"d2","link":"https://github.com/owner/repo/releases","iconUrl":"https://x/b.png","limit":"","dateAdded":"2026-12-28","guide":[],"source":"github","repo":"owner/repo"}]}"""
        val (apps, meta) = AppsParser.parseCatalog(json)
        assertEquals(2, apps.size)
        assertEquals("fdroid:org.a1", apps[0].apkSource)
        assertEquals("github:owner/repo", apps[1].apkSource)
        assertEquals("d", apps[0].description)
        assertEquals(listOf("step"), apps[0].guide)
        assertEquals("Feat", meta.featured!!.name)
        assertEquals("Hello", meta.headline!!.text)
        assertEquals(1, meta.trendingTop3.size)
        assertEquals("2026-12-29", meta.trendingDate)
    }

    @Test fun ignoresNonHttpsLinksAndBadEntries() {
        val json = """{"apps":[{"slug":"x","name":"X","category":"AI Tools","links":[{"label":"Website","url":"http://evil"},{"label":"GitHub","url":"https://github.com/a/b"}],"added":"2026-11-01"},{"name":"no slug"}]}"""
        val apps = AppsParser.parse(json)
        assertEquals(1, apps.size)
        assertEquals(listOf("AI Tools"), apps[0].categories)
        assertEquals(1, apps[0].links.size)
        assertEquals("github.com/a", Catalog.developer(apps[0]))
        assertTrue(Catalog.isOpenSource(apps[0]))
    }

    @Test fun versionCompare() {
        assertTrue(Versions.isNewer("v1.0.1", "1.0.0"))
        assertTrue(Versions.isNewer("1.1", "1.0.9"))
        assertTrue(Versions.isNewer("2.0.0", "1.9.9"))
        assertFalse(Versions.isNewer("v1.0.0", "1.0.0"))
        assertFalse(Versions.isNewer("1.0.0-beta", "1.0.0"))
        assertFalse(Versions.isNewer("0.9", "1.0.0"))
    }

    @Test fun parsesGithubRelease() {
        val json = """{"tag_name":"v1.2.0","draft":false,"prerelease":false,"body":"Naye features","html_url":"https://github.com/techkadak/techkadak-app/releases/tag/v1.2.0",
          "assets":[{"name":"checksums.txt","browser_download_url":"https://github.com/x/c.txt","size":10},
                    {"name":"TechKadak-v1.2.0.apk","browser_download_url":"https://github.com/techkadak/techkadak-app/releases/download/v1.2.0/TechKadak-v1.2.0.apk","size":5242880}]}"""
        val r = ReleaseParser.parse(json)!!
        assertEquals("1.2.0", r.version)
        assertTrue(r.apkUrl.endsWith(".apk"))
        assertEquals(5242880L, r.apkSize)
        assertNull(ReleaseParser.parse("""{"tag_name":"v9","draft":true,"assets":[]}"""))
        assertNull(ReleaseParser.parse("""{"tag_name":"v9","assets":[{"name":"src.zip","browser_download_url":"https://x/y.zip"}]}"""))
    }

    @Test fun catalogRowsAndSearch() {
        val apps = AppsParser.parse(bundled())
        assertEquals(apps.first(), Catalog.featured(apps, null))
        assertEquals(apps[1], Catalog.featured(apps, apps[1].slug))
        assertEquals(apps.first(), Catalog.featured(apps, "does-not-exist"))
        assertEquals(12, Catalog.topPicks(apps).size)
        assertTrue(Catalog.suggestions(apps, apps[0].name.take(2).lowercase()).isNotEmpty())
        assertTrue(Catalog.byDay(apps).first().first >= Catalog.byDay(apps).last().first)
        assertEquals(apps.size, Catalog.byDay(apps).sumOf { it.second.size })
    }
}
