package kz.campusbite.app.data

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kz.campusbite.app.MainActivity
import kz.campusbite.app.R
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.random.Random

// ---------- models ----------
data class CartLine(
    val meal: Meal,
    val large: Boolean = false,
    val addons: List<Addon> = emptyList(),
    val qty: Int = 1,
    val note: String = "",
) {
    val key: String get() = meal.id + "|" + large + "|" + addons.joinToString(",") { it.id } + "|" + note
    val unit: Int get() = meal.price + (if (large) meal.largeExtra else 0) + addons.sumOf { it.price }
    val total: Int get() = unit * qty
    val subtitle: String
        get() = buildList {
            add(if (large) "Large" else "Regular")
            addons.forEach { add(it.name) }
            if (note.isNotBlank()) add("“$note”")
        }.joinToString(" · ")
}

enum class OrderStatus(val label: String) {
    RECEIVED("Order received"), COOKING("Cooking"), READY("Ready for pickup"),
    PICKED_UP("Picked up"), CANCELLED("Cancelled")
}

data class Share(val name: String, val initials: String, val color: Int, val amount: Int, val lines: List<CartLine>)

data class Order(
    val id: Int,
    val canteenId: String,
    val lines: List<CartLine>,
    val subtotal: Int,
    val discount: Int,
    val bonusUsed: Int,
    val total: Int,
    val pickup: String,
    val payment: String,
    val status: OrderStatus,
    val placedAt: String,
    val date: String,
    val rating: Int? = null,
    val groupName: String? = null,
    val shares: List<Share> = emptyList(),
    val table: String? = null,
    val bonusEarned: Int = 0,
    val deliveryFee: Int = 0,
    val address: String? = null,
) {
    val delivery: Boolean get() = address != null
    val active: Boolean get() = status == OrderStatus.RECEIVED || status == OrderStatus.COOKING || status == OrderStatus.READY
    val itemCount: Int get() = lines.sumOf { it.qty }
}

enum class AlertKind { ORDER, PROMO, INFO, GROUP }
data class AppAlert(val id: Int, val title: String, val body: String, val time: String, val kind: AlertKind, val read: Boolean = false)

data class PaymentMethod(val id: String, val label: String, val sub: String, val declines: Boolean = false)

data class Promo(val code: String, val title: String, val percent: Int = 0, val flat: Int = 0, val min: Int = 0) {
    fun discount(subtotal: Int): Int = when {
        subtotal < min -> 0
        percent > 0 -> subtotal * percent / 100
        else -> minOf(flat, subtotal)
    }
}

enum class SplitMode(val label: String, val sub: String) {
    OWN("Everyone pays for own meal", "Each friend gets a payment request"),
    EQUAL("Split equally", "Total is divided by the number of people"),
    HOST("I pay for everyone", "Friends can pay you back later"),
}

enum class MemberStatus { INVITED, CHOOSING, READY, LEFT }

data class Member(
    val id: String,
    val name: String,
    val initials: String,
    val color: Int,
    val isYou: Boolean = false,
    val lines: List<CartLine> = emptyList(),
    val status: MemberStatus = MemberStatus.INVITED,
    val paid: Boolean = false,
    val payFailed: Boolean = false,
) {
    val total: Int get() = lines.sumOf { it.total }
}

enum class GroupStage { COLLECTING, PAYING, DONE }

data class GroupOrder(
    val code: String,
    val name: String,
    val canteenId: String,
    val pickup: String,
    val split: SplitMode,
    val members: List<Member>,
    val stage: GroupStage = GroupStage.COLLECTING,
    val closesAt: String,
    val orderId: Int? = null,
    val youAreHost: Boolean = true,
    val hostName: String = "",
) {
    val active: List<Member> get() = members.filter { it.status != MemberStatus.LEFT && it.status != MemberStatus.INVITED }
    val total: Int get() = active.sumOf { it.total }
    val link: String get() = "https://campusbite.kz/g/$code"
    fun shareOf(m: Member): Int {
        val people = active.filter { it.lines.isNotEmpty() }
        return when (split) {
            SplitMode.OWN -> m.total
            SplitMode.HOST -> if (m.isYou) total else 0
            SplitMode.EQUAL -> {
                if (people.isEmpty() || m !in people) 0 else {
                    val base = total / people.size
                    if (m.isYou) base + total % people.size else base
                }
            }
        }
    }
}

val timeFmt: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

fun tg(v: Int): String {
    val s = String.format(java.util.Locale.US, "%,d", kotlin.math.abs(v)).replace(",", " ")
    return (if (v < 0) "−" else "") + s + " ₸"
}

// ---------- view model ----------
class AppViewModel(app: Application) : AndroidViewModel(app) {
    private val prefs = app.getSharedPreferences("campusbite", Context.MODE_PRIVATE)

    var onboarded by mutableStateOf(prefs.getBoolean("onboarded", false))
        private set
    var signedIn by mutableStateOf(prefs.getBoolean("signedIn", false))
        private set
    var universityId by mutableStateOf(prefs.getString("uni", "kaznu") ?: "kaznu")
        private set
    var userName by mutableStateOf(prefs.getString("name", "Tamirlan Kabylbek") ?: "")
        private set
    var studentGroup by mutableStateOf(prefs.getString("group", "IT1-2412") ?: "")
        private set
    var email by mutableStateOf(prefs.getString("email", "") ?: "")
        private set
    var phone by mutableStateOf(prefs.getString("phone", "") ?: "")
        private set
    var darkMode by mutableStateOf(prefs.getBoolean("dark", false))
        private set
    var language by mutableStateOf(prefs.getString("lang", "en") ?: "en")
        private set
    var notificationsOn by mutableStateOf(prefs.getBoolean("notif", true))
        private set
    var bonus by mutableIntStateOf(prefs.getInt("bonus", 350))
        private set

    val favourites = mutableStateListOf<String>().apply { addAll(prefs.getStringSet("fav", emptySet()) ?: emptySet()) }
    val filters = mutableStateListOf<String>().apply { addAll(prefs.getStringSet("filters", emptySet()) ?: emptySet()) }

    val cart = mutableStateListOf<CartLine>()
    var cartCanteenId by mutableStateOf<String?>(null)
        private set
    var promo by mutableStateOf<Promo?>(null)
        private set
    var pickupSlot by mutableStateOf<String?>(null)
    var paymentId by mutableStateOf("kaspi")
    var useBonus by mutableStateOf(false)
    var table by mutableStateOf<String?>(null)
    private val defaultAddress = mapOf("kaznu" to "Al-Farabi ave 71, KazNU dorm 7", "nu" to "Kabanbay Batyr ave 53, NU campus", "sdu" to "Abylai Khan st 1/1, SDU campus", "iitu" to "Manas st 34/1, IITU")
    var address by mutableStateOf(prefs.getString("address", defaultAddress[universityId] ?: "Al-Farabi ave 71, KazNU dorm 7") ?: "")
    var courierNote by mutableStateOf("")
    fun saveAddress(a: String) { address = a; prefs.edit().putString("address", a).apply() }
    val cartIsDelivery: Boolean get() = Catalog.canteen(cartCanteenId ?: "")?.restaurant == true
    val deliveryFee: Int get() = if (cartIsDelivery) Catalog.canteen(cartCanteenId ?: "")?.deliveryFee ?: 0 else 0
    var lastOrderId by mutableStateOf<Int?>(null)
        private set
    var pendingCode by mutableStateOf<String?>(null)
        private set

    val orders = mutableStateListOf<Order>()
    val alerts = mutableStateListOf<AppAlert>()
    var group by mutableStateOf<GroupOrder?>(null)
        private set
    /** When true, "Add" on a meal puts it into your part of the group cart. */
    var groupMode by mutableStateOf(false)
    var toast by mutableStateOf<String?>(null)
    var pendingInvite by mutableStateOf<String?>(null)

    val payments = listOf(
        PaymentMethod("kaspi", "Kaspi Gold •• 4417", "Default card"),
        PaymentMethod("halyk", "Halyk card •• 2290", "Expires 01/27", declines = true),
        PaymentMethod("cash", "Pay at the counter", "Cash or card, order is held 10 min"),
    )
    val promos = listOf(
        Promo("STUDENT10", "10% off for students", percent = 10),
        Promo("FIRST500", "500 ₸ off orders from 2 000 ₸", flat = 500, min = 2000),
        Promo("COMBO15", "15% off any combo", percent = 15, min = 1500),
    )

    private var nextOrderId = 2471
    private var alertId = 1
    private val jobs = mutableListOf<Job>()
    private var groupJob: Job? = null

    init {
        kz.campusbite.app.ui.I18n.lang = language
        createChannel()
        seed()
    }

    val university get() = Catalog.university(universityId)
    val canteens get() = Catalog.canteensOf(universityId)
    val mainCanteen get() = canteens.first()
    val unreadAlerts get() = alerts.count { !it.read }

    // ---------- account ----------
    fun finishOnboarding() { onboarded = true; prefs.edit().putBoolean("onboarded", true).apply() }
    fun selectUniversity(id: String) {
        if (id != universityId) { cart.clear(); cartCanteenId = null; promo = null }
        universityId = id; prefs.edit().putString("uni", id).apply(); seedOrdersIfEmpty(force = true)
        // a default address follows the university; an address the user typed stays
        if (address.isBlank() || address in defaultAddress.values) defaultAddress[id]?.let { saveAddress(it) }
    }
    fun requestCode(mail: String): String {
        email = mail.trim()
        val code = (1000 + Random.nextInt(9000)).toString()
        pendingCode = code
        notify("CampusBite sign-in code", "Your code is $code. It expires in 5 minutes.")
        return code
    }
    fun verifyCode(code: String): Boolean {
        val ok = code == pendingCode || code == "0000"
        if (ok) {
            signedIn = true
            val local = email.substringBefore("@").replace('.', ' ').replace('_', ' ')
            if (local.isNotBlank() && prefs.getString("name", null) == null) {
                userName = local.split(" ").joinToString(" ") { w -> w.replaceFirstChar { it.uppercase() } }
            }
            prefs.edit().putBoolean("signedIn", true).putString("email", email).putString("name", userName).apply()
        }
        return ok
    }
    fun signOut() {
        signedIn = false; cart.clear(); cartCanteenId = null; group = null; groupMode = false
        prefs.edit().putBoolean("signedIn", false).apply()
    }
    fun updateProfile(name: String, grp: String, ph: String) {
        userName = name.trim(); studentGroup = grp.trim(); phone = ph.trim()
        prefs.edit().putString("name", userName).putString("group", studentGroup).putString("phone", phone).apply()
    }
    fun chooseLanguage(l: String) { language = l; kz.campusbite.app.ui.I18n.lang = l; prefs.edit().putString("lang", l).apply() }
    fun setDark(on: Boolean) { darkMode = on; prefs.edit().putBoolean("dark", on).apply() }
    fun setNotifications(on: Boolean) { notificationsOn = on; prefs.edit().putBoolean("notif", on).apply() }
    fun toggleFilter(f: String) {
        if (f in filters) filters.remove(f) else filters.add(f)
        prefs.edit().putStringSet("filters", filters.toSet()).apply()
    }
    fun toggleFavourite(id: String) {
        if (id in favourites) favourites.remove(id) else favourites.add(id)
        prefs.edit().putStringSet("fav", favourites.toSet()).apply()
    }
    fun visible(meal: Meal): Boolean =
        !("vegetarian" in filters && !meal.veg) && !("nospicy" in filters && meal.spicy)

    // ---------- cart ----------
    /** Returns false when the cart belongs to another canteen (caller shows the conflict dialog). */
    fun addToCart(line: CartLine, force: Boolean = false): Boolean {
        if (groupMode && group != null) { addToGroup(line); toast = "${line.meal.name} added for you"; return true }
        val c = line.meal.canteenId
        if (cartCanteenId != null && cartCanteenId != c && cart.isNotEmpty()) {
            if (!force) return false
            cart.clear(); promo = null
        }
        cartCanteenId = c
        val i = cart.indexOfFirst { it.key == line.key }
        if (i >= 0) cart[i] = cart[i].copy(qty = cart[i].qty + line.qty) else cart.add(line)
        toast = "${line.meal.name} added to cart"
        return true
    }
    fun changeQty(line: CartLine, delta: Int) {
        val i = cart.indexOfFirst { it.key == line.key }
        if (i < 0) return
        val q = cart[i].qty + delta
        if (q <= 0) cart.removeAt(i) else cart[i] = cart[i].copy(qty = q)
        if (cart.isEmpty()) { cartCanteenId = null; promo = null }
    }
    fun qtyInCart(mealId: String) = cart.filter { it.meal.id == mealId }.sumOf { it.qty }
    val cartCount get() = cart.sumOf { it.qty }
    val subtotal get() = cart.sumOf { it.total }
    val discount get() = promo?.discount(subtotal) ?: 0
    val bonusApplied get() = if (useBonus) minOf(bonus, (subtotal - discount).coerceAtLeast(0)) else 0
    val total get() = (subtotal - discount - bonusApplied).coerceAtLeast(0) + deliveryFee

    fun applyPromo(code: String): String? {
        val p = promos.firstOrNull { it.code.equals(code.trim(), ignoreCase = true) } ?: return "This code doesn’t exist or has expired"
        if (subtotal < p.min) return "This code works from ${tg(p.min)}"
        promo = p; return null
    }
    fun removePromo() { promo = null }

    fun slots(): List<Pair<String, Boolean>> {
        val now = LocalTime.now()
        var t = now.withSecond(0).withNano(0).plusMinutes((15 - now.minute % 15).toLong() + 15)
        return (0 until 6).map { i -> val s = t.format(timeFmt); t = t.plusMinutes(15); s to (i == 2) }
    }

    /** Returns null on success, or an error message when the card declines. */
    fun placeOrder(): String? {
        val pm = payments.first { it.id == paymentId }
        if (pm.declines) return "${pm.label.substringBefore(" ••")} declined the payment. Try another card."
        val c = cartCanteenId ?: return "Cart is empty"
        val id = nextOrderId++
        val earned = total * 5 / 100
        bonus = bonus - bonusApplied + earned
        prefs.edit().putInt("bonus", bonus).apply()
        val o = Order(
            id = id, canteenId = c, lines = cart.toList(), subtotal = subtotal, discount = discount, bonusUsed = bonusApplied,
            total = total, pickup = pickupSlot ?: slots().first().first, payment = pm.label, status = OrderStatus.RECEIVED,
            placedAt = LocalTime.now().format(timeFmt), date = "Today", table = table, bonusEarned = earned,
            deliveryFee = deliveryFee, address = if (cartIsDelivery) address else null,
        ).let { if (it.delivery) it.copy(pickup = Catalog.canteen(c)?.eta ?: "40 min") else it }
        orders.add(0, o)
        cart.clear(); cartCanteenId = null; promo = null; useBonus = false; pickupSlot = null; table = null
        lastOrderId = id
        runOrder(id)
        return null
    }

    private fun runOrder(id: Int) {
        jobs += viewModelScope.launch {
            delay(5000); setStatus(id, OrderStatus.COOKING)
            delay(14000); setStatus(id, OrderStatus.READY)
            val o = order(id) ?: return@launch
            val c = Catalog.canteen(o.canteenId)
            if (o.delivery) {
                notify("Order #$id: the courier is on the way", "Erlan picked up your order from ${c?.name}. About 15 min.")
                addAlert("Order #$id: the courier is on the way", "Erlan picked up your order from ${c?.name}.", AlertKind.ORDER)
                delay(20000)
                if (order(id)?.status == OrderStatus.READY) { markPickedUp(id); addAlert("Order #$id delivered", "Enjoy your meal!", AlertKind.ORDER) }
            } else {
                notify("Order #$id is ready", "Pick it up at ${c?.name}, ${c?.counter}. Show your QR code.")
                addAlert("Order #$id is ready", "Pick it up at ${c?.name}, ${c?.counter}.", AlertKind.ORDER)
            }
        }
    }
    private fun setStatus(id: Int, s: OrderStatus) {
        val i = orders.indexOfFirst { it.id == id }
        if (i >= 0 && orders[i].status != OrderStatus.CANCELLED && orders[i].status != OrderStatus.PICKED_UP) orders[i] = orders[i].copy(status = s)
    }
    fun order(id: Int) = orders.firstOrNull { it.id == id }
    fun markPickedUp(id: Int) { val i = orders.indexOfFirst { it.id == id }; if (i >= 0) orders[i] = orders[i].copy(status = OrderStatus.PICKED_UP) }
    fun cancelOrder(id: Int) {
        val i = orders.indexOfFirst { it.id == id }
        if (i >= 0) {
            val o = orders[i]
            orders[i] = o.copy(status = OrderStatus.CANCELLED)
            bonus = bonus + o.bonusUsed - o.bonusEarned; prefs.edit().putInt("bonus", bonus).apply()
            addAlert("Order #$id cancelled", "${tg(o.total)} will return to ${o.payment} within 1–3 days.", AlertKind.ORDER)
        }
    }
    fun rate(id: Int, stars: Int) { val i = orders.indexOfFirst { it.id == id }; if (i >= 0) orders[i] = orders[i].copy(rating = stars) }
    fun repeat(o: Order): Boolean {
        cart.clear(); cartCanteenId = o.canteenId; promo = null
        o.lines.filter { !it.meal.soldOut }.forEach { cart.add(it) }
        return cart.isNotEmpty()
    }

    // ---------- alerts ----------
    fun addAlert(title: String, body: String, kind: AlertKind) {
        alerts.add(0, AppAlert(alertId++, title, body, LocalTime.now().format(timeFmt), kind))
    }
    fun markAlertsRead() { for (i in alerts.indices) if (!alerts[i].read) alerts[i] = alerts[i].copy(read = true) }

    // ---------- group order ----------
    fun startGroup(name: String, canteenId: String, pickup: String, split: SplitMode) {
        groupJob?.cancel()
        val code = (1..4).map { "ABCDEFGHJKMNPQRSTUVWXYZ23456789"[Random.nextInt(31)] }.joinToString("")
        val closes = runCatching { LocalTime.parse(pickup, timeFmt).minusMinutes(15).format(timeFmt) }.getOrDefault(pickup)
        val firstName = userName.substringBefore(" ").ifBlank { "You" }
        group = GroupOrder(
            code = code, name = name.ifBlank { "$studentGroup lunch" }, canteenId = canteenId, pickup = pickup, split = split, closesAt = closes,
            members = listOf(Member("you", "$firstName (you)", initials(userName), 0, isYou = true, status = MemberStatus.CHOOSING)),
        )
        groupMode = true
        simulateFriends()
    }
    private fun initials(n: String) = n.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "ME" }

    private fun friendMeals(): List<Meal> = Catalog.mealsOf(group?.canteenId ?: "").filter { !it.soldOut }
    private fun pick(name: String, fallbackIndex: Int): Meal? {
        val ms = friendMeals(); if (ms.isEmpty()) return null
        return ms.firstOrNull { it.name == name } ?: ms[fallbackIndex % ms.size]
    }
    private fun lines(vararg ms: Meal?) = ms.filterNotNull().map { CartLine(it) }

    private fun simulateFriends() {
        groupJob = viewModelScope.launch {
            val friends = listOf(
                Member("aruzhan", "Aruzhan S.", "AS", 2),
                Member("dias", "Dias N.", "DN", 1),
                Member("madina", "Madina B.", "MB", 3),
            )
            friends.forEach { f -> updateGroup { it.copy(members = it.members + f) } }
            delay(1500); setMember("aruzhan") { it.copy(status = MemberStatus.CHOOSING) }
            delay(1200); setMember("dias") { it.copy(status = MemberStatus.CHOOSING) }
            delay(1800)
            setMember("aruzhan") { it.copy(lines = lines(pick("Lagman", 4)), status = MemberStatus.READY) }
            addAlert("Aruzhan joined your group order", "She added Lagman and is ready.", AlertKind.GROUP)
            delay(2000)
            setMember("dias") { it.copy(lines = lines(pick("Beef pilaf", 3), pick("Latte", 8)), status = MemberStatus.READY) }
            delay(1500); setMember("madina") { it.copy(status = MemberStatus.CHOOSING) }
        }
    }
    fun remind(memberId: String) {
        viewModelScope.launch {
            delay(2500)
            val g = group ?: return@launch
            if (g.stage != GroupStage.COLLECTING) return@launch
            setMember(memberId) { m -> if (m.status == MemberStatus.LEFT) m else m.copy(lines = lines(pick("Manty, 5 pieces", 5)), status = MemberStatus.READY) }
            addAlert("Madina is ready", "She added her meal to ${g.name}.", AlertKind.GROUP)
        }
    }

    // ----- friend's side: you were invited to someone else's group -----
    fun joinAsFriend(code: String = "7KQ2") {
        groupJob?.cancel()
        val main = mainCanteen
        val slot = slots()[1].first
        val closes = runCatching { LocalTime.parse(slot, timeFmt).minusMinutes(15).format(timeFmt) }.getOrDefault(slot)
        group = GroupOrder(
            code = code.uppercase(), name = "IT1-2412 lunch", canteenId = main.id, pickup = slot, split = SplitMode.OWN, closesAt = closes,
            youAreHost = false, hostName = "Aidar",
            members = listOf(
                Member("host", "Aidar K. (host)", "AK", 1, status = MemberStatus.READY),
                Member("you", "You", initials(userName), 0, isYou = true, status = MemberStatus.CHOOSING),
                Member("dias", "Dias N.", "DN", 2, status = MemberStatus.READY),
                Member("madina", "Madina B.", "MB", 3, status = MemberStatus.CHOOSING),
            ),
        )
        setMember("host") { it.copy(lines = lines(pick("Chicken pilaf combo", 0))) }
        setMember("dias") { it.copy(lines = lines(pick("Beef pilaf", 3), pick("Latte", 8))) }
        groupMode = true
    }
    /** Friend taps "I'm ready": Madina finishes, the host locks the cart and sends payment requests. */
    fun friendReady() {
        setMember("you") { it.copy(status = MemberStatus.READY) }
        groupJob = viewModelScope.launch {
            delay(1800)
            setMember("madina") { it.copy(lines = lines(pick("Manty, 5 pieces", 5)), status = MemberStatus.READY) }
            delay(1500)
            updateGroup { it.copy(stage = GroupStage.PAYING) }
            setMember("host") { it.copy(paid = true) }
            delay(600)
            setMember("dias") { it.copy(paid = true) }
            val g = group ?: return@launch
            val you = g.members.first { it.isYou }
            notify("Pay your share: ${tg(g.shareOf(you))}", "${g.hostName} locked “${g.name}”. Pay for your meal to send it to the kitchen.")
            addAlert("Payment request from ${g.hostName}", "Your share in ${g.name}: ${tg(g.shareOf(you))}", AlertKind.GROUP)
        }
    }
    fun payMyShare() {
        setMember("you") { it.copy(paid = true) }
        groupJob = viewModelScope.launch {
            delay(1500)
            setMember("madina") { it.copy(paid = true) }
            checkAllPaid()
        }
    }

    private fun addToGroup(line: CartLine) {
        setMember("you") { m ->
            val i = m.lines.indexOfFirst { it.key == line.key }
            val ls = m.lines.toMutableList()
            if (i >= 0) ls[i] = ls[i].copy(qty = ls[i].qty + line.qty) else ls.add(line)
            m.copy(lines = ls, status = MemberStatus.READY)
        }
    }
    fun changeGroupQty(line: CartLine, delta: Int) {
        setMember("you") { m ->
            val ls = m.lines.toMutableList()
            val i = ls.indexOfFirst { it.key == line.key }
            if (i >= 0) { val q = ls[i].qty + delta; if (q <= 0) ls.removeAt(i) else ls[i] = ls[i].copy(qty = q) }
            m.copy(lines = ls, status = if (ls.isEmpty()) MemberStatus.CHOOSING else MemberStatus.READY)
        }
    }
    fun setSplit(s: SplitMode) = updateGroup { it.copy(split = s) }
    fun removeMember(id: String) = setMember(id) { it.copy(status = MemberStatus.LEFT, lines = emptyList(), payFailed = false, paid = false) }
    fun dropNotReady() {
        group?.members?.filter { !it.isYou && it.status != MemberStatus.READY && it.status != MemberStatus.LEFT }?.forEach { removeMember(it.id) }
    }

    fun payGroup() {
        val g = group ?: return
        groupJob?.cancel()
        dropNotReady()
        updateGroup { it.copy(stage = GroupStage.PAYING) }
        setMember("you") { it.copy(paid = true) }
        groupJob = viewModelScope.launch {
            val others = (group?.active ?: emptyList()).filter { !it.isYou }
            for (m in others) {
                delay(1400)
                val share = group?.shareOf(m) ?: 0
                if (share == 0) { setMember(m.id) { it.copy(paid = true) }; continue }
                if (m.id == "madina") setMember(m.id) { it.copy(payFailed = true) }
                else setMember(m.id) { it.copy(paid = true) }
            }
            checkAllPaid()
        }
        addAlert("Payment requests sent", "Friends in ${g.name} got a request in Kaspi.", AlertKind.GROUP)
    }
    fun coverFor(id: String) { setMember(id) { it.copy(paid = true, payFailed = false) }; checkAllPaid() }
    fun retryFor(id: String) {
        setMember(id) { it.copy(payFailed = false) }
        viewModelScope.launch { delay(2000); setMember(id) { it.copy(paid = true) }; checkAllPaid() }
    }
    fun removeAndContinue(id: String) { removeMember(id); checkAllPaid() }

    private fun checkAllPaid() {
        val g = group ?: return
        if (g.stage != GroupStage.PAYING) return
        if (g.active.all { it.paid }) {
            val id = nextOrderId++
            val lines = g.active.flatMap { it.lines }
            val shares = g.active.map { m -> Share(m.name, m.initials, m.color, g.shareOf(m), m.lines) }
            val sub = lines.sumOf { it.total }
            val o = Order(
                id = id, canteenId = g.canteenId, lines = lines, subtotal = sub, discount = 0, bonusUsed = 0, total = sub,
                pickup = g.pickup, payment = "Group payment", status = OrderStatus.RECEIVED, placedAt = LocalTime.now().format(timeFmt),
                date = "Today", groupName = g.name, shares = shares, bonusEarned = if (g.active.size >= 4) 20 else 0,
            )
            orders.add(0, o)
            if (g.active.size >= 4) { bonus += 20; prefs.edit().putInt("bonus", bonus).apply() }
            group = g.copy(stage = GroupStage.DONE, orderId = id)
            groupMode = false
            lastOrderId = id
            runOrder(id)
            notify("Group order #$id confirmed", "${lines.sumOf { it.qty }} meals, pickup at ${g.pickup}.")
        }
    }
    fun leaveGroup() { groupJob?.cancel(); group = null; groupMode = false; toast = "You left the group order" }

    private fun updateGroup(f: (GroupOrder) -> GroupOrder) { group = group?.let(f) }
    private fun setMember(id: String, f: (Member) -> Member) = updateGroup { g -> g.copy(members = g.members.map { if (it.id == id) f(it) else it }) }

    // ---------- notifications ----------
    private fun createChannel() {
        val nm = getApplication<Application>().getSystemService(NotificationManager::class.java)
        nm?.createNotificationChannel(NotificationChannel("orders", "Orders", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Order status and sign-in codes"
        })
    }
    fun notify(title: String, body: String) {
        if (!notificationsOn) return
        val ctx = getApplication<Application>()
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(ctx, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) return
        val pi = PendingIntent.getActivity(ctx, 0, Intent(ctx, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP), PendingIntent.FLAG_IMMUTABLE)
        val n = NotificationCompat.Builder(ctx, "orders")
            .setSmallIcon(R.drawable.ic_stat_bite)
            .setContentTitle(kz.campusbite.app.ui.I18n.tr(title)).setContentText(kz.campusbite.app.ui.I18n.tr(body))
            .setStyle(NotificationCompat.BigTextStyle().bigText(kz.campusbite.app.ui.I18n.tr(body)))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true).setContentIntent(pi).build()
        try { NotificationManagerCompat.from(ctx).notify(Random.nextInt(100000), n) } catch (_: SecurityException) { }
    }

    // ---------- demo history ----------
    private fun seed() {
        seedOrdersIfEmpty(force = false)
        addAlert("Coffee Boom closes at 22:00", "Order coffee before 21:45 to pick it up today.", AlertKind.INFO)
        addAlert("Combo week: 10% off", "Use STUDENT10 at checkout for any combo.", AlertKind.PROMO)
        alerts[1] = alerts[1].copy(read = true)
    }
    private fun seedOrdersIfEmpty(force: Boolean) {
        if (force) orders.removeAll { !it.active }
        if (orders.any { !it.active }) return
        val cs = Catalog.canteensOf(universityId)
        val main = cs.first(); val cafe = cs.getOrElse(1) { main }
        fun find(c: String, name: String) = Catalog.mealsOf(c).firstOrNull { it.name == name } ?: Catalog.mealsOf(c).first()
        fun past(id: Int, c: String, ls: List<CartLine>, pickup: String, date: String, rating: Int? = null, group: String? = null, shares: List<Share> = emptyList()) {
            val sub = ls.sumOf { it.total }
            orders.add(Order(id, c, ls, sub, 0, 0, sub, pickup, if (group != null) "Group payment" else "Kaspi Gold •• 4417", OrderStatus.PICKED_UP, pickup, date, rating = rating, groupName = group, shares = shares, bonusEarned = sub * 5 / 100))
        }
        val g1 = listOf(CartLine(find(main.id, "Chicken pilaf combo")), CartLine(find(main.id, "Lagman")), CartLine(find(main.id, "Beef pilaf")), CartLine(find(main.id, "Latte")), CartLine(find(main.id, "Manty, 5 pieces")))
        past(2462, main.id, g1, "12:30", "5 Dec", 5, "IT1-2412 lunch", listOf(
            Share("Tamirlan (you)", "TK", 0, 1800, g1.subList(0, 1)), Share("Aruzhan S.", "AS", 2, 1600, g1.subList(1, 2)),
            Share("Dias N.", "DN", 1, 2350, g1.subList(2, 4)), Share("Madina B.", "MB", 3, 1200, g1.subList(4, 5)),
        ))
        past(2431, cafe.id, listOf(CartLine(find(cafe.id, "Latte")), CartLine(find(cafe.id, "Medovik"))), "10:15", "3 Dec", 5)
        past(2398, cafe.id, listOf(CartLine(find(cafe.id, "Cappuccino")), CartLine(find(cafe.id, "Croissant"))), "13:10", "2 Dec", 4)
        past(2350, main.id, listOf(CartLine(find(main.id, "Lagman"))), "12:30", "30 Nov")
        past(2311, main.id, listOf(CartLine(find(main.id, "Beef pilaf")), CartLine(find(main.id, "Black tea"))), "12:45", "26 Nov", 5)
        past(2270, cs.last().id, listOf(CartLine(Catalog.mealsOf(cs.last().id).first())), "17:20", "21 Nov")
    }

    // ---------- stats ----------
    data class Stats(val orders: Int, val spent: Int, val weeks: List<Pair<String, Int>>, val topMeal: String, val topCanteen: String, val badges: List<Pair<String, Boolean>>)
    fun stats(): Stats {
        val done = orders.filter { it.status != OrderStatus.CANCELLED }
        val weeks = listOf("Nov 17", "Nov 24", "Dec 1", "This week")
        val byWeek = listOf(
            done.filter { it.date in listOf("21 Nov") }.sumOf { it.total },
            done.filter { it.date in listOf("26 Nov", "30 Nov") }.sumOf { it.total },
            done.filter { it.date in listOf("2 Dec", "3 Dec", "5 Dec") }.sumOf { it.total },
            done.filter { it.date == "Today" }.sumOf { it.total },
        )
        val top = done.flatMap { it.lines }.groupBy { it.meal.name }.maxByOrNull { e -> e.value.sumOf { it.qty } }?.key ?: "—"
        val topC = done.groupBy { it.canteenId }.maxByOrNull { it.value.size }?.key?.let { Catalog.canteen(it)?.name } ?: "—"
        val badges = listOf(
            "First order" to done.isNotEmpty(),
            "Group leader" to done.any { it.groupName != null },
            "Sweet tooth" to done.any { o -> o.lines.any { it.meal.category == "Desserts" } },
            "Critic" to (done.count { it.rating != null } >= 3),
            "Regular" to (done.size >= 10),
        )
        return Stats(done.size, done.sumOf { it.total }, weeks.zip(byWeek), top, topC, badges)
    }

    override fun onCleared() { jobs.forEach { it.cancel() }; groupJob?.cancel() }
}
