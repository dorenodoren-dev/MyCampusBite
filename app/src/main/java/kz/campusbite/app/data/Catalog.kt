package kz.campusbite.app.data

import kz.campusbite.app.R

enum class Fallback { SOUP, DRINK, COFFEE, FOOD }

data class Addon(val id: String, val name: String, val price: Int)

data class Meal(
    val id: String,
    val canteenId: String,
    val name: String,
    val description: String,
    val price: Int,
    val kcal: Int,
    val category: String,
    val image: Int = 0,
    val fallback: Fallback = Fallback.FOOD,
    val veg: Boolean = false,
    val spicy: Boolean = false,
    val largeExtra: Int = 0,
    val addons: List<Addon> = emptyList(),
    val soldOut: Boolean = false,
    val ordersToday: Int = 0,
)

data class Canteen(
    val id: String,
    val universityId: String,
    val name: String,
    val place: String,
    val rating: Double,
    val minutes: Int,
    val openUntil: String,
    val counter: String,
    val cover: Int,
    val categories: List<String>,
)

data class University(
    val id: String,
    val short: String,
    val name: String,
    val city: String,
    val domain: String,
    val students: String,
)

private data class MealTpl(
    val key: String, val name: String, val desc: String, val price: Int, val kcal: Int, val cat: String,
    val image: Int = 0, val fallback: Fallback = Fallback.FOOD, val veg: Boolean = false, val spicy: Boolean = false,
    val largeExtra: Int = 0, val addons: List<Addon> = emptyList(), val soldOut: Boolean = false, val popular: Int = 0,
)

object Catalog {
    val universities = listOf(
        University("kaznu", "KazNU", "Al-Farabi Kazakh National University", "Almaty", "kaznu.kz", "25 000+ students"),
        University("nu", "NU", "Nazarbayev University", "Astana", "nu.edu.kz", "7 000+ students"),
        University("sdu", "SDU", "SDU University", "Kaskelen", "sdu.edu.kz", "9 000+ students"),
        University("iitu", "IITU", "International IT University", "Almaty", "iitu.edu.kz", "5 000+ students"),
    )

    private val salad = Addon("salad", "Extra achichuk salad", 300)
    private val bread = Addon("bread", "Fresh bread", 100)
    private val sauce = Addon("sauce", "Cheese sauce", 200)
    private val shot = Addon("shot", "Extra espresso shot", 250)
    private val syrup = Addon("syrup", "Caramel syrup", 150)

    private val kitchenMenu = listOf(
        MealTpl("pilafcombo", "Chicken pilaf combo", "Pilaf, achichuk salad and apple compote", 1800, 820, "Combos", R.drawable.food_plov, largeExtra = 300, addons = listOf(salad, bread), popular = 214),
        MealTpl("lagmancombo", "Lagman combo", "Lagman, bread and black tea", 1900, 760, "Combos", R.drawable.food_lagman, spicy = true, largeExtra = 300, addons = listOf(bread), popular = 96),
        MealTpl("donercombo", "Doner plate combo", "Doner plate, fries and ayran", 2400, 980, "Combos", R.drawable.food_doner_plate, addons = listOf(sauce)),
        MealTpl("beefpilaf", "Beef pilaf", "Rice, beef, yellow carrot, chickpeas", 1500, 690, "Hot meals", R.drawable.food_plov, largeExtra = 300, addons = listOf(salad, bread), popular = 120),
        MealTpl("lagman", "Lagman", "Hand-pulled noodles, beef, vegetables", 1600, 640, "Hot meals", R.drawable.food_lagman, spicy = true, largeExtra = 300, addons = listOf(bread), popular = 167),
        MealTpl("shashlik", "Shashlik, 2 skewers", "Grilled beef with onion and sauce", 2200, 610, "Hot meals", R.drawable.food_shashlik, addons = listOf(bread)),
        MealTpl("shorpa", "Shorpa", "Lamb soup with potato and herbs", 1100, 380, "Soups", fallback = Fallback.SOUP, addons = listOf(bread)),
        MealTpl("lentil", "Lentil soup", "Red lentils, carrot, lemon", 900, 300, "Soups", fallback = Fallback.SOUP, veg = true, addons = listOf(bread)),
        MealTpl("tea", "Black tea", "With lemon or milk, 0.3 l", 200, 5, "Drinks", fallback = Fallback.DRINK, veg = true),
        MealTpl("compote", "Apple compote", "Homemade, 0.3 l", 300, 110, "Drinks", fallback = Fallback.DRINK, veg = true),
        MealTpl("ayran", "Ayran", "Cold, 0.3 l", 350, 90, "Drinks", fallback = Fallback.DRINK, veg = true, soldOut = true),
    )

    private val cafeMenu = listOf(
        MealTpl("khachapuri", "Khachapuri", "Baked bread with suluguni cheese", 1300, 540, "Bakery", R.drawable.food_khachapuri, veg = true, popular = 88),
        MealTpl("pide", "Pide with cheese", "Turkish flatbread, cheese and egg", 1400, 600, "Bakery", R.drawable.food_pide, veg = true),
        MealTpl("rulet", "Roll cake", "Sponge roll with cream and berries", 900, 380, "Bakery", R.drawable.food_rulet, veg = true),
        MealTpl("latte", "Latte", "0.3 l, any milk", 850, 150, "Coffee", fallback = Fallback.COFFEE, veg = true, largeExtra = 200, addons = listOf(shot, syrup), popular = 143),
        MealTpl("cappuccino", "Cappuccino", "0.3 l", 800, 120, "Coffee", fallback = Fallback.COFFEE, veg = true, largeExtra = 200, addons = listOf(shot, syrup)),
        MealTpl("americano", "Americano", "0.3 l", 600, 10, "Coffee", fallback = Fallback.COFFEE, veg = true, largeExtra = 150, addons = listOf(shot)),
        MealTpl("fries", "Fries", "Crispy, with salt", 700, 410, "Snacks", R.drawable.food_fries, veg = true, addons = listOf(sauce)),
        MealTpl("sauce", "Cheese sauce", "50 g", 200, 120, "Snacks", R.drawable.food_sauce, veg = true),
    )

    private val grillMenu = listOf(
        MealTpl("donerwrap", "Doner wrap", "Chicken, vegetables, garlic sauce", 1500, 650, "Doner", R.drawable.food_doner_wrap, addons = listOf(sauce), popular = 131),
        MealTpl("donerplate", "Doner plate", "Chicken doner, rice, salad, sauce", 2000, 820, "Doner", R.drawable.food_doner_plate, addons = listOf(sauce)),
        MealTpl("shashlikg", "Shashlik, 2 skewers", "Grilled beef with onion", 2200, 610, "Grill", R.drawable.food_shashlik),
        MealTpl("pidemeat", "Pide with meat", "Flatbread with minced beef", 1700, 720, "Grill", R.drawable.food_pide),
        MealTpl("pizza", "Pizza Four seasons", "30 cm, cheese, mushrooms, tomato", 2900, 1500, "Pizza", R.drawable.food_pizza, largeExtra = 900),
        MealTpl("pepperoni", "Pepperoni pizza", "30 cm, beef pepperoni, mozzarella", 2700, 1400, "Pizza", R.drawable.food_pepperoni, spicy = true, largeExtra = 900),
        MealTpl("friesg", "Fries", "Crispy, with salt", 700, 410, "Sides", R.drawable.food_fries, veg = true, addons = listOf(sauce)),
        MealTpl("sauceg", "Cheese sauce", "50 g", 200, 120, "Sides", R.drawable.food_sauce, veg = true),
    )

    private data class CanteenTpl(val key: String, val name: String, val place: String, val rating: Double, val min: Int, val until: String, val counter: String, val cover: Int, val menu: List<MealTpl>)

    private val canteenTpls = mapOf(
        "kaznu" to listOf(
            CanteenTpl("main", "Main canteen", "Main building, 1st floor", 4.8, 10, "18:00", "counter 2", R.drawable.food_plov, kitchenMenu),
            CanteenTpl("library", "Library café", "Library, ground floor", 4.6, 5, "18:00", "café counter", R.drawable.food_khachapuri, cafeMenu),
            CanteenTpl("grill", "Grill corner", "Sports block", 4.5, 15, "20:00", "window 1", R.drawable.food_shashlik, grillMenu),
        ),
        "nu" to listOf(
            CanteenTpl("main", "Main dining hall", "Block C1, ground floor", 4.7, 10, "21:00", "counter 3", R.drawable.food_plov, kitchenMenu),
            CanteenTpl("atrium", "Atrium food court", "Atrium, 2nd floor", 4.6, 8, "22:00", "window 2", R.drawable.food_doner_plate, grillMenu),
            CanteenTpl("cafe", "Library café", "Library, 1st floor", 4.5, 5, "20:00", "café counter", R.drawable.food_pide, cafeMenu),
        ),
        "sdu" to listOf(
            CanteenTpl("main", "SDU canteen", "Main block, floor -1", 4.6, 12, "18:00", "counter 1", R.drawable.food_lagman, kitchenMenu),
            CanteenTpl("coffee", "Coffee point", "Block F, 1st floor", 4.7, 4, "19:00", "café counter", R.drawable.food_rulet, cafeMenu),
        ),
        "iitu" to listOf(
            CanteenTpl("main", "IITU canteen", "Main building, 1st floor", 4.5, 10, "18:00", "counter 1", R.drawable.food_plov, kitchenMenu),
            CanteenTpl("grill", "Student center grill", "Student center", 4.4, 12, "20:00", "window 1", R.drawable.food_doner_wrap, grillMenu),
            CanteenTpl("coffee", "Coffee point", "Lobby", 4.6, 4, "19:00", "café counter", R.drawable.food_khachapuri, cafeMenu),
        ),
    )

    val canteens: List<Canteen>
    val meals: List<Meal>

    init {
        val cs = mutableListOf<Canteen>()
        val ms = mutableListOf<Meal>()
        canteenTpls.forEach { (uni, list) ->
            list.forEach { c ->
                val id = "$uni-${c.key}"
                cs += Canteen(id, uni, c.name, c.place, c.rating, c.min, c.until, c.counter, c.cover, c.menu.map { it.cat }.distinct())
                c.menu.forEach { m ->
                    ms += Meal(
                        id = "$id-${m.key}", canteenId = id, name = m.name, description = m.desc, price = m.price, kcal = m.kcal,
                        category = m.cat, image = m.image, fallback = m.fallback, veg = m.veg, spicy = m.spicy,
                        largeExtra = m.largeExtra, addons = m.addons, soldOut = m.soldOut, ordersToday = m.popular,
                    )
                }
            }
        }
        canteens = cs
        meals = ms
    }

    fun university(id: String) = universities.firstOrNull { it.id == id } ?: universities.first()
    fun canteen(id: String) = canteens.firstOrNull { it.id == id }
    fun meal(id: String) = meals.firstOrNull { it.id == id }
    fun canteensOf(uni: String) = canteens.filter { it.universityId == uni }
    fun mealsOf(canteenId: String) = meals.filter { it.canteenId == canteenId }
}
