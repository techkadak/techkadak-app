package com.techkadak.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techkadak.app.data.uiStudio.AppearanceKind
import com.techkadak.app.data.uiStudio.CardLook
import com.techkadak.app.data.uiStudio.HomeRegistry
import com.techkadak.app.data.uiStudio.MotionStyle
import com.techkadak.app.data.uiStudio.NavRegistry
import com.techkadak.app.data.uiStudio.PalettePreset
import com.techkadak.app.data.uiStudio.SavedDesign
import com.techkadak.app.data.uiStudio.UiStudioConfig
import com.techkadak.app.data.uiStudio.UiStudioPrefs
import kotlinx.coroutines.launch

private fun previewGradient(preset: String): List<Color> {
    val scaled = preset.length % 6
    return listOf(
        Color(0xFF1E2A3A),
        when (scaled) {
            0 -> Color(0xFF00CBA5); 1 -> Color(0xFF9BFF2E); 2 -> Color(0xFFA66BFF)
            3 -> Color(0xFFFF3D71); 4 -> Color(0xFF35BDF5); else -> Color(0xFFFFC24D)
        }
    )
}

private object UiPreviewBus { @Volatile var pending: Pair<String, String>? = null }
private class PreviewHolder { var value: Pair<String, String>? = null }

@Composable
fun CustomizeScreen(
    context: android.content.Context,
    config: UiStudioConfig,
    onBack: () -> Unit,
    onApply: (UiStudioConfig) -> Unit,
    onReset: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var saved by remember { mutableStateOf<List<SavedDesign>>(emptyList()) }
    LaunchedEffect(Unit) { UiStudioPrefs.savedDesigns(context).collect { saved = it } }

    // section state
    var section by remember { mutableStateOf(0) }
    val sections = listOf("Home UI", "Navigation", "Appearance", "Colors", "Cards", "Motion", "Saved")

    var homeSel by remember { mutableStateOf(config.homePreset) }
    var navSel by remember { mutableStateOf(config.navPreset) }
    var appearanceSel by remember { mutableStateOf(config.appearance) }
    var paletteSel by remember { mutableStateOf(config.palette) }
    var cardSel by remember { mutableStateOf(config.card) }
    var motionSel by remember { mutableStateOf(config.motion) }
    var speed by remember { mutableFloatStateOf(config.speed) }
    var intensity by remember { mutableFloatStateOf(config.intensity) }
    var reduced by remember { mutableStateOf(config.reducedMotion) }

    fun currentConfig() = UiStudioConfig(homeSel, navSel, appearanceSel, paletteSel, cardSel, motionSel, speed, intensity, reduced)

    Column(Modifier.fillMaxSize().background(Color(0xFF12141C))) {
        // Header
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back", tint = Color(0xFFF5F6FA)) }
            Column {
                Text("Customize", color = Color(0xFF00CBA5), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                Text("Your app. Your style. Your experience.", color = Color(0xFF8A93A6), style = MaterialTheme.typography.labelSmall)
            }
        }

        // Section chips
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            sections.forEachIndexed { i, s ->
                val sel = section == i
                Surface(
                    color = if (sel) Color(0xFF00CBA5) else Color(0xFF1D212E),
                    contentColor = if (sel) Color.White else Color(0xFF8A93A6),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.clickable { section = i }
                ) {
                    Text(s, Modifier.padding(horizontal = 13.dp, vertical = 7.dp), style = MaterialTheme.typography.labelMedium, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium)
                }
            }
        }

    var showPreview by remember { mutableStateOf<Pair<String, String>?>(null) }
    LaunchedEffect(Unit) {
        while (true) {
            val p = UiPreviewBus.pending
            if (p != null) { showPreview = p; UiPreviewBus.pending = null }
            kotlinx.coroutines.delay(120)
        }
    }

        Box(Modifier.weight(1f)) {
        when (section) {
            0 -> PresetGallery(
                count = HomeRegistry.presets.size,
                selected = homeSel,
                label = { HomeRegistry.presets[it].name },
                gradient = { previewGradient(HomeRegistry.presets[it].name) },
                onSelect = { label -> homeSel = label; UiPreviewBus.pending = "home" to label },
                kind = "home"
            )
            1 -> PresetGallery(
                count = NavRegistry.presets.size,
                selected = navSel,
                label = { NavRegistry.presets[it].name },
                gradient = { previewGradient(NavRegistry.presets[it].name) },
                onSelect = { label -> navSel = label; UiPreviewBus.pending = "nav" to label },
                navChip = true,
                kind = "nav"
            )
            2 -> PresetGallery(
                count = AppearanceKind.entries.size,
                selected = appearanceSel,
                label = { AppearanceKind.entries[it].label },
                gradient = { previewGradient(AppearanceKind.entries[it].id) },
                onSelect = { label -> appearanceSel = label; UiPreviewBus.pending = "appearance" to label },
                kind = "appearance"
            )
            3 -> PresetGallery(
                count = PalettePreset.entries.size,
                selected = paletteSel,
                label = { PalettePreset.entries[it].label },
                gradient = { listOf(Color(PalettePreset.entries[it].accent.toInt()), Color(0xFF12141C)) },
                onSelect = { label -> paletteSel = label; UiPreviewBus.pending = "colors" to label },
                swatch = true,
                kind = "colors"
            )
            4 -> PresetGallery(
                count = CardLook.entries.size,
                selected = cardSel,
                label = { CardLook.entries[it].label },
                gradient = { previewGradient(CardLook.entries[it].id) },
                onSelect = { label -> cardSel = label; UiPreviewBus.pending = "cards" to label },
                kind = "cards"
            )
            5 -> {
                PresetGallery(
                    count = MotionStyle.entries.size,
                    selected = motionSel,
                    label = { MotionStyle.entries[it].label },
                    gradient = { previewGradient(MotionStyle.entries[it].id) },
                    onSelect = { label -> motionSel = label; UiPreviewBus.pending = "motion" to label },
                    kind = "motion"
                )
                Column(Modifier.padding(horizontal = 18.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Speed: ${"%.1f".format(speed)}×", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.labelMedium)
                    Slider(value = speed, onValueChange = { speed = it }, valueRange = 0.5f..2f)
                    Text("Motion intensity: ${"%.1f".format(intensity)}", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.labelMedium)
                    Slider(value = intensity, onValueChange = { intensity = it }, valueRange = 0.5f..2f)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Reduced motion", color = Color(0xFFF5F6FA), modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = reduced, onCheckedChange = { reduced = it })
                    }
                }
            }
            else -> {
                LazyVerticalGrid(columns = GridCells.Fixed(1), contentPadding = PaddingValues(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(saved, key = { it.name }) { d ->
                        Surface(color = Color(0xFF1D212E), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(d.name, color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("Home: ${d.config.homePreset.take(30)} • Nav: ${d.config.navPreset.take(30)}", color = Color(0xFF8A93A6), style = MaterialTheme.typography.labelSmall)
                                }
                                TextButton(onClick = {
                                    homeSel = d.config.homePreset; navSel = d.config.navPreset
                                    appearanceSel = d.config.appearance; paletteSel = d.config.palette
                                    cardSel = d.config.card; motionSel = d.config.motion
                                    speed = d.config.speed; intensity = d.config.intensity; reduced = d.config.reducedMotion
                                }) { Text("Apply", color = Color(0xFF00CBA5)) }
                                IconButton(onClick = {
                                    saved = saved.filterNot { it.name == d.name }
                                    scope.launch { UiStudioPrefs.saveDesigns(context, saved.filterNot { it.name == d.name }) }
                                }) { Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = Color(0xFFFF5B65)) }
                            }
                        }
                    }
                    item {
                        Surface(color = Color(0xFF1D212E), shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Save current setup as a design", color = Color(0xFFF5F6FA), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                var name by remember { mutableStateOf("") }
                                OutlinedTextField(name, { name = it }, placeholder = { Text("e.g. My Neon Setup") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = {
                                        val n = name.trim().ifBlank { "Design ${saved.size + 1}" }
                                        saved = saved + SavedDesign(n, currentConfig())
                                        scope.launch { UiStudioPrefs.saveDesigns(context, saved) }
                                        name = ""
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Save") }
                            }
                        }
                    }
                }
            }
        }

        }
        // Bottom actions
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = {
                    scope.launch { UiStudioPrefs.reset(context) }
                    onReset()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, Color(0xFF343B49))
            ) { Text("Reset", color = Color(0xFF8A93A6)) }
            Button(
                onClick = { onApply(currentConfig()) },
                modifier = Modifier.weight(2f),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5))
            ) { Text("Apply Design", color = Color.White, fontWeight = FontWeight.Bold) }
        }

        showPreview?.let { (kind, label) ->
        var dialogAccent by remember { mutableStateOf(Color(0xFF00CBA5)) }
        LaunchedEffect(kind, label) {
            dialogAccent = when (kind) {
                "colors" -> runCatching { Color(PalettePreset.entries.first { it.label == label }.accent.toInt()) }.getOrDefault(Color(0xFF00CBA5))
                else -> Color(0xFF00CBA5)
            }
        }
        UiStudioPreviewDialog(
            kind = kind,
            label = label,
            accent = dialogAccent,
            onApply = {
                if (kind == "colors" && paletteSel != label) paletteSel = label
                showPreview = null
                onApply(currentConfig())
            },
            onClose = { showPreview = null }
        )
    }
    }
}


@Composable
private fun PresetGallery(
    count: Int,
    selected: String,
    label: (Int) -> String,
    gradient: (Int) -> List<Color>,
    onSelect: (String) -> Unit,
    navChip: Boolean = false,
    swatch: Boolean = false,
    kind: String = "home"
) {
    LazyVerticalGrid(columns = GridCells.Fixed(2), contentPadding = PaddingValues(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        items(count) { i ->
            val l = label(i)
            val sel = l == selected
            Surface(
                color = if (sel) Color(0xFF00CBA5).copy(alpha = 0.12f) else Color(0xFF1D212E),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(if (sel) 2.dp else 1.dp, if (sel) Color(0xFF00CBA5) else Color(0xFF2A2F3E)),
                modifier = Modifier.fillMaxWidth().clickable { onSelect(l) }
            ) {
                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.fillMaxWidth().height(76.dp).clip(RoundedCornerShape(12.dp)).background(Brush.linearGradient(gradient(i))),
                        contentAlignment = Alignment.Center
                    ) {
                        when (kind) {
                            "nav" -> {
                                Box(Modifier.fillMaxWidth(0.9f).height(26.dp).clip(RoundedCornerShape(13.dp)).background(Color(0xB3000000)), contentAlignment = Alignment.Center) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                        repeat(4) { j ->
                                            Box(Modifier.size(8.dp).clip(RoundedCornerShape(999.dp)).background(if (j == 2) Color(0xFFFFFFFF) else Color(0x66FFFFFF)))
                                        }
                                    }
                                }
                            }
                            "appearance" -> {
                                Column(Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.weight(1f).height(30.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x66FFFFFF)))
                                        Box(Modifier.weight(1f).height(30.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x33000000)))
                                    }
                                    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(99.dp)).background(Color(0x55FFFFFF)))
                                }
                            }
                            "colors" -> {
                                Column(Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF000000)))
                                    Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(99.dp)).background(Color(0xAAFFFFFF)))
                                }
                            }
                            "cards" -> {
                                Box(Modifier.fillMaxWidth(0.7f).height(34.dp).clip(RoundedCornerShape(12.dp)).background(Color(0x99FFFFFF)).border(1.dp, Color(0xCCFFFFFF), RoundedCornerShape(12.dp)))
                            }
                            "motion" -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Box(Modifier.size(22.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFFFFFFFF)))
                                    Box(Modifier.size(22.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x66FFFFFF)))
                                }
                            }
                            else -> {
                                Column(Modifier.fillMaxSize().padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Box(Modifier.fillMaxWidth(0.7f).height(8.dp).clip(RoundedCornerShape(99.dp)).background(Color(0xAAFFFFFF)))
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x55FFFFFF)))
                                        Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x55FFFFFF)))
                                        Box(Modifier.weight(1f).height(34.dp).clip(RoundedCornerShape(8.dp)).background(Color(0x55FFFFFF)))
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(l, color = if (sel) Color(0xFF00CBA5) else Color(0xFFF5F6FA), style = MaterialTheme.typography.labelSmall, fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium, maxLines = 2)
                }
            }
        }
    }
}

@Composable
private fun UiStudioPreviewDialog(
    kind: String,
    label: String,
    accent: Color,
    onApply: () -> Unit,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Color(0xFF171B26),
        title = { Text(label, color = Color(0xFFF5F6FA), fontWeight = FontWeight.Black) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Phone-style preview frame
                Box(
                    Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(22.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF1D222F), Color(0xFF0C0E15))))
                        .border(1.dp, Color(0xFF2A2F3E), RoundedCornerShape(22.dp))
                ) {
                    when (kind) {
                        "nav" -> MiniNavPreview(accent)
                        "colors" -> {
                            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(label, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Box(Modifier.fillMaxWidth().height(56.dp).clip(RoundedCornerShape(14.dp)).background(accent))
                                Box(Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(99.dp)).background(Color(0xFF3A4152)))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    repeat(3) { Box(Modifier.weight(1f).height(70.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF232937))) }
                                }
                            }
                        }
                        "cards" -> {
                            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(20.dp)).background(accent.copy(alpha = 0.25f)).border(1.dp, accent, RoundedCornerShape(20.dp)))
                                Box(Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF232937)))
                                Box(Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(20.dp)).background(Color(0xFF232937)))
                            }
                        }
                        "motion" -> {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                var anim by remember { mutableStateOf(false) }
                                LaunchedEffect(Unit) {
                                    while (true) {
                                        kotlinx.coroutines.delay(600)
                                        anim = !anim
                                    }
                                }
                                Box(
                                    Modifier.size(72.dp).clip(RoundedCornerShape(if (anim) 24.dp else 50.dp))
                                        .background(accent)
                                        .graphicsLayer {
                                            scaleX = if (anim) 1.15f else 0.85f
                                            scaleY = if (anim) 1.15f else 0.85f
                                        }
                                )
                            }
                        }
                        "appearance" -> {
                            Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Box(Modifier.fillMaxWidth().height(44.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF2B3142)))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    repeat(2) { Box(Modifier.weight(1f).height(90.dp).clip(RoundedCornerShape(14.dp)).background(accent.copy(alpha = 0.18f))) }
                                }
                                Box(Modifier.fillMaxWidth().height(70.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF232937)))
                            }
                        }
                        else -> MiniHomePreview(accent)
                    }
                }
                Text("This is a live preview — Apply to see it on the real screens.", color = Color(0xFF8A93A6), style = MaterialTheme.typography.labelSmall)
            }
        },
        confirmButton = {
            Button(onClick = onApply, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00CBA5)), shape = RoundedCornerShape(12.dp)) {
                Text("Apply", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = { TextButton(onClick = onClose) { Text("Close", color = Color(0xFF8A93A6)) } }
    )
}

@Composable
private fun MiniHomePreview(accent: Color) {
    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Box(Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF232937)))
        Box(Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(18.dp)).background(accent.copy(alpha = 0.28f)).border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(18.dp)))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(4) { Box(Modifier.weight(1f).height(24.dp).clip(RoundedCornerShape(99.dp)).background(Color(0xFF2B3142))) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { Box(Modifier.weight(1f).height(96.dp).clip(RoundedCornerShape(14.dp)).background(Color(0xFF232937))) }
        }
    }
}

@Composable
private fun MiniNavPreview(accent: Color) {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(64.dp).clip(RoundedCornerShape(32.dp))
                .background(Color(0xFF10131C)).border(1.dp, Color(0xFF2A2F3E), RoundedCornerShape(32.dp))
        ) {
            Row(Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceEvenly) {
                repeat(5) { i ->
                    Box(
                        Modifier.size(38.dp).clip(RoundedCornerShape(999.dp))
                            .background(if (i == 2) accent else Color(0xFF2B3142)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (i == 2) Box(Modifier.size(16.dp).clip(RoundedCornerShape(999.dp)).background(Color(0xFF10131C)))
                    }
                }
            }
        }
    }
}
