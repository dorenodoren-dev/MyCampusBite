package kz.campusbite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kz.campusbite.app.data.AlertKind
import kz.campusbite.app.data.AppViewModel
import kz.campusbite.app.data.Catalog
import kz.campusbite.app.data.Order
import kz.campusbite.app.data.OrderStatus
import kz.campusbite.app.data.tg
import kz.campusbite.app.ui.Avatar
import kz.campusbite.app.ui.AvatarStack
import kz.campusbite.app.ui.BtnKind
import kz.campusbite.app.ui.CbButton
import kz.campusbite.app.ui.CbCard
import kz.campusbite.app.ui.ChipKind
import kz.campusbite.app.ui.EmptyState
import kz.campusbite.app.ui.HeroIcon
import kz.campusbite.app.ui.IconBox
import kz.campusbite.app.ui.KV
import kz.campusbite.app.ui.ListGroup
import kz.campusbite.app.ui.MealImage
import kz.campusbite.app.ui.Note
import kz.campusbite.app.ui.Pill
import kz.campusbite.app.ui.QrCode
import kz.campusbite.app.ui.RowItem
import kz.campusbite.app.ui.Screen
import kz.campusbite.app.ui.Sep
import kz.campusbite.app.ui.StatusChip
import kz.campusbite.app.ui.T
import kz.campusbite.app.ui.cb
import kz.campusbite.app.ui.theme.CbType

private fun chipFor(o: Order): Pair<String, ChipKind> = when (o.status) {
    OrderStatus.RECEIVED, OrderStatus.COOKING -> o.status.label to ChipKind.Warning
    OrderStatus.READY -> (if (o.delivery) "On the way" else "Ready") to ChipKind.Success
    OrderStatus.PICKED_UP -> (if (o.delivery) "Delivered" else "Picked up") to ChipKind.Neutral
    OrderStatus.CANCELLED -> "Cancelled" to ChipKind.Error
}

@Composable
private fun OrderRow(o: Order, onClick: () -> Unit) {
    val c = cb()
    val ct = Catalog.canteen(o.canteenId)
    RowItem(
        "#${o.id}, " + (o.groupName?.let { "Group · $it" } ?: ct?.name ?: ""),
        "${o.itemCount} items · ${tg(o.total)} · " + (if (o.active) "pickup ${o.pickup}" else o.date),
        leading = {
            if (o.groupName != null) AvatarStack(o.shares.take(2).map { it.initials to it.color }, 30.dp)
            else MealImage(o.lines.first().meal, Modifier.size(44.dp), 10.dp)
        },
        trailing = { val (t, k) = chipFor(o); StatusChip(t, k) },
        onClick = onClick, subColor = c.textSecondary,
    )
}

@Composable
fun OrdersScreen(vm: AppViewModel, onOrder: (Order) -> Unit, onHome: () -> Unit) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    val active = vm.orders.filter { it.active }
    val past = vm.orders.filter { !it.active }
    Screen("Orders") {
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(cb().border).padding(4.dp)) {
            listOf("Active (${active.size})", "Past (${past.size})").forEachIndexed { i, s ->
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(if (tab == i) cb().surface else cb().border).clickable { tab = i }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) { T(s, CbType.Title, if (tab == i) cb().text else cb().textSecondary) }
            }
        }
        val list = if (tab == 0) active else past
        if (list.isEmpty()) {
            EmptyState(Icons.Outlined.ReceiptLong, if (tab == 0) "No active orders" else "No past orders", "Order before the break and skip the queue. Your orders appear here.") {
                CbButton("Order something", onHome, BtnKind.Accent)
            }
        } else ListGroup {
            list.forEachIndexed { i, o -> OrderRow(o) { onOrder(o) }; if (i < list.lastIndex) Sep() }
        }
    }
}

@Composable
fun TrackingScreen(vm: AppViewModel, orderId: Int, onBack: () -> Unit, onQr: () -> Unit, onRate: () -> Unit, onHelp: () -> Unit) {
    val c = cb()
    val o = vm.order(orderId) ?: return
    val ct = Catalog.canteen(o.canteenId)
    var askCancel by remember { mutableStateOf(false) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val steps = listOf(
        Triple(OrderStatus.RECEIVED, "Order received", "Paid at ${o.placedAt}"),
        Triple(OrderStatus.COOKING, "Cooking", "The kitchen is preparing your meal"),
        if (o.delivery) Triple(OrderStatus.READY, "Courier on the way", "Erlan · about 15 min") else Triple(OrderStatus.READY, "Ready for pickup", "${ct?.name}, ${ct?.counter}"),
        Triple(OrderStatus.PICKED_UP, if (o.delivery) "Delivered" else "Picked up", "Enjoy your meal"),
    )
    val cur = steps.indexOfFirst { it.first == o.status }
    Screen("Order #${o.id}", onBack, footer = {
        when (o.status) {
            OrderStatus.RECEIVED -> { if (!o.delivery) CbButton("Show pickup QR", onQr, BtnKind.Primary); CbButton("Cancel order", { askCancel = true }, BtnKind.Danger) }
            OrderStatus.COOKING -> if (!o.delivery) CbButton("Show pickup QR", onQr, BtnKind.Primary) else CbButton("Call the restaurant", { callNumber(ctx) }, BtnKind.Secondary)
            OrderStatus.READY -> if (o.delivery) {
                CbButton("Call the courier", { callNumber(ctx) }, BtnKind.Accent); CbButton("I got my order", { vm.markPickedUp(o.id) }, BtnKind.Secondary)
            } else { CbButton("Show pickup QR", onQr, BtnKind.Accent); CbButton("I’ve picked it up", { vm.markPickedUp(o.id) }, BtnKind.Secondary) }
            OrderStatus.PICKED_UP -> CbButton(if (o.rating == null) "Rate your meal" else "You rated ${o.rating} ★", onRate, BtnKind.Accent, enabled = o.rating == null)
            OrderStatus.CANCELLED -> CbButton("Back to orders", onBack, BtnKind.Secondary)
        }
    }) {
        CbCard {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                MealImage(o.lines.first().meal, Modifier.size(52.dp), 12.dp)
                Column(Modifier.weight(1f)) {
                    T("${ct?.name}, ${ct?.counter}", CbType.Title)
                    T(when { o.groupName != null -> "Group order · ${o.groupName}"; o.delivery -> "Delivery to {0}".replace("{0}", o.address ?: ""); else -> "Pickup at ${o.pickup}" }, CbType.BodyS, c.textSecondary)
                }
                val (t, k) = when (o.status) {
                    OrderStatus.RECEIVED -> "About ${(ct?.minutes ?: 10) + 3} min" to ChipKind.Warning
                    OrderStatus.COOKING -> "About ${ct?.minutes ?: 10} min" to ChipKind.Warning
                    else -> chipFor(o)
                }
                StatusChip(t, k)
            }
        }
        if (o.status == OrderStatus.CANCELLED) {
            CbCard(bg = c.errorSoft) { T("This order was cancelled. ${tg(o.total)} returns to ${o.payment} within 1–3 days.", CbType.BodyS, c.error) }
        } else {
            CbCard(spacing = 0.dp) {
                steps.forEachIndexed { i, (_, title, sub) ->
                    val done = i < cur || o.status == OrderStatus.PICKED_UP
                    val now = i == cur && o.status != OrderStatus.PICKED_UP
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.size(24.dp).clip(CircleShape).then(
                                    when {
                                        done -> Modifier.background(c.success)
                                        now -> Modifier.border(3.dp, c.accent, CircleShape)
                                        else -> Modifier.border(2.dp, c.border, CircleShape)
                                    }
                                ),
                                contentAlignment = Alignment.Center,
                            ) { if (done) T("✓", CbType.Caption, androidx.compose.ui.graphics.Color.White) }
                            if (i < steps.lastIndex) Box(Modifier.size(width = 2.dp, height = 28.dp).background(if (done) c.success else c.border))
                        }
                        Column(Modifier.padding(bottom = 10.dp)) {
                            T(title, CbType.Title, if (done || now) c.text else c.textSecondary)
                            T(sub, CbType.BodyS, c.textSecondary)
                        }
                    }
                }
            }
        }
        if (o.delivery && o.status == OrderStatus.READY) {
            CbCard(bg = c.primary) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Avatar("EB", 0, 46.dp)
                    Column(Modifier.weight(1f)) {
                        T("Erlan, courier", CbType.Title, androidx.compose.ui.graphics.Color.White)
                        T("Bicycle · about 15 min away", CbType.BodyS, androidx.compose.ui.graphics.Color(0xFFFFF2D4))
                    }
                }
                kz.campusbite.app.ui.Progress(0.6f, c.accent)
            }
        }
        CbCard(spacing = 6.dp) {
            T("Your order", CbType.Title)
            o.lines.forEach { l -> KV("${l.meal.name} × ${l.qty}", tg(l.total)) }
            if (o.discount > 0) KV("Promo", tg(-o.discount), vColor = c.success)
            if (o.bonusUsed > 0) KV("Bonus points", tg(-o.bonusUsed), vColor = c.success)
            if (o.deliveryFee > 0) KV("Delivery fee", tg(o.deliveryFee))
            KV("Paid", tg(o.total), big = true)
        }
        if (o.shares.isNotEmpty()) {
            CbCard(spacing = 8.dp) {
                T("Who paid", CbType.Title)
                o.shares.forEach { s ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Avatar(s.initials, s.color, 32.dp); T(s.name, CbType.Body, modifier = Modifier.weight(1f)); T(tg(s.amount), CbType.Title)
                    }
                }
            }
        }
        T("Problem with the order?", CbType.Title, c.link, Modifier.clickable(onClick = onHelp))
    }
    if (askCancel) AlertDialog(
        onDismissRequest = { askCancel = false },
        icon = { Icon(Icons.Outlined.Warning, null, tint = c.error) },
        title = { T("Cancel order #${o.id}?", CbType.DisplayS) },
        text = { T("The kitchen has not started yet. ${tg(o.total)} will return to ${o.payment} within 1–3 days.", CbType.Body, c.textSecondary) },
        confirmButton = { TextButton({ vm.cancelOrder(o.id); askCancel = false }) { T("Cancel order", CbType.Title, c.error) } },
        dismissButton = { TextButton({ askCancel = false }) { T("Keep order", CbType.Title) } },
        containerColor = c.surface,
    )
}

@Composable
fun PickupQrScreen(vm: AppViewModel, orderId: Int, onBack: () -> Unit) {
    val c = cb()
    val o = vm.order(orderId) ?: return
    val ct = Catalog.canteen(o.canteenId)
    Screen("Pickup QR", onBack, backIcon = Icons.Filled.Close, footer = {
        if (o.status == OrderStatus.READY) CbButton("I’ve picked it up", { vm.markPickedUp(o.id); onBack() }, BtnKind.Accent)
    }) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Spacer(Modifier.height(16.dp))
            T("Order #${o.id}", CbType.DisplayL)
            T("Show this code at ${ct?.name}, ${ct?.counter}", CbType.Body, c.textSecondary, align = TextAlign.Center)
            QrCode("campusbite:order:${o.id}", 230.dp)
            T("Code ${o.id}-${(o.id * 7) % 100}", CbType.Title)
            val (t, k) = chipFor(o); StatusChip(t, k)
            Note(Icons.Outlined.Info, "Turn the screen brightness up if the scanner can’t read the code.")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RateScreen(vm: AppViewModel, orderId: Int, onBack: () -> Unit, onDone: () -> Unit) {
    val c = cb()
    val o = vm.order(orderId) ?: return
    var stars by rememberSaveable { mutableIntStateOf(0) }
    var tags by remember { mutableStateOf(setOf<String>()) }
    var comment by rememberSaveable { mutableStateOf("") }
    val words = listOf("", "Very bad", "Bad", "Okay", "Good", "Excellent!")
    Screen("Rate meal", onBack, footer = { CbButton("Send", { vm.rate(o.id, stars); onDone() }, BtnKind.Accent, enabled = stars > 0) }) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MealImage(o.lines.first().meal, Modifier.size(84.dp), 20.dp)
            T("How was ${o.lines.first().meal.name}?", CbType.DisplayS, align = TextAlign.Center)
            T("#${o.id}, ${Catalog.canteen(o.canteenId)?.name}", CbType.BodyS, c.textSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..5).forEach { i ->
                    Icon(if (i <= stars) Icons.Filled.Star else Icons.Filled.StarBorder, "$i stars", tint = if (i <= stars) c.accent else c.border,
                        modifier = Modifier.size(44.dp).clip(CircleShape).clickable { stars = i })
                }
            }
            T(words[stars], CbType.Title, c.textSecondary)
        }
        if (stars > 0) {
            T(if (stars >= 4) "What did you like?" else "What went wrong?", CbType.Title)
            val opts = if (stars >= 4) listOf("Tasty", "Hot", "Big portion", "Fast", "Good price") else listOf("Cold", "Late", "Small portion", "Wrong item", "Not tasty")
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                opts.forEach { t -> Pill(t, t in tags, { tags = if (t in tags) tags - t else tags + t }) }
            }
            CbField(comment, { comment = it }, "Tell the canteen more (optional)", singleLine = false)
        }
    }
}

@Composable
fun ThanksScreen(onHome: () -> Unit) {
    val c = cb()
    Screen(footer = { CbButton("Back to home", onHome, BtnKind.Primary) }) {
        Spacer(Modifier.height(90.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroIcon(Icons.Outlined.Favorite, c.accentSoft, c.accent)
            T("Thank you!", CbType.DisplayL)
            T("Your rating helps the canteen cook better. You got +10 bonus points.", CbType.Body, c.textSecondary, align = TextAlign.Center)
        }
    }
}

@Composable
fun ReceiptScreen(vm: AppViewModel, orderId: Int, onBack: () -> Unit, onRepeat: () -> Unit, onHelp: () -> Unit) {
    val c = cb()
    val o = vm.order(orderId) ?: return
    val ct = Catalog.canteen(o.canteenId)
    Screen("Receipt #${o.id}", onBack, footer = {
        CbButton("Repeat order", { if (vm.repeat(o)) onRepeat() }, BtnKind.Primary)
    }) {
        ListGroup {
            RowItem(if (o.groupName != null) "Group order · ${o.shares.size} people" else ct?.name ?: "", "${ct?.name} · ${o.date}, ${o.pickup}",
                leading = { MealImage(o.lines.first().meal, Modifier.size(48.dp), 12.dp) },
                trailing = { val (t, k) = chipFor(o); StatusChip(t, k) })
        }
        if (o.shares.isNotEmpty()) {
            ListGroup {
                o.shares.forEachIndexed { i, s ->
                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Avatar(s.initials, s.color, 34.dp); T(s.name, CbType.Title, modifier = Modifier.weight(1f)); StatusChip("Paid ${tg(s.amount)}", ChipKind.Success)
                        }
                        s.lines.forEach { l -> Row(Modifier.padding(start = 44.dp)) { T("${l.meal.name} × ${l.qty}", CbType.BodyS, c.textSecondary, Modifier.weight(1f)); T(tg(l.total), CbType.BodyS) } }
                    }
                    if (i < o.shares.lastIndex) Sep()
                }
            }
        }
        CbCard(spacing = 8.dp) {
            o.lines.forEach { l -> KV("${l.meal.name}${if (l.large) " (large)" else ""} × ${l.qty}", tg(l.total)) }
            Sep()
            KV("Subtotal", tg(o.subtotal))
            if (o.discount > 0) KV("Promo", tg(-o.discount), vColor = c.success)
            if (o.bonusUsed > 0) KV("Bonus points", tg(-o.bonusUsed), vColor = c.success)
            KV("Paid with", o.payment)
            KV("Total", tg(o.total), big = true)
        }
        if (o.rating != null) Note(Icons.Filled.Star, "You rated this order ${o.rating} of 5", c.accent)
        T("Report a problem", CbType.Title, c.link, Modifier.clickable(onClick = onHelp))
    }
}

@Composable
fun AlertsScreen(vm: AppViewModel) {
    val c = cb()
    LaunchedEffect(Unit) { kotlinx.coroutines.delay(1500); vm.markAlertsRead() }
    Screen("Alerts") {
        if (vm.alerts.isEmpty()) EmptyState(Icons.Outlined.NotificationsNone, "No alerts yet", "Order updates and canteen news will appear here.")
        else ListGroup {
            vm.alerts.forEachIndexed { i, a ->
                val icon = when (a.kind) { AlertKind.ORDER -> Icons.Outlined.Restaurant; AlertKind.PROMO -> Icons.Outlined.Campaign; AlertKind.GROUP -> Icons.Outlined.Groups; AlertKind.INFO -> Icons.Outlined.Info }
                RowItem(a.title, a.body + " · " + a.time,
                    leading = { IconBox(icon, if (a.read) c.bg else c.accentSoft) },
                    trailing = { if (!a.read) Box(Modifier.size(10.dp).clip(CircleShape).background(c.accent)) })
                if (i < vm.alerts.lastIndex) Sep()
            }
        }
    }
}

@Suppress("unused") private val keepHelp = Icons.Outlined.HelpOutline
@Suppress("unused") private val keepPill: @Composable () -> Unit = { Pill("", false, {}) }


fun callNumber(ctx: android.content.Context) {
    runCatching { ctx.startActivity(android.content.Intent(android.content.Intent.ACTION_DIAL, android.net.Uri.parse("tel:+77000000000"))) }
}
