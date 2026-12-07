package kz.campusbite.app.ui

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.LocalDrink
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.SoupKitchen
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.scale
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import kz.campusbite.app.data.Fallback
import kz.campusbite.app.data.Meal
import kz.campusbite.app.ui.theme.CbType
import kz.campusbite.app.ui.theme.LocalCb

@Composable
fun cb() = LocalCb.current

@Composable
fun T(
    text: String,
    style: TextStyle = CbType.Body,
    color: Color = cb().text,
    modifier: Modifier = Modifier,
    align: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    strike: Boolean = false,
) = Text(
    I18n.tr(text), modifier = modifier, style = style, color = color, textAlign = align, maxLines = maxLines,
    overflow = TextOverflow.Ellipsis, textDecoration = if (strike) TextDecoration.LineThrough else null,
)

/** Standard screen: app bar, scrollable body, sticky footer. */
@Composable
fun Screen(
    title: String = "",
    onBack: (() -> Unit)? = null,
    backIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack,
    right: (@Composable () -> Unit)? = null,
    scroll: Boolean = true,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    footerNote: String? = null,
    bodyPadding: Dp = 18.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = cb()
    Column(Modifier.fillMaxSize().background(c.bg)) {
        if (onBack != null || title.isNotEmpty() || right != null) AppBar(title, onBack, backIcon, right)
        val body = Modifier.weight(1f).fillMaxWidth()
        Column(
            (if (scroll) body.verticalScroll(rememberScrollState()) else body).padding(horizontal = bodyPadding, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content,
        )
        if (footer != null) {
            Column(
                Modifier.fillMaxWidth().background(c.surface).padding(horizontal = 18.dp).padding(top = 12.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (footerNote != null) T(footerNote, CbType.BodyS, c.textSecondary, Modifier.fillMaxWidth(), TextAlign.Center)
                footer()
            }
        }
    }
}

@Composable
fun AppBar(title: String, onBack: (() -> Unit)?, backIcon: ImageVector = Icons.AutoMirrored.Filled.ArrowBack, right: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) IconCircle(backIcon, "Back", onBack) else Spacer(Modifier.size(40.dp))
        T(title, CbType.Title, modifier = Modifier.weight(1f), align = TextAlign.Center, maxLines = 1)
        if (right != null) right() else Spacer(Modifier.size(40.dp))
    }
}

@Composable
fun IconCircle(icon: ImageVector, desc: String, onClick: () -> Unit, size: Dp = 40.dp, tint: Color = cb().text, bg: Color = cb().surface) {
    Box(
        Modifier.size(size).clip(CircleShape).background(bg).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, desc, tint = tint, modifier = Modifier.size(20.dp)) }
}

enum class BtnKind { Primary, Accent, Secondary, Danger, Ghost }

@Composable
fun CbButton(
    text: String,
    onClick: () -> Unit,
    kind: BtnKind = BtnKind.Primary,
    value: String? = null,
    enabled: Boolean = true,
    modifier: Modifier = Modifier.fillMaxWidth(),
    icon: ImageVector? = null,
) {
    val c = cb()
    val (bg, fg) = when (kind) {
        BtnKind.Primary -> c.primary to c.onPrimary
        BtnKind.Accent -> c.accent to Color(0xFF1C2740)
        BtnKind.Secondary -> c.surface to c.text
        BtnKind.Danger -> c.surface to c.error
        BtnKind.Ghost -> Color.Transparent to c.link
    }
    val shape = RoundedCornerShape(15.dp)
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.97f else 1f, label = "press")
    Row(
        modifier.height(52.dp).scale(scale).alpha(if (enabled) 1f else 0.45f).clip(shape).background(bg)
            .then(if (kind == BtnKind.Secondary || kind == BtnKind.Danger) Modifier.border(1.dp, c.border, shape) else Modifier)
            .clickable(interactionSource = src, indication = androidx.compose.material3.ripple(), enabled = enabled, onClick = onClick).padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (value == null) Arrangement.Center else Arrangement.SpaceBetween,
    ) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)) }
        T(text, CbType.Button, fg, maxLines = 1)
        if (value != null) T(value, CbType.Button, fg)
    }
}

@Composable
fun CbCard(
    modifier: Modifier = Modifier,
    bg: Color = cb().surface,
    padding: Dp = 14.dp,
    spacing: Dp = 10.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(bg)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).padding(padding),
        verticalArrangement = Arrangement.spacedBy(spacing),
        content = content,
    )
}

/** White rounded group of rows with thin dividers, like "List group" in Figma. */
@Composable
fun ListGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(cb().surface), content = content)
}

@Composable
fun Sep() = HorizontalDivider(thickness = 1.dp, color = cb().border)

@Composable
fun RowItem(
    title: String,
    sub: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = { Chevron() },
    onClick: (() -> Unit)? = null,
    subColor: Color = cb().textSecondary,
    titleColor: Color = cb().text,
) {
    Row(
        Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (leading != null) leading()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            T(title, CbType.Title, titleColor)
            if (sub != null) T(sub, CbType.BodyS, subColor)
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun Chevron() = Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = cb().textSecondary)

@Composable
fun IconBox(icon: ImageVector, bg: Color = cb().bg, tint: Color = cb().text, size: Dp = 38.dp) {
    Box(Modifier.size(size).clip(RoundedCornerShape(12.dp)).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun FoodImage(res: Int, modifier: Modifier, corner: Dp = 14.dp) {
    Image(painterResource(res), null, modifier.clip(RoundedCornerShape(corner)), contentScale = ContentScale.Crop)
}

@Composable
fun MealImage(meal: Meal, modifier: Modifier, corner: Dp = 14.dp) {
    if (meal.image != 0) FoodImage(meal.image, modifier, corner)
    else {
        val c = cb()
        val icon = when (meal.fallback) {
            Fallback.SOUP -> Icons.Outlined.SoupKitchen
            Fallback.DRINK -> Icons.Outlined.LocalDrink
            Fallback.COFFEE -> Icons.Outlined.Coffee
            Fallback.FOOD -> Icons.Outlined.Restaurant
        }
        Box(modifier.clip(RoundedCornerShape(corner)).background(c.accentSoft), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = c.accent, modifier = Modifier.size(32.dp))
        }
    }
}

@Composable
fun QrCode(text: String, size: Dp = 180.dp) {
    val c = cb()
    val bmp = remember(text) {
        val px = 512
        val hints = mapOf(EncodeHintType.MARGIN to 0)
        val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, px, px, hints)
        val b = Bitmap.createBitmap(px, px, Bitmap.Config.RGB_565)
        val dark = 0xFF1F2A44.toInt(); val light = 0xFFFFFFFF.toInt()
        for (x in 0 until px) for (y in 0 until px) b.setPixel(x, y, if (m.get(x, y)) dark else light)
        b.asImageBitmap()
    }
    Box(Modifier.clip(RoundedCornerShape(18.dp)).background(Color.White).padding(14.dp)) {
        Image(bmp, "QR code", Modifier.size(size))
    }
}

val avatarColors = listOf(
    Color(0xFFF2A516) to Color(0xFF1C2740),
    Color(0xFF1F2A44) to Color.White,
    Color(0xFFE1F4EA) to Color(0xFF157A4A),
    Color(0xFFFDECEB) to Color(0xFFCF3F36),
)

@Composable
fun Avatar(initials: String, color: Int, size: Dp = 40.dp) {
    val (bg, fg) = avatarColors[color % avatarColors.size]
    Box(
        Modifier.size(size).clip(CircleShape).border(2.dp, cb().surface, CircleShape).background(bg),
        contentAlignment = Alignment.Center,
    ) { T(initials, if (size > 44.dp) CbType.Title else CbType.Caption, fg) }
}

@Composable
fun AvatarStack(people: List<Pair<String, Int>>, size: Dp = 40.dp) {
    Row {
        people.forEachIndexed { i, (ini, col) ->
            Box(Modifier.offset(x = (-10 * i).dp)) { Avatar(ini, col, size) }
        }
    }
}

enum class ChipKind { Success, Warning, Neutral, Error }

@Composable
fun StatusChip(text: String, kind: ChipKind) {
    val c = cb()
    val (bg, fg) = when (kind) {
        ChipKind.Success -> c.successSoft to c.success
        ChipKind.Warning -> c.accentSoft to c.text
        ChipKind.Neutral -> c.bg to c.textSecondary
        ChipKind.Error -> c.errorSoft to c.error
    }
    T(text, CbType.Caption, fg, Modifier.clip(RoundedCornerShape(50)).background(bg).padding(horizontal = 10.dp, vertical = 4.dp), maxLines = 1)
}

@Composable
fun Pill(text: String, selected: Boolean, onClick: () -> Unit, enabled: Boolean = true, modifier: Modifier = Modifier) {
    val c = cb()
    val bg = when { selected -> c.primary; !enabled -> c.border; else -> c.surface }
    val fg = when { selected -> c.onPrimary; !enabled -> c.textSecondary; else -> c.text }
    T(
        text, CbType.Title, fg,
        modifier.clip(RoundedCornerShape(50)).background(bg).clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 9.dp),
        strike = !enabled, maxLines = 1,
    )
}

@Composable
fun Stepper(qty: Int, onMinus: () -> Unit, onPlus: () -> Unit, compact: Boolean = false) {
    val c = cb()
    Row(
        Modifier.clip(RoundedCornerShape(12.dp)).border(1.dp, c.border, RoundedCornerShape(12.dp)).background(c.surface)
            .padding(horizontal = 4.dp, vertical = if (compact) 0.dp else 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onMinus), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Remove, "Less", tint = c.text, modifier = Modifier.size(18.dp)) }
        T("$qty", CbType.Title, modifier = Modifier.widthIn(min = 18.dp), align = TextAlign.Center)
        Box(Modifier.size(34.dp).clip(CircleShape).clickable(onClick = onPlus), contentAlignment = Alignment.Center) { Icon(Icons.Filled.Add, "More", tint = c.text, modifier = Modifier.size(18.dp)) }
    }
}

@Composable
fun AddFab(onClick: () -> Unit) {
    val c = cb()
    val src = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val scale by androidx.compose.animation.core.animateFloatAsState(if (pressed) 0.85f else 1f, label = "fab")
    Box(
        Modifier.size(34.dp).scale(scale).shadow(4.dp, CircleShape).clip(CircleShape).background(c.surface).clickable(interactionSource = src, indication = androidx.compose.material3.ripple(), onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(Icons.Filled.Add, "Add", tint = c.text, modifier = Modifier.size(20.dp)) }
}

@Composable
fun SectionHeader(title: String, action: String? = null, onAction: () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        T(title, CbType.DisplayS.copy(fontSize = CbType.Title.fontSize * 1.15f), modifier = Modifier.weight(1f))
        if (action != null) T(action, CbType.Title, cb().link, Modifier.clickable(onClick = onAction))
    }
}

@Composable
fun KV(k: String, v: String, big: Boolean = false, vColor: Color = cb().text) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        T(k, if (big) CbType.Title else CbType.BodyS, if (big) cb().text else cb().textSecondary, Modifier.weight(1f))
        T(v, if (big) CbType.Title.copy(fontSize = CbType.Title.fontSize * 1.1f) else CbType.Title.copy(fontSize = CbType.BodyS.fontSize), vColor)
    }
}

@Composable
fun Radio(on: Boolean) {
    val c = cb()
    Box(
        Modifier.size(22.dp).clip(CircleShape).then(
            if (on) Modifier.background(c.primary) else Modifier.border(2.dp, c.border, CircleShape)
        ),
        contentAlignment = Alignment.Center,
    ) { if (on) Box(Modifier.size(8.dp).clip(CircleShape).background(Color.White)) }
}

@Composable
fun Check(on: Boolean) {
    val c = cb()
    Box(
        Modifier.size(22.dp).clip(RoundedCornerShape(6.dp)).then(
            if (on) Modifier.background(c.primary) else Modifier.border(2.dp, c.border, RoundedCornerShape(6.dp))
        ),
        contentAlignment = Alignment.Center,
    ) { if (on) T("✓", CbType.Caption, Color.White) }
}

@Composable
fun HeroIcon(icon: ImageVector, bg: Color, tint: Color, size: Dp = 96.dp) {
    Box(Modifier.size(size).clip(CircleShape).background(bg), contentAlignment = Alignment.Center) {
        Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.45f))
    }
}

@Composable
fun EmptyState(icon: ImageVector, title: String, body: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    val c = cb()
    Column(modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        HeroIcon(icon, c.accentSoft, c.accent, 110.dp)
        Spacer(Modifier.height(6.dp))
        T(title, CbType.DisplayS, align = TextAlign.Center)
        T(body, CbType.Body, c.textSecondary, align = TextAlign.Center)
        if (action != null) { Spacer(Modifier.height(8.dp)); action() }
    }
}

@Composable
fun Progress(frac: Float, color: Color = cb().success) {
    val c = cb()
    Box(Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)).background(c.bg)) {
        Box(Modifier.fillMaxWidth(frac.coerceIn(0f, 1f)).height(8.dp).clip(RoundedCornerShape(4.dp)).background(color))
    }
}

@Composable
fun Note(icon: ImageVector, text: String, color: Color = cb().textSecondary) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        T(text, CbType.BodyS, color, Modifier.weight(1f))
    }
}

@Composable
fun SoftBanner(bg: Color, content: @Composable RowScope.() -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(bg).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), content = content,
    )
}

fun Modifier.clickableNoIndication(onClick: () -> Unit): Modifier = this.clickable(onClick = onClick)

@Suppress("unused")
val outline = BorderStroke(1.dp, Color(0xFFE6E8EE))
