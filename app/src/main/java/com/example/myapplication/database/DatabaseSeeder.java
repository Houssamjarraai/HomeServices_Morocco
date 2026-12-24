package com.example.myapplication.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;

import com.example.myapplication.utils.PasswordUtils;

import java.util.Random;

public class DatabaseSeeder {

    private static final String TAG = "DatabaseSeeder";

    public static void seedIfNecessary(SQLiteDatabase db) {
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM users", null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();

        if (count > 10) {
            return;
        }

        db.beginTransaction();
        try {
            seedMoroccanData(db);
            db.setTransactionSuccessful();
        } catch (Exception e) {
            Log.e(TAG, "Error seeding database: " + e.getMessage(), e);
        } finally {
            db.endTransaction();
        }
    }

    private static void seedMoroccanData(SQLiteDatabase db) {
        String defaultPass = PasswordUtils.hashPassword("password123");
        String adminPass = PasswordUtils.hashPassword("admin123");
        String dateNow = "2025-01-01 10:00";

        ContentValues adminCV = new ContentValues();
        adminCV.put("name", "Administrateur HomeServices");
        adminCV.put("email", "admin@homeservices.com");
        adminCV.put("password_hash", adminPass);
        adminCV.put("phone", "+212 524-400000");
        adminCV.put("role", "ADMIN");
        adminCV.put("status", "ACTIVE");
        adminCV.put("created_at", dateNow);
        db.insert("users", null, adminCV);

        String[][] categories = {
                {"Plomberie", "Dépannage fuite d'eau, débouchage canalisation, chauffe-eau", "ic_cat_plumbing"},
                {"Électricité", "Câblage, installation prises, disjoncteurs, spots LED", "ic_cat_electrical"},
                {"Peinture & Finition", "Peinture intérieure/extérieure, enduit, plâtre décoratif", "ic_cat_painting"},
                {"Menuiserie", "Menuiserie bois, aluminium, réparation portes et placards", "ic_cat_carpentry"},
                {"Nettoyage & Ménage", "Nettoyage maison, nettoyage tapis à la vapeur, fin de chantier", "ic_cat_cleaning"},
                {"Climatisation", "Installation, entretien et recharge gaz climatiseur", "ic_cat_ac"},
                {"Froid & Réfrigération", "Dépannage réfrigérateur, chambre froide, congélateur", "ic_cat_refrigeration"},
                {"Réparation Électroménager", "Machine à laver, lave-vaisselle, four encastrable", "ic_cat_appliance"},
                {"Serrurerie", "Ouverture de porte, changement de serrure haute sécurité 3 points", "ic_cat_locksmith"},
                {"Jardinage & Espaces Verts", "Taille de palmiers, entretien jardin, gazon et arrosage", "ic_cat_gardening"},
                {"Décoration d'intérieur", "Agencement intérieur, placo, fausses poutres, zellige", "ic_cat_decoration"},
                {"Carrelage & Zellige", "Pose carrelage, marbre sol, zellige traditionnel marocain", "ic_cat_tiling"},
                {"Maintenance Générale", "Bricolage, petits travaux, fixation TV et rideaux", "ic_cat_maintenance"},
                {"Déménagement & Transport", "Transport meuble, démontage/remontage, emballage", "ic_cat_moving"}
        };

        long[] catIds = new long[categories.length];
        for (int i = 0; i < categories.length; i++) {
            ContentValues cv = new ContentValues();
            cv.put("name", categories[i][0]);
            cv.put("description", categories[i][1]);
            cv.put("icon_name", categories[i][2]);
            catIds[i] = db.insert("categories", null, cv);
        }

        Object[][] services = {
                {catIds[0], "Dépannage Fuite d'Eau", "Détection et réparation de fuites sous évier, robinet et tuyauterie", 150.0},
                {catIds[0], "Débouchage Canalisation / Évier", "Débouchage rapide de siphons, toilettes et conduites d'évacuation", 200.0},
                {catIds[0], "Entretien & Réparation Chauffe-eau", "Détartrage et réparation de chauffe-eau électrique ou à gaz", 250.0},
                {catIds[0], "Installation Robinetterie", "Pose de mélangeurs, mitigeurs, colonnes de douche et sanitaires", 180.0},

                {catIds[1], "Diagnostic & Court-circuit", "Recherche de panne électrique et remise en service du disjoncteur", 150.0},
                {catIds[1], "Installation Tableau Électrique", "Montage et mise aux normes du tableau électrique principal", 350.0},
                {catIds[1], "Pose Prises & Spots LED", "Installation d'interrupteurs, prises encastrées et éclairage LED", 120.0},

                {catIds[2], "Peinture Chambre / Salon", "Peinture vinylique ou satinée haute qualité pour murs et plafonds", 800.0},
                {catIds[2], "Application Enduit & Façade", "Ravalement de façade et traitement anti-humidité", 1500.0},

                {catIds[3], "Réparation Porte & Serrure Bois", "Ajustement de portes en bois, rabotage et réparation charnières", 150.0},
                {catIds[3], "Pose Placard Sur Mesure", "Fabrication et montage de dressing et placards intégrés sur mesure", 600.0},
                {catIds[3], "Menuiserie Aluminium & Fenêtres", "Installation et réparation de baies vitrées et fenêtres alu", 400.0},

                {catIds[4], "Ménage Complet Appartement / Villa", "Nettoyage approfondi de toutes les pièces, cuisine et sanitaires", 350.0},
                {catIds[4], "Nettoyage Tapis & Canapés", "Lavage à la vapeur et shampouinage de canapés, fauteuils et tapis", 250.0},
                {catIds[4], "Nettoyage Fin de Chantier", "Dépoussiérage lourd, décapage des sols et vitres après travaux", 600.0},

                {catIds[5], "Recharge Gaz Climatiseur", "Contrôle d'étanchéité et recharge en gaz réfrigérant R410A / R32", 300.0},
                {catIds[5], "Entretien & Nettoyage Filtres", "Désinfection antibactérienne de l'évaporateur et filtres à air", 150.0},
                {catIds[5], "Installation Climatiseur Split", "Fixation unité intérieure/extérieure et raccordement frigorifique", 450.0},

                {catIds[6], "Dépannage Réfrigérateur", "Diagnostic froid insuffisant, thermostat et carte électronique", 250.0},
                {catIds[6], "Remplacement Compresseur Frigo", "Changement de compresseur et recharge du circuit frigorifique", 500.0},

                {catIds[7], "Réparation Machine à Laver", "Changement courroie, pompe de vidange et roulements de tambour", 200.0},
                {catIds[7], "Réparation Lave-vaisselle & Four", "Dépannage résistance chauffante, carte mère et joints d'étanchéité", 220.0},

                {catIds[8], "Ouverture de Porte Claquée", "Ouverture rapide sans dégât pour porte simple ou blindée", 200.0},
                {catIds[8], "Changement Serrure 3 Points", "Installation de cylindre et serrure de haute sécurité certifiée", 300.0},

                {catIds[9], "Taille Palmiers & Élagage", "Nettoyage de palmiers, taille de haie et élagage d'arbres fruitiers", 250.0},
                {catIds[9], "Entretien Pelouse & Arrosage", "Tonte de pelouse, désherbage et installation arrosage automatique", 200.0},

                {catIds[10], "Pose Faux Plafond Placo", "Installation de faux plafond en plaques de plâtre avec gorge de lumière", 500.0},
                {catIds[10], "Aménagement & Habillage Mural", "Pose de panneaux bois décoratifs, papier peint et moulures", 800.0},

                {catIds[11], "Pose Carrelage & Marbre Sol", "Pose droite ou diagonale de carrelage grand format et marbre", 350.0},
                {catIds[11], "Pose Zellige Traditionnel", "Artisanat zellige traditionnel marocain pour fontaine, cuisine ou bain", 500.0},

                {catIds[12], "Pack Bricolage & Fixations", "Accrochage de TV écran plat, cadres, lustres et hampes de rideaux", 150.0},
                {catIds[12], "Petits Travaux Dépannage", "Fixations diverses, serrures, étanchéité joints en silicone", 120.0},

                {catIds[13], "Déménagement & Transport Camion", "Transport sécurisé avec camionnette et 2 manutentionnaires", 500.0},
                {catIds[13], "Démontage & Remontage Mobilier", "Démontage soigné de lits, armoires et remontage à destination", 300.0}
        };

        long[] serviceIds = new long[services.length];
        for (int i = 0; i < services.length; i++) {
            ContentValues cv = new ContentValues();
            cv.put("category_id", (Long) services[i][0]);
            cv.put("name", (String) services[i][1]);
            cv.put("description", (String) services[i][2]);
            cv.put("estimated_price", (Double) services[i][3]);
            serviceIds[i] = db.insert("services", null, cv);
        }

        String[][] customersData = {
                {"Leila Bennani", "leila@example.ma", "+212 661-112233", "Marrakech", "14 Rue de la Liberté, Guéliz, Marrakech"},
                {"Meriem El Amrani", "meriem@example.ma", "+212 662-223344", "Marrakech", "28 Av. Yacoub El Mansour, Hivernage, Marrakech"},
                {"Fatima Zohra Tazi", "fatima@example.ma", "+212 663-334455", "Marrakech", "Darb El Qadi, Médina, Marrakech"},
                {"Houda Chraibi", "houda@example.ma", "+212 664-445566", "Marrakech", "Lotissement Les Fleurs, Targa, Marrakech"},
                {"Kenza Lahlou", "kenza@example.ma", "+212 665-556677", "Marrakech", "Résidence Al Kouther, Semlalia, Marrakech"},
                {"Salma Benjelloun", "salma@example.ma", "+212 666-667788", "Casablanca", "55 Bd Al Massira Al Khadra, Maârif, Casablanca"},
                {"Zineb Alami", "zineb@example.ma", "+212 667-778899", "Casablanca", "12 Av. de l'Anfa, Anfa, Casablanca"},
                {"Iman Berrada", "iman@example.ma", "+212 668-889900", "Rabat", "34 Av. Fal Ould Oumeir, Agdal, Rabat"},
                {"Siham Naciri", "siham@example.ma", "+212 669-990011", "Rabat", "Villa 18, Av. Annakhil, Hay Riad, Rabat"},
                {"Sara Filali", "sara@example.ma", "+212 670-001122", "Tanger", "Immeuble Miramar, Malabata, Tanger"},
                {"Yasmine Bouazza", "yasmine@example.ma", "+212 671-112233", "Agadir", "Résidence Les Dunes, Founty, Agadir"},
                {"Bouchra Saadi", "bouchra@example.ma", "+212 672-223344", "Fès", "18 Av. Hassan II, Ville Nouvelle, Fès"},
                {"Asmaa Kabbaj", "asmaa@example.ma", "+212 673-334455", "Meknès", "Boulevard Allal Ben Abdellah, Hamria, Meknès"},
                {"Nadia Amrani", "nadia@example.ma", "+212 674-445566", "Marrakech", "Derb Chtouka, Kasbah, Marrakech"},
                {"Khadija Belhaj", "khadija@example.ma", "+212 675-556677", "Marrakech", "Unité 4, Daoudiate, Marrakech"},
                {"Latifa Cherkaoui", "latifa@example.ma", "+212 676-667788", "Marrakech", "Appartement 12, Massira 1, Marrakech"},
                {"Samira Sefrioui", "samira@example.ma", "+212 677-778899", "Casablanca", "Rue Jules Cesar, Gauthier, Casablanca"},
                {"Ghita Kadiri", "ghita@example.ma", "+212 678-889900", "Rabat", "Avenue Mehdi Ben Barka, Souissi, Rabat"},
                {"Hind Senhaji", "hind@example.ma", "+212 679-990011", "Tétouan", "Boulevard Mohamed V, Wilaya, Tétouan"},
                {"Amina Guessous", "amina@example.ma", "+212 680-001122", "Essaouira", "Derb Laalou, Médina, Essaouira"}
        };

        long[] customerUserIds = new long[customersData.length];
        for (int i = 0; i < customersData.length; i++) {
            ContentValues userCV = new ContentValues();
            userCV.put("name", customersData[i][0]);
            userCV.put("email", customersData[i][1]);
            userCV.put("password_hash", defaultPass);
            userCV.put("phone", customersData[i][2]);
            userCV.put("role", "CUSTOMER");
            userCV.put("status", "ACTIVE");
            userCV.put("created_at", dateNow);
            customerUserIds[i] = db.insert("users", null, userCV);

            ContentValues addrCV = new ContentValues();
            addrCV.put("customer_id", customerUserIds[i]);
            addrCV.put("label", "Domicile");
            addrCV.put("full_address", customersData[i][4]);
            addrCV.put("is_default", 1);
            db.insert("addresses", null, addrCV);
        }

        Object[][] providersData = {
                {"Youssef El Mansouri", "youssef.plomberie@homeservices.ma", "+212 661-987601", catIds[0], "Plombier expérimenté qualifié pour fuites d'eau, sanibroyeurs et installation chauffe-eau à Marrakech.", "Marrakech", "Guéliz", "45 Rue Ibn Aicha, Guéliz, Marrakech", 180.0, 4.9, 34, 185, 9, 1},
                {"Amine Benali", "amine.elec@homeservices.ma", "+212 662-987602", catIds[1], "Electricien professionnel spécialiste des pannes, tableaux électriques et éclairage LED moderne.", "Marrakech", "Guéliz", "12 Av. Mohammed V, Guéliz, Marrakech", 200.0, 4.8, 28, 140, 7, 1},
                {"Karim Chraibi", "karim.peintre@homeservices.ma", "+212 663-987603", catIds[2], "Artisan peintre décorateur, spécialiste enduit lissé, peinture satinée et tadelakt traditionnel.", "Marrakech", "Hivernage", "22 Rue Haroun Errachid, Hivernage, Marrakech", 250.0, 5.0, 42, 210, 11, 1},
                {"Rachid El Idrissi", "rachid.menuisier@homeservices.ma", "+212 664-987604", catIds[3], "Menuisier chevronné pour réparation portes bois, pose dressing sur mesure et alu.", "Marrakech", "Médina", "78 Derb Dabachi, Médina, Marrakech", 170.0, 4.7, 19, 95, 8, 1},
                {"Hamza Berrada", "hamza.nettoyage@homeservices.ma", "+212 665-987605", catIds[4], "Service de nettoyage professionnel pour riads, villas et appartements avec matériel moderne.", "Marrakech", "Targa", "Villa 4, Lotissement Al Fadel, Targa, Marrakech", 150.0, 4.9, 56, 310, 6, 1},
                {"Mehdi Bouazza", "mehdi.clim@homeservices.ma", "+212 666-987606", catIds[5], "Technicien frigoriste agréé pour entretien, recharge gaz et pose climatiseur split.", "Marrakech", "Semlalia", "15 Bd Abdelkrim Khattabi, Semlalia, Marrakech", 220.0, 4.8, 31, 160, 10, 1},
                {"Omar Tazi", "omar.froid@homeservices.ma", "+212 667-987607", catIds[6], "Spécialiste froid ménager et commercial, réparation réfrigérateur et congélateur rapide.", "Marrakech", "Daoudiate", "Unité 3, N° 145, Daoudiate, Marrakech", 200.0, 4.6, 22, 115, 8, 1},
                {"Driss Alami", "driss.electromenager@homeservices.ma", "+212 668-987608", catIds[7], "Réparateur d'expérience pour machines à laver, lave-vaisselle et fours toutes marques.", "Marrakech", "Massira", "Magasin 8, Massira 2, Marrakech", 180.0, 4.7, 25, 130, 9, 1},
                {"Hassan Benjelloun", "hassan.serrurier@homeservices.ma", "+212 669-987609", catIds[8], "Serrurier d'urgence 24/7 pour ouverture de portes claquées et blindage de serrures.", "Marrakech", "Kasbah", "4 Derb Chtouka, Kasbah, Marrakech", 200.0, 5.0, 48, 250, 12, 1},
                {"Othmane Naciri", "othmane.jardin@homeservices.ma", "+212 670-987610", catIds[9], "Jardinier paysagiste pour entretien de pelouses, taille de palmiers et système d'arrosage.", "Marrakech", "Route de l'Ourika", "Km 4, Route de l'Ourika, Marrakech", 190.0, 4.8, 38, 190, 7, 1},
                {"Zakaria Hilali", "zakaria.deco@homeservices.ma", "+212 671-987611", catIds[10], "Décorateur d'intérieur spécialiste faux plafonds placo, gorges de lumière et moulures.", "Marrakech", "Guéliz", "88 Rue de la Liberté, Guéliz, Marrakech", 300.0, 4.9, 29, 145, 9, 1},
                {"Nabil Filali", "nabil.carrelage@homeservices.ma", "+212 672-987612", catIds[11], "Maître carreleur zelligeur, spécialiste pose marbre, carrelage grand format et zellige.", "Marrakech", "Mhamid", "Secteur 5, Mhamid, Marrakech", 220.0, 4.9, 36, 220, 14, 1},
                {"Mustapha Saadi", "mustapha.bricoleur@homeservices.ma", "+212 673-987613", catIds[12], "Technicien de maintenance polyvalent pour tous vos petits travaux et fixations à domicile.", "Marrakech", "Sidi Youssef Ben Ali", "Rue 10, Sidi Youssef Ben Ali, Marrakech", 140.0, 4.7, 18, 90, 5, 1},
                {"Soufiane Kabbaj", "soufiane.demenagement@homeservices.ma", "+212 674-987614", catIds[13], "Service déménagement complet avec camion grande capacité, emballage et démontage.", "Marrakech", "Route de Safi", "Zone Industrielle, Route de Safi, Marrakech", 350.0, 4.8, 44, 280, 8, 1},
                {"Adil Amrani", "adil.plomberie@homeservices.ma", "+212 675-987615", catIds[0], "Plombier chauffagiste certifié pour fuites d'eau urgentes et assainissement.", "Marrakech", "Mellah", "Derb El Qadi, Mellah, Marrakech", 170.0, 4.6, 15, 80, 6, 1},
                {"Reda Bennani", "reda.elec@homeservices.ma", "+212 676-987616", catIds[1], "Electricien bâtiment et domotique pour installation électrique sécurisée.", "Marrakech", "Route de Fès", "Résidence Atlas, Route de Fès, Marrakech", 190.0, 4.7, 21, 105, 7, 1},
                {"Tarik Sqalli", "tarik.peintre@homeservices.ma", "+212 677-987617", catIds[2], "Peintre finition soignée, stucco, khayal et réfection d'appartements.", "Marrakech", "Agdal", "Avenue Mohammed VI, Agdal, Marrakech", 230.0, 4.8, 27, 135, 9, 1},
                {"Anass Zouiten", "anass.menuisier@homeservices.ma", "+212 678-987618", catIds[3], "Menuisier créateur de meubles en bois massif et pose portes iso-phoniques.", "Marrakech", "Guéliz", "Rue Tariq Ibn Ziad, Guéliz, Marrakech", 200.0, 4.9, 33, 175, 11, 1},
                {"Khalid El Khattabi", "khalid.nettoyage@homeservices.ma", "+212 679-987619", catIds[4], "Nettoyage écologique de maisons, vitres hautes et shampouinage moquette.", "Marrakech", "Hivernage", "Avenue de France, Hivernage, Marrakech", 160.0, 4.8, 30, 165, 5, 1},
                {"Ismail Bargach", "ismail.clim@homeservices.ma", "+212 680-987620", catIds[5], "Dépannage rapide climatisation gainable et split toutes marques.", "Marrakech", "Semlalia", "Boulevard Zerktouni, Semlalia, Marrakech", 210.0, 4.7, 20, 110, 8, 1},
                {"Said Belhaj", "said.serrurier@homeservices.ma", "+212 681-987621", catIds[8], "Artisan serrurier métallier pour blindage de portes et déblocage rideaux métalliques.", "Marrakech", "Daoudiate", "Unité 1, Daoudiate, Marrakech", 190.0, 4.8, 26, 140, 10, 1},
                {"Brahim Oukaci", "brahim.jardin@homeservices.ma", "+212 682-987622", catIds[9], "Jardinier passionné pour création de jardins andalous et entretien de palmeraie.", "Marrakech", "Route de Casablanca", "Km 8, Route de Casablanca, Marrakech", 180.0, 4.9, 37, 200, 13, 1},
                {"Abdelilah Boutaleb", "abdelilah.carrelage@homeservices.ma", "+212 683-987623", catIds[11], "Spécialiste pose rhab, marbre de Khemissat et dallage extérieur villa.", "Marrakech", "Targa", "Route de Targa, Marrakech", 240.0, 4.8, 32, 180, 12, 1},
                {"Ilyas Cherkaoui", "ilyas.bricolage@homeservices.ma", "+212 684-987624", catIds[12], "Agent de maintenance pour résidence secondaire et conciergerie à Marrakech.", "Marrakech", "Guéliz", "Rue Mauritanie, Guéliz, Marrakech", 150.0, 4.6, 17, 85, 6, 1},
                {"Bader Lazrak", "bader.demenagement@homeservices.ma", "+212 685-987625", catIds[13], "Déménagement professionnel d'entreprises et particuliers avec montes-meubles.", "Marrakech", "Route de Safi", "Zone Industrielle Sidi Ghanem, Marrakech", 380.0, 5.0, 51, 320, 15, 1},

                {"Walid Sefrioui", "walid.plomberie@homeservices.ma", "+212 686-987626", catIds[0], "Plombier sanitaire haute précision pour appartements et locaux commerciaux à Casablanca.", "Casablanca", "Maârif", "88 Bd Zerktouni, Maârif, Casablanca", 220.0, 4.9, 45, 260, 10, 1},
                {"Younes Kadiri", "younes.elec@homeservices.ma", "+212 687-987627", catIds[1], "Electricien industriel et résidentiel, rénovation électrique totale à Casablanca.", "Casablanca", "Anfa", "14 Bd d'Anfa, Anfa, Casablanca", 250.0, 4.8, 39, 210, 11, 1},
                {"Noureddine El Fassi", "noureddine.peintre@homeservices.ma", "+212 688-987628", catIds[2], "Peintre applicateur papier peint de luxe, stucco et peinture époxy sol.", "Casablanca", "Gauthier", "25 Rue Jules Cesar, Gauthier, Casablanca", 280.0, 4.9, 33, 190, 12, 1},
                {"Bilal Choukri", "bilal.clim@homeservices.ma", "+212 689-987629", catIds[5], "Technicien génie climatique pour système VRV et climatisation centrale.", "Casablanca", "Ain Diab", "Boulevard de la Corniche, Ain Diab, Casablanca", 300.0, 5.0, 40, 240, 9, 1},
                {"Jaouad Senhaji", "jaouad.nettoyage@homeservices.ma", "+212 690-987630", catIds[4], "Société de nettoyage express pour bureaux et logements à Casablanca.", "Casablanca", "Bourgogne", "Boulevard de Bourgogne, Casablanca", 180.0, 4.7, 29, 150, 7, 1},
                {"Mounir Guessous", "mounir.serrurier@homeservices.ma", "+212 691-987631", catIds[8], "Expert serrurier ouvertures blindées et coffres-forts.", "Casablanca", "Derb Sultan", "Avenue 2 Mars, Derb Sultan, Casablanca", 220.0, 4.8, 35, 185, 13, 1},
                {"Hicham Lahlou", "hicham.carrelage@homeservices.ma", "+212 692-987632", catIds[11], "Poseur marbriste qualifié pour villas de luxe et appartements.", "Casablanca", "Ain Sebaâ", "Route de Rabat, Ain Sebaâ, Casablanca", 260.0, 4.9, 41, 230, 14, 1},
                {"Ayoub Benmoussa", "ayoub.demenagement@homeservices.ma", "+212 693-987633", catIds[13], "Déménageur expérimenté grand Casablanca et inter-villes.", "Casablanca", "Hay Hassani", "Boulevard Oued Lao, Hay Hassani, Casablanca", 400.0, 4.8, 47, 290, 10, 1},

                {"Fouad Radi", "fouad.plomberie@homeservices.ma", "+212 694-987634", catIds[0], "Artisan plombier sanitaire expérimenté pour le grand Rabat et Salé.", "Rabat", "Agdal", "12 Av. Fal Ould Oumeir, Agdal, Rabat", 200.0, 4.9, 37, 205, 11, 1},
                {"Nizar Bennis", "nizar.elec@homeservices.ma", "+212 695-987635", catIds[1], "Electricien qualifié pour villas et bureaux à Souissi et Hay Riad.", "Rabat", "Hay Riad", "Avenue Annakhil, Hay Riad, Rabat", 230.0, 5.0, 43, 235, 9, 1},
                {"Houssam Rahmouni", "houssam.menuisier@homeservices.ma", "+212 696-987636", catIds[3], "Menuisier ébéniste pour rénovation boiseries anciennes et cuisines équipées.", "Rabat", "Hassan", "Avenue Mohammed V, Hassan, Rabat", 220.0, 4.8, 28, 140, 12, 1},
                {"Zouhair Skali", "zouhair.clim@homeservices.ma", "+212 697-987637", catIds[5], "Spécialiste climatisation, pompes à chaleur et ventilation VMC.", "Rabat", "Souissi", "Avenue Mehdi Ben Barka, Souissi, Rabat", 270.0, 4.9, 32, 170, 8, 1},
                {"Kamel Belkadi", "kamel.nettoyage@homeservices.ma", "+212 698-987638", catIds[4], "Service d'entretien et nettoyage haut de gamme à Rabat.", "Rabat", "Les Orangers", "Rue Al Mansour Ad Dahbi, Les Orangers, Rabat", 170.0, 4.7, 24, 125, 6, 1},
                {"Salim El Amrani", "salim.jardin@homeservices.ma", "+212 699-987639", catIds[9], "Jardinier spécialiste parcs et jardins de résidence diplomatique.", "Rabat", "Souissi", "Boulevard Al Kifah, Souissi, Rabat", 210.0, 5.0, 39, 210, 15, 1},

                {"Aziz Touhami", "aziz.plomberie@homeservices.ma", "+212 650-987640", catIds[0], "Plombier rapide pour urgences fuites d'eau et chauffe-eau à Tanger.", "Tanger", "Malabata", "Boulevard Mohamed V, Malabata, Tanger", 190.0, 4.8, 30, 160, 8, 1},
                {"Sofiane Benchekroun", "sofiane.elec@homeservices.ma", "+212 651-987641", catIds[1], "Electricien généraliste bâtiment pour particuliers et commerces.", "Tanger", "Iberia", "Place Koweit, Iberia, Tanger", 210.0, 4.9, 35, 190, 10, 1},
                {"Jawad Lahbabi", "jawad.peintre@homeservices.ma", "+212 652-987642", catIds[2], "Peintre décorateur peinture italienne et traitement contre l'humidité marine.", "Tanger", "Marshan", "Avenue Hassan II, Marshan, Tanger", 230.0, 4.7, 23, 115, 9, 1},
                {"Chafik Daoudi", "chafik.clim@homeservices.ma", "+212 653-987643", catIds[5], "Technicien pose et dépannage climatiseur inversé réversible.", "Tanger", "Boukhalef", "Route de l'Aéroport, Boukhalef, Tanger", 200.0, 4.8, 27, 140, 7, 1},

                {"Mohamed Amine Kettani", "amine.plomberie@homeservices.ma", "+212 654-987644", catIds[0], "Plomberie sanitaire et rénovation salles de bain à Agadir.", "Agadir", "Founty", "Avenue Hassan II, Founty, Agadir", 180.0, 4.9, 31, 165, 9, 1},
                {"Abdelkader El Ouali", "abdelkader.elec@homeservices.ma", "+212 655-987645", catIds[1], "Electricien basse tension et dépannage d'urgence à Agadir.", "Agadir", "Talborjt", "Boulevard 20 Août, Talborjt, Agadir", 190.0, 4.7, 25, 130, 8, 1},
                {"Yassine Mansour", "yassine.nettoyage@homeservices.ma", "+212 656-987646", catIds[4], "Nettoyage villa, vitrerie et shampouinage salon à Agadir.", "Agadir", "Charaf", "Avenue FAR, Charaf, Agadir", 160.0, 4.8, 28, 150, 6, 1},

                {"Redouane Berrada", "redouane.plomberie@homeservices.ma", "+212 657-987647", catIds[0], "Maître plombier traditionnel et moderne à Fès.", "Fès", "Ville Nouvelle", "Avenue des FAR, Ville Nouvelle, Fès", 160.0, 4.8, 29, 145, 11, 1},
                {"Hamza Skalli", "hamza.carrelage@homeservices.ma", "+212 658-987648", catIds[11], "Maître artisan zelligeur et marbriste traditionnel de Fès.", "Fès", "Médina", "Talaa Kebira, Médina, Fès", 250.0, 5.0, 50, 310, 16, 1},
                {"Mehdi El Hachimi", "mehdi.elec@homeservices.ma", "+212 659-987649", catIds[1], "Electricien bâtiment et dépannage rapide à Meknès.", "Meknès", "Hamria", "Boulevard Allal Ben Abdellah, Hamria, Meknès", 170.0, 4.7, 22, 110, 7, 1},
                {"Anas Zeroual", "anas.peintre@homeservices.ma", "+212 660-987650", catIds[2], "Peintre qualifié pour maisons et locaux professionnels à Meknès.", "Meknès", "Belle Vue", "Avenue des Forces Armées Royales, Meknès", 180.0, 4.8, 26, 135, 8, 1}
        };

        long[] providerIds = new long[providersData.length];
        for (int i = 0; i < providersData.length; i++) {
            ContentValues userCV = new ContentValues();
            userCV.put("name", (String) providersData[i][0]);
            userCV.put("email", (String) providersData[i][1]);
            userCV.put("password_hash", defaultPass);
            userCV.put("phone", (String) providersData[i][2]);
            userCV.put("role", "PROVIDER");
            userCV.put("status", "ACTIVE");
            userCV.put("created_at", dateNow);
            long uId = db.insert("users", null, userCV);

            ContentValues pCV = new ContentValues();
            pCV.put("user_id", uId);
            pCV.put("category_id", (Long) providersData[i][3]);
            pCV.put("bio", (String) providersData[i][4]);
            pCV.put("city", (String) providersData[i][5]);
            pCV.put("address", (String) providersData[i][7]);
            pCV.put("hourly_rate", (Double) providersData[i][8]);
            pCV.put("rating", (Double) providersData[i][9]);
            pCV.put("total_reviews", (Integer) providersData[i][10]);
            pCV.put("total_jobs", (Integer) providersData[i][11]);
            pCV.put("experience_years", (Integer) providersData[i][12]);
            pCV.put("is_available", (Integer) providersData[i][13]);
            providerIds[i] = db.insert("providers", null, pCV);
        }

        String[] statuses = {"PENDING", "ACCEPTED", "IN_PROGRESS", "COMPLETED", "CANCELLED"};
        String[] problemDescriptions = {
                "Fuite d'eau importante sous le lavabo de la salle de bain.",
                "Disjoncteur principal qui saute dès l'allumage du climatiseur.",
                "Peinture complète de la chambre à coucher principale en blanc satiné.",
                "Problème de serrure bloquée sur la porte d'entrée principale.",
                "Nettoyage en profondeur de la villa avant emménagement.",
                "Recharge en gaz frigorifique pour climatiseur split 18000 BTU.",
                "Réfrigérateur qui ne refroidit plus la partie supérieure.",
                "Machine à laver qui fait un bruit anormal lors de l'essorage.",
                "Fixation de support TV mural 65 pouces et pose de 3 rideaux.",
                "Taille de 4 grands palmiers et nettoyage du jardin arrière.",
                "Pose de zellige traditionnel marocain sur le mur de la fontaine.",
                "Déménagement d'un appartement 3 pièces vers le quartier Guéliz.",
                "Remplacement du robinet mitigeur de la cuisine.",
                "Installation de 6 spots LED encastrés au plafond du salon."
        };

        String[] dates = {"2025-01-10", "2025-01-15", "2025-01-20", "2025-02-05", "2025-02-14", "2025-02-28", "2025-03-02"};
        String[] times = {"09:00 AM", "10:30 AM", "02:00 PM", "04:30 PM", "06:00 PM"};

        Random rand = new Random(42);

        for (int i = 0; i < 110; i++) {
            int cIndex = rand.nextInt(customerUserIds.length);
            int pIndex = rand.nextInt(providerIds.length);
            int sIndex = rand.nextInt(serviceIds.length);

            long cId = customerUserIds[cIndex];
            long pId = providerIds[pIndex];
            long sId = serviceIds[sIndex];

            String status = statuses[i % statuses.length];
            String date = dates[rand.nextInt(dates.length)];
            String time = times[rand.nextInt(times.length)];
            String desc = problemDescriptions[rand.nextInt(problemDescriptions.length)];
            double price = 150.0 + (rand.nextInt(10) * 50);

            ContentValues bCV = new ContentValues();
            bCV.put("customer_id", cId);
            bCV.put("provider_id", pId);
            bCV.put("service_id", sId);
            bCV.put("booking_date", date);
            bCV.put("booking_time", time);
            bCV.put("address", customersData[cIndex][4]);
            bCV.put("problem_description", desc);
            bCV.put("status", status);
            bCV.put("total_price", price);
            bCV.put("created_at", date + " 08:30");
            long bookingId = db.insert("bookings", null, bCV);

            if ("COMPLETED".equals(status) && i % 2 == 0) {
                ContentValues revCV = new ContentValues();
                revCV.put("booking_id", bookingId);
                revCV.put("customer_id", cId);
                revCV.put("provider_id", pId);
                revCV.put("rating", 4.0 + (rand.nextInt(3) * 0.5));
                revCV.put("comment", "Excellent travail ! Très ponctuel et professionnel. Je recommande vivement.");
                revCV.put("review_date", date + " 18:00");
                db.insert("reviews", null, revCV);
            }
        }
    }
}
