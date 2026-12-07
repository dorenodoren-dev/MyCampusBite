package kz.campusbite.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Stars
import androidx.compose.material.icons.outlined.TableRestaurant
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kz.campusbite.app.data.AppViewModel
import kz.campusbite.app.data.CartLine
import kz.campusbite.app.data.Catalog
import kz.campusbite.app.data.tg
import kz.campusbite.app.ui.AvatarStack
import kz.campusbite.app.ui.BtnKind
import kz.campusbite.app.ui.CbButton
import kz.campusbite.app.ui.CbCard
import kz.campusbite.app.ui.Chevron
import kz.campusbite.app.ui.ChipKind
import kz.campusbite.app.ui.EmptyState
import kz.campusbite.app.ui.HeroIcon
import kz.campusbite.app.ui.IconBox
import kz.campusbite.app.ui.IconCircle
import kz.campusbite.app.ui.KV
import kz.campusbite.app.ui.ListGroup
import kz.campusbite.app.ui.MealImage
import kz.campusbite.app.ui.Note
import kz.campusbite.app.ui.Pill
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
import kz.campusbite.app.ui.clickableNoIndication
import kz.campusbite.app.ui.theme.CbType

@Composable
fun CartLineRow(line: CartLine, onMinus: () -> Unit, onPlus: () -> Unit) {
    val c = cb()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            MealImage(line.meal, Modifier.size(56.dp), 12.dp)
            Column(Modifier.weight(1f)) {
                T(line.meal.name, CbType.Title)
                T(line.subtitle, CbType.BodyS, c.textSecondary, maxLines = 2)
                T(tg(line.total), CbType.Title)
            }
        }
        Stepper(line.qty, onMinus, onPlus, compact = true)
    }
}

@Composable
fun CartScreen(vm: AppViewModel, onBack: () -> Unit, onPromo: () -> Unit, onCheckout: () -> Unit, onHome: () -> Unit, onGroup: () -> Unit, onMeal: (String) -> Unit) {
    val c = cb()
    val ct = Catalog.canteen(vm.cartCanteenId ?: "")
    if (vm.cart.isEmpty() || ct == null) {
        Screen("Your cart", onBack) {
            EmptyState(Icons.Outlined.ShoppingBag, "Your cart is empty", "Add a meal from any canteen. We keep it warm until your pickup time.") {
                CbButton("Go to menu", onHome, BtnKind.Accent)
            }
        }
        return
    }
    val suggestions = Catalog.mealsOf(ct.id).filter { m -> !m.soldOut && vm.visible(m) && vm.cart.none { it.meal.id == m.id } && (m.category == "Drinks" || m.category == "Coffee" || m.category == "Snacks" || m.category == "Sides" || m.category == "Bakery") }.take(3)
    Screen(
        "Your cart", onBack,
        right = { IconCircle(Icons.Filled.Close, "Clear", { vm.cart.toList().forEach { l -> vm.changeQty(l, -l.qty) } }) },
        footer = { CbButton("Go to checkout", onCheckout, BtnKind.Primary, tg(vm.total)) },
    ) {
        T("${ct.name} · ${ct.place}", CbType.BodyS, c.textSecondary)
        ListGroup {
            vm.cart.forEachIndexed { i, l ->
                Column(Modifier.padding(14.dp)) { CartLineRow(l, { vm.changeQty(l, -1) }, { vm.changeQty(l, 1) }) }
                if (i < vm.cart.lastIndex) Sep()
            }
        }
        ListGroup {
            val p = vm.promo
            RowItem(
                if (p == null) "Add a promo code" else "${p.code} applied",
                if (p == null) "Student discounts, bonus codes" else p.title,
                leading = { IconBox(Icons.Outlined.LocalOffer, if (p == null) c.bg else c.successSoft, if (p == null) c.text else c.success) },
                onClick = onPromo, subColor = if (p == null) c.textSecondary else c.success,
            )
        }
        SoftBanner(c.accentSoft) {
            AvatarStack(listOf("AS" to 2, "DN" to 1), 32.dp)
            Column(Modifier.weight(1f)) {
                T("Order with friends", CbType.Title)
                T("Turn this into a group order", CbType.BodyS, c.textSecondary)
            }
            T("Start", CbType.Title, c.link, Modifier.clickableNoIndication(onGroup))
        }
        if (suggestions.isNotEmpty()) {
            T("Goes well with", CbType.Title)
            ListGroup {
                suggestions.forEachIndexed { i, m ->
                    RowItem(m.name, tg(m.price), leading = { MealImage(m, Modifier.size(44.dp), 10.dp) },
                        trailing = { kz.campusbite.app.ui.AddFab { vm.addToCart(CartLine(m)) } }, onClick = { onMeal(m.id) })
                    if (i < suggestions.lastIndex) Sep()
                }
            }
        }
        CbCard(spacing = 8.dp) {
            KV("Subtotal", tg(vm.subtotal))
            if (vm.discount > 0) KV("Promo ${vm.promo?.code}", tg(-vm.discount), vColor = c.success)
            KV("Service fee", "0 ₸")
            if (vm.deliveryFee > 0) KV("Delivery fee", tg(vm.deliveryFee))
            Sep()
            KV("Total", tg(vm.total), big = true)
        }
        if (ct.restaurant) Note(Icons.Outlined.Place, "Delivery to {0}".replace("{0}", vm.address))
        else Note(Icons.Outlined.Place, "Pickup at ${ct.name}, ${ct.counter}. Ready in about ${ct.minutes} min after payment.")
    }
}

@Composable
fun PromoScreen(vm: AppViewModel, onBack: () -> Unit) {
    val c = cb()
    var code by rememberSaveable { mutableStateOf(vm.promo?.code ?: "") }
    var err by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf(vm.promo != null) }
    Screen("Promo code", onBack, footer = {
        CbButton(if (ok) "Done" else "Apply", {
            if (ok) { onBack() } else { err = vm.applyPromo(code); ok = err == null }
        }, if (ok) BtnKind.Primary else BtnKind.Accent, enabled = code.isNotBlank())
    }) {
        CbField(code, { code = it.uppercase(); err = null; ok = false }, "Enter code, e.g. STUDENT10", Icons.Outlined.LocalOffer, error = err != null)
        if (err != null) SoftBanner(c.errorSoft) { androidx.compose.material3.Icon(Icons.Outlined.ErrorOutline, null, tint = c.error); T(err!!, CbType.BodyS, c.error) }
        if (ok && vm.promo != null) SoftBanner(c.successSoft) {
            androidx.compose.material3.Icon(Icons.Outlined.Check, null, tint = c.success)
            T("${vm.promo!!.code} applied: you save ${tg(vm.discount)}", CbType.BodyS, c.success, Modifier.weight(1f))
            T("Remove", CbType.Title, c.error, Modifier.clickableNoIndication { vm.removePromo(); ok = false; code = "" })
        }
        T("Available for you", CbType.Title)
        ListGroup {
            vm.promos.forEachIndexed { i, p ->
                val usable = vm.subtotal >= p.min
                RowItem(p.code, p.title + if (!usable) " · from ${tg(p.min)}" else "",
                    leading = { IconBox(Icons.Outlined.LocalOffer, c.accentSoft, c.text) },
                    trailing = { if (vm.promo?.code == p.code) StatusChip("Applied", ChipKind.Success) else T("Use", CbType.Title, if (usable) c.link else c.textSecondary) },
                    onClick = { code = p.code; err = vm.applyPromo(p.code); ok = err == null })
                if (i < vm.promos.lastIndex) Sep()
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CheckoutScreen(vm: AppViewModel, onBack: () -> Unit, onPayment: () -> Unit, onPay: () -> Unit, onGroup: () -> Unit) {
    val c = cb()
    val ct = Catalog.canteen(vm.cartCanteenId ?: "") ?: return
    val slots = remember { vm.slots() }
    if (vm.pickupSlot == null || slots.none { it.first == vm.pickupSlot && !it.second }) vm.pickupSlot = slots.first { !it.second }.first
    var fullTapped by remember { mutableStateOf<String?>(null) }
    val pm = vm.payments.first { it.id == vm.paymentId }
    Screen("Checkout", onBack, footer = { CbButton("Pay", onPay, BtnKind.Accent, tg(vm.total)) }) {
        if (ct.restaurant) {
            T("Delivery address", CbType.Title)
            CbField(vm.address, { vm.saveAddress(it) }, "Street, house, flat", Icons.Outlined.Place)
            CbField(vm.courierNote, { vm.courierNote = it }, "Comment for the courier, e.g. call at the gate")
            ListGroup { RowItem("${ct.name} · ${ct.cuisine}", "Delivery in {0}".replace("{0}", ct.eta), leading = { IconBox(Icons.Outlined.ShoppingBag) }, trailing = null) }
        } else {
        T("Pickup place", CbType.Title)
        ListGroup {
            RowItem("${ct.name}, ${ct.counter}", ct.place, leading = { IconBox(Icons.Outlined.Place) }, trailing = null)
            if (vm.table != null) { Sep(); RowItem("Table ${vm.table}", "We bring the order to your table", leading = { IconBox(Icons.Outlined.TableRestaurant) }, trailing = { T("Remove", CbType.Title, c.error, Modifier.clickableNoIndication { vm.table = null }) }) }
        }
        T("Pickup time, today", CbType.Title)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            slots.forEach { (s, full) ->
                Pill(s, vm.pickupSlot == s, { if (full) { fullTapped = s } else { vm.pickupSlot = s; fullTapped = null } })
            }
        }
        val full = slots.firstOrNull { it.second }?.first
        if (fullTapped != null) SoftBanner(c.errorSoft) { androidx.compose.material3.Icon(Icons.Outlined.ErrorOutline, null, tint = c.error); T("$fullTapped is fully booked. The kitchen can’t take more orders for this time.", CbType.BodyS, c.error, Modifier.weight(1f)) }
        else if (full != null) T("$full is fully booked", CbType.BodyS, c.textSecondary)
        }
        T("Payment", CbType.Title)
        ListGroup {
            RowItem(pm.label, "Tap to change", leading = { IconBox(Icons.Outlined.CreditCard) }, onClick = onPayment)
            Sep()
            RowItem("Use bonus points", "You have ${vm.bonus} pts · 1 pt = 1 ₸",
                leading = { IconBox(Icons.Outlined.Stars, c.accentSoft) },
                trailing = {
                    Switch(vm.useBonus, { vm.useBonus = it }, colors = SwitchDefaults.colors(checkedTrackColor = c.accent, checkedThumbColor = androidx.compose.ui.graphics.Color.White))
                })
        }
        CbCard(spacing = 8.dp) {
            if (ct.restaurant) KV("Delivery", ct.eta) else KV("Pickup", "${ct.name}, ${vm.pickupSlot}")
            KV("Meals", tg(vm.subtotal))
            if (vm.deliveryFee > 0) KV("Delivery fee", tg(vm.deliveryFee))
            if (vm.discount > 0) KV("Promo ${vm.promo?.code}", tg(-vm.discount), vColor = c.success)
            if (vm.bonusApplied > 0) KV("Bonus points", tg(-vm.bonusApplied), vColor = c.success)
            Sep()
            KV("Total", tg(vm.total), big = true)
            T("You will earn ${vm.total * 5 / 100} bonus points", CbType.BodyS, c.success)
        }
        if (!ct.restaurant) T("Eating with friends? Turn this into a group order", CbType.Title, c.link, Modifier.clickableNoIndication(onGroup))
    }
}

@Composable
fun PaymentMethodScreen(vm: AppViewModel, onBack: () -> Unit, onAddCard: () -> Unit) {
    val c = cb()
    Screen("Payment method", onBack) {
        ListGroup {
            vm.payments.forEachIndexed { i, p ->
                RowItem(p.label, p.sub, leading = { Radio(vm.paymentId == p.id) },
                    trailing = { IconBox(if (p.id == "cash") Icons.Outlined.AccountBalanceWallet else Icons.Outlined.CreditCard) },
                    onClick = { vm.paymentId = p.id; onBack() })
                if (i < vm.payments.lastIndex) Sep()
            }
        }
        ListGroup { RowItem("Add a bank card", "Visa, Mastercard, Kaspi", leading = { IconBox(Icons.Outlined.CreditCard, c.accentSoft) }, onClick = onAddCard) }
        Note(Icons.Outlined.Info, "Card data is stored by the bank. CampusBite never sees the full number.")
    }
}

@Composable
fun AddCardScreen(onBack: () -> Unit) {
    val c = cb()
    var num by rememberSaveable { mutableStateOf("") }
    var exp by rememberSaveable { mutableStateOf("") }
    var cvc by rememberSaveable { mutableStateOf("") }
    val valid = num.filter { it.isDigit() }.length == 16 && Regex("^(0[1-9]|1[0-2])/\\d{2}$").matches(exp) && cvc.length == 3
    Screen("Add card", onBack, footer = { CbButton("Save card", onBack, BtnKind.Primary, enabled = valid) }) {
        CbCard(bg = c.primary, spacing = 18.dp) {
            T("CampusBite card", CbType.Caption, androidx.compose.ui.graphics.Color(0xFFFFF2D4))
            T(num.ifBlank { "•••• •••• •••• ••••" }, CbType.DisplayS, androidx.compose.ui.graphics.Color.White)
            T(if (exp.isBlank()) "MM/YY" else exp, CbType.Title, androidx.compose.ui.graphics.Color.White)
        }
        CbField(num, { v -> num = v.filter { it.isDigit() }.take(16).chunked(4).joinToString(" ") }, "Card number", Icons.Outlined.CreditCard, androidx.compose.ui.text.input.KeyboardType.Number)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            CbField(exp, { v -> val d = v.filter { it.isDigit() }.take(4); exp = if (d.length > 2) d.take(2) + "/" + d.drop(2) else d }, "MM/YY", keyboard = androidx.compose.ui.text.input.KeyboardType.Number, modifier = Modifier.weight(1f))
            CbField(cvc, { v -> cvc = v.filter { it.isDigit() }.take(3) }, "CVC", keyboard = androidx.compose.ui.text.input.KeyboardType.NumberPassword, modifier = Modifier.weight(1f))
        }
        Note(Icons.Outlined.Info, "Demo app: the card is not really saved or charged.")
    }
}

@Composable
fun ProcessingScreen(vm: AppViewModel, onDone: (Int) -> Unit, onFailed: (String) -> Unit) {
    val c = cb()
    LaunchedEffect(Unit) {
        delay(1600)
        val err = vm.placeOrder()
        if (err == null) onDone(vm.lastOrderId ?: 0) else onFailed(err)
    }
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        CircularProgressIndicator(color = c.accent, strokeWidth = 5.dp, modifier = Modifier.size(64.dp))
        Spacer(Modifier.height(20.dp))
        T("Processing payment…", CbType.DisplayS)
        T("Please don’t close the app", CbType.Body, c.textSecondary)
    }
}

@Composable
fun PaymentFailedScreen(message: String, onBack: () -> Unit, onChange: () -> Unit) {
    val c = cb()
    Screen(footer = {
        CbButton("Choose another card", onChange, BtnKind.Primary)
        CbButton("Back to checkout", onBack, BtnKind.Secondary)
    }) {
        Spacer(Modifier.height(70.dp))
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            HeroIcon(Icons.Outlined.ErrorOutline, c.errorSoft, c.error)
            T("Payment failed", CbType.DisplayL, align = TextAlign.Center)
            T(message, CbType.Body, c.textSecondary, align = TextAlign.Center)
            T("No money was taken from your card.", CbType.BodyS, c.textSecondary, align = TextAlign.Center)
        }
    }
}

@Composable
fun OrderConfirmedScreen(vm: AppViewModel, orderId: Int, onTrack: () -> Unit, onHome: () -> Unit) {
    val c = cb()
    val o = vm.order(orderId) ?: return
    val ct = Catalog.canteen(o.canteenId)
    Screen(footer = {
        CbButton("Track order", onTrack, BtnKind.Primary)
        CbButton("Back to home", onHome, BtnKind.Secondary)
    }) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Spacer(Modifier.height(10.dp))
            HeroIcon(Icons.Outlined.Check, c.successSoft, c.success, 80.dp)
            T("Order #${o.id} is confirmed", CbType.DisplayS, align = TextAlign.Center)
            T("We will notify you when it is ready", CbType.Body, c.textSecondary, align = TextAlign.Center)
            if (!o.delivery) {
                QrCode("campusbite:order:${o.id}", 170.dp)
                T("Show at ${ct?.counter}", CbType.Caption, c.textSecondary)
            }
        }
        CbCard(spacing = 8.dp) {
            if (o.delivery) { KV("Delivery", o.pickup); KV("Delivery address", o.address ?: "") } else KV("Pickup", "${ct?.name}, ${o.pickup}")
            KV("Paid with", o.payment)
            if (o.bonusEarned > 0) KV("Bonus earned", "+${o.bonusEarned} pts", vColor = c.success)
            KV("Total", tg(o.total), big = true)
        }
    }
}

@Suppress("unused") private val keepBack = Icons.AutoMirrored.Filled.ArrowBack
@Suppress("unused") private val keepChev: @Composable () -> Unit = { Chevron() }
