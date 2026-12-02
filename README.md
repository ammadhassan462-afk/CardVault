# CardVault (Android — Java + XML)

**CardVault** is an offline-first physical card organizer built with **Java and XML**. This repository extends Assignment 2 (local authentication and card vault CRUD) with Assignment 3 features: custom adapters, SQLite data integration, Options/Context/Popup menus, Tab Navigation, and a Navigation Drawer.

---

## Newly Implemented Features (Assignment 3)

### 1. Adapters & Data Display
- **Custom `RecyclerView.Adapter` (`CardAdapter`):** Renders saved cards with thumbnail previews, category badges, masked identifiers, expiry dates, favorite stars, long-press Context Menu support, and a 3-dot Popup Menu trigger.
- **Custom `BaseAdapter` (`CategoryAdapter`):** Powers a `ListView` in the **Categories** tab displaying each card category alongside its live SQLite card count.
- **Tab Adapter (`MainPagerAdapter`):** Extends `FragmentStateAdapter` to manage `ViewPager2` tab fragments (`OverviewFragment`, `FavoritesFragment`, `CategoriesFragment`).

### 2. Data Source Integration (SQLite)
- Uses **SQLite (`DatabaseHelper`, v2)** stored locally in `cardvault.db` with an `ALTER TABLE` migration adding `is_favorite`.
- Supports full CRUD, search/category filtering, dynamic sorting (*Most Recent*, *Name A–Z*, *Category*), favorite/pinning queries, category count aggregation (`GROUP BY`), and sample card restoration.

### 3. Menus
- **Options Menu (`menu_main_options.xml`):** Attached to `MainActivity`'s `MaterialToolbar` with Search, Add Card, Sort By submenu, Restore Sample Cards, About dialog, and Sign Out.
- **Context Menu (`menu_card_context.xml`):** Triggered by **long-pressing** any card item in Overview, Favorites, or My Cards (View Details, Edit Card, Add/Remove Favorites, Delete Card).
- **Popup Menu (`menu_card_popup.xml`):** Triggered via the **3-dot overflow button** on each card row (View 3D Card, Copy Identifier, Share Card Info, Toggle Favorite, Edit, Delete).

### 4. Navigation Components
- **Navigation Drawer (`DrawerLayout` + `NavigationView`):** Accessible via the toolbar hamburger icon or left-edge swipe, featuring a user profile header (`nav_header.xml`) and direct access to Dashboard, Favorite Cards, Categories, All Cards, Add New Card, Settings, and Sign Out.
- **Tab Navigation (`TabLayout` + `ViewPager2`):** Three swipeable tabs on `MainActivity` — **Overview**, **Favorites**, and **Categories** (tapping any category opens `MyCardsActivity` pre-filtered to that category).
- **Assignment 2 Continuity:** All authentication screens (`SplashActivity`, `LoginActivity`, `RegisterActivity`, `ForgotPasswordActivity`, `ResetPasswordActivity`) and bottom navigation remain fully functional.

---

## Navigation Flow

```
SplashActivity -> LoginActivity (Demo: user@cardvault.app / password123)
  └── MainActivity (Toolbar + Options Menu + Navigation Drawer)
        ├── Tab 1: Overview (Summary Hero + Recent Cards RecyclerView)
        ├── Tab 2: Favorites (Pinned Cards RecyclerView)
        ├── Tab 3: Categories (Category Counts ListView -> MyCardsActivity filtered)
        ├── Navigation Drawer -> Dashboard / Favorites / Categories / All Cards / Add Card / Settings / Sign Out
        └── Card Item Actions -> Tap (CardDetailsActivity) | Thumbnail (CardViewerActivity 3D) | Long-Press (Context Menu) | 3-Dot (Popup Menu)
```

---

## Building & Running

1. Open the `CardVault` folder in **Android Studio**.
2. Sync Gradle and run on an emulator or physical device (minSdk 24, targetSdk 34).
3. Sign in with the built-in demo credentials: `user@cardvault.app` / `password123` (or register a new local account).
