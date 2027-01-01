# HomeServices Morocco

An Android home services marketplace connecting customers across Morocco with skilled professionals and artisans (plumbers, electricians, painters, carpenters, HVAC technicians, cleaners, locksmiths, gardeners, tilers, and more).

Built with **Java**, **XML Layouts**, **Material Design 3**, and **SQLite**, including a pre-seeded Moroccan demo dataset.

---

## Features

- **Customer & Provider Workflows:** Browse service categories, view artisan profiles, and manage bookings with real statuses (`Pending`, `Accepted`, `In Progress`, `Completed`, `Cancelled`).
- **Admin Panel:** Manage users, providers, and platform activity.
- **Security:** Password hashing using **SHA-256** (`PasswordUtils`) and local session management (`SessionManager`).
- **Pre-Seeded Moroccan Dataset:** Automatically populated on first launch:
  - **50+ Provider / Artisan accounts** across all service categories
  - **20+ Customer accounts** with addresses and booking histories
  - **110+ Bookings** with statuses and customer reviews
  - **National Coverage:** Marrakech (Guéliz, Hivernage, Médina, Kasbah, Targa, etc.), Casablanca, Rabat, Salé, Fès, Meknès, Tanger, Tétouan, Agadir, Safi, Essaouira, Oujda, Kenitra, El Jadida, Beni Mellal, Nador
  - **Currency:** Pricing in Moroccan Dirhams (**DH / MAD**)

---

## Tech Stack

- **Language:** Java
- **UI:** Android XML Layouts, Material Design 3, RecyclerView
- **Database:** SQLite (`DatabaseHelper` & `DatabaseSeeder`)
- **Security:** SHA-256 password hashing

---

## Project Architecture

```text
com.example.myapplication/
├── activities/      # 17 Android Activities (Java + XML)
├── adapters/        # RecyclerView adapters for lists & cards
├── database/        # SQLite DatabaseHelper & DatabaseSeeder
├── models/          # Data models (User, Provider, Booking, etc.)
├── repositories/    # Data access layer (UserRepository, ProviderRepository, etc.)
└── utils/           # Utilities (PasswordUtils SHA-256, SessionManager, DateUtils)
```

---

## Installation & Running

### Option 1: Run from Source (Android Studio)

1. Clone the repository:
   ```bash
   git clone https://github.com/Houssamjarraai/HomeServices_Morocco.git
   ```
2. Open the `HomeServices_Morocco` folder in **Android Studio**.
3. Let Gradle sync dependencies.
4. Click **Run 'app'** (`Shift + F10`) on an Android emulator or physical device.
5. The app launches `SplashActivity` and seeds the SQLite database automatically on first run.

### Option 2: Install Demo APK

Download `HomeServices-Morocco-Demo.apk` from the repository root and install it on an Android device (with unknown sources enabled for testing).

---

## Demo Accounts

All demo passwords are stored using **SHA-256** hashing.

| Role | Email | Password | Notes |
|---|---|---|---|
| **Admin** | `admin@homeservices.com` | `admin123` | Admin Panel |
| **Client** | `leila@example.ma` | `password123` | Marrakech (Guéliz) |
| **Client** | `salma@example.ma` | `password123` | Casablanca (Maârif) |
| **Provider** | `youssef.plomberie@homeservices.ma` | `password123` | Plumber — Marrakech |
| **Provider** | `amine.elec@homeservices.ma` | `password123` | Electrician — Marrakech |
| **Provider** | `hamza.carrelage@homeservices.ma` | `password123` | Tiler — Fès |
