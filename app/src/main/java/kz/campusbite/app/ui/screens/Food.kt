package kz.campusbite.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kz.campusbite.app.R
import kz.campusbite.app.data.AppViewModel
import kz.campusbite.app.data.CartLine
import kz.campusbite.app.data.Catalog
import kz.campusbite.app.data.Meal
import kz.campusbite.app.data.tg
import kz.campusbite.app.ui.AddFab
import kz.campusbite.app.ui.AvatarStack
import kz.campusbite.app.ui.BtnKind
import kz.campusbite.app.ui.CbButton
import kz.campusbite.app.ui.CbCard
import kz.campusbite.app.ui.Check
import kz.campusbite.app.ui.ChipKind
import kz.campusbite.app.ui.EmptyState
import kz.campusbite.app.ui.FoodImage
import kz.campusbite.app.ui.IconCircle
import kz.campusbite.app.ui.ListGroup
import kz.campusbite.app.ui.MealImage
import kz.campusbite.app.ui.Pill
import kz.campusbite.app.ui.Radio
import kz.campusbite.app.ui.RowItem
import kz.campusbite.app.ui.Screen
import kz.campusbite.app.ui.SectionHeader
import kz.campusbite.app.ui.Sep
import kz.campusbite.app.ui.SoftBanner
import kz.campusbite.app.ui.StatusChip
import kz.campusbite.app.ui.Stepper
import kz.campusbite.app.ui.T
import kz.campusbite.app.ui.cb
import kz.campusbite.app.ui.theme.CbType

// ---------- shared ----------
@Composable
fun CartConflict(vm: AppViewModel, pending: CartLine?, onDismiss: () -> Unit, onDone: () -> Unit) {
    if (pending == null) return
    val from = Catalog.canteen(vm.cartCanteenId ?: "")?.name ?: "another café"
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { T("Start a new cart?", CbType.DisplayS) },
        text = { T("Your cart has meals from $from. One order can come from one café only. Clear the cart and add ${pending.meal.name}?", CbType.Body, cb().textSecondary) },
        confirmButton = { TextButton({ vm.addToCart(pending, force = true); onDone() }) { T("Start new cart", CbType.Title, cb().error) } },
        dismissButton = { TextButton(onDismiss) { T("Keep my cart", CbType.Title) } },
        containerColor = cb().surface,
    )
}

@Composable
fun MealRow(meal: Meal, vm: AppViewModel, showCanteen: Boolean = false, onOpen: () -> Unit, onQuickAdd: () -> Unit) {
    val c = cb()
    val inCart = vm.qtyInCart(meal.id)
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpen).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                T(meal.name, CbType.Title, modifier = Modifier.weight(1f, fill = false), maxLines = 1)
                T("★ " + "%.1f".format(meal.rating), CbType.Caption, c.textSecondary)
            }
            T(if (showCanteen) (Catalog.canteen(meal.canteenId)?.name ?: "") + " · " + meal.description else meal.description, CbType.BodyS, c.textSecondary, maxLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                T(tg(meal.price), CbType.Title, if (meal.soldOut) c.textSecondary else c.text, strike = meal.soldOut)
                if (meal.oldPrice > 0) T(tg(meal.oldPrice), CbType.BodyS, c.textSecondary, strike = true)
                if (meal.soldOut) StatusChip("Sold out", ChipKind.Error)
                else if (meal.isNew && inCart == 0) StatusChip("New", ChipKind.Warning)
                else if (inCart > 0) StatusChip("In cart × $inCart", ChipKind.Success)
                if (meal.spicy) StatusChip("Spicy", ChipKind.Warning)
            }
        }
        Box(Modifier.size(width = 96.dp, height = 84.dp)) {
            MealImage(meal, Modifier.fillMaxSize())
            if (!meal.soldOut) Box(Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 6.dp)) { AddFab(onQuickAdd) }
        }
    }
}

@Composable
private fun SearchStub(onClick: () -> Unit) {
    val c = cb()
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(c.surface).clickable(onClick = onClick).padding(14.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Outlined.Search, null, tint = c.textSecondary)
        T("Pilaf, lagman, coffee…", CbType.Body, c.textSecondary)
    }
}

// ---------- home ----------
fun busy(ct: kz.campusbite.app.data.Canteen): Pair<String, ChipKind> {
    val now = java.time.LocalTime.now()
    val open = runCatching { now.isAfter(java.time.LocalTime.parse(ct.opensAt)) && now.isBefore(java.time.LocalTime.parse(ct.openUntil)) }.getOrDefault(true)
    return when {
        !open -> "Closed · opens ${ct.opensAt}" to ChipKind.Error
        now.hour in 12..13 || (now.hour == 11 && now.minute >= 40) -> "Busy · ${ct.minutes + 6} min" to ChipKind.Warning
        else -> "Quiet · ${ct.minutes} min" to ChipKind.Success
    }
}

private data class Slide(val img: Int, val tag: String, val title: String, val sub: String, val cta: String)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun HeroCarousel(onSlide: (Int) -> Unit) {
    val slides = listOf(
        Slide(R.drawable.img_doner_plate, "Combo week", "Lunch combos 10% off", "Use STUDENT10 at checkout", "See combos"),
        Slide(R.drawable.img_cheesecake, "Sweet week", "Desserts from 600 ₸", "Medovik −30% until 15:00", "See desserts"),
        Slide(R.drawable.img_pizza, "Eat together", "Group order, no service fee", "4+ friends get +20 points each", "Start a group"),
    )
    val state = androidx.compose.foundation.pager.rememberPagerState { slides.size }
    LaunchedEffect(state) {
        while (true) { kotlinx.coroutines.delay(4500); state.animateScrollToPage((state.currentPage + 1) % slides.size) }
    }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        androidx.compose.foundation.pager.HorizontalPager(state, pageSpacing = 12.dp) { i ->
            val sl = slides[i]
            Box(Modifier.fillMaxWidth().height(170.dp).clip(RoundedCornerShape(20.dp)).clickable { onSlide(i) }) {
                FoodImage(sl.img, Modifier.fillMaxSize(), 0.dp)
                Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xF01F2A44), Color(0x661F2A44), Color(0x001F2A44)))))
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    T(sl.tag, CbType.Caption, Color(0xFF1C2740), Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFFFF2D4)).padding(horizontal = 10.dp, vertical = 3.dp))
                    T(sl.title, CbType.DisplayS, Color.White)
                    T(sl.sub, CbType.BodyS, Color.White)
                    Spacer(Modifier.height(2.dp))
                    T(sl.cta, CbType.Title, Color(0xFF1C2740), Modifier.clip(RoundedCornerShape(12.dp)).background(Color.White).padding(horizontal = 14.dp, vertical = 8.dp))
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(slides.size) { i ->
                Box(Modifier.padding(3.dp).height(6.dp).width(if (state.currentPage == i) 18.dp else 6.dp).clip(CircleShape)
                    .background(if (state.currentPage == i) cb().accent else cb().border))
            }
        }
    }
}

@Composable
private fun Countdown(until: java.time.LocalTime): String {
    var now by remember { mutableStateOf(java.time.LocalTime.now()) }
    LaunchedEffect(Unit) { while (true) { kotlinx.coroutines.delay(1000); now = java.time.LocalTime.now() } }
    val secs = java.time.Duration.between(now, until).seconds.let { if (it < 0) it + 24 * 3600 else it }
    return "%02d:%02d:%02d".format(secs / 3600, (secs % 3600) / 60, secs % 60)
}

@Composable
fun HomeScreen(
    vm: AppViewModel, onSearch: () -> Unit, onAlerts: () -> Unit, onCanteens: () -> Unit, onCanteen: (String) -> Unit,
    onMeal: (String) -> Unit, onTrack: (Int) -> Unit, onGroup: () -> Unit, onFavourites: () -> Unit, onCart: () -> Unit,
    onCategory: (String) -> Unit = {}, onJoin: () -> Unit = {}, onRestaurants: () -> Unit = {},
) {
    val c = cb()
    var pending by remember { mutableStateOf<CartLine?>(null) }
    val first = vm.userName.substringBefore(" ").ifBlank { "student" }
    val all = vm.canteens.flatMap { Catalog.mealsOf(it.id) }.filter { vm.visible(it) }
    val popular = all.filter { it.ordersToday > 0 && it.category != "Desserts" }.distinctBy { it.name }.sortedByDescending { it.ordersToday }.take(4)
    val sweets = all.filter { it.category == "Desserts" }.distinctBy { it.name }.take(8)
    val deal = Catalog.mealsOf(vm.mainCanteen.id).firstOrNull { it.oldPrice > 0 }
    val active = vm.orders.firstOrNull { it.active }
    val hour = java.time.LocalTime.now().hour
    val greet = when (hour) { in 5..11 -> "Good morning"; in 12..17 -> "Good afternoon"; else -> "Good evening" }
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f).clickable(onClick = onCanteens)) {
                    T("$greet, $first", CbType.BodyS, c.textSecondary)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(Icons.Outlined.Place, null, tint = c.accent, modifier = Modifier.size(16.dp))
                        T("${vm.university.short}, ${vm.mainCanteen.name}", CbType.Title)
                    }
                }
                BadgedBox(badge = { if (vm.unreadAlerts > 0) Badge(containerColor = c.error) { T("${vm.unreadAlerts}", CbType.Caption, Color.White) } }) {
                    IconCircle(Icons.Outlined.Notifications, "Alerts", onAlerts)
                }
            }
            T("What are we eating today?", CbType.DisplayL)
            SearchStub(onSearch)

            if (active != null) {
                val ct = Catalog.canteen(active.canteenId)
                CbCard(bg = c.primary, onClick = { onTrack(active.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Outlined.Schedule, null, tint = c.accent)
                        Column(Modifier.weight(1f)) {
                            T("Order #${active.id} · ${active.status.label}", CbType.Title, Color.White)
                            T("${ct?.name}, pickup at ${active.pickup}", CbType.BodyS, Color(0xFFFFF2D4))
                        }
                        T("Track", CbType.Title, c.accent)
                    }
                }
            }

            HeroCarousel { i -> when (i) { 0 -> onCategory("Combos"); 1 -> onCategory("Desserts"); else -> onGroup() } }

            // categories
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Catalog.categories.forEach { k ->
                    Column(Modifier.width(72.dp).clickable { onCategory(k.label) }, horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FoodImage(k.image, Modifier.size(64.dp), 32.dp)
                        T(k.label, CbType.Caption, maxLines = 1)
                    }
                }
            }

            // deal of the day
            if (deal != null) {
                val left = Countdown(java.time.LocalTime.of(15, 0))
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.surface).clickable { onMeal(deal.id) }.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box {
                        MealImage(deal, Modifier.size(width = 112.dp, height = 96.dp), 16.dp)
                        T("−${100 - deal.price * 100 / deal.oldPrice}%", CbType.Caption, Color.White, Modifier.padding(6.dp).clip(RoundedCornerShape(8.dp)).background(c.error).padding(horizontal = 6.dp, vertical = 2.dp))
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        T("DEAL OF THE DAY", CbType.Caption, c.accent)
                        T(deal.name, CbType.Title)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            T(tg(deal.price), CbType.Title)
                            T(tg(deal.oldPrice), CbType.BodyS, c.textSecondary, strike = true)
                        }
                        T("Ends in $left", CbType.BodyS, c.error)
                    }
                    AddFab { if (!vm.addToCart(CartLine(deal))) pending = CartLine(deal) }
                }
            }

            // group order entry
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(c.accentSoft).padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.clickable(onClick = onGroup)) {
                    AvatarStack(listOf("AS" to 2, "DN" to 1, "MB" to 3), 34.dp)
                    Column(Modifier.weight(1f)) {
                        T("Order with friends", CbType.Title)
                        T("One pickup, everyone pays for own meal", CbType.BodyS, c.textSecondary)
                    }
                    Icon(Icons.Outlined.Groups, null, tint = c.text)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    T("Start a group", CbType.Caption, Color.White, Modifier.clip(RoundedCornerShape(50)).background(c.primary).clickable(onClick = onGroup).padding(horizontal = 12.dp, vertical = 7.dp))
                    T("I have an invite", CbType.Caption, c.text, Modifier.clip(RoundedCornerShape(50)).background(c.surface).clickable(onClick = onJoin).padding(horizontal = 12.dp, vertical = 7.dp))
                }
            }

            SectionHeader("Cafés near ${vm.university.short}", "See all", onCanteens)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                vm.canteens.forEach { ct ->
                    Column(Modifier.width(220.dp).clip(RoundedCornerShape(18.dp)).background(c.surface).clickable { onCanteen(ct.id) }) {
                        Box {
                            FoodImage(ct.cover, Modifier.fillMaxWidth().height(120.dp), 0.dp)
                            Box(Modifier.padding(8.dp)) { val (t, k) = busy(ct); StatusChip(t, k) }
                        }
                        Column(Modifier.padding(12.dp)) {
                            T(ct.name, CbType.Title)
                            T("★ ${ct.rating} · ${ct.place}", CbType.BodyS, c.textSecondary, maxLines = 1)
                        }
                    }
                }
            }

            SectionHeader(if (Catalog.cityKey(vm.universityId) == "astana") "Restaurants in Astana" else "Restaurants in Almaty", "See all", onRestaurants)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Catalog.restaurantsFor(vm.universityId).forEach { r -> RestaurantCard(r, Modifier.width(240.dp)) { onCanteen(r.id) } }
            }

            SectionHeader("Popular today", "Saved", onFavourites)
            ListGroup {
                popular.forEachIndexed { i, m ->
                    MealRow(m, vm, showCanteen = true, onOpen = { onMeal(m.id) }, onQuickAdd = { if (!vm.addToCart(CartLine(m))) pending = CartLine(m) })
                    if (i < popular.lastIndex) Sep()
                }
            }

            SectionHeader("Sweet tooth", "All desserts") { onCategory("Desserts") }
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                sweets.forEach { m ->
                    Column(Modifier.width(150.dp).clip(RoundedCornerShape(18.dp)).background(c.surface).clickable { onMeal(m.id) }) {
                        Box {
                            MealImage(m, Modifier.fillMaxWidth().height(110.dp), 0.dp)
                            Box(Modifier.align(Alignment.BottomEnd).padding(8.dp)) { AddFab { if (!vm.addToCart(CartLine(m))) pending = CartLine(m) } }
                            if (m.isNew) Box(Modifier.padding(8.dp)) { StatusChip("New", ChipKind.Warning) }
                        }
                        Column(Modifier.padding(10.dp)) {
                            T(m.name, CbType.Title, maxLines = 1)
                            T(tg(m.price) + "  ★ " + "%.1f".format(m.rating), CbType.BodyS, c.textSecondary)
                        }
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }
        if (vm.cartCount > 0) {
            Box(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                CbButton("Cart · ${vm.cartCount} items", onCart, BtnKind.Primary, tg(vm.subtotal))
            }
        }
    }
    CartConflict(vm, pending, { pending = null }, { pending = null })
}

// ---------- restaurants ----------
@Composable
fun RestaurantCard(r: kz.campusbite.app.data.Canteen, modifier: Modifier = Modifier.fillMaxWidth(), onClick: () -> Unit) {
    val c = cb()
    Column(modifier.clip(RoundedCornerShape(18.dp)).background(c.surface).clickable(onClick = onClick)) {
        Box {
            FoodImage(r.cover, Modifier.fillMaxWidth().height(130.dp), 0.dp)
            Box(Modifier.padding(8.dp)) { StatusChip("Delivery · ${r.eta}", ChipKind.Success) }
        }
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                T(r.name, CbType.Title, modifier = Modifier.weight(1f))
                Icon(Icons.Filled.Star, null, tint = c.accent, modifier = Modifier.size(15.dp)); T(" ${r.rating}", CbType.Title)
            }
            Row { T(r.cuisine, CbType.BodyS, c.textSecondary); T(" · " + r.place + " · ", CbType.BodyS, c.textSecondary, maxLines = 1); T("Delivery fee {0}".replace("{0}", tg(r.deliveryFee)), CbType.BodyS, c.textSecondary, maxLines = 1) }
        }
    }
}

@Composable
fun RestaurantsScreen(vm: AppViewModel, onBack: () -> Unit, onOpen: (String) -> Unit) {
    val c = cb()
    var cuisine by rememberSaveable { mutableStateOf("All cuisines") }
    val all = Catalog.restaurantsFor(vm.universityId)
    val shown = if (cuisine == "All cuisines") all else all.filter { it.cuisine == cuisine }
    Screen(if (Catalog.cityKey(vm.universityId) == "astana") "Restaurants in Astana" else "Restaurants in Almaty", onBack) {
        T("Delivery to {0}".replace("{0}", vm.address), CbType.BodyS, c.textSecondary)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (listOf("All cuisines") + all.map { it.cuisine }.distinct()).forEach { k -> Pill(k, cuisine == k, { cuisine = k }) }
        }
        shown.forEach { r -> RestaurantCard(r) { onOpen(r.id) } }
        kz.campusbite.app.ui.Note(Icons.Outlined.Schedule, "Demo menus: prices and dishes are examples, not the real menu.")
    }
}

// ---------- category ----------
@Composable
fun CategoryScreen(vm: AppViewModel, label: String, onBack: () -> Unit, onMeal: (String) -> Unit) {
    val cat = Catalog.categories.firstOrNull { it.label == label }
    val keys = cat?.keys ?: listOf(label)
    var pending by remember { mutableStateOf<CartLine?>(null) }
    var sort by rememberSaveable { mutableStateOf("Popular") }
    val list0 = vm.canteens.flatMap { Catalog.mealsOf(it.id) }.filter { it.category in keys && vm.visible(it) }
    val list = when (sort) { "Cheapest" -> list0.sortedBy { it.price }; "Top rated" -> list0.sortedByDescending { it.rating }; else -> list0.sortedByDescending { it.ordersToday } }
    Screen(label, onBack) {
        if (cat != null) Box(Modifier.fillMaxWidth().height(140.dp).clip(RoundedCornerShape(20.dp))) {
            FoodImage(cat.image, Modifier.fillMaxSize(), 0.dp)
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x001F2A44), Color(0xCC1F2A44)))))
            Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                T(label, CbType.DisplayS, Color.White)
                T("${list.size} meals in cafés near ${vm.university.short}", CbType.BodyS, Color.White)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { listOf("Popular", "Cheapest", "Top rated").forEach { s -> Pill(s, sort == s, { sort = s }) } }
        if (list.isEmpty()) EmptyState(Icons.Outlined.SearchOff, "Nothing here yet", "Try another category or turn off food preferences in Profile.")
        else ListGroup {
            list.forEachIndexed { i, m ->
                MealRow(m, vm, showCanteen = true, onOpen = { onMeal(m.id) }, onQuickAdd = { if (!vm.addToCart(CartLine(m))) pending = CartLine(m) })
                if (i < list.lastIndex) Sep()
            }
        }
    }
    CartConflict(vm, pending, { pending = null }, { pending = null })
}

// ---------- search ----------
@Composable
fun SearchScreen(vm: AppViewModel, onBack: () -> Unit, onMeal: (String) -> Unit) {
    val c = cb()
    var q by rememberSaveable { mutableStateOf("") }
    var pending by remember { mutableStateOf<CartLine?>(null) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    val all = vm.canteens.flatMap { Catalog.mealsOf(it.id) }.filter { vm.visible(it) }
    val res = if (q.isBlank()) emptyList() else all.filter { it.name.contains(q, true) || it.description.contains(q, true) || it.category.contains(q, true) }
    Screen("Search", onBack) {
        CbField(q, { q = it }, "Meal, drink or café", Icons.Outlined.Search, modifier = Modifier.focusRequester(focus))
        if (q.isBlank()) {
            T("Popular searches", CbType.Title)
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Pilaf", "Lagman", "Latte", "Doner", "Soup", "Pizza").forEach { s -> Pill(s, false, { q = s }) }
            }
            if (vm.filters.isNotEmpty()) T("Food preferences are on: ${vm.filters.joinToString { if (it == "nospicy") "no spicy" else it }}", CbType.BodyS, c.textSecondary)
        } else if (res.isEmpty()) {
            EmptyState(Icons.Outlined.SearchOff, "Nothing found for “$q”", "Check the spelling or try another word, like “soup” or “coffee”.")
        } else {
            T("${res.size} results", CbType.BodyS, c.textSecondary)
            ListGroup {
                res.forEachIndexed { i, m ->
                    MealRow(m, vm, showCanteen = true, onOpen = { onMeal(m.id) }, onQuickAdd = { if (!vm.addToCart(CartLine(m))) pending = CartLine(m) })
                    if (i < res.lastIndex) Sep()
                }
            }
        }
    }
    CartConflict(vm, pending, { pending = null }, { pending = null })
}

// ---------- canteens ----------
@Composable
fun CanteensScreen(vm: AppViewModel, onBack: () -> Unit, onCanteen: (String) -> Unit, onChangeUni: () -> Unit) {
    val c = cb()
    Screen("Cafés", onBack) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            T(vm.university.name, CbType.BodyS, c.textSecondary, Modifier.weight(1f))
            T("Change", CbType.Title, c.link, Modifier.clickable(onClick = onChangeUni))
        }
        vm.canteens.forEach { ct ->
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(18.dp)).background(c.surface).clickable { onCanteen(ct.id) }) {
                FoodImage(ct.cover, Modifier.fillMaxWidth().height(130.dp), 0.dp)
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        T(ct.name, CbType.Title)
                        T("${ct.place} · open until ${ct.openUntil}", CbType.BodyS, c.textSecondary)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, null, tint = c.accent, modifier = Modifier.size(16.dp)); T(" ${ct.rating}", CbType.Title)
                        }
                        T("${ct.minutes} min", CbType.BodyS, c.textSecondary)
                    }
                }
            }
        }
        kz.campusbite.app.ui.Note(Icons.Outlined.Schedule, "Demo menus: prices and dishes are examples, not the real menu.")
    }
}

// ---------- menu ----------
@Composable
fun MenuScreen(vm: AppViewModel, canteenId: String, onBack: () -> Unit, onMeal: (String) -> Unit, onCart: () -> Unit, onGroupCart: () -> Unit, onSearch: () -> Unit) {
    val c = cb()
    val ct = Catalog.canteen(canteenId) ?: return
    val meals = Catalog.mealsOf(canteenId).filter { vm.visible(it) }
    var cat by rememberSaveable { mutableStateOf("All") }
    var pending by remember { mutableStateOf<CartLine?>(null) }
    val g = vm.group
    val inGroup = vm.groupMode && g != null
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(190.dp)) {
                FoodImage(ct.cover, Modifier.fillMaxSize(), 0.dp)
                Row(Modifier.fillMaxWidth().padding(16.dp)) {
                    IconCircle(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
                    Spacer(Modifier.weight(1f))
                    IconCircle(Icons.Outlined.Search, "Search", onSearch)
                }
            }
            Column(Modifier.padding(horizontal = 18.dp).offset(y = (-34).dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(
                    Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp)).background(c.surface).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    T(ct.name, CbType.DisplayS)
                    if (ct.restaurant) Row { T(ct.cuisine, CbType.BodyS, c.textSecondary); T(" · ", CbType.BodyS, c.textSecondary); T(ct.place, CbType.BodyS, c.textSecondary) }
                    else T(ct.place, CbType.BodyS, c.textSecondary)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                        Column { T("★ ${ct.rating}", CbType.Title); T("rating", CbType.BodyS, c.textSecondary) }
                        if (ct.restaurant) {
                            Column { T(ct.eta, CbType.Title); T("delivery", CbType.BodyS, c.textSecondary) }
                            Column { T(tg(ct.deliveryFee), CbType.Title); T("Delivery fee", CbType.BodyS, c.textSecondary) }
                        } else {
                            Column { T("{0} min".replace("{0}", "${ct.minutes}"), CbType.Title); T("pickup", CbType.BodyS, c.textSecondary) }
                            Column { T("Open", CbType.Title, c.success); T("until {0}".replace("{0}", ct.openUntil), CbType.BodyS, c.textSecondary) }
                        }
                    }
                    if (ct.restaurant) T("Demo menu: prices are examples.", CbType.Caption, c.textSecondary)
                }
                if (inGroup) {
                    SoftBanner(c.primary) {
                        AvatarStack(g!!.active.map { it.initials to it.color }, 30.dp)
                        Column(Modifier.weight(1f)) {
                            T("${g.name} · ${g.active.size} people", CbType.Title, Color.White)
                            T("You add for yourself · closes at ${g.closesAt}", CbType.BodyS, Color(0xFFFFF2D4))
                        }
                    }
                }
                Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("All") + ct.categories).forEach { k ->
                        val n = if (k == "All") meals.size else meals.count { it.category == k }
                        Pill("$k $n", cat == k, { cat = k })
                    }
                }
                val shown = if (cat == "All") meals else meals.filter { it.category == cat }
                val groups = shown.groupBy { it.category }
                if (shown.isEmpty()) T("No meals match your food preferences here.", CbType.Body, c.textSecondary)
                groups.forEach { (k, list) ->
                    T(k, CbType.Title)
                    ListGroup {
                        list.forEachIndexed { i, m ->
                            MealRow(m, vm, onOpen = { onMeal(m.id) }, onQuickAdd = { if (!vm.addToCart(CartLine(m))) pending = CartLine(m) })
                            if (i < list.lastIndex) Sep()
                        }
                    }
                }
            }
        }
        val count = if (inGroup) g!!.members.first { it.isYou }.lines.sumOf { it.qty } else if (vm.cartCanteenId == canteenId) vm.cartCount else 0
        if (inGroup) {
            Box(Modifier.background(c.surface).padding(horizontal = 18.dp, vertical = 12.dp)) {
                CbButton("Group cart · ${g!!.active.sumOf { m -> m.lines.sumOf { it.qty } }} items", onGroupCart, BtnKind.Primary, tg(g.total))
            }
        } else if (count > 0) {
            Box(Modifier.background(c.surface).padding(horizontal = 18.dp, vertical = 12.dp)) {
                CbButton("View cart · $count items", onCart, BtnKind.Primary, tg(vm.subtotal))
            }
        }
    }
    CartConflict(vm, pending, { pending = null }, { pending = null })
}

// ---------- meal details ----------
@Composable
fun MealScreen(vm: AppViewModel, mealId: String, onBack: () -> Unit, onAdded: () -> Unit) {
    val c = cb()
    val meal = Catalog.meal(mealId) ?: return
    var large by rememberSaveable { mutableStateOf(false) }
    var addons by remember { mutableStateOf(setOf<String>()) }
    var qty by rememberSaveable { mutableIntStateOf(1) }
    var note by rememberSaveable { mutableStateOf("") }
    var pending by remember { mutableStateOf<CartLine?>(null) }
    val line = CartLine(meal, large, meal.addons.filter { it.id in addons }, qty, note.trim())
    val fav = meal.id in vm.favourites
    Column(Modifier.fillMaxSize().background(c.bg)) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Box(Modifier.fillMaxWidth().height(300.dp)) {
                MealImage(meal, Modifier.fillMaxSize(), 0.dp)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0x55000000), Color.Transparent, Color.Transparent))))
                Row(Modifier.fillMaxWidth().padding(16.dp)) {
                    IconCircle(Icons.AutoMirrored.Filled.ArrowBack, "Back", onBack)
                    Spacer(Modifier.weight(1f))
                    IconCircle(if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder, "Save", { vm.toggleFavourite(meal.id) }, tint = if (fav) c.error else c.text)
                }
            }
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                T(meal.name, CbType.DisplayL)
                T(meal.description, CbType.Body, c.textSecondary)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    T(tg(meal.price), CbType.DisplayS)
                    if (meal.oldPrice > 0) T(tg(meal.oldPrice), CbType.Body, c.textSecondary, strike = true)
                    Spacer(Modifier.weight(1f))
                    Icon(Icons.Filled.Star, null, tint = c.accent, modifier = Modifier.size(18.dp))
                    T("%.1f".format(meal.rating) + " · ${meal.reviews} reviews", CbType.BodyS, c.textSecondary)
                }
                T(Catalog.canteen(meal.canteenId)?.name ?: "", CbType.BodyS, c.textSecondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("${meal.kcal}" to "kcal", "${meal.protein} g" to "protein", "${meal.fat} g" to "fat", "${meal.carbs} g" to "carbs").forEach { (v, k) ->
                        Column(Modifier.weight(1f).clip(RoundedCornerShape(14.dp)).background(c.surface).padding(vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            T(v, CbType.Title); T(k, CbType.Caption, c.textSecondary)
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip("Halal", ChipKind.Success)
                    if (meal.veg) StatusChip("Vegetarian", ChipKind.Success)
                    if (meal.spicy) StatusChip("Spicy", ChipKind.Warning)
                }
                if (meal.soldOut) {
                    CbCard(bg = c.errorSoft, padding = 12.dp) { T("Sold out for today. It comes back tomorrow at 9:00.", CbType.BodyS, c.error) }
                }
                if (meal.largeExtra > 0) {
                    T("Portion", CbType.Title)
                    ListGroup {
                        RowItem("Regular", null, leading = { Radio(!large) }, trailing = { T(tg(meal.price), CbType.BodyS, c.textSecondary) }, onClick = { large = false })
                        Sep()
                        RowItem("Large", null, leading = { Radio(large) }, trailing = { T("+" + tg(meal.largeExtra), CbType.BodyS, c.textSecondary) }, onClick = { large = true })
                    }
                }
                if (meal.addons.isNotEmpty()) {
                    T("Add-ons", CbType.Title)
                    ListGroup {
                        meal.addons.forEachIndexed { i, a ->
                            val on = a.id in addons
                            RowItem(a.name, null, leading = { Check(on) }, trailing = { T("+" + tg(a.price), CbType.BodyS, c.textSecondary) },
                                onClick = { addons = if (on) addons - a.id else addons + a.id })
                            if (i < meal.addons.lastIndex) Sep()
                        }
                    }
                }
                T("Note for the kitchen", CbType.Title)
                CbField(note, { if (it.length <= 80) note = it }, "e.g. no onion, less salt")
                T("Allergies? Ask at ${Catalog.canteen(meal.canteenId)?.counter}. All meat is halal.", CbType.BodyS, c.textSecondary)
                val pairs = Catalog.mealsOf(meal.canteenId).filter { it.id != meal.id && !it.soldOut && (it.category in listOf("Desserts", "Drinks", "Coffee", "Salads") ) && it.category != meal.category }.take(6)
                if (pairs.isNotEmpty()) {
                    T("Goes well with", CbType.Title)
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pairs.forEach { p ->
                            Column(Modifier.width(120.dp).clip(RoundedCornerShape(16.dp)).background(c.surface)) {
                                MealImage(p, Modifier.fillMaxWidth().height(80.dp), 0.dp)
                                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) { T(p.name, CbType.Caption, maxLines = 1); T(tg(p.price), CbType.BodyS, c.textSecondary) }
                                    Box(Modifier.size(28.dp).clip(CircleShape).background(c.accentSoft).clickable { if (!vm.addToCart(CartLine(p))) pending = CartLine(p) }, contentAlignment = Alignment.Center) { T("+", CbType.Title) }
                                }
                            }
                        }
                    }
                }
                T("Reviews", CbType.Title)
                val reviews = when (meal.category) {
                    "Desserts" -> listOf(Triple("Aruzhan", 5, "Fresh and not too sweet. Perfect with latte."), Triple("Dias", 4, "Big piece for this price."))
                    "Coffee", "Drinks" -> listOf(Triple("Madina", 5, "Ready in 3 minutes, still hot when I came."), Triple("Aidar", 4, "Good, but I want oat milk."))
                    else -> listOf(Triple("Dias", 5, "Tastes like home. Portion is big."), Triple("Aruzhan", 4, "Hot and fast. A bit salty for me."), Triple("Madina", 5, "Best lunch on campus."))
                }
                ListGroup {
                    reviews.forEachIndexed { i, (who, st, txt) ->
                        Row(Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            kz.campusbite.app.ui.Avatar(who.take(1) + "S", i + 1, 34.dp)
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row { T(who, CbType.Title, modifier = Modifier.weight(1f)); T("★".repeat(st), CbType.Caption, c.accent) }
                                T(txt, CbType.BodyS, c.textSecondary)
                            }
                        }
                        if (i < reviews.lastIndex) Sep()
                    }
                }
            }
        }
        Row(
            Modifier.fillMaxWidth().background(c.surface).padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically,
        ) {
            Stepper(qty, { if (qty > 1) qty-- }, { if (qty < 20) qty++ })
            CbButton(
                if (vm.groupMode && vm.group != null) "Add for me" else "Add", {
                    if (vm.addToCart(line)) { onAdded() } else { pending = line }
                }, BtnKind.Accent, tg(line.total), enabled = !meal.soldOut, modifier = Modifier.weight(1f),
            )
        }
    }
    CartConflict(vm, pending, { pending = null }, { pending = null; onAdded() })
}

// ---------- favourites ----------
@Composable
fun FavouritesScreen(vm: AppViewModel, onBack: () -> Unit, onMeal: (String) -> Unit, onHome: () -> Unit) {
    val list = vm.favourites.mapNotNull { Catalog.meal(it) }
    var pending by remember { mutableStateOf<CartLine?>(null) }
    Screen("Favourites", onBack) {
        if (list.isEmpty()) {
            EmptyState(Icons.Filled.FavoriteBorder, "No favourites yet", "Tap the heart on a meal to save it here. Then you can order it again in two taps.") {
                CbButton("Find something tasty", onHome, BtnKind.Accent)
            }
        } else ListGroup {
            list.forEachIndexed { i, m ->
                MealRow(m, vm, showCanteen = true, onOpen = { onMeal(m.id) }, onQuickAdd = { if (!vm.addToCart(CartLine(m))) pending = CartLine(m) })
                if (i < list.lastIndex) Sep()
            }
        }
    }
    CartConflict(vm, pending, { pending = null }, { pending = null })
}

@Suppress("unused")
private val keepCircle = CircleShape
