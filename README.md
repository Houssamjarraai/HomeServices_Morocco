# HomeServices – Plateforme de Services à Domicile au Maroc

HomeServices est une application mobile marketplace sous Android connectant les clients aux artisans et professionnels qualifiés au Maroc (plombiers, électriciens, peintres, menuisiers, agents de ménage, techniciens climatisation & froid, serruriers, jardiniers, carreleurs, etc.).

L'application est construite à 100% en **Java**, **XML Layouts**, **Composants Material Design 3**, et **Base de données SQLite** intégrant un jeu de données de démonstration marocain complet et réaliste.

---

## 🇲🇦 Jeu de Données Marocain (Données de Démonstration)

L'application intègre automatiquement un jeu de données réaliste lors du premier lancement :

- **50+ Comptes Professionnels / Artisans** répartis sur toutes les catégories de services.
- **20+ Comptes Clients** avec adresses et historiques de réservations.
- **110+ Réservations** avec statuts réels (`En attente`, `Accepté`, `En cours`, `Terminé`, `Annulé`) et avis clients.
- **Couverture Géographique Nationale :**
  - **Marrakech :** Guéliz, Hivernage, Médina, Kasbah, Mellah, Sidi Youssef Ben Ali, Daoudiate, Mhamid, Targa, Semlalia, Massira, Agdal, Route de Casablanca, Route de Safi, Route de l'Ourika, Route de Fès. (Avenues : Mohammed V, Hassan II, Zerktouni, Rue de la Liberté, etc.)
  - **Autre Villes du Maroc :** Casablanca, Rabat, Salé, Fès, Meknès, Tanger, Tétouan, Agadir, Safi, Essaouira, Oujda, Kenitra, El Jadida, Beni Mellal, Nador.
- **Tarification en Dirhams (DH / MAD).**

---

## 🔑 Comptes de Démonstration pour les Tests

Tous les mots de passe sont sécurisés via un hachage **SHA-256**.

### **1. Compte Administrateur (Admin Panel)**
- **Email :** `admin@homeservices.com`
- **Mot de passe :** `admin123`
- **Rôle :** `ADMIN`

### **2. Exemples de Comptes Clients**
- **Email :** `leila@example.ma` | **Mot de passe :** `password123` (Client à Marrakech - Guéliz)
- **Email :** `meriem@example.ma` | **Mot de passe :** `password123` (Client à Marrakech - Hivernage)
- **Email :** `salma@example.ma` | **Mot de passe :** `password123` (Client à Casablanca - Maârif)
- **Email :** `iman@example.ma` | **Mot de passe :** `password123` (Client à Rabat - Agdal)

### **3. Exemples de Comptes Professionnels / Artisans**
- **Youssef El Mansouri** (`youssef.plomberie@homeservices.ma` / `password123`) – Plombier à Marrakech (Guéliz)
- **Amine Benali** (`amine.elec@homeservices.ma` / `password123`) – Électricien à Marrakech (Guéliz)
- **Karim Chraibi** (`karim.peintre@homeservices.ma` / `password123`) – Peintre à Marrakech (Hivernage)
- **Hamza Skalli** (`hamza.carrelage@homeservices.ma` / `password123`) – Carreleur & Zelligeur à Fès
- **Walid Sefrioui** (`walid.plomberie@homeservices.ma` / `password123`) – Plombier à Casablanca (Maârif)
- **Fouad Radi** (`fouad.plomberie@homeservices.ma` / `password123`) – Plombier à Rabat (Agdal)
- **Aziz Touhami** (`aziz.plomberie@homeservices.ma` / `password123`) – Plombier à Tanger (Malabata)

---

## 🛠️ Architecture & Composants

```
com.example.myapplication/
├── activities/            # 17 Activités Android (Java + XML)
├── adapters/              # Adapteurs RecyclerView pour les listes
├── database/              # SQLite DatabaseHelper & DatabaseSeeder
├── models/                # Modèles de données (User, Provider, Booking, etc.)
├── repositories/          # Repositories (UserRepository, ProviderRepository, etc.)
└── utils/                 # Utilities (PasswordUtils SHA-256, SessionManager, DateUtils)
```

---

## 🚀 Exécution dans Android Studio

1. Ouvrez **Android Studio**.
2. Ouvrez le projet : `prjet app dev mobile`.
3. Lancez la compilation et cliquez sur **Run 'app'** (`Shift + F10`).
4. L'application démarrera avec l'écran de démarrage `SplashActivity` et initialisera la base SQLite avec toutes les données de démonstration marocaines.
