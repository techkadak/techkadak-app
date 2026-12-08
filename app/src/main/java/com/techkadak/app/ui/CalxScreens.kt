package com.techkadak.app.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.techkadak.app.data.calx.CalxHistoryEntry
import com.techkadak.app.data.calx.CalxPrefs
import com.techkadak.app.data.calx.CalxThemePrefs
import com.techkadak.app.data.calx.CalculatorEngine
import com.techkadak.app.data.calx.VaultManager
import com.techkadak.app.data.calx.VaultMeta
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.pow
import java.io.File

private fun fmtBytes(b: Long): String = when {
    b >= 1 shl 30 -> "%.2f GB".format(b.toDouble() / (1 shl 30))
    b >= 1 shl 20 -> "%.2f MB".format(b.toDouble() / (1 shl 20))
    b >= 1 shl 10 -> "%.1f KB".format(b.toDouble() / (1 shl 10))
    else -> "$b B"
}

private enum class XSection {
    DASH, CALC, TOOLS, CONVERT, VAULT, NOTES, THEME, UPDATES
}

@Composable
fun CalxScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var section by remember { mutableStateOf(XSection.DASH) }
    var theme by remember { mutableStateOf(CalxThemePrefs()) }
    LaunchedEffect(Unit) { CalxPrefs.theme(context).collect { theme = it } }

    val bg = Color(if (theme.useDark) theme.backgroundHex else 0xFFF2F4F7)
    val card = Color(if (theme.useDark) 0xFF20232E else 0xFFFFFFFF)
    val accent = Color(theme.accentHex)
    val t1 = Color(if (theme.useDark) 0xFFF5F6FA else 0xFF16181D)
    val t2 = Color(if (theme.useDark) 0xFFA4AAB8 else 0xFF5F6673)
    fun saveTheme(t: CalxThemePrefs) { scope.launch { CalxPrefs.saveTheme(context, t) } }

    Column(Modifier.fillMaxSize().background(bg)) {
        Row(Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("CALCX", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, color = accent)
            Spacer(Modifier.weight(1f))
        }
        Row(
            Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            XSection.entries.forEach { sec ->
                val sel = section == sec
                Surface(color = if (sel) accent else card, contentColor = if (sel) Color.White else t2, shape = RoundedCornerShape(999.dp),
                    modifier = Modifier.clickable { section = sec }) {
                    Text(sec.name, Modifier.padding(horizontal = 14.dp, vertical = 8.dp), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
        when (section) {
            XSection.DASH -> XDash(accent, card, t1, t2) { section = it }
            XSection.CALC -> XCalc(accent, card, t1, t2, scope, context)
            XSection.TOOLS -> XTools(accent, card, t1, t2)
            XSection.CONVERT -> XConvert(accent, card, t1, t2)
            XSection.VAULT -> XVault(accent, card, t1, t2, scope, context)
            XSection.NOTES -> XNotes(accent, card, t1, t2, scope, context)
            XSection.THEME -> XTheme(theme, accent, card, t1, t2, ::saveTheme)
            XSection.UPDATES -> XUpdates(accent, card, t1, t2)
        }
    }
}

private val xIcons = mapOf(
    XSection.CALC to Icons.Rounded.Calculate, XSection.TOOLS to Icons.Rounded.Handyman,
    XSection.CONVERT to Icons.Rounded.SwapHoriz, XSection.VAULT to Icons.Rounded.Lock,
    XSection.NOTES to Icons.Rounded.EditNote, XSection.THEME to Icons.Rounded.Palette,
    XSection.UPDATES to Icons.Rounded.SystemUpdate
)

@Composable
private fun XCard(accent: Color, card: Color, t1: Color, t2: Color, icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, sub: String, onClick: () -> Unit) {
    Surface(color = card, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(color = accent.copy(alpha = 0.16f), shape = RoundedCornerShape(10.dp)) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.padding(8.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(title, color = t1, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(sub, color = t2, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun XDash(accent: Color, card: Color, t1: Color, t2: Color, onOpen: (XSection) -> Unit) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(color = card, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("CALCX", color = accent, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
                Text("Ultimate Smart Calculator & Private Vault", color = t2, style = MaterialTheme.typography.bodySmall)
            }
        }
        XCard(accent, card, t1, t2, Icons.Rounded.Calculate, "Calculator", "Basic / Scientific / Programmer", { onOpen(XSection.CALC) })
        XCard(accent, card, t1, t2, Icons.Rounded.Handyman, "Tools", "EMI, GST, BMI, Age, Split…", { onOpen(XSection.TOOLS) })
        XCard(accent, card, t1, t2, Icons.Rounded.SwapHoriz, "Unit Converter", "Length, Weight, Speed, Data…", { onOpen(XSection.CONVERT) })
        XCard(accent, card, t1, t2, Icons.Rounded.Lock, "Vault", "PIN-guarded encrypted photos/videos", { onOpen(XSection.VAULT) })
        XCard(accent, card, t1, t2, Icons.Rounded.EditNote, "Private Notes", "Encrypted notes", { onOpen(XSection.NOTES) })
        XCard(accent, card, t1, t2, Icons.Rounded.Palette, "Theme Studio", "Dark / accent / background", { onOpen(XSection.THEME) })
        XCard(accent, card, t1, t2, Icons.Rounded.SystemUpdate, "Update Center", "Check for new Tech Kadak builds", { onOpen(XSection.UPDATES) })
    }
}

@Composable
private fun XCalc(accent: Color, card: Color, t1: Color, t2: Color, scope: kotlinx.coroutines.CoroutineScope, context: android.content.Context) {
    var mode by remember { mutableStateOf("basic") }
    var expr by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var history by remember { mutableStateOf<List<CalxHistoryEntry>>(emptyList()) }
    var pL by remember { mutableLongStateOf(0L) }
    var pR by remember { mutableLongStateOf(0L) }
    var pOp by remember { mutableStateOf("+") }
    var pBase by remember { mutableIntStateOf(10) }
    LaunchedEffect(Unit) { CalxPrefs.history(context).collect { history = it } }

    fun press(ch: String) {
        when (ch) {
            "C" -> { expr = ""; result = "" }
            "⌫" -> expr = expr.dropLast(1)
            "=" -> {
                if (mode == "programmer") {
                    val r = CalculatorEngine.programmerEval(pL, pR, pOp)
                    result = CalculatorEngine.formatBase(r, pBase)
                    val e = "${CalculatorEngine.formatBase(pL, pBase)} $pOp ${CalculatorEngine.formatBase(pR, pBase)}"
                    scope.launch { CalxPrefs.saveHistory(context, (listOf(CalxHistoryEntry(expression = e, result = result, mode = "programmer")) + history).take(300)) }
                } else {
                    val v = CalculatorEngine.evaluate(expr)
                    result = if (v == null) "Error" else if (v % 1.0 == 0.0) v.toLong().toString() else v.toString()
                    if (v != null) scope.launch { CalxPrefs.saveHistory(context, (listOf(CalxHistoryEntry(expression = expr, result = result, mode = mode)) + history).take(300)) }
                }
            }
            else -> expr += ch
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("basic" to "Basic", "scientific" to "Scientific", "programmer" to "Programmer").forEach { (id, l) ->
                FilterChip(selected = mode == id, onClick = { mode = id }, label = { Text(l) })
            }
        }
        Surface(color = card, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(expr.ifBlank { "0" }, color = t2, style = MaterialTheme.typography.titleMedium, maxLines = 2, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
                Text(result, color = accent, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.End)
            }
        }
        if (mode == "programmer") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(2 to "BIN", 8 to "OCT", 10 to "DEC", 16 to "HEX").forEach { (b, l) ->
                    FilterChip(selected = pBase == b, onClick = { pBase = b }, label = { Text(l) })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(pL.toString(), { pL = it.toLongOrNull() ?: 0L }, modifier = Modifier.weight(1f), label = { Text("A") })
                OutlinedTextField(pR.toString(), { pR = it.toLongOrNull() ?: 0L }, modifier = Modifier.weight(1f), label = { Text("B") })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("+", "-", "*", "/", "%", "&", "|", "^", "<<", ">>").forEach { op ->
                    FilterChip(selected = pOp == op, onClick = { pOp = op }, label = { Text(op) })
                }
            }
            Button(onClick = { press("=") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = accent)) { Text("Evaluate") }
        } else {
            val rows = if (mode == "scientific") listOf(
                listOf("sin(", "cos(", "tan(", "ln(", "log(", "√("),
                listOf("π", "e", "^", "!", "%", "("),
                listOf("7", "8", "9", "÷", "⌫", ")"),
                listOf("4", "5", "6", "×", "C", "√"),
                listOf("1", "2", "3", "-", "(", ")" ),
                listOf("0", ".", "=", "+", "(", ")")
            ) else listOf(
                listOf("C", "⌫", "%", "÷"),
                listOf("7", "8", "9", "×"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf("0", ".", "=", "=")
            )
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { key ->
                        val op = key in listOf("÷", "×", "-", "+", "%", "^", "!", "=", "C", "⌫")
                        val eq = key == "="
                        Button(onClick = {
                            when (key) {
                                "÷" -> press("/")
                                "×" -> press("*")
                                "√(" -> press("sqrt(")
                                "√" -> press("sqrt(")
                                "π" -> press("pi")
                                else -> press(key)
                            }
                        }, modifier = Modifier.weight(1f).height(if (mode == "basic") 52.dp else 46.dp), shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = if (eq) accent else if (op) accent.copy(alpha = 0.16f) else card,
                                contentColor = if (eq) Color.White else if (op) accent else t1)) {
                            Text(key, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
        if (history.isNotEmpty()) {
            Text("Recent", color = t2, style = MaterialTheme.typography.labelLarge)
            history.take(4).forEach { h ->
                Surface(color = card, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(Modifier.padding(10.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(h.expression, color = t2, style = MaterialTheme.typography.bodySmall, maxLines = 1, modifier = Modifier.weight(1f))
                        Text("= ${h.result}", color = accent, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private data class TD(val id: String, val label: String, val group: String)

private val xTools = listOf(
    TD("emi", "EMI Calculator", "Finance"), TD("sip", "SIP Calculator", "Finance"),
    TD("compound", "Compound Interest", "Finance"), TD("gst", "GST Calculator", "Finance"),
    TD("discount", "Discount", "Finance"), TD("percent", "Percentage", "Daily"),
    TD("age", "Age Calculator", "Daily"), TD("split", "Split Bill", "Daily"),
    TD("mileage", "Fuel Mileage", "Daily"), TD("bmi", "BMI", "Health"),
    TD("bmr", "BMR", "Health"), TD("calorie", "Calorie", "Health"),
    TD("water", "Water Intake", "Health"), TD("area", "Area", "Construction"),
    TD("paint", "Paint", "Construction")
)

@Composable
private fun XTools(accent: Color, card: Color, t1: Color, t2: Color) {
    var sel by remember { mutableStateOf<String?>(null) }
    if (sel != null) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { sel = null }) { Icon(Icons.Rounded.ArrowBack, contentDescription = "Back") }
                Text(xTools.first { it.id == sel }.label, color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            }
            var a by remember { mutableStateOf("100000") }
            var b by remember { mutableStateOf("10") }
            var c by remember { mutableStateOf("12") }
            var out by remember { mutableStateOf("") }
            when (sel) {
                "emi" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Loan (₹)") }); OutlinedTextField(b, { b = it }, label = { Text("Rate %") }); OutlinedTextField(c, { c = it }, label = { Text("Months") })
                    Button(onClick = {
                        val emi = CalculatorEngine.emi(a.toDoubleOrNull() ?: 0.0, b.toDoubleOrNull() ?: 0.0, c.toIntOrNull() ?: 1)
                        out = "EMI: ₹${"%.2f".format(emi)} • Total: ₹${"%.2f".format(emi * (c.toIntOrNull() ?: 1))}"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "sip" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Monthly (₹)") }); OutlinedTextField(b, { b = it }, label = { Text("Return %") }); OutlinedTextField(c, { c = it }, label = { Text("Months") })
                    Button(onClick = {
                        val i = (b.toDoubleOrNull() ?: 0.0) / 1200.0; val m = c.toIntOrNull() ?: 1; val p = a.toDoubleOrNull() ?: 0.0
                        val tot = if (i == 0.0) p * m else p * (((1 + i).pow(m) - 1) / i) * (1 + i)
                        out = "Invested ₹${"%.0f".format(p * m)} → Maturity ₹${"%.2f".format(tot)}"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "compound" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Principal (₹)") }); OutlinedTextField(b, { b = it }, label = { Text("Rate %") }); OutlinedTextField(c, { c = it }, label = { Text("Years") })
                    Button(onClick = {
                        val p = a.toDoubleOrNull() ?: 0.0
                        val tot = p * (1 + (b.toDoubleOrNull() ?: 0.0) / 100).pow(c.toDoubleOrNull() ?: 0.0)
                        out = "Amount ₹${"%.2f".format(tot)} • Interest ₹${"%.2f".format(tot - p)}"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "gst" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Amount (₹)") }); OutlinedTextField(b, { b = it }, label = { Text("GST %") })
                    Button(onClick = {
                        val p = a.toDoubleOrNull() ?: 0.0; val g = p * (b.toDoubleOrNull() ?: 0.0) / 100
                        out = "GST ₹${"%.2f".format(g)} • Total ₹${"%.2f".format(p + g)}"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "discount" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Price (₹)") }); OutlinedTextField(b, { b = it }, label = { Text("Discount %") })
                    Button(onClick = {
                        val p = a.toDoubleOrNull() ?: 0.0; val d = p * (b.toDoubleOrNull() ?: 0.0) / 100
                        out = "You pay ₹${"%.2f".format(p - d)} (save ₹${"%.2f".format(d)})"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "percent" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Value") }); OutlinedTextField(b, { b = it }, label = { Text("Total") })
                    Button(onClick = { out = "${(a.toDoubleOrNull() ?: 0.0) * 100 / (b.toDoubleOrNull() ?: 1.0)}%" }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "age" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Year") }); OutlinedTextField(b, { b = it }, label = { Text("Month") }); OutlinedTextField(c, { c = it }, label = { Text("Day") })
                    Button(onClick = {
                        val bd = runCatching { java.time.LocalDate.of(a.toIntOrNull() ?: 2000, b.toIntOrNull() ?: 1, c.toIntOrNull() ?: 1) }.getOrNull()
                        out = if (bd == null) "Invalid date" else "Age: ${java.time.temporal.ChronoUnit.YEARS.between(bd, java.time.LocalDate.now())} years"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "split" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Total (₹)") }); OutlinedTextField(b, { b = it }, label = { Text("People") })
                    Button(onClick = { out = "Each pays ₹${"%.2f".format((a.toDoubleOrNull() ?: 0.0) / (b.toIntOrNull() ?: 1))}" }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Split") }
                }
                "mileage" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Distance km") }); OutlinedTextField(b, { b = it }, label = { Text("Fuel L") })
                    Button(onClick = { out = "Mileage: ${"%.1f".format((a.toDoubleOrNull() ?: 0.0) / (b.toDoubleOrNull() ?: 1.0))} km/L" }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "bmi" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Weight kg") }); OutlinedTextField(b, { b = it }, label = { Text("Height cm") })
                    Button(onClick = {
                        val bmi = (a.toDoubleOrNull() ?: 0.0) / ((b.toDoubleOrNull() ?: 1.0) / 100).pow(2)
                        val cat = if (bmi < 18.5) "Underweight" else if (bmi < 25) "Normal" else if (bmi < 30) "Overweight" else "Obese"
                        out = "BMI ${"%.1f".format(bmi)} — $cat"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "bmr" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Weight kg") }); OutlinedTextField(b, { b = it }, label = { Text("Height cm") }); OutlinedTextField(c, { c = it }, label = { Text("Age") })
                    Button(onClick = {
                        val w = a.toDoubleOrNull() ?: 0.0; val h = b.toDoubleOrNull() ?: 0.0; val age = c.toIntOrNull() ?: 30
                        val bmr = 88.362 + 13.397 * w + 4.799 * h - 5.677 * age
                        out = "BMR ${"%.0f".format(bmr)} kcal/day (estimate)"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "calorie" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Weight kg") }); OutlinedTextField(b, { b = it }, label = { Text("Height cm") }); OutlinedTextField(c, { c = it }, label = { Text("Age") })
                    Button(onClick = {
                        val w = a.toDoubleOrNull() ?: 0.0; val h = b.toDoubleOrNull() ?: 0.0; val age = c.toIntOrNull() ?: 30
                        val bmr = 88.362 + 13.397 * w + 4.799 * h - 5.677 * age
                        out = "Maintenance ~${"%.0f".format(bmr * 1.375)} kcal/day (estimate)"
                    }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "water" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Weight kg") })
                    Button(onClick = { out = "~${"%.1f".format((a.toDoubleOrNull() ?: 0.0) * 0.033)} litres/day (estimate)" }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "area" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Length") }); OutlinedTextField(b, { b = it }, label = { Text("Width") })
                    Button(onClick = { out = "Area ${"%.2f".format((a.toDoubleOrNull() ?: 0.0) * (b.toDoubleOrNull() ?: 0.0))} sq units" }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
                "paint" -> {
                    OutlinedTextField(a, { a = it }, label = { Text("Area sqft") }); OutlinedTextField(b, { b = it }, label = { Text("Coats") })
                    Button(onClick = { out = "~${"%.1f".format((a.toDoubleOrNull() ?: 0.0) * (b.toIntOrNull() ?: 1) / 350.0)} litres" }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Calculate") }
                }
            }
            if (out.isNotBlank()) {
                Surface(color = card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(out, Modifier.padding(14.dp), color = accent, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        xTools.groupBy { it.group }.forEach { (g, list) ->
            item { Text(g, color = accent, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp)) }
            items(list, key = { it.id }) { t ->
                Surface(color = card, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { sel = t.id }) {
                    Text(t.label, Modifier.padding(12.dp), color = t1, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun XConvert(accent: Color, card: Color, t1: Color, t2: Color) {
    val units = mapOf(
        "Length" to mapOf("m" to 1.0, "km" to 1000.0, "cm" to 0.01, "ft" to 0.3048, "mile" to 1609.344),
        "Weight" to mapOf("kg" to 1.0, "g" to 0.001, "lb" to 0.453592, "oz" to 0.0283495),
        "Speed" to mapOf("km/h" to 1.0, "m/s" to 3.6, "mph" to 1.609344),
        "Data" to mapOf("MB" to 1.0, "GB" to 1024.0, "TB" to 1048576.0),
        "Temperature" to emptyMap()
    )
    var cat by remember { mutableStateOf("Length") }
    var from by remember { mutableStateOf("m") }
    var to by remember { mutableStateOf("km") }
    var value by remember { mutableStateOf("1") }
    var out by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Unit Converter", color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            units.keys.forEach { x ->
                FilterChip(selected = cat == x, onClick = {
                    cat = x
                    val ks = units[x]!!.keys.toList()
                    from = ks.getOrElse(0) { "" }; to = ks.getOrElse(1) { "" }
                }, label = { Text(x) })
            }
        }
        if (cat == "Temperature") {
            var cv by remember { mutableStateOf("25") }
            OutlinedTextField(cv, { cv = it }, label = { Text("Celsius") })
            Button(onClick = {
                val v = cv.toDoubleOrNull() ?: 0.0
                out = "$v°C = ${v * 9 / 5 + 32}°F = ${v + 273.15}K"
            }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Convert") }
        } else {
            val ks = units[cat]!!.keys.toList()
            if (from !in ks) from = ks.first()
            if (to !in ks) to = ks.getOrElse(1) { ks.first() }
            OutlinedTextField(value, { value = it }, label = { Text("Value") }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { ks.forEach { k -> FilterChip(selected = from == k, onClick = { from = k }, label = { Text(k) }) } }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { ks.forEach { k -> FilterChip(selected = to == k, onClick = { to = k }, label = { Text(k) }) } }
            Button(onClick = {
                val r = (value.toDoubleOrNull() ?: 0.0) * (units[cat]!![from] ?: 1.0) / (units[cat]!![to] ?: 1.0)
                out = "$value $from = ${"%.4f".format(r)} $to"
            }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Convert") }
        }
        if (out.isNotBlank()) {
            Surface(color = card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(out, Modifier.padding(14.dp), color = accent, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun XVault(accent: Color, card: Color, t1: Color, t2: Color, scope: kotlinx.coroutines.CoroutineScope, context: android.content.Context) {
    var ready by remember { mutableStateOf(false) }
    var unlocked by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var items by remember { mutableStateOf<List<VaultMeta>>(emptyList()) }
    var preview by remember { mutableStateOf<VaultMeta?>(null) }
    LaunchedEffect(Unit) {
        CalxPrefs.pinConfigured(context).collect { ready = it }
        CalxPrefs.vaultMeta(context).collect { items = it }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(10)) { uris ->
        uris.forEach { uri ->
            val name = uri.lastPathSegment?.substringAfterLast('/') ?: "photo_${System.currentTimeMillis()}.jpg"
            val type = if (name.substringAfterLast('.', "").lowercase() in setOf("mp4", "mov", "avi", "mkv")) "video" else "image"
            scope.launch {
                val imp = withContext(Dispatchers.IO) {
                    val fd = context.contentResolver.openFileDescriptor(uri, "r")
                    val src = File.createTempFile("calx_import", ".tmp", context.cacheDir)
                    fd?.use { f -> android.os.ParcelFileDescriptor.AutoCloseInputStream(f).use { input -> src.outputStream().use { out -> input.copyTo(out) } } }
                    VaultManager.importFile(context, src, name, type)
                }
                if (imp != null) items = items + imp
            }
        }
    }
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!ready) {
            Text("Set up Vault PIN", color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            Text("Locks private photos, videos & notes. Stored as a secure hash only.", color = t2, style = MaterialTheme.typography.bodySmall)
            OutlinedTextField(pin, { pin = it.filter { ch -> ch.isDigit() }.take(6) }, label = { Text("Create PIN") }, singleLine = true)
            Button(onClick = { if (pin.length >= 4) scope.launch { CalxPrefs.configurePin(context, pin); ready = true } },
                enabled = pin.length >= 4, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Create PIN") }
        } else if (!unlocked) {
            Text("Vault Locked", color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
            OutlinedTextField(pin, { pin = it.filter { ch -> ch.isDigit() }.take(6) }, label = { Text("PIN") }, singleLine = true)
            if (wrong) Text("Wrong PIN", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            Button(onClick = {
                scope.launch {
                    if (CalxPrefs.verifyPin(context, pin)) { unlocked = true; wrong = false; pin = "" } else { wrong = true; pin = "" }
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Unlock") }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Private Vault", color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, modifier = Modifier.weight(1f))
                TextButton(onClick = { unlocked = false }) { Text("Lock") }
            }
            Text("AES-256-GCM encrypted via device Keystore. Copies are temporary.", color = t2, style = MaterialTheme.typography.labelSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)) }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp)) {
                    Text("Import Photos/Videos")
                }
                OutlinedButton(onClick = {
                    scope.launch {
                        items = items + VaultMeta(id = "note_${System.currentTimeMillis()}", name = "Vault uses ${fmtBytes(VaultManager.storageBytes(context))}", type = "note")
                    }
                }, shape = RoundedCornerShape(12.dp)) { Text("Info") }
            }
            if (items.isEmpty()) {
                Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(48.dp), tint = t2)
                        Text("Vault empty", color = t2)
                    }
                }
            } else {
                LazyVerticalGrid(columns = GridCells.Fixed(3), verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(items, key = { it.id }) { meta ->
                        if (meta.type == "note") {
                            Surface(color = card, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { preview = meta }) {
                                Column(Modifier.padding(10.dp)) {
                                    Icon(Icons.Rounded.Info, contentDescription = null, tint = accent)
                                    Text(meta.name, color = t1, style = MaterialTheme.typography.labelSmall, maxLines = 3)
                                }
                            }
                        } else {
                            var bmp by remember(meta.id) { mutableStateOf<android.graphics.Bitmap?>(null) }
                            LaunchedEffect(meta.id) {
                                bmp = withContext(Dispatchers.IO) {
                                    val tmp = VaultManager.decryptToCache(context, meta) ?: return@withContext null
                                    try { android.graphics.BitmapFactory.decodeFile(tmp.absolutePath) } finally { tmp.delete() }
                                }
                            }
                            Surface(color = card, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth().clickable { preview = meta }) {
                                Box {
                                    if (bmp != null) Image(bmp!!.asImageBitmap(), contentDescription = meta.name, modifier = Modifier.fillMaxWidth().height(90.dp), contentScale = ContentScale.Crop)
                                    else Box(Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) { Icon(Icons.Rounded.Image, contentDescription = null, tint = t2) }
                                    if (meta.type == "video") Icon(Icons.Rounded.PlayCircle, contentDescription = null, tint = Color.White, modifier = Modifier.align(Alignment.Center))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    preview?.let { meta ->
        AlertDialog(
            onDismissRequest = { preview = null }, containerColor = card,
            title = { Text(meta.name, color = t1, fontWeight = FontWeight.Black) },
            text = { Text("Size ${fmtBytes(meta.sizeBytes)} — encrypted at rest.", color = t2, style = MaterialTheme.typography.bodySmall) },
            confirmButton = {
                Button(onClick = { scope.launch { VaultManager.exportToDownloads(context, meta); preview = null } }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp)) { Text("Export to Downloads") }
            },
            dismissButton = {
                TextButton(onClick = { VaultManager.deleteFile(context, meta.id); items = items.filterNot { it.id == meta.id }; preview = null }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                TextButton(onClick = { preview = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun XNotes(accent: Color, card: Color, t1: Color, t2: Color, scope: kotlinx.coroutines.CoroutineScope, context: android.content.Context) {
    var text by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { CalxPrefs.notes(context).collect { text = it } }
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Private Notes", color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        OutlinedTextField(text, { text = it }, modifier = Modifier.fillMaxWidth().weight(1f), placeholder = { Text("Write here…") })
        Button(onClick = { scope.launch { CalxPrefs.saveNotes(context, text) } }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Save") }
    }
}

@Composable
private fun XTheme(theme: CalxThemePrefs, accent: Color, card: Color, t1: Color, t2: Color, onSave: (CalxThemePrefs) -> Unit) {
    var dark by remember { mutableStateOf(theme.useDark) }
    var acc by remember { mutableLongStateOf(theme.accentHex) }
    var bg by remember { mutableLongStateOf(theme.backgroundHex) }
    val accents = listOf(0xFF00CBA5L, 0xFFB7FF2AL, 0xFFFF3D71L, 0xFFA66BFFL, 0xFF35DDF2L, 0xFFFFC24DL)
    val bgs = listOf(0xFF191B25L, 0xFF000000L, 0xFF20232EL, 0xFF1A1A2EL)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Theme Studio", color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Dark theme", color = t1, modifier = Modifier.weight(1f))
            Switch(checked = dark, onCheckedChange = { dark = it })
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            accents.forEach { hex -> Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(hex)).clickable { acc = hex }) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            bgs.forEach { hex -> Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(Color(hex)).clickable { bg = hex }) }
        }
        Button(onClick = { onSave(CalxThemePrefs(dark, acc, bg)) }, colors = ButtonDefaults.buttonColors(containerColor = accent), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) { Text("Apply") }
    }
}

@Composable
private fun XUpdates(accent: Color, card: Color, t1: Color, t2: Color) {
    Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Update Center", color = t1, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black)
        Surface(color = card, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Current version: v${com.techkadak.app.BuildConfig.VERSION_NAME}", color = t1, style = MaterialTheme.typography.bodyMedium)
                Text("Version code: ${com.techkadak.app.BuildConfig.VERSION_CODE}", color = t2, style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("Home screen par 'Update' card dikhta hai jab koi naya release hota hai — wahi se download + install karo.", color = t2, style = MaterialTheme.typography.labelSmall)
    }
}
