# CampusBite

Android app for ordering food in university canteens: order before the break, pick up with a QR code, and order together with friends (group order with split bill).

Built with Kotlin and Jetpack Compose. Design follows the CampusBite Figma file (colors, type, spacing).

## Download

Open **Releases** on the right and download `CampusBite.apk`. On the phone allow "Install unknown apps" for your browser or file manager. Android 8.0+.

Every push to `main` builds a new APK with GitHub Actions (`.github/workflows/build.yml`).

## Features

- Three languages: English, Kazakh, Russian (switch in Settings or on the first screen)
- Almaty restaurants with delivery (TAU Uzbechka, Marmaris, Navat, Del Papa, Kishmish, Coffee Boom — demo menus), courier tracking
- Real photos of KazNU, NU, SDU and IITU
- High-quality food photos (Wikimedia Commons, see PHOTO_CREDITS.md), desserts section, deal of the day, categories, ratings, nutrition, reviews, food stats and achievements
- Onboarding, university choice (KazNU, NU, SDU, IITU), sign in with an email code
- Home with canteens, promo, popular meals, active order card
- Canteen menu with categories, meal details (portion, add-ons, note for the kitchen), favourites, search
- Cart, promo codes (STUDENT10, FIRST500, COMBO15), checkout with pickup time slots, payment methods, bonus points
- Payment processing, failed payment, order confirmation with a real QR code
- Live order tracking (received → cooking → ready) with a system notification, pickup QR, cancel, rating
- Orders history, receipt, repeat order
- **Group order**: create a group, invite by QR / link / share, live group cart, remind friends, lock cart, split modes (own meal / equally / I pay all), payments with a failed-payment case, one QR for all
- Table QR scan (simulated camera), alerts, profile, personal info, bonus points, food preferences (vegetarian, no spicy), dark theme, help/FAQ, contact support

Demo data only: no real payments, friends in group orders are simulated.

## Build locally

Open the folder in Android Studio (Ladybug or newer) and press Run, or run `gradle :app:assembleRelease` with Gradle 8.14 and JDK 17.
