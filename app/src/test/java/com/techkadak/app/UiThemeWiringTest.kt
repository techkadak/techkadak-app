package com.techkadak.app

import com.techkadak.app.data.uiStudio.HomeRegistry
import com.techkadak.app.data.uiStudio.NavRegistry
import com.techkadak.app.ui.UiAuto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UiThemeWiringTest {
    @Test
    fun allGalleryThemesResolveToDistinctRealPalettes() {
        val themes = HomeRegistry.presets
        assertEquals(32, themes.size)
        assertEquals(32, themes.map { it.name }.distinct().size)
        assertEquals(32, themes.map { UiAuto.themeAccent(it.name) }.distinct().size)
        themes.forEach { preset ->
            assertNotNull("${preset.name} must have a visible accent", UiAuto.themeAccent(preset.name))
        }
    }

    @Test
    fun allNavigationChoicesPersistAsKnownDistinctPresets() {
        val styles = NavRegistry.presets
        assertEquals(32, styles.size)
        assertEquals(32, styles.map { it.name }.distinct().size)
        assertTrue(styles.all { it.height in 64..100 })
        assertTrue(styles.any { !it.labels })
        assertTrue(styles.any { it.bubble })
        assertTrue(styles.any { it.glow })
    }
}
