package kz.campusbite.app.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kz.campusbite.app.R
import kz.campusbite.app.data.AppViewModel
import kz.campusbite.app.data.Catalog
import kz.campusbite.app.ui.BtnKind
import kz.campusbite.app.ui.CbButton
import kz.campusbite.app.ui.CbCard
import kz.campusbite.app.ui.FoodImage
import kz.campusbite.app.ui.HeroIcon
import kz.campusbite.app.ui.ListGroup
import kz.campusbite.app.ui.Note
import kz.campusbite.app.ui.RowItem
import kz.campusbite.app.ui.Screen
import kz.campusbite.app.ui.Sep
import kz.campusbite.app.ui.T
import kz.campusbite.app.ui.cb
import kz.campusbite.app.ui.tr
import kz.campusbite.app.ui.theme.CbType

@Composable
fun CbField(
    value: String,
    onChange: (String) -> Unit,
    placeholder: String,
    leading: ImageVector? = null,
    keyboard: KeyboardType = KeyboardType.Text,
    error: Boolean = false,
    singleLine: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val c = cb()
    BasicTextField(
        value = value, onValueChange = onChange, singleLine = singleLine,
        textStyle = CbType.Body.copy(color = c.text),
        cursorBrush = SolidColor(c.accent),
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surface)
                    .border(if (error) 1.5.dp else 1.dp, if (error) c.error else c.border, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (leading != null) Icon(leading, null, tint = c.textSecondary, modifier = Modifier.size(20.dp))
                Box(Modifier.weight(1f)) {
                    if (value.isEmpty()) T(placeholder, CbType.Body, c.textSecondary)
                    inner()
                }
            }
        },
    )
}

@Composable
fun SplashScreen(vm: AppViewModel, go: (String) -> Unit) {
    val c = cb()
    LaunchedEffect(Unit) {
        delay(1100)
        go(when { !vm.onboarded -> "onboarding"; !vm.signedIn -> "signin"; else -> "home" })
    }
    Column(
        Modifier.fillMaxSize().background(Color(0xFF1F2A44)),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center,
    ) {
        Box(Modifier.size(96.dp).clip(RoundedCornerShape(28.dp)).background(c.accent), contentAlignment = Alignment.Center) {
            T("CB", CbType.DisplayL, Color(0xFF1C2740))
        }
        Spacer(Modifier.height(18.dp))
        T("CampusBite", CbType.DisplayL, Color.White)
        T("Skip the queue", CbType.Body, Color(0xFFFFF2D4))
    }
}

private data class OnbPage(val img: Int, val title: String, val body: String)

@Composable
fun OnboardingScreen(vm: AppViewModel, done: () -> Unit) {
    val c = cb()
    val pages = listOf(
        OnbPage(R.drawable.img_plov, "Cafés near your university", "Menus, prices and waiting time of cafés and restaurants in Almaty and Astana in one app."),
        OnbPage(R.drawable.img_plov, "Order before the break, skip the queue", "Choose a pickup time. Your meal is hot and waiting at the counter."),
        OnbPage(R.drawable.img_medovik, "Show the QR code, take your food", "No cash, no lines. Eat with friends and split the bill in one tap."),
    )
    val state = rememberPagerState { pages.size }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            kz.campusbite.app.ui.I18n.languages.forEach { (code, name) ->
                kz.campusbite.app.ui.Pill(name, vm.language == code, { vm.chooseLanguage(code) })
            }
        }
        HorizontalPager(state, Modifier.weight(1f)) { i ->
            val p = pages[i]
            Column {
                Box(Modifier.fillMaxWidth().height(380.dp)) {
                    FoodImage(p.img, Modifier.fillMaxSize(), corner = 0.dp)
                    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, c.bg), startY = 500f)))
                }
                Column(Modifier.padding(horizontal = 24.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    T(p.title, CbType.DisplayL)
                    T(p.body, CbType.Body, c.textSecondary)
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.Center) {
            repeat(pages.size) { i ->
                Box(Modifier.padding(3.dp).height(8.dp).width(if (state.currentPage == i) 22.dp else 8.dp).clip(CircleShape)
                    .background(if (state.currentPage == i) c.accent else c.border))
            }
        }
        Column(Modifier.padding(horizontal = 18.dp).padding(bottom = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            val last = state.currentPage == pages.lastIndex
            CbButton(if (last) "Get started" else "Next", {
                if (last) { vm.finishOnboarding(); done() } else scope.launch { state.animateScrollToPage(state.currentPage + 1) }
            }, BtnKind.Accent)
            if (!last) CbButton("Skip", { vm.finishOnboarding(); done() }, BtnKind.Ghost)
        }
    }
}

@Composable
fun UniversityScreen(vm: AppViewModel, onBack: (() -> Unit)?, onPick: () -> Unit, onDetails: (String) -> Unit) {
    val c = cb()
    var q by rememberSaveable { mutableStateOf("") }
    val list = Catalog.universities.filter { q.isBlank() || it.name.contains(q, true) || it.short.contains(q, true) || it.city.contains(q, true) }
    Screen("Choose your university", onBack) {
        CbField(q, { q = it }, "Search, e.g. KazNU or Astana", Icons.Outlined.Search)
        if (list.isEmpty()) Note(Icons.Outlined.Info, "No university found. Write to support@campusbite.kz and we will add yours.")
        ListGroup {
            list.forEachIndexed { i, u ->
                RowItem(
                    u.short + " · " + tr(u.city), u.name,
                    leading = {
                        Box {
                            FoodImage(u.photo, Modifier.size(56.dp), 14.dp)
                            if (u.id == vm.universityId) Box(Modifier.align(Alignment.BottomEnd).size(18.dp).clip(CircleShape).background(c.accent), contentAlignment = Alignment.Center) { T("✓", CbType.Caption, Color(0xFF1C2740)) }
                        }
                    },
                    onClick = { vm.selectUniversity(u.id); onPick() },
                    trailing = {
                        Box(Modifier.clip(RoundedCornerShape(10.dp)).clickable { onDetails(u.id) }.padding(6.dp)) {
                            Icon(Icons.Outlined.Info, "About", tint = c.textSecondary)
                        }
                    },
                )
                if (i < list.lastIndex) Sep()
            }
        }
    }
}

@Composable
fun UniversityDetails(vm: AppViewModel, id: String, onBack: () -> Unit, onChoose: () -> Unit) {
    val c = cb()
    val u = Catalog.university(id)
    val cs = Catalog.canteensOf(id)
    Screen(u.short, onBack, footer = { CbButton("Choose ${u.short}", { vm.selectUniversity(id); onChoose() }, BtnKind.Accent) }) {
        Box(Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(20.dp))) {
            FoodImage(u.photo, Modifier.fillMaxSize(), 0.dp)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC1F2A44)))))
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                T(u.name, CbType.DisplayS, Color.White)
                Row { T(u.city, CbType.BodyS, Color.White); T(" · ", CbType.BodyS, Color.White); T(u.students, CbType.BodyS, Color.White) }
            }
        }
        T("Cafés near campus", CbType.Title)
        ListGroup {
            cs.forEachIndexed { i, ct ->
                RowItem(ct.name, "${ct.place} · ★ ${ct.rating} · until ${ct.openUntil}",
                    leading = { FoodImage(ct.cover, Modifier.size(48.dp), 12.dp) }, trailing = null)
                if (i < cs.lastIndex) Sep()
            }
        }
        Note(Icons.Outlined.Map, "Sign in with your university email (…@${u.domain}) to order.")
    }
}

@Composable
fun SignInScreen(vm: AppViewModel, onBack: (() -> Unit)?, onChangeUni: () -> Unit, onSent: () -> Unit) {
    val c = cb()
    val u = vm.university
    var mail by rememberSaveable { mutableStateOf(vm.email) }
    var err by remember { mutableStateOf<String?>(null) }
    Screen("Sign in", onBack, footer = {
        CbButton("Send code", {
            val m = mail.trim()
            err = when {
                !Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$").matches(m) -> "Enter a valid email, e.g. name@${u.domain}"
                else -> null
            }
            if (err == null) { vm.requestCode(m); onSent() }
        }, BtnKind.Accent)
    }) {
        Spacer(Modifier.height(8.dp))
        T("Welcome to CampusBite", CbType.DisplayL)
        T("We will send a 4-digit code to your email. No password needed.", CbType.Body, c.textSecondary)
        CbCard(onClick = onChangeUni) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FoodImage(u.photo, Modifier.size(52.dp), 12.dp)
                Column(Modifier.weight(1f)) { T(u.short, CbType.Title); T(u.name, CbType.BodyS, c.textSecondary) }
                T("Change", CbType.Title, c.link)
            }
        }
        T("University email", CbType.Caption, c.textSecondary)
        CbField(mail, { mail = it; err = null }, "name@${u.domain}", Icons.Outlined.Email, KeyboardType.Email, err != null)
        if (err != null) T(err!!, CbType.BodyS, c.error)
        T("By continuing you agree to the Terms and the Privacy policy.", CbType.BodyS, c.textSecondary)
    }
}

@Composable
fun CodeScreen(vm: AppViewModel, onBack: () -> Unit, onOk: () -> Unit) {
    val c = cb()
    var code by remember { mutableStateOf("") }
    var wrong by remember { mutableStateOf(false) }
    var left by remember { mutableStateOf(59) }
    LaunchedEffect(left) { if (left > 0) { delay(1000); left-- } }
    Screen("Email code", onBack, footer = {
        CbButton("Confirm", { if (vm.verifyCode(code)) { onOk() } else { wrong = true } }, BtnKind.Primary, enabled = code.length == 4)
    }) {
        Spacer(Modifier.height(8.dp))
        T("Enter the code", CbType.DisplayL)
        T("We sent it to ${vm.email}", CbType.Body, c.textSecondary)
        BasicTextField(
            value = code, onValueChange = { v -> code = v.filter { it.isDigit() }.take(4); wrong = false },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            decorationBox = {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    repeat(4) { i ->
                        val ch = code.getOrNull(i)?.toString() ?: ""
                        Box(
                            Modifier.size(64.dp).clip(RoundedCornerShape(16.dp)).background(c.surface)
                                .border(if (i == code.length || wrong) 2.dp else 1.dp, if (wrong) c.error else if (i == code.length) c.accent else c.border, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center,
                        ) { T(ch, CbType.DisplayL, align = TextAlign.Center) }
                    }
                }
            },
        )
        if (wrong) T("Wrong code. Check the last email or ask for a new one.", CbType.BodyS, c.error)
        val pending = vm.pendingCode
        if (pending != null) {
            CbCard(bg = c.accentSoft, padding = 12.dp) { T("Demo mode: your code is $pending (also sent as a notification).", CbType.BodyS) }
        }
        if (left > 0) T("Send again in 0:${left.toString().padStart(2, '0')}", CbType.BodyS, c.textSecondary)
        else T("Send the code again", CbType.Title, c.link, Modifier.clickable { vm.requestCode(vm.email); left = 59 })
    }
}

@Composable
fun AllowNotificationsScreen(vm: AppViewModel, done: () -> Unit) {
    val c = cb()
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { ok -> vm.setNotifications(ok); done() }
    Screen(footer = {
        CbButton("Allow notifications", {
            if (Build.VERSION.SDK_INT >= 33) launcher.launch(Manifest.permission.POST_NOTIFICATIONS) else { vm.setNotifications(true); done() }
        }, BtnKind.Accent)
        CbButton("Not now", { vm.setNotifications(false); done() }, BtnKind.Secondary)
    }) {
        Spacer(Modifier.height(60.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroIcon(Icons.Outlined.NotificationsActive, c.accentSoft, c.accent, 120.dp)
            T("Know when your food is ready", CbType.DisplayL, align = TextAlign.Center)
            T("We only send order updates and sign-in codes. No spam, you can turn it off in Settings.", CbType.Body, c.textSecondary, align = TextAlign.Center)
        }
    }
}

@Suppress("unused")
private val keep = Icons.Filled.Close
