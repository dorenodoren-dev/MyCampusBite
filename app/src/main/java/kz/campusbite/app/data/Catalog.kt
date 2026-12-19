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
    val isNew: Boolean = false,
    val oldPrice: Int = 0,
) {
    /** Simple deterministic demo rating so every meal has one. */
    val rating: Double get() = 4.3 + (kotlin.math.abs(id.hashCode()) % 7) / 10.0
    val reviews: Int get() = 18 + kotlin.math.abs(id.hashCode()) % 160
    val protein: Int get() = if (fallback == Fallback.DRINK || fallback == Fallback.COFFEE) kcal / 40 else kcal * 18 / 400
    val fat: Int get() = kcal * 30 / 900
    val carbs: Int get() = kcal * 50 / 400
}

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
    val opensAt: String = "08:00",
    val restaurant: Boolean = false,
    val cuisine: String = "",
    val deliveryFee: Int = 0,
    val eta: String = "",
)

data class University(
    val id: String,
    val short: String,
    val name: String,
    val city: String,
    val domain: String,
    val students: String,
    val photo: Int,
)

private data class MealTpl(
    val key: String, val name: String, val desc: String, val price: Int, val kcal: Int, val cat: String,
    val image: Int = 0, val fallback: Fallback = Fallback.FOOD, val veg: Boolean = false, val spicy: Boolean = false,
    val largeExtra: Int = 0, val addons: List<Addon> = emptyList(), val soldOut: Boolean = false, val popular: Int = 0,
    val isNew: Boolean = false,
    val old: Int = 0,
)

object Catalog {
    val universities = listOf(
        University("kaznu", "KazNU", "Al-Farabi Kazakh National University", "Almaty", "kaznu.kz", "25 000+ students", R.drawable.img_uni_kaznu),
        University("nu", "NU", "Nazarbayev University", "Astana", "nu.edu.kz", "7 000+ students", R.drawable.img_uni_nu),
        University("sdu", "SDU", "SDU University", "Kaskelen", "sdu.edu.kz", "9 000+ students", R.drawable.img_uni_sdu),
        University("iitu", "IITU", "International IT University", "Almaty", "iitu.edu.kz", "5 000+ students", R.drawable.img_uni_iitu),
    )

    private val salad = Addon("salad", "Extra achichuk salad", 300)
    private val bread = Addon("bread", "Fresh bread", 100)
    private val sauce = Addon("sauce", "Cheese sauce", 200)
    private val shot = Addon("shot", "Extra espresso shot", 250)
    private val syrup = Addon("syrup", "Caramel syrup", 150)

    private val cream = Addon("cream", "Whipped cream", 200)
    private val scoop = Addon("scoop", "Scoop of ice cream", 350)

    private val desserts = listOf(
        MealTpl("medovik", "Medovik", "Honey layer cake with sour cream", 900, 420, "Desserts", R.drawable.img_medovik, veg = true, popular = 112, addons = listOf(cream)),
        MealTpl("cheesecake", "Cheesecake", "New York style, berry sauce", 1200, 450, "Desserts", R.drawable.img_cheesecake, veg = true, popular = 74),
        MealTpl("chakchak", "Chak-chak", "Fried dough with honey, 150 g", 600, 480, "Desserts", R.drawable.img_chakchak, veg = true, isNew = true),
        MealTpl("baklava", "Baklava", "Walnuts, honey, thin dough, 2 pieces", 700, 430, "Desserts", R.drawable.img_baklava, veg = true),
        MealTpl("napoleon", "Napoleon", "Puff pastry with vanilla cream", 950, 460, "Desserts", R.drawable.img_napoleon, veg = true),
        MealTpl("brownie", "Chocolate brownie", "Warm, with a scoop of ice cream", 800, 410, "Desserts", R.drawable.img_brownie, veg = true, addons = listOf(scoop), isNew = true),
        MealTpl("syrniki", "Syrniki", "Cottage cheese pancakes, sour cream, jam", 1100, 520, "Desserts", R.drawable.img_syrniki, veg = true),
        MealTpl("icecream", "Crumble with ice cream", "Warm apple crumble, vanilla scoop", 900, 430, "Desserts", R.drawable.img_icecream, veg = true),
        MealTpl("rulet", "Roll cake", "Sponge roll with cream and berries", 900, 380, "Desserts", R.drawable.img_rulet, veg = true),
    )
    private fun dessert(vararg keys: String) = desserts.filter { it.key in keys }

    private val kitchenMenu = listOf(
        MealTpl("pilafcombo", "Chicken pilaf combo", "Pilaf, achichuk salad and apple compote", 1800, 820, "Combos", R.drawable.img_plov, largeExtra = 300, addons = listOf(salad, bread), popular = 214),
        MealTpl("lagmancombo", "Lagman combo", "Lagman, bread and black tea", 1900, 760, "Combos", R.drawable.img_lagman, spicy = true, largeExtra = 300, addons = listOf(bread), popular = 96),
        MealTpl("donercombo", "Doner plate combo", "Doner plate, fries and ayran", 2400, 980, "Combos", R.drawable.img_doner_plate, addons = listOf(sauce)),
        MealTpl("beefpilaf", "Beef pilaf", "Rice, beef, yellow carrot, chickpeas", 1500, 690, "Hot meals", R.drawable.img_plov, largeExtra = 300, addons = listOf(salad, bread), popular = 120),
        MealTpl("lagman", "Lagman", "Hand-pulled noodles, beef, vegetables", 1600, 640, "Hot meals", R.drawable.img_lagman, spicy = true, addons = listOf(bread), popular = 167),
        MealTpl("manty", "Manty, 5 pieces", "Steamed dumplings with beef and onion", 1200, 560, "Hot meals", R.drawable.img_manty, addons = listOf(Addon("sourcream", "Sour cream", 150)), popular = 140),
        MealTpl("beshbarmak", "Beshbarmak", "Boiled meat, flat noodles, onion broth", 2300, 870, "Hot meals", R.drawable.img_beshbarmak, isNew = true),
        MealTpl("shashlik", "Shashlik, 2 skewers", "Grilled beef with onion and sauce", 2200, 610, "Hot meals", R.drawable.img_shashlik, addons = listOf(bread)),
        MealTpl("shorpa", "Shorpa", "Lamb soup with potato and herbs", 1100, 380, "Soups", R.drawable.img_shorpa, addons = listOf(bread)),
        MealTpl("borscht", "Borscht", "Beetroot soup with sour cream", 1000, 340, "Soups", R.drawable.img_borscht, addons = listOf(bread)),
        MealTpl("lentil", "Lentil soup", "Red lentils, carrot, lemon", 900, 300, "Soups", R.drawable.img_lentil, veg = true, addons = listOf(bread)),
        MealTpl("samsa", "Samsa", "Baked pastry with beef and onion", 450, 330, "Pastry", R.drawable.img_samsa, popular = 158),
        MealTpl("baursak", "Baursak, 10 pieces", "Fried dough, fresh every morning", 400, 390, "Pastry", R.drawable.img_baursak, veg = true),
        MealTpl("achichuk", "Achichuk salad", "Tomato, onion, pepper", 500, 70, "Salads", R.drawable.img_achichuk, veg = true),
        MealTpl("greek", "Greek salad", "Feta, olives, cucumber, tomato", 1100, 240, "Salads", R.drawable.img_salad, veg = true),
    ) + dessert("medovik", "chakchak", "cheesecake").map { if (it.key == "medovik") it.copy(price = 630, old = 900) else it } + listOf(
        MealTpl("tea", "Black tea", "With lemon or milk, 0.3 l", 200, 5, "Drinks", R.drawable.img_tea, veg = true),
        MealTpl("latte", "Latte", "0.3 l, any milk", 850, 150, "Drinks", R.drawable.img_latte, veg = true, addons = listOf(shot, syrup)),
        MealTpl("compote", "Apple compote", "Homemade, 0.3 l", 300, 110, "Drinks", fallback = Fallback.DRINK, veg = true),
        MealTpl("lemonade", "Lemonade", "Lemon and mint, 0.4 l", 600, 120, "Drinks", R.drawable.img_lemonade, veg = true),
        MealTpl("ayran", "Ayran", "Cold, 0.3 l", 350, 90, "Drinks", R.drawable.img_ayran, veg = true, soldOut = true),
    )

    private val cafeMenu = listOf(
        MealTpl("khachapuri", "Khachapuri", "Adjarian boat with cheese and egg", 1300, 540, "Bakery", R.drawable.img_khachapuri, veg = true, popular = 88),
        MealTpl("pide", "Pide with cheese", "Turkish flatbread, cheese and egg", 1400, 600, "Bakery", R.drawable.img_pide, veg = true),
        MealTpl("croissant", "Croissant", "Butter croissant, baked today", 650, 280, "Bakery", R.drawable.img_croissant, veg = true, popular = 97),
        MealTpl("samsac", "Samsa", "Baked pastry with beef and onion", 450, 330, "Bakery", R.drawable.img_samsa),
    ) + desserts + listOf(
        MealTpl("latte", "Latte", "0.3 l, any milk", 850, 150, "Coffee", R.drawable.img_latte, veg = true, largeExtra = 200, addons = listOf(shot, syrup), popular = 143),
        MealTpl("cappuccino", "Cappuccino", "0.3 l", 800, 120, "Coffee", R.drawable.img_cappuccino, veg = true, largeExtra = 200, addons = listOf(shot, syrup)),
        MealTpl("americano", "Americano", "0.3 l", 600, 10, "Coffee", R.drawable.img_americano, veg = true, largeExtra = 150, addons = listOf(shot)),
        MealTpl("teac", "Black tea", "With lemon, 0.3 l", 200, 5, "Coffee", R.drawable.img_tea, veg = true),
        MealTpl("lemonadec", "Lemonade", "Lemon and mint, 0.4 l", 600, 120, "Coffee", R.drawable.img_lemonade, veg = true),
        MealTpl("fries", "Fries", "Crispy, with salt", 700, 410, "Snacks", R.drawable.img_fries, veg = true, addons = listOf(sauce)),
    )

    private val grillMenu = listOf(
        MealTpl("donerwrap", "Doner wrap", "Chicken, vegetables, garlic sauce", 1500, 650, "Doner", R.drawable.img_shawarma, addons = listOf(sauce), popular = 131),
        MealTpl("donerbread", "Doner in bread", "Chicken doner in a soft bun, salad", 1600, 700, "Doner", R.drawable.img_doner_bread, addons = listOf(sauce)),
        MealTpl("donerplate", "Doner plate", "Chicken doner, salad, sauce", 2000, 820, "Doner", R.drawable.img_doner_plate, addons = listOf(sauce)),
        MealTpl("shashlikg", "Shashlik, 2 skewers", "Grilled beef with onion", 2200, 610, "Grill", R.drawable.img_shashlik),
        MealTpl("pidemeat", "Pide with meat", "Flatbread with minced beef", 1700, 720, "Grill", R.drawable.img_pide),
        MealTpl("pizza", "Pizza Margherita", "30 cm, tomato, mozzarella, basil", 2600, 1400, "Pizza", R.drawable.img_pizza, veg = true, largeExtra = 900),
        MealTpl("pepperoni", "Pepperoni pizza", "30 cm, beef pepperoni, mozzarella", 2700, 1400, "Pizza", R.drawable.img_pepperoni, spicy = true, largeExtra = 900, popular = 64),
        MealTpl("friesg", "Fries", "Crispy, with salt", 700, 410, "Sides", R.drawable.img_fries, veg = true, addons = listOf(sauce)),
        MealTpl("lemonadeg", "Lemonade", "Lemon and mint, 0.4 l", 600, 120, "Sides", R.drawable.img_lemonade, veg = true),
    ) + dessert("icecream", "brownie", "baklava")

    // ---------- Almaty restaurants (delivery, demo menus) ----------
    private val restaurantTpls = listOf(
        Pair(Canteen("almaty-tau", "almaty", "TAU Uzbechka", "Medeu district", 4.8, 40, "23:00", "", R.drawable.img_plov, emptyList(), "10:00", true, "Uzbek", 590, "35–45 min"), listOf(
            MealTpl("plov", "Tashkent plov", "Rice, beef, yellow carrot, quail egg", 2700, 950, "Main dishes", R.drawable.img_plov, popular = 320),
            MealTpl("lagman", "Lagman", "Hand-pulled noodles, beef, vegetables", 2400, 720, "Main dishes", R.drawable.img_lagman, spicy = true),
            MealTpl("manty", "Manty, 4 pieces", "Steamed dumplings with lamb", 2200, 640, "Main dishes", R.drawable.img_manty),
            MealTpl("shashlik", "Lamb shashlik", "2 skewers, onion, sauce", 3200, 700, "Grill", R.drawable.img_shashlik),
            MealTpl("samsa", "Tandoor samsa", "Beef and onion, from the tandoor", 900, 360, "Bakery", R.drawable.img_samsa),
            MealTpl("achichuk", "Achichuk salad", "Tomato, onion, pepper", 900, 70, "Salads", R.drawable.img_achichuk, veg = true),
            MealTpl("chakchak", "Chak-chak", "Fried dough with honey", 1200, 480, "Desserts", R.drawable.img_chakchak, veg = true),
            MealTpl("tea", "Green tea, pot", "0.8 l", 800, 5, "Drinks", R.drawable.img_tea, veg = true),
        )),
        Pair(Canteen("almaty-marmaris", "almaty", "Marmaris", "Bostandyk district", 4.7, 45, "23:00", "", R.drawable.img_doner_plate, emptyList(), "10:00", true, "Turkish", 690, "40–50 min"), listOf(
            MealTpl("donerplate", "Doner plate", "Chicken doner, salad, sauce, bread", 3200, 880, "Doner", R.drawable.img_doner_plate, popular = 210),
            MealTpl("donerwrap", "Doner wrap", "Chicken, vegetables, garlic sauce", 2200, 650, "Doner", R.drawable.img_shawarma),
            MealTpl("pide", "Pide with cheese", "Turkish flatbread, cheese and egg", 2600, 640, "Pide", R.drawable.img_pide, veg = true),
            MealTpl("pidemeat", "Pide with meat", "Flatbread with minced beef", 2900, 760, "Pide", R.drawable.img_pide),
            MealTpl("lentil", "Lentil soup", "Red lentils, lemon", 1500, 300, "Soups", R.drawable.img_lentil, veg = true),
            MealTpl("baklava", "Baklava", "Pistachio, 3 pieces", 1800, 520, "Desserts", R.drawable.img_baklava, veg = true),
            MealTpl("ayran", "Ayran", "0.3 l", 600, 90, "Drinks", R.drawable.img_ayran, veg = true),
            MealTpl("tea", "Turkish tea", "Glass", 400, 5, "Drinks", R.drawable.img_tea, veg = true),
        )),
        Pair(Canteen("almaty-navat", "almaty", "Navat", "Almaly district", 4.6, 45, "00:00", "", R.drawable.img_beshbarmak, emptyList(), "09:00", true, "Kazakh", 590, "40–55 min"), listOf(
            MealTpl("beshbarmak", "Beshbarmak", "Horse meat and beef, flat noodles, broth", 4200, 980, "Main dishes", R.drawable.img_beshbarmak, popular = 180),
            MealTpl("shorpa", "Shorpa", "Lamb broth with potato", 2500, 420, "Soups", R.drawable.img_shorpa),
            MealTpl("lagman", "Lagman", "Hand-pulled noodles, beef", 2600, 720, "Main dishes", R.drawable.img_lagman, spicy = true),
            MealTpl("baursak", "Baursak", "With honey and butter", 900, 390, "Bakery", R.drawable.img_baursak, veg = true),
            MealTpl("medovik", "Medovik", "Honey layer cake", 1500, 420, "Desserts", R.drawable.img_medovik, veg = true),
            MealTpl("tea", "Kazakh tea with milk", "Pot, 0.8 l", 900, 60, "Drinks", R.drawable.img_tea, veg = true),
        )),
        Pair(Canteen("almaty-delpapa", "almaty", "Del Papa", "Medeu district", 4.7, 50, "00:00", "", R.drawable.img_pizza, emptyList(), "11:00", true, "Italian", 790, "45–55 min"), listOf(
            MealTpl("margherita", "Pizza Margherita", "Tomato, mozzarella, basil", 3900, 1400, "Pizza", R.drawable.img_pizza, veg = true, popular = 150),
            MealTpl("pepperoni", "Pepperoni pizza", "Beef pepperoni, mozzarella", 4400, 1500, "Pizza", R.drawable.img_pepperoni, spicy = true),
            MealTpl("greek", "Greek salad", "Feta, olives, vegetables", 2900, 260, "Salads", R.drawable.img_salad, veg = true),
            MealTpl("cheesecake", "Cheesecake", "New York style", 2500, 450, "Desserts", R.drawable.img_cheesecake, veg = true),
            MealTpl("cappuccino", "Cappuccino", "0.3 l", 1400, 120, "Drinks", R.drawable.img_cappuccino, veg = true),
            MealTpl("lemonade", "Lemonade", "Lemon and mint, 0.5 l", 1500, 120, "Drinks", R.drawable.img_lemonade, veg = true),
        )),
        Pair(Canteen("almaty-kishmish", "almaty", "Kishmish", "Auezov district", 4.6, 40, "23:00", "", R.drawable.img_samsa, emptyList(), "10:00", true, "Uzbek", 490, "35–45 min"), listOf(
            MealTpl("samsa", "Samsa", "Beef and onion", 800, 330, "Bakery", R.drawable.img_samsa, popular = 140),
            MealTpl("plov", "Wedding plov", "Rice, beef, raisins, chickpeas", 2500, 900, "Main dishes", R.drawable.img_plov),
            MealTpl("manty", "Manty, 4 pieces", "Pumpkin and beef", 2300, 600, "Main dishes", R.drawable.img_manty),
            MealTpl("shashlik", "Beef shashlik", "2 skewers", 2900, 640, "Grill", R.drawable.img_shashlik),
            MealTpl("compote", "Apple compote", "0.5 l", 700, 150, "Drinks", fallback = Fallback.DRINK, veg = true),
        )),
        Pair(Canteen("almaty-coffeeboom", "almaty", "Coffee Boom", "Bostandyk district", 4.5, 30, "22:00", "", R.drawable.img_cappuccino, emptyList(), "08:00", true, "Coffee & desserts", 490, "25–35 min"), listOf(
            MealTpl("latte", "Latte", "0.4 l, any milk", 1500, 180, "Coffee", R.drawable.img_latte, veg = true, popular = 260, addons = listOf(shot, syrup)),
            MealTpl("cappuccino", "Cappuccino", "0.3 l", 1400, 120, "Coffee", R.drawable.img_cappuccino, veg = true),
            MealTpl("americano", "Americano", "0.3 l", 1100, 10, "Coffee", R.drawable.img_americano, veg = true),
            MealTpl("croissant", "Croissant", "Butter croissant", 1100, 280, "Bakery", R.drawable.img_croissant, veg = true),
            MealTpl("cheesecake", "Cheesecake", "Berry sauce", 2200, 450, "Desserts", R.drawable.img_cheesecake, veg = true),
            MealTpl("brownie", "Chocolate brownie", "With ice cream", 1500, 410, "Desserts", R.drawable.img_brownie, veg = true),
            MealTpl("syrniki", "Syrniki", "Sour cream, jam", 2300, 520, "Desserts", R.drawable.img_syrniki, veg = true),
        )),
        // ---------- Astana restaurants near Nazarbayev University (delivery, demo menus) ----------
        Pair(Canteen("astana-uchquduq", "astana", "Uchquduq", "Mangilik El Ave 52A", 4.9, 30, "23:00", "", R.drawable.img_plov, emptyList(), "12:00", true, "Uzbek", 490, "25–35 min"), listOf(
            MealTpl("plov", "Tashkent plov", "Rice, beef, yellow carrot, quail egg", 2900, 950, "Main dishes", R.drawable.img_plov, popular = 240),
            MealTpl("lagman", "Lagman", "Hand-pulled noodles, beef, vegetables", 2600, 720, "Main dishes", R.drawable.img_lagman, spicy = true),
            MealTpl("manty", "Manty, 4 pieces", "Steamed dumplings with lamb", 2400, 640, "Main dishes", R.drawable.img_manty),
            MealTpl("shashlik", "Lamb shashlik", "2 skewers, onion, sauce", 3400, 700, "Grill", R.drawable.img_shashlik),
            MealTpl("samsa", "Tandoor samsa", "Beef and onion", 950, 360, "Bakery", R.drawable.img_samsa),
            MealTpl("achichuk", "Achichuk salad", "Tomato, onion, pepper", 1000, 70, "Salads", R.drawable.img_achichuk, veg = true),
            MealTpl("tea", "Green tea, pot", "0.8 l", 900, 5, "Drinks", R.drawable.img_tea, veg = true),
        )),
        Pair(Canteen("astana-kishlak", "astana", "Kishlak", "Kabanbay Batyr Ave 19/1", 4.9, 35, "23:00", "", R.drawable.img_shashlik, emptyList(), "11:30", true, "Central Asian", 590, "30–40 min"), listOf(
            MealTpl("shashlik", "Beef shashlik", "2 skewers, onion", 3200, 640, "Grill", R.drawable.img_shashlik, popular = 190),
            MealTpl("beshbarmak", "Beshbarmak", "Horse meat and beef, flat noodles, broth", 4400, 980, "Main dishes", R.drawable.img_beshbarmak),
            MealTpl("plov", "Wedding plov", "Rice, beef, raisins, chickpeas", 2800, 900, "Main dishes", R.drawable.img_plov),
            MealTpl("shorpa", "Shorpa", "Lamb broth with potato", 2400, 420, "Soups", R.drawable.img_shorpa),
            MealTpl("baursak", "Baursak", "With honey and butter", 900, 390, "Bakery", R.drawable.img_baursak, veg = true),
            MealTpl("chakchak", "Chak-chak", "Fried dough with honey", 1300, 480, "Desserts", R.drawable.img_chakchak, veg = true),
        )),
        Pair(Canteen("astana-bao", "astana", "Bao Noodles & Sushi Bar", "Kabanbay Batyr Ave 62", 4.4, 20, "22:00", "", R.drawable.img_lagman, emptyList(), "10:00", true, "Asian", 390, "15–25 min"), listOf(
            MealTpl("noodles", "Wok noodles with beef", "Wheat noodles, beef, vegetables, soy sauce", 2600, 690, "Noodles", R.drawable.img_lagman, spicy = true, popular = 170),
            MealTpl("gyoza", "Gyoza, 6 pieces", "Pan-fried dumplings with chicken", 2200, 480, "Noodles", R.drawable.img_manty),
            MealTpl("salad", "Asian salad", "Cucumber, sesame, soy dressing", 1600, 160, "Salads", R.drawable.img_salad, veg = true),
            MealTpl("lemonade", "Ginger lemonade", "0.5 l", 1300, 120, "Drinks", R.drawable.img_lemonade, veg = true),
            MealTpl("cheesecake", "Matcha cheesecake", "With berry sauce", 2000, 450, "Desserts", R.drawable.img_cheesecake, veg = true),
        )),
        Pair(Canteen("astana-linebrew", "astana", "Line Brew", "Mangilik El Ave C2.4", 4.8, 40, "00:00", "", R.drawable.img_doner_plate, emptyList(), "12:00", true, "Grill", 790, "35–45 min"), listOf(
            MealTpl("shashlik", "Grilled beef skewers", "With onion and sauce", 3900, 700, "Grill", R.drawable.img_shashlik, popular = 120),
            MealTpl("donerplate", "Chicken grill plate", "Chicken, salad, sauce", 3500, 820, "Grill", R.drawable.img_doner_plate),
            MealTpl("fries", "Fries", "Crispy, with salt", 1200, 410, "Sides", R.drawable.img_fries, veg = true),
            MealTpl("greek", "Greek salad", "Feta, olives, vegetables", 2600, 260, "Salads", R.drawable.img_salad, veg = true),
            MealTpl("lemonade", "Lemonade", "Lemon and mint, 0.5 l", 1400, 120, "Drinks", R.drawable.img_lemonade, veg = true),
        )),
        Pair(Canteen("astana-coffeeboom", "astana", "Coffee Boom", "Mangilik El Ave 47P", 4.8, 20, "23:00", "", R.drawable.img_cappuccino, emptyList(), "08:00", true, "Coffee & desserts", 390, "15–25 min"), listOf(
            MealTpl("latte", "Latte", "0.4 l, any milk", 1500, 180, "Coffee", R.drawable.img_latte, veg = true, popular = 230, addons = listOf(shot, syrup)),
            MealTpl("cappuccino", "Cappuccino", "0.3 l", 1400, 120, "Coffee", R.drawable.img_cappuccino, veg = true),
            MealTpl("croissant", "Croissant", "Butter croissant", 1100, 280, "Bakery", R.drawable.img_croissant, veg = true),
            MealTpl("syrniki", "Syrniki", "Sour cream, jam", 2300, 520, "Desserts", R.drawable.img_syrniki, veg = true),
            MealTpl("brownie", "Chocolate brownie", "With ice cream", 1500, 410, "Desserts", R.drawable.img_brownie, veg = true),
        )),
        Pair(Canteen("astana-discovery", "astana", "Discovery Coffee", "Mangilik El Ave 51/2", 4.9, 20, "00:00", "", R.drawable.img_latte, emptyList(), "08:00", true, "Coffee & desserts", 390, "15–25 min"), listOf(
            MealTpl("americano", "Americano", "0.3 l", 1000, 10, "Coffee", R.drawable.img_americano, veg = true, popular = 110),
            MealTpl("latte", "Latte", "0.3 l", 1400, 150, "Coffee", R.drawable.img_latte, veg = true),
            MealTpl("medovik", "Medovik", "Honey layer cake", 1600, 420, "Desserts", R.drawable.img_medovik, veg = true),
            MealTpl("napoleon", "Napoleon", "Puff pastry, vanilla cream", 1600, 460, "Desserts", R.drawable.img_napoleon, veg = true),
        )),
    )

    private data class CanteenTpl(val key: String, val name: String, val place: String, val rating: Double, val min: Int, val until: String, val counter: String, val cover: Int, val menu: List<MealTpl>)

    // Real cafés and restaurants in Almaty and Astana near each university (pickup). Menus are demo.
    private val canteenTpls = mapOf(
        "kaznu" to listOf(
            CanteenTpl("qaganat", "Qaganat", "Bostandyk district, Almaty", 4.6, 15, "23:00", "pickup counter", R.drawable.img_lagman, kitchenMenu),
            CanteenTpl("coffeeboom", "Coffee Boom", "Bostandyk district, Almaty", 4.5, 8, "22:00", "pickup counter", R.drawable.img_cappuccino, cafeMenu),
            CanteenTpl("marmaris", "Marmaris", "Bostandyk district, Almaty", 4.7, 15, "23:00", "pickup counter", R.drawable.img_doner_plate, grillMenu),
        ),
        "nu" to listOf(
            CanteenTpl("kishlak", "Kishlak", "Kabanbay Batyr Ave 19/1", 4.9, 15, "23:00", "pickup counter", R.drawable.img_plov, kitchenMenu),
            CanteenTpl("coffeeboom", "Coffee Boom", "Mangilik El Ave 47P", 4.8, 8, "23:00", "pickup counter", R.drawable.img_cappuccino, cafeMenu),
            CanteenTpl("linebrew", "Line Brew", "Mangilik El Ave C2.4", 4.8, 20, "23:00", "pickup counter", R.drawable.img_doner_plate, grillMenu),
        ),
        "sdu" to listOf(
            CanteenTpl("qaganat", "Qaganat", "Nauryzbay district, Almaty", 4.6, 15, "23:00", "pickup counter", R.drawable.img_lagman, kitchenMenu),
            CanteenTpl("coffeeboom", "Coffee Boom", "Nauryzbay district, Almaty", 4.5, 8, "22:00", "pickup counter", R.drawable.img_cappuccino, cafeMenu),
        ),
        "iitu" to listOf(
            CanteenTpl("qaganat", "Qaganat", "Almaly district, Almaty", 4.4, 15, "23:00", "pickup counter", R.drawable.img_lagman, kitchenMenu),
            CanteenTpl("marmaris", "Marmaris", "Bostandyk district, Almaty", 4.7, 15, "23:00", "pickup counter", R.drawable.img_doner_plate, grillMenu),
            CanteenTpl("coffeeboom", "Coffee Boom", "Almaly district, Almaty", 4.5, 8, "22:00", "pickup counter", R.drawable.img_cappuccino, cafeMenu),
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
                        largeExtra = m.largeExtra, addons = m.addons, soldOut = m.soldOut, ordersToday = m.popular, isNew = m.isNew, oldPrice = m.old,
                    )
                }
            }
        }
        restaurantTpls.forEach { (c, menu) ->
            cs += c.copy(categories = menu.map { it.cat }.distinct())
            menu.forEach { m ->
                ms += Meal(
                    id = "${c.id}-${m.key}", canteenId = c.id, name = m.name, description = m.desc, price = m.price, kcal = m.kcal,
                    category = m.cat, image = m.image, fallback = m.fallback, veg = m.veg, spicy = m.spicy,
                    largeExtra = m.largeExtra, addons = m.addons, soldOut = m.soldOut, ordersToday = m.popular, isNew = m.isNew, oldPrice = m.old,
                )
            }
        }
        canteens = cs
        meals = ms
    }

    data class Cat(val label: String, val image: Int, val keys: List<String>)
    val categories = listOf(
        Cat("Combos", R.drawable.img_plov, listOf("Combos")),
        Cat("Hot meals", R.drawable.img_beshbarmak, listOf("Hot meals", "Grill")),
        Cat("Soups", R.drawable.img_borscht, listOf("Soups")),
        Cat("Desserts", R.drawable.img_medovik, listOf("Desserts")),
        Cat("Coffee", R.drawable.img_latte, listOf("Coffee", "Drinks")),
        Cat("Pastry", R.drawable.img_samsa, listOf("Pastry", "Bakery")),
        Cat("Pizza & doner", R.drawable.img_pizza, listOf("Pizza", "Doner")),
        Cat("Salads", R.drawable.img_salad, listOf("Salads")),
    )

    fun university(id: String) = universities.firstOrNull { it.id == id } ?: universities.first()
    fun canteen(id: String) = canteens.firstOrNull { it.id == id }
    fun meal(id: String) = meals.firstOrNull { it.id == id }
    fun canteensOf(uni: String) = canteens.filter { it.universityId == uni }
    val restaurants get() = canteens.filter { it.restaurant }
    /** Restaurants of the university's city: Astana for NU, Almaty for the others. */
    fun cityKey(uni: String) = if (university(uni).city == "Astana") "astana" else "almaty"
    fun cityName(uni: String) = if (cityKey(uni) == "astana") "Astana" else "Almaty"
    fun restaurantsFor(uni: String) = canteens.filter { it.restaurant && it.universityId == cityKey(uni) }
    fun mealsOf(canteenId: String) = meals.filter { it.canteenId == canteenId }
}
