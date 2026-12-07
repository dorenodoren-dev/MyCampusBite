package kz.campusbite.app.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kz.campusbite.app.data.AppViewModel
import kz.campusbite.app.data.Catalog
import kz.campusbite.app.data.GroupStage
import kz.campusbite.app.data.Member
import kz.campusbite.app.data.MemberStatus
import kz.campusbite.app.data.SplitMode
import kz.campusbite.app.data.tg
import kz.campusbite.app.ui.Avatar
import kz.campusbite.app.ui.AvatarStack
import kz.campusbite.app.ui.BtnKind
import kz.campusbite.app.ui.CbButton
import kz.campusbite.app.ui.CbCard
import kz.campusbite.app.ui.ChipKind
import kz.campusbite.app.ui.FoodImage
import kz.campusbite.app.ui.HeroIcon
import kz.campusbite.app.ui.IconBox
import kz.campusbite.app.ui.IconCircle
import kz.campusbite.app.ui.KV
import kz.campusbite.app.ui.ListGroup
import kz.campusbite.app.ui.Note
import kz.campusbite.app.ui.Pill
import kz.campusbite.app.ui.Progress
import kz.campusbite.app.ui.QrCode
import kz.campusbite.app.ui.Radio
import kz.campusbite.app.ui.RowItem
import kz.campusbite.app.ui.Screen
import kz.campusbite.app.ui.Sep
import kz.campusbite.app.ui.SoftBanner
import kz.campusbite.app.ui.StatusChip
import kz.campusbite.app.ui.Stepper
import kz.campusbite.app.ui.T
import kz.campusbite.app.ui.cb
import kz.campusbite.app.ui.theme.CbType

private fun statusChip(m: Member): Pair<String, ChipKind> = when (m.status) {
    MemberStatus.INVITED -> "Invited" to ChipKind.Warning
    MemberStatus.CHOOSING -> "Choosing…" to ChipKind.Neutral
    MemberStatus.READY -> "Ready" to ChipKind.Success
    MemberStatus.LEFT -> "Left" to ChipKind.Error
}

@Composable
fun GroupIntroScreen(vm: AppViewModel, onBack: () -> Unit, onStart: () -> Unit, onOpen: () -> Unit, onJoin: () -> Unit = {}) {
    val c = cb()
    val g = vm.group
    Screen("Group order", onBack, backIcon = Icons.Filled.Close, footer = {
        if (g != null && g.stage != GroupStage.DONE) CbButton("Open “${g.name}”", onOpen, BtnKind.Primary)
        CbButton("Start group order", onStart, BtnKind.Accent)
    }) {
        CbCard(padding = 22.dp, spacing = 12.dp) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                AvatarStack(listOf("KT" to 0, "AS" to 2, "DN" to 1, "MB" to 3), 54.dp)
                T("Order lunch together", CbType.DisplayS, align = TextAlign.Center)
                T("Everyone picks their own meal. You get one order, one pickup time and a fair split of the bill.", CbType.Body, c.textSecondary, align = TextAlign.Center)
            }
        }
        ListGroup {
            listOf(
                Triple("1", "Invite friends", "Share a link or a QR code. Up to 8 people."),
                Triple("2", "Everyone adds a meal", "The group cart updates live for all."),
                Triple("3", "Split and pay", "Each pays for own meal, or split equally."),
            ).forEachIndexed { i, (n, t, s) ->
                RowItem(t, s, leading = {
                    Box(Modifier.size(34.dp).clip(CircleShape).background(c.accentSoft), contentAlignment = Alignment.Center) { T(n, CbType.Title) }
                }, trailing = null)
                if (i < 2) Sep()
            }
        }
        SoftBanner(c.successSoft) {
            Icon(Icons.Outlined.Stars, null, tint = c.success)
            T("Groups of 4 or more pay no service fee and earn +20 bonus points.", CbType.BodyS, c.success, Modifier.weight(1f))
        }
        ListGroup { RowItem("Got an invite from a friend?", "Open the link or join with a code", leading = { IconBox(Icons.Outlined.PersonAdd, c.accentSoft) }, onClick = onJoin) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GroupSetupScreen(vm: AppViewModel, onBack: () -> Unit, onCreated: () -> Unit) {
    val c = cb()
    var name by rememberSaveable { mutableStateOf("${vm.studentGroup} lunch") }
    var canteenId by rememberSaveable { mutableStateOf(vm.cartCanteenId ?: vm.mainCanteen.id) }
    val slots = remember { vm.slots() }
    var slot by rememberSaveable { mutableStateOf(slots[1].first) }
    var split by rememberSaveable { mutableStateOf(SplitMode.OWN) }
    var pickCanteen by remember { mutableStateOf(false) }
    val ct = Catalog.canteen(canteenId) ?: vm.mainCanteen
    Screen("New group order", onBack, footer = {
        CbButton("Create and invite friends", { vm.startGroup(name.trim(), canteenId, slot, split); onCreated() }, BtnKind.Primary, enabled = name.isNotBlank())
    }) {
        T("Group name", CbType.Title)
        CbField(name, { if (it.length <= 30) name = it }, "e.g. IT1-2412 lunch")
        T("Canteen", CbType.Title)
        ListGroup {
            RowItem("${ct.name}, ${ct.counter}", "${ct.place} · ★ ${ct.rating}", leading = { FoodImage(ct.cover, Modifier.size(44.dp), 12.dp) }, onClick = { pickCanteen = !pickCanteen })
            if (pickCanteen) vm.canteens.filter { it.id != canteenId }.forEach { o ->
                Sep(); RowItem(o.name, o.place, leading = { FoodImage(o.cover, Modifier.size(44.dp), 12.dp) }, trailing = null, onClick = { canteenId = o.id; pickCanteen = false })
            }
        }
        T("Pickup time, today", CbType.Title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slots.forEach { (s, full) -> Pill(s, slot == s, { slot = s }, enabled = !full) }
        }
        T("Who pays", CbType.Title)
        ListGroup {
            SplitMode.entries.forEachIndexed { i, m ->
                RowItem(m.label, m.sub, leading = { Radio(split == m) }, trailing = null, onClick = { split = m })
                if (i < SplitMode.entries.lastIndex) Sep()
            }
        }
        val closes = runCatching { java.time.LocalTime.parse(slot).minusMinutes(15).toString() }.getOrDefault(slot)
        Note(Icons.Outlined.Info, "The cart closes at $closes, 15 minutes before pickup.")
    }
}

private fun copy(ctx: Context, text: String) {
    val cm = ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText("CampusBite group link", text))
    Toast.makeText(ctx, kz.campusbite.app.ui.tr("Link copied"), Toast.LENGTH_SHORT).show()
}

private fun share(ctx: Context, title: String, text: String) {
    val i = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, kz.campusbite.app.ui.tr(text))
    ctx.startActivity(Intent.createChooser(i, kz.campusbite.app.ui.tr(title)))
}

@Composable
fun GroupInviteScreen(vm: AppViewModel, onBack: () -> Unit, onCart: () -> Unit) {
    val c = cb()
    val ctx = LocalContext.current
    val g = vm.group ?: return
    val ct = Catalog.canteen(g.canteenId)
    val msg = "Join my group order “${g.name}” in CampusBite: ${ct?.name}, pickup ${g.pickup}. Add your meal before ${g.closesAt}: ${g.link}"
    val joined = g.members.count { it.status != MemberStatus.INVITED && it.status != MemberStatus.LEFT }
    Screen("Invite friends", onBack, footer = {
        CbButton("Open group cart", onCart, BtnKind.Primary, "$joined of ${g.members.size} joined")
    }) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            QrCode(g.link, 160.dp)
            T("Friends scan this to join", CbType.Caption, c.textSecondary)
        }
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surface).padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            T(g.link.removePrefix("https://"), CbType.Body, modifier = Modifier.weight(1f))
            Row(
                Modifier.clip(RoundedCornerShape(10.dp)).background(c.accentSoft).clickable { copy(ctx, g.link) }.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) { Icon(Icons.Outlined.ContentCopy, null, tint = c.text, modifier = Modifier.size(16.dp)); T("Copy", CbType.Caption) }
        }
        CbButton("Share invite", { share(ctx, "Invite to group order", msg) }, BtnKind.Secondary, icon = Icons.Outlined.Share)
        T("From your group ${vm.studentGroup}", CbType.Title)
        ListGroup {
            val friends = g.members.filter { !it.isYou }
            friends.forEachIndexed { i, m ->
                val (t, k) = statusChip(m)
                RowItem(m.name, when (m.status) {
                    MemberStatus.INVITED -> "Invite sent in Telegram"
                    MemberStatus.CHOOSING -> "Joined, choosing a meal"
                    MemberStatus.READY -> "Joined, ${m.lines.sumOf { it.qty }} item(s)"
                    MemberStatus.LEFT -> "Left the group"
                }, leading = { Avatar(m.initials, m.color) }, trailing = { StatusChip(t, k) })
                if (i < friends.lastIndex) Sep()
            }
        }
    }
}

@Composable
fun GroupCartScreen(vm: AppViewModel, onBack: () -> Unit, onInvite: () -> Unit, onMenu: () -> Unit, onReview: () -> Unit, onLeft: () -> Unit, onTimeUp: () -> Unit = {}) {
    val c = cb()
    val g = vm.group ?: return
    var askLeave by remember { mutableStateOf(false) }
    var askLock by remember { mutableStateOf(false) }
    val ready = g.members.count { it.status == MemberStatus.READY }
    val counted = g.members.count { it.status != MemberStatus.LEFT }
    val notReady = g.members.filter { !it.isYou && (it.status == MemberStatus.CHOOSING || it.status == MemberStatus.INVITED) }
    val you = g.members.first { it.isYou }
    Screen(g.name, onBack, right = { IconCircle(Icons.Outlined.PersonAdd, "Invite", onInvite) }, footer = {
        CbButton("Review and lock cart", { if (notReady.isNotEmpty()) { onTimeUp() } else { onReview() } }, BtnKind.Primary, tg(g.total), enabled = you.lines.isNotEmpty())
    }, footerNote = if (you.lines.isEmpty()) "Add your own meal first" else "You can lock the cart even if someone is still choosing.") {
        CbCard(spacing = 8.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("$ready of $counted ready", CbType.Title, modifier = Modifier.weight(1f))
                StatusChip("Closes at ${g.closesAt}", ChipKind.Warning)
            }
            Progress(if (counted == 0) 0f else ready.toFloat() / counted)
            T("${Catalog.canteen(g.canteenId)?.name} · pickup ${g.pickup} · ${g.split.label.lowercase()}", CbType.BodyS, c.textSecondary)
        }
        ListGroup {
            g.members.filter { it.status != MemberStatus.LEFT }.forEachIndexed { i, m ->
                if (i > 0) Sep()
                Column(Modifier.padding(horizontal = 14.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Avatar(m.initials, m.color)
                        T(m.name, CbType.Title, modifier = Modifier.weight(1f))
                        if (!m.isYou && m.status == MemberStatus.CHOOSING) {
                            T("Remind", CbType.Caption, c.text, Modifier.clip(RoundedCornerShape(50)).background(c.accentSoft).clickable { vm.remind(m.id) }.padding(horizontal = 10.dp, vertical = 4.dp))
                        }
                        val (t, k) = statusChip(m); StatusChip(t, k)
                    }
                    if (m.isYou) {
                        m.lines.forEach { l ->
                            Row(Modifier.padding(start = 50.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) { T(l.meal.name, CbType.Body); T(tg(l.total), CbType.BodyS, c.textSecondary) }
                                Stepper(l.qty, { vm.changeGroupQty(l, -1) }, { vm.changeGroupQty(l, 1) }, compact = true)
                            }
                        }
                        T(if (m.lines.isEmpty()) "+ Choose your meal" else "+ Add more", CbType.Title, c.link, Modifier.padding(start = 50.dp).clickable(onClick = onMenu))
                    } else {
                        if (m.lines.isEmpty()) T(if (m.status == MemberStatus.INVITED) "Hasn’t opened the link yet" else "Still choosing…", CbType.BodyS, c.textSecondary, Modifier.padding(start = 50.dp))
                        m.lines.forEach { l ->
                            Row(Modifier.padding(start = 50.dp)) {
                                T("${l.meal.name}${if (l.large) ", large" else ""} × ${l.qty}", CbType.BodyS, c.textSecondary, Modifier.weight(1f))
                                T(tg(l.total), CbType.BodyS)
                            }
                        }
                    }
                }
            }
        }
        CbCard { KV("So far, ${g.active.sumOf { m -> m.lines.sumOf { it.qty } }} items", tg(g.total), big = true) }
        T("Leave and delete group order", CbType.Title, c.error, Modifier.clickable { askLeave = true })
    }
    if (askLock) AlertDialog(
        onDismissRequest = { askLock = false },
        title = { T("${notReady.joinToString { it.name.substringBefore(" ") }} didn’t add a meal", CbType.DisplayS) },
        text = { T("You can order without them now, or wait a bit and remind them. Pickup time stays ${g.pickup}.", CbType.Body, c.textSecondary) },
        confirmButton = { TextButton({ askLock = false; vm.dropNotReady(); onReview() }) { T("Order without them", CbType.Title, c.error) } },
        dismissButton = { TextButton({ askLock = false; notReady.forEach { vm.remind(it.id) } }) { T("Remind and wait", CbType.Title) } },
        containerColor = c.surface,
    )
    if (askLeave) AlertDialog(
        onDismissRequest = { askLeave = false },
        title = { T("Delete “${g.name}”?", CbType.DisplayS) },
        text = { T("Friends will see that the group order was cancelled. Nobody is charged.", CbType.Body, c.textSecondary) },
        confirmButton = { TextButton({ askLeave = false; vm.leaveGroup(); onLeft() }) { T("Delete", CbType.Title, c.error) } },
        dismissButton = { TextButton({ askLeave = false }) { T("Stay", CbType.Title) } },
        containerColor = c.surface,
    )
}

@Composable
fun GroupReviewScreen(vm: AppViewModel, onBack: () -> Unit, onPaying: () -> Unit) {
    val c = cb()
    val g = vm.group ?: return
    val ct = Catalog.canteen(g.canteenId)
    val you = g.members.first { it.isYou }
    val people = g.active
    val free = people.size >= 4
    Screen("Review group order", onBack, footer = {
        CbButton(if (g.split == SplitMode.HOST) "Pay for everyone" else "Pay my share, send requests", { vm.payGroup(); onPaying() }, BtnKind.Accent, tg(g.shareOf(you)))
    }, footerNote = if (g.split == SplitMode.HOST) "Friends don’t pay anything now." else "Friends get a Kaspi request. The kitchen starts when all have paid.") {
        ListGroup { RowItem("${ct?.name}, ${ct?.counter}", "Today, ${g.pickup} · one pickup for all", leading = { IconBox(Icons.Outlined.Place) }, trailing = null) }
        T("How to split", CbType.Title)
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.border).padding(4.dp)) {
            listOf(SplitMode.OWN to "Own meal", SplitMode.EQUAL to "Equally", SplitMode.HOST to "I pay all").forEach { (m, label) ->
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(11.dp)).background(if (g.split == m) c.surface else c.border).clickable { vm.setSplit(m) }.padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) { T(label, CbType.Caption, if (g.split == m) c.text else c.textSecondary) }
            }
        }
        ListGroup {
            people.forEachIndexed { i, m ->
                RowItem(m.name, "${m.lines.sumOf { it.qty }} item(s) · meals ${tg(m.total)}", leading = { Avatar(m.initials, m.color) }, trailing = { T(tg(g.shareOf(m)), CbType.Title) })
                if (i < people.lastIndex) Sep()
            }
        }
        CbCard(spacing = 8.dp) {
            KV("Meals", tg(g.total))
            Row(verticalAlignment = Alignment.CenterVertically) {
                T("Service fee", CbType.BodyS, c.textSecondary, Modifier.weight(1f))
                if (free) StatusChip("Free for groups", ChipKind.Success) else T("0 ₸", CbType.BodyS)
            }
            Sep()
            KV("Total", tg(g.total), big = true)
            if (free) T("Everyone earns +20 bonus points", CbType.BodyS, c.success)
        }
    }
}

@Composable
fun GroupPaymentsScreen(vm: AppViewModel, onBack: () -> Unit, onDone: (Int) -> Unit) {
    val c = cb()
    val g = vm.group ?: return
    LaunchedEffect(g.stage, g.orderId) { if (g.stage == GroupStage.DONE && g.orderId != null) onDone(g.orderId) }
    val people = g.active
    val paid = people.count { it.paid }
    val failed = people.firstOrNull { it.payFailed }
    var choice by rememberSaveable { mutableStateOf(0) }
    Screen("Payments", onBack, footer = {
        if (failed != null) CbButton("Continue", {
            when (choice) { 0 -> vm.coverFor(failed.id); 1 -> vm.removeAndContinue(failed.id); else -> vm.retryFor(failed.id) }
        }, BtnKind.Primary, if (choice == 0) tg(g.shareOf(failed)) else null)
        else CbButton("Waiting for friends…", {}, BtnKind.Secondary, enabled = false)
    }) {
        CbCard(spacing = 8.dp) {
            T("$paid of ${people.size} paid", CbType.DisplayS)
            Progress(if (people.isEmpty()) 0f else paid.toFloat() / people.size)
            T("The order goes to the kitchen when everyone pays.", CbType.BodyS, c.textSecondary)
        }
        ListGroup {
            people.forEachIndexed { i, m ->
                val (t, k) = when { m.paid -> "Paid" to ChipKind.Success; m.payFailed -> "Failed" to ChipKind.Error; else -> "Waiting" to ChipKind.Warning }
                RowItem(m.name, tg(g.shareOf(m)) + if (m.isYou) " · ${vm.payments.first().label}" else "", leading = { Avatar(m.initials, m.color) }, trailing = { StatusChip(t, k) })
                if (i < people.lastIndex) Sep()
            }
        }
        if (failed != null) {
            SoftBanner(c.errorSoft) {
                Icon(Icons.Outlined.ErrorOutline, null, tint = c.error)
                T("${failed.name.substringBefore(" ")}’s payment didn’t go through. Kaspi declined the card.", CbType.BodyS, c.error, Modifier.weight(1f))
            }
            ListGroup {
                listOf(
                    "Pay for ${failed.name.substringBefore(" ")}" to "${tg(g.shareOf(failed))} from your card, she can pay you back",
                    "Remove her meal" to "Order without it",
                    "Wait for her to retry" to "She gets one more request",
                ).forEachIndexed { i, (t, s) ->
                    RowItem(t, s, leading = { Radio(choice == i) }, trailing = null, onClick = { choice = i })
                    if (i < 2) Sep()
                }
            }
        }
    }
}

@Composable
fun GroupDoneScreen(vm: AppViewModel, orderId: Int, onTrack: () -> Unit, onHome: () -> Unit) {
    val c = cb()
    val o = vm.order(orderId) ?: return
    val ct = Catalog.canteen(o.canteenId)
    Screen(footer = {
        CbButton("Track order", onTrack, BtnKind.Primary)
        CbButton("Back to home", onHome, BtnKind.Secondary)
    }) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Spacer(Modifier.height(6.dp))
            HeroIcon(Icons.Outlined.Check, c.successSoft, c.success, 80.dp)
            T("Group order #${o.id} is confirmed", CbType.DisplayS, align = TextAlign.Center)
            T("${o.itemCount} meals, one pickup at ${o.pickup}. Any member can show this code.", CbType.Body, c.textSecondary, align = TextAlign.Center)
            QrCode("campusbite:order:${o.id}", 150.dp)
            T("Show at ${ct?.counter}", CbType.Caption, c.textSecondary)
        }
        CbCard(spacing = 8.dp) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                AvatarStack(o.shares.map { it.initials to it.color }, 34.dp)
                T("Everyone paid · ${tg(o.total)}", CbType.Title, modifier = Modifier.weight(1f))
            }
            if (o.bonusEarned > 0) KV("Bonus earned", "+${o.bonusEarned} pts each", vColor = c.success)
        }
    }
}


// ===================== friend's side =====================

@Composable
fun JoinGroupScreen(vm: AppViewModel, onBack: () -> Unit, onJoined: () -> Unit) {
    val c = cb()
    var code by rememberSaveable { mutableStateOf("7KQ2") }
    val ct = vm.mainCanteen
    val slot = remember { vm.slots()[1].first }
    val closes = runCatching { java.time.LocalTime.parse(slot).minusMinutes(15).toString() }.getOrDefault(slot)
    Screen("", onBack, backIcon = Icons.Filled.Close, footer = {
        CbButton("Join and choose a meal", { vm.joinAsFriend(code); onJoined() }, BtnKind.Accent, enabled = code.length == 4)
        CbButton("Not now", onBack, BtnKind.Secondary)
    }) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AvatarStack(listOf("AK" to 1, "DN" to 2, "MB" to 3), 54.dp)
            T("GROUP ORDER", CbType.Caption, c.textSecondary)
            T("Aidar invited you to “IT1-2412 lunch”", CbType.DisplayS, align = TextAlign.Center)
        }
        CbCard(spacing = 10.dp) {
            KV("Canteen", "${ct.name}, ${ct.counter}")
            KV("Pickup", "Today, $slot")
            KV("Add your meal until", closes)
            KV("Payment", "You pay for your meal")
            KV("Already joined", "3 people")
        }
        T("Invite code", CbType.Caption, c.textSecondary)
        CbField(code, { v -> code = v.uppercase().filter { it.isLetterOrDigit() }.take(4) }, "e.g. 7KQ2")
        Note(Icons.Outlined.Info, "You will not be charged until Aidar locks the cart.")
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FriendCartScreen(vm: AppViewModel, onBack: () -> Unit, onMenu: () -> Unit, onPay: () -> Unit, onLeft: () -> Unit, onDone: (Int) -> Unit) {
    val c = cb()
    val g = vm.group ?: return
    val you = g.members.first { it.isYou }
    var sheet by remember { mutableStateOf(false) }
    LaunchedEffect(g.stage, you.paid) {
        if (g.stage == GroupStage.PAYING && !you.paid) onPay()
        if (g.stage == GroupStage.DONE && g.orderId != null) onDone(g.orderId)
    }
    Screen(g.name, onBack, footer = {
        if (you.status == MemberStatus.READY) CbButton("Waiting for ${g.hostName} to lock the cart…", {}, BtnKind.Secondary, enabled = false)
        else CbButton("I’m ready", { vm.friendReady() }, BtnKind.Accent, tg(you.total), enabled = you.lines.isNotEmpty())
    }) {
        SoftBanner(c.accentSoft) {
            Avatar("AK", 1, 36.dp)
            T("${g.hostName} places the order at ${g.closesAt}. You pay only for your own meal.", CbType.BodyS, modifier = Modifier.weight(1f))
        }
        T("Your meal", CbType.Title)
        ListGroup {
            you.lines.forEach { l ->
                Column(Modifier.padding(14.dp)) { CartLineRow(l, { vm.changeGroupQty(l, -1) }, { vm.changeGroupQty(l, 1) }) }
                Sep()
            }
            RowItem(if (you.lines.isEmpty()) "Choose your meal" else "Add more from the menu", "${Catalog.canteen(g.canteenId)?.name}", leading = { IconBox(Icons.Outlined.PersonAdd, c.accentSoft) }, onClick = onMenu)
        }
        T("Others in the group", CbType.Title)
        ListGroup {
            val others = g.members.filter { !it.isYou && it.status != MemberStatus.LEFT }
            others.forEachIndexed { i, m ->
                val (t, k) = statusChip(m)
                RowItem(m.name, if (m.lines.isEmpty()) "Still choosing" else "${m.lines.sumOf { it.qty }} item(s)", leading = { Avatar(m.initials, m.color) }, trailing = { StatusChip(t, k) })
                if (i < others.lastIndex) Sep()
            }
        }
        CbCard { KV("Group total so far", tg(g.total), big = true) }
        T("Leave group order", CbType.Title, c.error, Modifier.fillMaxWidth().clickable { sheet = true }, TextAlign.Center)
    }
    if (sheet) androidx.compose.material3.ModalBottomSheet(onDismissRequest = { sheet = false }, containerColor = c.surface) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp).padding(bottom = 28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroIcon(Icons.Outlined.ErrorOutline, c.errorSoft, c.error, 80.dp)
            T("Leave “${g.name}”?", CbType.DisplayS, align = TextAlign.Center)
            T(if (you.lines.isEmpty()) "You haven’t added anything yet." else "Your ${you.lines.joinToString { it.meal.name }} will be removed from the group cart. You will not be charged.", CbType.Body, c.textSecondary, align = TextAlign.Center)
            CbButton("Leave group", { sheet = false; vm.leaveGroup(); onLeft() }, BtnKind.Danger)
            CbButton("Stay in group", { sheet = false }, BtnKind.Primary)
        }
    }
}

@Composable
fun PayShareScreen(vm: AppViewModel, onBack: () -> Unit, onDone: (Int) -> Unit) {
    val c = cb()
    val g = vm.group ?: return
    val you = g.members.first { it.isYou }
    var paying by remember { mutableStateOf(false) }
    LaunchedEffect(g.stage, g.orderId) { if (g.stage == GroupStage.DONE && g.orderId != null) onDone(g.orderId) }
    Screen("Your share", onBack, backIcon = Icons.Filled.Close, footer = {
        CbButton(if (paying) "Waiting for Madina…" else "Pay", { paying = true; vm.payMyShare() }, BtnKind.Accent, if (paying) null else tg(g.shareOf(you)), enabled = !paying)
    }) {
        CbCard(spacing = 10.dp) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Avatar("AK", 1, 48.dp)
                T("${g.hostName} asks you to pay for your meal in “${g.name}”", CbType.Body, c.textSecondary, align = TextAlign.Center)
                T(tg(g.shareOf(you)), CbType.DisplayL.copy(fontSize = CbType.DisplayL.fontSize * 1.4f))
            }
        }
        ListGroup {
            you.lines.forEachIndexed { i, l ->
                RowItem(l.meal.name, "× ${l.qty}", leading = { kz.campusbite.app.ui.MealImage(l.meal, Modifier.size(48.dp), 10.dp) }, trailing = { T(tg(l.total), CbType.Title) })
                if (i < you.lines.lastIndex) Sep()
            }
        }
        ListGroup { RowItem(vm.payments.first().label, "Tap to change", leading = { IconBox(Icons.Outlined.Stars) }, trailing = null) }
        CbCard(spacing = 8.dp) {
            T("Group payments", CbType.Title)
            g.active.forEach { m ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Avatar(m.initials, m.color, 30.dp); T(m.name, CbType.Body, modifier = Modifier.weight(1f))
                    StatusChip(if (m.paid) "Paid" else "Waiting", if (m.paid) ChipKind.Success else ChipKind.Warning)
                }
            }
        }
        Note(Icons.Outlined.Place, "Pickup at ${g.pickup}, ${Catalog.canteen(g.canteenId)?.counter}. ${g.hostName} can take all meals.")
    }
}

@Composable
fun TimeUpScreen(vm: AppViewModel, onBack: () -> Unit, onReview: () -> Unit) {
    val c = cb()
    val g = vm.group ?: return
    val late = g.members.filter { !it.isYou && (it.status == MemberStatus.CHOOSING || it.status == MemberStatus.INVITED) }
    val names = late.joinToString { it.name.substringBefore(" ") }
    val without = g.active.filter { it !in late }.sumOf { it.total }
    LaunchedEffect(late.size) { if (late.isEmpty()) onReview() }
    Screen(g.name, onBack, footer = {
        CbButton("Order without ${if (late.size == 1) names else "them"}", { vm.dropNotReady(); onReview() }, BtnKind.Primary, tg(without))
        CbButton("Remind and give 5 more minutes", { late.forEach { vm.remind(it.id) } }, BtnKind.Secondary)
    }) {
        Column(Modifier.fillMaxWidth().padding(top = 30.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroIcon(Icons.Outlined.Info, c.accentSoft, c.accent)
            T("$names didn’t add a meal", CbType.DisplayS, align = TextAlign.Center)
            T("The cart closes at ${g.closesAt}. You can give more time or order without ${if (late.size == 1) "her" else "them"}. Pickup time stays ${g.pickup}.", CbType.Body, c.textSecondary, align = TextAlign.Center)
        }
        ListGroup {
            late.forEachIndexed { i, m ->
                val (t, k) = statusChip(m)
                RowItem(m.name, "No items yet", leading = { Avatar(m.initials, m.color) }, trailing = { StatusChip(t, k) })
                if (i < late.lastIndex) Sep()
            }
        }
    }
}
