package `in`.demo.phulambri.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import `in`.demo.phulambri.R
import `in`.demo.phulambri.data.L

val Navy = Color(0xFF142B45); val Green = Color(0xFF167A55); val Mint = Color(0xFFEAF5EF)
val Bg = Color(0xFFF3F6F8); val Ink = Color(0xFF243342); val Muted = Color(0xFF627282)
val Amber = Color(0xFF8A5A00); val AmberBg = Color(0xFFFFF2D6); val Red = Color(0xFFB3261E)

val LocalMarathi = staticCompositionLocalOf { true }

@Composable fun t(mr: String, en: String) = if (LocalMarathi.current) mr else en
@Composable fun L.s() = get(LocalMarathi.current)

@Composable fun AppTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(primary = Green, onPrimary = Color.White, secondary = Navy, background = Bg,
        surface = Color.White, onSurface = Ink, onBackground = Ink, onSurfaceVariant = Muted,
        primaryContainer = Mint, onPrimaryContainer = Navy, secondaryContainer = Mint, onSecondaryContainer = Navy, error = Red),
    content = content)

/** Scrolling page with a header. Every page shows the DEMO label and the language switch. */
@Composable fun Page(title: String, onBack: (() -> Unit)?, onLanguage: () -> Unit, offline: Boolean, admin: Boolean = false,
                     content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize().background(Bg)) {
        // Navy strip behind the status bar keeps its white icons readable in both workspaces.
        Column(Modifier.fillMaxWidth().background(Navy).statusBarsPadding().background(if (admin) Navy else Color.White)) {
            val fg = if (admin) Color.White else Navy
            Row(Modifier.padding(horizontal = 8.dp).heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) IconButton(onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, t("मागे", "Back"), tint = fg) }
                else Spacer(Modifier.width(8.dp))
                Text(title, Modifier.weight(1f), color = fg, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onLanguage) { Text(t("English", "मराठी"), color = if (admin) Color(0xFF8FE0BC) else Green) }
            }
            Text(t("डेमो • नमुना माहिती", "DEMO • SAMPLE DATA"), Modifier.fillMaxWidth().background(AmberBg).padding(horizontal = 16.dp, vertical = 4.dp),
                color = Amber, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            if (offline) Text(t("ऑफलाइन (सिम्युलेटेड) — बदल या उपकरणावर जतन होतात", "Offline (simulated) — changes are saved on this device"),
                Modifier.fillMaxWidth().background(Ink).padding(horizontal = 16.dp, vertical = 8.dp), color = Color.White)
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).imePadding().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable fun AppCard(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier.fillMaxWidth().then(if (onClick != null) Modifier.clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(1.dp)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content)
    }
}

/** President card with the photo cut-out. No statements are attributed to him. */
@Composable fun PresidentHero(headline: String) {
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(24.dp)).background(Brush.linearGradient(listOf(Navy, Color(0xFF155A52))))
        .height(IntrinsicSize.Min)) {
        Canvas(Modifier.matchParentSize()) {
            drawCircle(Color.White.copy(alpha = .07f), size.height * .62f, Offset(size.width * .82f, size.height * .55f))
            drawCircle(Color(0xFF8FE0BC).copy(alpha = .10f), size.height * .42f, Offset(size.width * .82f, size.height * .55f))
        }
        Row(Modifier.fillMaxWidth().heightIn(min = 184.dp), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f).padding(start = 16.dp, top = 16.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(headline, color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(t("श्री. राजेंद्र ठोंबरे", "Shri Rajendra Thombre"), color = Color(0xFF8FE0BC), fontWeight = FontWeight.Bold)
                Text(t("नगराध्यक्ष, फुलंब्री नगर पंचायत", "Nagaradhyaksh (President), Phulambri Nagar Panchayat"),
                    color = Color.White, style = MaterialTheme.typography.bodySmall)
            }
            Image(painterResource(R.drawable.president_half),
                contentDescription = t("नगराध्यक्ष श्री. राजेंद्र ठोंबरे यांचे छायाचित्र", "Photo of Nagaradhyaksh Shri Rajendra Thombre"),
                modifier = Modifier.width(140.dp).height(176.dp), contentScale = ContentScale.Fit, alignment = Alignment.BottomCenter)
        }
    }
}

@Composable fun BigAction(icon: ImageVector, label: String, tint: Color, modifier: Modifier, onClick: () -> Unit) {
    AppCard(modifier.fillMaxHeight(), onClick) {
        Box(Modifier.size(48.dp).clip(CircleShape).background(tint.copy(alpha = .12f)), Alignment.Center) { Icon(icon, null, tint = tint) }
        Text(label, fontWeight = FontWeight.SemiBold)
    }
}

@Composable fun Chip(text: String, color: Color = Green) = Text(text,
    Modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = .12f)).padding(horizontal = 12.dp, vertical = 4.dp),
    color = color, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)

@Composable fun SectionTitle(text: String) = Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Navy)
@Composable fun Empty(text: String) = AppCard { Icon(Icons.Filled.Inbox, null, tint = Muted); Text(text, color = Muted) }
@Composable fun Primary(text: String, enabled: Boolean = true, onClick: () -> Unit) =
    Button(onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = enabled) { Text(text) }
@Composable fun Secondary(text: String, enabled: Boolean = true, onClick: () -> Unit) =
    OutlinedButton(onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled = enabled) { Text(text) }

/** Dropdown selector. The first option may be an "All" entry represented by null. */
@Composable fun <T> Picker(label: String, value: T, options: List<T>, name: @Composable (T) -> String,
                           modifier: Modifier = Modifier.fillMaxWidth(), onPick: (T) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedButton({ open = true }, Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
            Text("$label: ${name(value)}", Modifier.weight(1f)); Icon(Icons.Filled.KeyboardArrowDown, null)
        }
        DropdownMenu(open, { open = false }) {
            options.forEach { o -> DropdownMenuItem({ Text(name(o)) }, { open = false; onPick(o) }) }
        }
    }
}

@Composable fun Progress(label: String, value: Int, color: Color) {
    Row { Text(label, Modifier.weight(1f), color = Muted); Text("$value%", fontWeight = FontWeight.Bold) }
    LinearProgressIndicator({ value / 100f }, Modifier.fillMaxWidth().height(8.dp).semantics { contentDescription = "$label $value%" },
        color = color, trackColor = Bg)
}

@Composable fun Bars(data: List<Pair<String, Int>>, color: Color = Green) {
    val max = data.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
    data.forEach { (label, v) ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, Modifier.width(120.dp), style = MaterialTheme.typography.bodySmall)
            Box(Modifier.weight(1f).height(16.dp)) {
                Box(Modifier.fillMaxWidth(v / max.toFloat()).fillMaxHeight().clip(RoundedCornerShape(8.dp)).background(color))
            }
            Text("$v", Modifier.width(32.dp).padding(start = 8.dp), fontWeight = FontWeight.Bold)
        }
    }
}

/** Original vector illustration used in place of site photos. kind 0..5; stage 0 = before, 1 = after. */
@Composable fun WorkArt(kind: Int, stage: Int = 1, modifier: Modifier = Modifier.fillMaxWidth().height(128.dp)) {
    val desc = t("नमुना चित्र", "Sample illustration")
    Box(modifier.clip(RoundedCornerShape(12.dp)).semantics { contentDescription = desc }) {
        Canvas(Modifier.fillMaxSize()) { scene(kind, stage) }
        Text(desc, Modifier.align(Alignment.TopStart).padding(8.dp).clip(RoundedCornerShape(8.dp)).background(Color.White).padding(horizontal = 8.dp),
            style = MaterialTheme.typography.labelSmall, color = Ink)
    }
}

private fun DrawScope.scene(kind: Int, stage: Int) {
    val w = size.width; val h = size.height
    drawRect(Color(0xFFD6ECF5)); drawRect(Color(0xFFB8D8B0), Offset(0f, h * .65f), Size(w, h * .35f))
    drawCircle(Color(0xFFF2C14E), h * .1f, Offset(w * .86f, h * .2f))
    fun box(x: Float, y: Float, bw: Float, bh: Float, c: Color) = drawRect(c, Offset(w * x, h * y), Size(w * bw, h * bh))
    when (kind) {
        0 -> { box(0f, .7f, 1f, .2f, Color(0xFF4A5560)); for (i in 0..6) box(.04f + i * .15f, .79f, .07f, .025f, Color.White)
               if (stage == 0) drawOval(Color(0xFF2A2F35), Offset(w * .42f, h * .73f), Size(w * .16f, h * .1f)) }
        1 -> { box(.36f, .2f, .28f, .26f, Color(0xFF5B8DB8)); box(.39f, .46f, .03f, .34f, Navy); box(.58f, .46f, .03f, .34f, Navy)
               if (stage == 1) box(.48f, .46f, .04f, .34f, Color(0xFF5B8DB8)) }
        2 -> { box(0f, .72f, 1f, .2f, Color(0xFF8D7B68))
               for (i in 0..3) drawCircle(if (stage == 1) Color(0xFF667A8A) else Color(0xFF4F4335), h * .09f, Offset(w * (.16f + i * .23f), h * .82f)) }
        3 -> { for (i in 0..2) { val x = .18f + i * .3f; box(x, .3f, .015f, .5f, Navy)
               drawCircle(if (stage == 1) Color(0xFFFFD54F) else Color(0xFF9AA5AE), h * .07f, Offset(w * x, h * .29f)) } }
        4 -> { for (i in 0..2) { val x = w * (.2f + i * .28f); box(.2f + i * .28f - .01f, .55f, .02f, .25f, Color(0xFF7A5B3A))
               drawCircle(Green, h * .17f, Offset(x, h * .48f)) } }
        else -> { box(.25f, .42f, .5f, .4f, Color(0xFFF4E3C1))
               drawPath(Path().apply { moveTo(w * .22f, h * .43f); lineTo(w * .5f, h * .2f); lineTo(w * .78f, h * .43f); close() }, Color(0xFFB5563A))
               box(.45f, .6f, .1f, .22f, Navy); if (stage == 1) { box(.3f, .52f, .09f, .12f, Color(0xFF5B8DB8)); box(.61f, .52f, .09f, .12f, Color(0xFF5B8DB8)) } }
    }
}

/** Shows a picked photo, with an explicit error state if it cannot be read. */
@Composable fun LocalPhoto(path: String) {
    val bmp = remember(path) {
        runCatching { BitmapFactory.decodeFile(path, BitmapFactory.Options().apply { inSampleSize = 4 })?.asImageBitmap() }.getOrNull()
    }
    if (bmp == null) Text(t("फोटो उघडता आला नाही", "Could not open the photo"), color = Red)
    else Image(bmp, t("निवडलेला फोटो", "Selected photo"), Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop)
}

@Composable fun MockMap(x: Float, y: Float) = Canvas(Modifier.fillMaxSize()) {
    drawRect(Color(0xFFE4EFE4))
    for (i in 1..3) {
        drawLine(Color.White, Offset(0f, size.height * i / 4), Offset(size.width, size.height * i / 4 - 12f), 14f)
        drawLine(Color.White, Offset(size.width * i / 4, 0f), Offset(size.width * i / 4 + 20f, size.height), 14f)
    }
    drawCircle(Color.White, 26f, Offset(size.width * x, size.height * y)); drawCircle(Green, 18f, Offset(size.width * x, size.height * y))
}
