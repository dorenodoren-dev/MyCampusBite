package kz.campusbite.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Eco
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.LocalFireDepartment
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kz.campusbite.app.data.AppViewModel
import kz.campusbite.app.data.Catalog
import kz.campusbite.app.ui.Avatar
import kz.campusbite.app.ui.BtnKind
import kz.campusbite.app.ui.CbButton
import kz.campusbite.app.ui.CbCard
import kz.campusbite.app.ui.FoodImage
import kz.campusbite.app.ui.HeroIcon
import kz.campusbite.app.ui.IconBox
import kz.campusbite.app.ui.KV
import kz.campusbite.app.ui.ListGroup
import kz.campusbite.app.ui.Note
import kz.campusbite.app.ui.Progress
import kz.campusbite.app.ui.RowItem
import kz.campusbite.app.ui.Screen
import kz.campusbite.app.ui.Sep
import kz.campusbite.app.ui.T
import kz.campusbite.app.ui.cb
import kz.campusbite.app.ui.theme.CbType

@Composable
private fun Toggle(on: Boolean, onChange: (Boolean) -> Unit) {
    val c = cb()
    Switch(on, onChange, colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = Color.White))
}

@Composable
fun ProfileScreen(vm: AppViewModel, go: (String) -> Unit, onLoggedOut: () -> Unit) {
    val c = cb()
    var askLogout by remember { mutableStateOf(false) }
    val initials = vm.userName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }
    Screen("Profile") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp), modifier = Modifier.clickable { go("personal") }) {
            Avatar(initials.ifBlank { "ME" }, 0, 62.dp)
            Column(Modifier.weight(1f)) {
                T(vm.userName, CbType.DisplayS)
                T("${vm.studentGroup}, ${vm.university.short}", CbType.BodyS, c.textSecondary)
            }
        }
        CbCard(bg = c.primary, padding = 18.dp, spacing = 6.dp, onClick = { go("bonus") }) {
            T("CampusBite bonus", CbType.BodyS, Color(0xFFFFF2D4))
            T("${vm.bonus} pts", CbType.DisplayL.copy(fontSize = CbType.DisplayL.fontSize * 1.5f), Color.White)
            val left = (1000 - vm.bonus).coerceAtLeast(0)
            T(if (left > 0) "$left points to a free combo" else "You can get a free combo!", CbType.BodyS, Color(0xFFFFF2D4))
        }
        val st = remember(vm.orders.size) { vm.stats() }
        CbCard(spacing = 10.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) { T("Your food stats", CbType.Title); T("${st.orders} orders · ${kz.campusbite.app.data.tg(st.spent)}", CbType.BodyS, c.textSecondary) }
                T("Last 4 weeks", CbType.Caption, c.textSecondary)
            }
            val max = (st.weeks.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
            Row(Modifier.fillMaxWidth().height(110.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Bottom) {
                st.weeks.forEachIndexed { i, (label, v) ->
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        T(if (v > 0) "${v / 1000}.${(v % 1000) / 100}k" else "0", CbType.Caption, c.textSecondary)
                        Box(Modifier.fillMaxWidth().height((8 + 60f * v / max).dp).clip(RoundedCornerShape(8.dp)).background(if (i == st.weeks.lastIndex) c.accent else c.primary.copy(alpha = 0.75f)))
                        T(label, CbType.Caption, c.textSecondary, maxLines = 1)
                    }
                }
            }
            Sep()
            KV("Favourite meal", st.topMeal)
            KV("Favourite canteen", st.topCanteen)
        }
        T("Achievements", CbType.Caption, c.textSecondary)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            st.badges.forEach { (name, got) ->
                Column(
                    Modifier.width(96.dp).clip(RoundedCornerShape(16.dp)).background(if (got) c.accentSoft else c.surface).padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Outlined.Stars, null, tint = if (got) c.accent else c.border, modifier = Modifier.size(30.dp))
                    T(name, CbType.Caption, if (got) c.text else c.textSecondary, align = TextAlign.Center, maxLines = 1)
                }
            }
        }
        T("Account", CbType.Caption, c.textSecondary)
        ListGroup {
            RowItem("Personal info", "Name, group, phone", leading = { IconBox(Icons.Outlined.Person) }, onClick = { go("personal") }); Sep()
            RowItem("My university", vm.university.name, leading = { IconBox(Icons.Outlined.School) }, onClick = { go("myuni") }); Sep()
            RowItem("Payment methods", "${vm.payments.size} saved", leading = { IconBox(Icons.Outlined.CreditCard) }, onClick = { go("payment") }); Sep()
            RowItem("Favourites", "${vm.favourites.size} meals", leading = { IconBox(Icons.Outlined.FavoriteBorder) }, onClick = { go("favourites") }); Sep()
            RowItem("Food preferences", if (vm.filters.isEmpty()) "No filters" else vm.filters.joinToString { if (it == "nospicy") "No spicy" else it.replaceFirstChar { ch -> ch.uppercase() } }, leading = { IconBox(Icons.Outlined.Eco) }, onClick = { go("prefs") }); Sep()
            RowItem("Settings", "Notifications, dark theme", leading = { IconBox(Icons.Outlined.Settings) }, onClick = { go("settings") }); Sep()
            RowItem("Help and support", null, leading = { IconBox(Icons.AutoMirrored.Outlined.HelpOutline) }, onClick = { go("help") })
        }
        ListGroup {
            RowItem("Log out", null, leading = { IconBox(Icons.AutoMirrored.Outlined.Logout, c.errorSoft, c.error) }, trailing = null, onClick = { askLogout = true }, titleColor = c.error)
        }
        T("CampusBite 1.0 · made for ${vm.university.short} students", CbType.BodyS, c.textSecondary, Modifier.fillMaxWidth(), TextAlign.Center)
    }
    if (askLogout) AlertDialog(
        onDismissRequest = { askLogout = false },
        title = { T("Log out of CampusBite?", CbType.DisplayS) },
        text = { T("Your cart will be cleared. Orders and bonus points stay in your account.", CbType.Body, c.textSecondary) },
        confirmButton = { TextButton({ askLogout = false; vm.signOut(); onLoggedOut() }) { T("Log out", CbType.Title, c.error) } },
        dismissButton = { TextButton({ askLogout = false }) { T("Cancel", CbType.Title) } },
        containerColor = c.surface,
    )
}

@Composable
fun PersonalInfoScreen(vm: AppViewModel, onBack: () -> Unit) {
    val c = cb()
    var name by rememberSaveable { mutableStateOf(vm.userName) }
    var grp by rememberSaveable { mutableStateOf(vm.studentGroup) }
    var phone by rememberSaveable { mutableStateOf(vm.phone) }
    var saved by remember { mutableStateOf(false) }
    Screen("Personal info", onBack, footer = {
        CbButton(if (saved) "Saved ✓" else "Save", { vm.updateProfile(name, grp, phone); saved = true }, BtnKind.Primary, enabled = name.isNotBlank())
    }) {
        T("Full name", CbType.Caption, c.textSecondary)
        CbField(name, { name = it; saved = false }, "Name Surname", Icons.Outlined.Person)
        T("Group", CbType.Caption, c.textSecondary)
        CbField(grp, { grp = it.uppercase(); saved = false }, "e.g. IT1-2412", Icons.Outlined.School)
        T("Phone (for the canteen, optional)", CbType.Caption, c.textSecondary)
        CbField(phone, { phone = it; saved = false }, "+7 7__ ___ __ __", Icons.Outlined.Phone, KeyboardType.Phone)
        T("Email", CbType.Caption, c.textSecondary)
        CbCard(padding = 14.dp) { Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) { Icon(Icons.Outlined.Email, null, tint = c.textSecondary); T(vm.email.ifBlank { "Not set" }, CbType.Body) } }
        Note(Icons.Outlined.Person, "Your name is shown to friends in group orders and to the canteen staff.")
    }
}

@Composable
fun MyUniversityScreen(vm: AppViewModel, onBack: () -> Unit, onChange: () -> Unit, onCanteen: (String) -> Unit) {
    val c = cb()
    val u = vm.university
    Screen("My university", onBack, footer = { CbButton("Change university", onChange, BtnKind.Secondary) }) {
        Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(20.dp))) {
            FoodImage(u.photo, Modifier.fillMaxSize(), 0.dp)
            Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC1F2A44)))))
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                T(u.name, CbType.DisplayS, Color.White)
                Row { T(u.city, CbType.BodyS, Color.White); T(" · ", CbType.BodyS, Color.White); T(u.students, CbType.BodyS, Color.White) }
            }
        }
        T("Canteens", CbType.Title)
        ListGroup {
            vm.canteens.forEachIndexed { i, ct ->
                RowItem(ct.name, "${ct.place} · until ${ct.openUntil}", leading = { FoodImage(ct.cover, Modifier.size(44.dp), 12.dp) }, onClick = { onCanteen(ct.id) })
                if (i < vm.canteens.lastIndex) Sep()
            }
        }
    }
}

@Composable
fun BonusScreen(vm: AppViewModel, onBack: () -> Unit) {
    val c = cb()
    Screen("Bonus points", onBack) {
        CbCard(bg = c.primary, padding = 20.dp, spacing = 8.dp) {
            T("Your balance", CbType.BodyS, Color(0xFFFFF2D4))
            T("${vm.bonus} pts", CbType.DisplayL.copy(fontSize = CbType.DisplayL.fontSize * 1.6f), Color.White)
            Progress(vm.bonus / 1000f, c.accent)
            T("Free combo at 1 000 pts", CbType.BodyS, Color(0xFFFFF2D4))
        }
        T("How to earn", CbType.Title)
        ListGroup {
            RowItem("5% of every order", "Points come after pickup", leading = { IconBox(Icons.Outlined.Stars, c.accentSoft) }, trailing = null); Sep()
            RowItem("+20 for group orders", "When 4 or more friends order together", leading = { IconBox(Icons.Outlined.Stars, c.accentSoft) }, trailing = null); Sep()
            RowItem("+10 for a rating", "Rate your meal after pickup", leading = { IconBox(Icons.Outlined.Stars, c.accentSoft) }, trailing = null)
        }
        T("How to spend", CbType.Title)
        CbCard(spacing = 6.dp) {
            KV("1 point", "1 ₸ off")
            KV("Free combo", "1 000 pts")
            T("Turn on “Use bonus points” at checkout.", CbType.BodyS, c.textSecondary)
        }
        T("History", CbType.Title)
        ListGroup {
            vm.orders.filter { it.bonusEarned > 0 || it.bonusUsed > 0 }.take(5).forEachIndexed { i, o ->
                if (i > 0) Sep()
                RowItem("Order #${o.id}", o.date, trailing = { T((if (o.bonusEarned > 0) "+${o.bonusEarned}" else "") + (if (o.bonusUsed > 0) " −${o.bonusUsed}" else ""), CbType.Title, c.success) })
            }
            if (vm.orders.none { it.bonusEarned > 0 || it.bonusUsed > 0 }) RowItem("Welcome bonus", "When you joined", trailing = { T("+350", CbType.Title, c.success) })
        }
    }
}

@Composable
fun PreferencesScreen(vm: AppViewModel, onBack: () -> Unit) {
    val c = cb()
    Screen("Food preferences", onBack) {
        T("We hide meals that don’t match. You can change it any time.", CbType.Body, c.textSecondary)
        ListGroup {
            RowItem("Vegetarian only", "Show meals without meat and fish", leading = { IconBox(Icons.Outlined.Eco, c.successSoft, c.success) }, trailing = { Toggle("vegetarian" in vm.filters) { vm.toggleFilter("vegetarian") } }); Sep()
            RowItem("No spicy food", "Hide lagman, pepperoni and other spicy meals", leading = { IconBox(Icons.Outlined.LocalFireDepartment, c.errorSoft, c.error) }, trailing = { Toggle("nospicy" in vm.filters) { vm.toggleFilter("nospicy") } }); Sep()
            RowItem("Halal", "All meat in campus canteens is halal", leading = { IconBox(Icons.Outlined.Tune) }, trailing = { Toggle(true) {} })
        }
        val hidden = vm.canteens.flatMap { Catalog.mealsOf(it.id) }.count { !vm.visible(it) }
        if (hidden > 0) Note(Icons.Outlined.Tune, "$hidden meals are hidden in ${vm.university.short} canteens.")
    }
}

@Composable
fun SettingsScreen(vm: AppViewModel, onBack: () -> Unit) {
    val c = cb()
    var pickLang by remember { mutableStateOf(false) }
    Screen("Settings", onBack) {
        ListGroup {
            RowItem("Order notifications", "When the order is ready, codes", leading = { IconBox(Icons.Outlined.Notifications) }, trailing = { Toggle(vm.notificationsOn) { vm.setNotifications(it) } }); Sep()
            RowItem("Dark theme", "Easier on the eyes in the evening", leading = { IconBox(Icons.Outlined.DarkMode) }, trailing = { Toggle(vm.darkMode) { vm.setDark(it) } }); Sep()
            RowItem("Language", kz.campusbite.app.ui.I18n.languages.first { it.first == vm.language }.second, leading = { IconBox(Icons.Outlined.Language) }, trailing = { T(vm.language.uppercase(), CbType.Title, c.textSecondary) }, onClick = { pickLang = true })
        }
        if (pickLang) AlertDialog(
            onDismissRequest = { pickLang = false },
            title = { T("Language", CbType.DisplayS) },
            text = {
                Column {
                    kz.campusbite.app.ui.I18n.languages.forEach { (code, name) ->
                        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { vm.chooseLanguage(code); pickLang = false }.padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            kz.campusbite.app.ui.Radio(vm.language == code); T(name, CbType.Title)
                        }
                    }
                }
            },
            confirmButton = {}, containerColor = c.surface,
        )
        CbCard(spacing = 6.dp) {
            KV("Version", "1.0 (1)")
            KV("Data", "Stored on this phone")
        }
    }
}

@Composable
fun HelpScreen(onBack: () -> Unit, onContact: () -> Unit) {
    val c = cb()
    val faq = listOf(
        "How do I pick up my order?" to "Come to the counter at your pickup time and show the QR code from the order screen. The staff scans it and gives you the meal.",
        "Can I cancel an order?" to "Yes, while the status is “Order received”. When the kitchen starts cooking, the order can’t be cancelled.",
        "My meal was wrong or cold" to "Open the order, tap “Problem with the order?” and tell us. We return the money or give bonus points.",
        "How does a group order work?" to "Start a group order, share the link. Each friend adds a meal and pays for it. You get one QR code for everybody.",
        "When do I get bonus points?" to "5% of the order after pickup, +20 for a group of 4+, +10 for a rating.",
    )
    var open by rememberSaveable { mutableStateOf(-1) }
    Screen("Help", onBack, footer = { CbButton("Contact support", onContact, BtnKind.Primary, icon = Icons.AutoMirrored.Outlined.Chat) }) {
        T("Popular questions", CbType.Title)
        ListGroup {
            faq.forEachIndexed { i, (q, a) ->
                Column(Modifier.fillMaxWidth().clickable { open = if (open == i) -1 else i }.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        T(q, CbType.Title, modifier = Modifier.weight(1f))
                        Icon(if (open == i) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown, null, tint = c.textSecondary)
                    }
                    if (open == i) T(a, CbType.Body, c.textSecondary)
                }
                if (i < faq.lastIndex) Sep()
            }
        }
    }
}

@Composable
fun ContactSupportScreen(vm: AppViewModel, onBack: () -> Unit) {
    val c = cb()
    val ctx = LocalContext.current
    var topic by rememberSaveable { mutableStateOf("Order problem") }
    var text by rememberSaveable { mutableStateOf("") }
    var sent by remember { mutableStateOf(false) }
    val last = vm.orders.firstOrNull()
    Screen("Contact support", onBack, footer = {
        if (!sent) CbButton("Send", { sent = true }, BtnKind.Accent, enabled = text.length >= 5)
        else CbButton("Write by email instead", {
            val i = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:support@campusbite.kz")).putExtra(Intent.EXTRA_SUBJECT, "CampusBite: $topic").putExtra(Intent.EXTRA_TEXT, text)
            runCatching { ctx.startActivity(i) }
        }, BtnKind.Secondary)
    }) {
        if (sent) {
            Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                HeroIcon(Icons.AutoMirrored.Outlined.Chat, c.successSoft, c.success)
                T("Message sent", CbType.DisplayS)
                T("Support usually answers in 10 minutes from 9:00 to 20:00. The answer comes to Alerts and to ${vm.email.ifBlank { "your email" }}.", CbType.Body, c.textSecondary, align = TextAlign.Center)
            }
        } else {
            T("Topic", CbType.Title)
            ListGroup {
                listOf("Order problem", "Payment or refund", "Group order", "App bug", "Other").forEachIndexed { i, t ->
                    RowItem(t, if (t == "Order problem" && last != null) "Last order #${last.id}" else null, leading = { kz.campusbite.app.ui.Radio(topic == t) }, trailing = null, onClick = { topic = t })
                    if (i < 4) Sep()
                }
            }
            T("Message", CbType.Title)
            CbField(text, { text = it }, "Describe what happened", singleLine = false)
        }
    }
}

@Composable
fun ScanScreen(vm: AppViewModel, onFound: () -> Unit) {
    val c = cb()
    val tr = rememberInfiniteTransition(label = "scan")
    val y by tr.animateFloat(0f, 1f, infiniteRepeatable(tween(1600), RepeatMode.Reverse), label = "line")
    Screen("Scan QR") {
        T("Scan the QR code on your table to order to it, or at the canteen entrance to open the menu.", CbType.Body, c.textSecondary)
        BoxWithConstraints(Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(22.dp)).background(Color(0xFF0F1420)), contentAlignment = Alignment.Center) {
            val side = 220.dp
            Box(Modifier.size(side).border(3.dp, c.accent, RoundedCornerShape(20.dp)))
            Box(Modifier.size(width = side - 24.dp, height = 2.dp).offset(y = (side - 24.dp) * (y - 0.5f)).background(c.accent))
            Icon(Icons.Outlined.QrCodeScanner, null, tint = Color.White.copy(alpha = 0.25f), modifier = Modifier.size(90.dp))
        }
        Note(Icons.Outlined.TableRestaurant, "Demo: the camera is simulated. Tap below to “scan” table 12.")
        CbButton("Scan table 12", { vm.table = "12"; onFound() }, BtnKind.Accent)
    }
}

@Composable
fun TableFoundScreen(vm: AppViewModel, onBack: () -> Unit, onMenu: (String) -> Unit) {
    val c = cb()
    val ct = vm.mainCanteen
    Screen("Table found", onBack, footer = { CbButton("Open menu", { onMenu(ct.id) }, BtnKind.Accent) }) {
        FoodImage(ct.cover, Modifier.fillMaxWidth().height(170.dp), 18.dp)
        T("${ct.name} · Table ${vm.table ?: "12"}", CbType.DisplayS)
        T("Order from your seat. We bring the meal to your table when it is ready, no need to stand at the counter.", CbType.Body, c.textSecondary)
        CbCard(spacing = 6.dp) {
            KV("Canteen", "${ct.name}, ${vm.university.short}")
            KV("Table", vm.table ?: "12")
            KV("Waiting time", "about ${ct.minutes} min")
        }
    }
}

@Suppress("unused") private val keepCircle = CircleShape
@Suppress("unused") private val keepSpacer: @Composable () -> Unit = { Spacer(Modifier.fillMaxSize()) }
