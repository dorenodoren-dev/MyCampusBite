package kz.campusbite.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kz.campusbite.app.data.AppViewModel
import kz.campusbite.app.ui.T
import kz.campusbite.app.ui.cb
import kz.campusbite.app.ui.screens.*
import kz.campusbite.app.ui.theme.CampusBiteTheme
import kz.campusbite.app.ui.theme.CbType

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        kz.campusbite.app.ui.I18n.load(this)
        setContent {
            val vm: AppViewModel = viewModel()
            val dark = vm.darkMode
            androidx.compose.runtime.LaunchedEffect(dark) { this@MainActivity.enableEdgeToEdge(
                statusBarStyle = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
                navigationBarStyle = if (dark) SystemBarStyle.dark(android.graphics.Color.TRANSPARENT) else SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            ) }
            androidx.compose.runtime.LaunchedEffect(Unit) { inviteFrom(intent)?.let { vm.pendingInvite = it } }
            CampusBiteTheme(dark) { App(vm) }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

/** https://campusbite.kz/g/7KQ2 → "7KQ2" */
fun inviteFrom(intent: android.content.Intent?): String? =
    intent?.data?.takeIf { it.host == "campusbite.kz" && it.path?.startsWith("/g/") == true }?.lastPathSegment

private val tabs = listOf("home", "orders", "scan", "alerts", "profile")

private fun NavHostController.tab(route: String) = navigate(route) {
    popUpTo("home") { saveState = true }
    launchSingleTop = true
    restoreState = true
}

private fun NavHostController.home() = navigate("home") { popUpTo(0) { inclusive = true } }

@Composable
fun App(vm: AppViewModel) {
    val c = cb()
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val back: () -> Unit = { if (!nav.popBackStack()) nav.home() }
    Column(Modifier.fillMaxSize().background(c.bg).windowInsetsPadding(WindowInsets.safeDrawing)) {
        Box(Modifier.weight(1f)) {
            NavHost(nav, startDestination = "splash", enterTransition = { fadeIn() }, exitTransition = { fadeOut() }) {
                composable("splash") { SplashScreen(vm) { r -> nav.navigate(r) { popUpTo("splash") { inclusive = true } } } }
                composable("onboarding") { OnboardingScreen(vm) { nav.navigate("uni_first") { popUpTo("onboarding") { inclusive = true } } } }
                composable("uni_first") { UniversityScreen(vm, null, { nav.navigate("signin") }, { nav.navigate("unidetails/$it") }) }
                composable("uni") { UniversityScreen(vm, back, back, { nav.navigate("unidetails/$it") }) }
                composable("unidetails/{id}") { e -> UniversityDetails(vm, e.arguments?.getString("id") ?: "kaznu", back) { if (vm.signedIn) nav.home() else nav.navigate("signin") } }
                composable("signin") { SignInScreen(vm, if (nav.previousBackStackEntry != null) back else null, { nav.navigate("uni") }, { nav.navigate("code") }) }
                composable("code") { CodeScreen(vm, back) { nav.navigate("allownotif") { popUpTo(0) { inclusive = true } } } }
                composable("allownotif") { AllowNotificationsScreen(vm) { nav.home() } }

                composable("home") {
                    HomeScreen(
                        vm, onSearch = { nav.navigate("search") }, onAlerts = { nav.tab("alerts") }, onCanteens = { nav.navigate("canteens") },
                        onCanteen = { nav.navigate("menu/$it") }, onMeal = { nav.navigate("meal/$it") }, onTrack = { nav.navigate("tracking/$it") },
                        onGroup = { nav.navigate(if (vm.group != null && vm.group?.stage != kz.campusbite.app.data.GroupStage.DONE) "group/cart" else "group/intro") },
                        onFavourites = { nav.navigate("favourites") }, onCart = { nav.navigate("cart") },
                        onCategory = { nav.navigate("category/${android.net.Uri.encode(it)}") }, onJoin = { nav.navigate("group/join") },
                        onRestaurants = { nav.navigate("restaurants") },
                    )
                }
                composable("category/{label}") { e -> CategoryScreen(vm, e.arguments?.getString("label") ?: "", back) { nav.navigate("meal/$it") } }
                composable("restaurants") { RestaurantsScreen(vm, back) { nav.navigate("menu/$it") } }
                composable("search") { SearchScreen(vm, back) { nav.navigate("meal/$it") } }
                composable("canteens") { CanteensScreen(vm, back, { nav.navigate("menu/$it") }, { nav.navigate("uni") }) }
                composable("menu/{id}") { e ->
                    MenuScreen(vm, e.arguments?.getString("id") ?: "", back, { nav.navigate("meal/$it") }, { nav.navigate("cart") }, { nav.navigate("group/cart") }, { nav.navigate("search") })
                }
                composable("meal/{id}") { e -> MealScreen(vm, e.arguments?.getString("id") ?: "", back) { back() } }
                composable("favourites") { FavouritesScreen(vm, back, { nav.navigate("meal/$it") }) { nav.home() } }
                composable("cart") {
                    CartScreen(vm, back, { nav.navigate("promo") }, { nav.navigate("checkout") }, { nav.home() }, { nav.navigate("group/intro") }, { nav.navigate("meal/$it") })
                }
                composable("promo") { PromoScreen(vm, back) }
                composable("checkout") { CheckoutScreen(vm, back, { nav.navigate("payment") }, { nav.navigate("processing") }, { nav.navigate("group/intro") }) }
                composable("payment") { PaymentMethodScreen(vm, back) { nav.navigate("addcard") } }
                composable("addcard") { AddCardScreen(back) }
                composable("processing") {
                    ProcessingScreen(vm, { id -> nav.navigate("confirmed/$id") { popUpTo("home") } }, { msg ->
                        nav.navigate("failed/${android.net.Uri.encode(msg)}") { popUpTo("checkout") }
                    })
                }
                composable("failed/{msg}") { e -> PaymentFailedScreen(e.arguments?.getString("msg") ?: "", back) { nav.navigate("payment") { popUpTo("checkout") } } }
                composable("confirmed/{id}") { e ->
                    val id = e.arguments?.getString("id")?.toIntOrNull() ?: 0
                    OrderConfirmedScreen(vm, id, { nav.navigate("tracking/$id") { popUpTo("home") } }) { nav.home() }
                }

                composable("orders") {
                    OrdersScreen(vm, { o -> nav.navigate(if (o.active) "tracking/${o.id}" else "receipt/${o.id}") }) { nav.home() }
                }
                composable("tracking/{id}") { e ->
                    val id = e.arguments?.getString("id")?.toIntOrNull() ?: 0
                    TrackingScreen(vm, id, back, { nav.navigate("qr/$id") }, { nav.navigate("rate/$id") }, { nav.navigate("support") })
                }
                composable("qr/{id}") { e -> PickupQrScreen(vm, e.arguments?.getString("id")?.toIntOrNull() ?: 0, back) }
                composable("rate/{id}") { e -> RateScreen(vm, e.arguments?.getString("id")?.toIntOrNull() ?: 0, back) { nav.navigate("thanks") { popUpTo("home") } } }
                composable("thanks") { ThanksScreen { nav.home() } }
                composable("receipt/{id}") { e ->
                    ReceiptScreen(vm, e.arguments?.getString("id")?.toIntOrNull() ?: 0, back, { nav.navigate("cart") }, { nav.navigate("support") })
                }

                composable("scan") { ScanScreen(vm) { nav.navigate("table") } }
                composable("table") { TableFoundScreen(vm, back) { nav.navigate("menu/$it") } }
                composable("alerts") { AlertsScreen(vm) }
                composable("profile") { ProfileScreen(vm, { nav.navigate(it) }) { nav.navigate("signin") { popUpTo(0) { inclusive = true } } } }
                composable("personal") { PersonalInfoScreen(vm, back) }
                composable("myuni") { MyUniversityScreen(vm, back, { nav.navigate("uni") }) { nav.navigate("menu/$it") } }
                composable("bonus") { BonusScreen(vm, back) }
                composable("prefs") { PreferencesScreen(vm, back) }
                composable("settings") { SettingsScreen(vm, back) }
                composable("help") { HelpScreen(back) { nav.navigate("support") } }
                composable("support") { ContactSupportScreen(vm, back) }

                composable("group/intro") { GroupIntroScreen(vm, back, { nav.navigate("group/setup") }, { nav.navigate("group/cart") }, { nav.navigate("group/join") }) }
                composable("group/join") { JoinGroupScreen(vm, back) { nav.navigate("group/cart") { popUpTo("group/join") { inclusive = true } } } }
                composable("group/share") { PayShareScreen(vm, back) { id -> nav.navigate("group/done/$id") { popUpTo("home") } } }
                composable("group/timeup") { TimeUpScreen(vm, back) { nav.navigate("group/review") { popUpTo("group/cart") } } }
                composable("group/setup") { GroupSetupScreen(vm, back) { nav.navigate("group/invite") { popUpTo("group/intro") { inclusive = true } } } }
                composable("group/invite") { GroupInviteScreen(vm, back) { nav.navigate("group/cart") { popUpTo("group/invite") { inclusive = true } } } }
                composable("group/cart") {
                    if (vm.group?.youAreHost == false) {
                        FriendCartScreen(vm, back, { nav.navigate("menu/${vm.group?.canteenId}") }, { nav.navigate("group/share") }, { nav.home() }) { id -> nav.navigate("group/done/$id") { popUpTo("home") } }
                    } else {
                        GroupCartScreen(vm, back, { nav.navigate("group/invite") }, { nav.navigate("menu/${vm.group?.canteenId}") }, { nav.navigate("group/review") }, { nav.home() }) { nav.navigate("group/timeup") }
                    }
                }
                composable("group/review") { GroupReviewScreen(vm, back) { nav.navigate("group/pay") } }
                composable("group/pay") { GroupPaymentsScreen(vm, back) { id -> nav.navigate("group/done/$id") { popUpTo("home") } } }
                composable("group/done/{id}") { e ->
                    val id = e.arguments?.getString("id")?.toIntOrNull() ?: 0
                    GroupDoneScreen(vm, id, { nav.navigate("tracking/$id") { popUpTo("home") } }) { nav.home() }
                }
            }
        }
        val toast = vm.toast
        androidx.compose.runtime.LaunchedEffect(toast) { if (toast != null) { kotlinx.coroutines.delay(1800); vm.toast = null } }
        androidx.compose.animation.AnimatedVisibility(
            visible = toast != null,
            enter = androidx.compose.animation.slideInVertically { it } + fadeIn(),
            exit = androidx.compose.animation.slideOutVertically { it } + fadeOut(),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp).shadow(8.dp, androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
                    .clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).background(Color(0xFF1F2A44)).padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(androidx.compose.material.icons.Icons.Outlined.CheckCircle, null, tint = c.accent)
                T(vm.toast ?: "", CbType.Title, Color.White, Modifier.weight(1f), maxLines = 1)
                if (vm.cartCount > 0 && route != "cart") T("Cart", CbType.Title, c.accent, Modifier.clickable { vm.toast = null; nav.navigate("cart") })
            }
        }
        androidx.compose.runtime.LaunchedEffect(route, vm.pendingInvite) {
            if (route == "home" && vm.pendingInvite != null) { vm.pendingInvite = null; nav.navigate("group/join") }
        }
        if (route in tabs) BottomBar(route ?: "home", vm.unreadAlerts) { nav.tab(it) }
    }
}

@Composable
private fun BottomBar(current: String, unread: Int, onTab: (String) -> Unit) {
    val c = cb()
    Column(Modifier.fillMaxWidth().background(c.surface)) {
        HorizontalDivider(color = c.border)
        Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
            TabItem("Home", Icons.Outlined.Home, Icons.Filled.Home, current == "home") { onTab("home") }
            TabItem("Orders", Icons.Outlined.ReceiptLong, Icons.Filled.ReceiptLong, current == "orders") { onTab("orders") }
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onTab("scan") }) {
                Box(Modifier.offset(y = (-6).dp).size(52.dp).shadow(6.dp, CircleShape).clip(CircleShape).background(c.accent), contentAlignment = Alignment.Center) {
                    Icon(Icons.Outlined.QrCodeScanner, "Scan", tint = Color(0xFF1C2740))
                }
                T("Scan", CbType.Caption, if (current == "scan") c.text else c.textSecondary)
            }
            Box {
                TabItem("Alerts", Icons.Outlined.Notifications, Icons.Filled.Notifications, current == "alerts") { onTab("alerts") }
                if (unread > 0) Box(Modifier.align(Alignment.TopEnd).offset(x = (-8).dp).size(9.dp).clip(CircleShape).background(c.error))
            }
            TabItem("Profile", Icons.Outlined.Person, Icons.Filled.Person, current == "profile") { onTab("profile") }
        }
    }
}

@Composable
private fun TabItem(label: String, icon: ImageVector, selectedIcon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val c = cb()
    Column(
        Modifier.clip(CircleShape).clickable(onClick = onClick).padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(if (selected) selectedIcon else icon, label, tint = if (selected) c.text else c.textSecondary, modifier = Modifier.size(24.dp))
        T(label, CbType.Caption, if (selected) c.text else c.textSecondary)
    }
}
