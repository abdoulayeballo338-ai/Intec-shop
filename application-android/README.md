# INTEC-SHOP Android

Application cliente Android pour consulter le catalogue INTEC-SHOP, gérer un panier, passer et suivre des commandes, choisir le mode de paiement prévu par l'API et gérer son profil.

## Technologies et architecture

- Kotlin, Jetpack Compose et Material 3
- Navigation Compose, ViewModel, Coroutines et StateFlow
- Retrofit, OkHttp et Gson pour l'API REST Laravel
- DataStore Preferences pour conserver le jeton Sanctum
- Coil pour les images produits

Le code est séparé entre `data/model`, `data/remote`, `data/repository`, `viewmodel`, `navigation` et `ui`. Les structures JSON correspondent aux réponses actuelles du backend : objets/tableaux JSON directs, et enveloppe `{ "panier": ..., "total": ... }` pour le panier. Le jeton est conservé dans DataStore sous forme chiffrée avec une clé AES/GCM Android Keystore.

## Configuration de l'API

Par défaut, l'émulateur Android utilise `http://10.0.2.2:8000/api/`. Démarrez Laravel sur le port 8000, par exemple :

```shell
cd backend-laravel
php artisan serve --host=0.0.0.0 --port=8000
```

Pour un téléphone connecté au même réseau Wi-Fi, remplacez l'adresse par l'IP locale du PC (ex. `http://192.168.1.20:8000/api/`) dans les options Gradle :

```shell
gradle -PAPI_BASE_URL=http://192.168.1.20:8000/api/ assembleDebug
```

Dans Android Studio, ajoutez `API_BASE_URL` aux Gradle properties de configuration, ou passez le paramètre correspondant à Gradle. L'URL doit se terminer par `/api/`. Le manifeste autorise HTTP pour le développement local ; configurez HTTPS avant toute publication. La route `/ping` peut être utilisée pour vérifier l'accès réseau à l'API.

## Installation et exécution

1. Ouvrir le dossier `application-android` dans Android Studio (Android SDK 35 requis).
2. Synchroniser Gradle et lancer la configuration `app`.
3. Démarrer le backend Laravel et sélectionner un émulateur ou un appareil configuré sur la même adresse réseau.
4. L'application démarre sur la connexion ; inscription et connexion utilisent les routes `/register` et `/login` et restaurent la session via `/user`.

## Fonctionnalités

- Écrans splash/session, connexion et inscription avec validation des champs.
- Accueil alimenté par l'API : catégories, produits récents, recherche et catalogue filtrable.
- Détails produit, images serveur, prix, stock et ajout au panier.
- Panier API : mise à jour des quantités, suppression, vidage et création de commande avec adresse de livraison.
- Liste et détail des commandes, affichage de statut, annulation uniquement quand le statut est `en_attente`.
- Enregistrement d'un mode de paiement `a_la_livraison` ou `mobile_money`, avec affichage du statut renvoyé par Laravel. L'application ne simule ni ne confirme un paiement.
- Profil, modification des informations, changement du mot de passe et déconnexion.
- Ajout automatique du jeton Sanctum aux appels authentifiés et suppression du jeton sur une réponse HTTP 401.

Les transitions de paiement et les validations restent côté backend. Les routes et règles client observées sont documentées à partir des contrôleurs et modèles existants ; l'application ne propose pas de fonctions d'administration.

## Compatibilité backend à corriger

Dans le backend actuellement présent, `PanierController::ajouter` rejette un produit lorsque `$produit->actif` est faux, mais la migration et le modèle `Produit` ne déclarent aucun champ `actif`. En l'état, les ajouts panier peuvent donc être refusés par Laravel ; l'application transmet les requêtes prévues sans contourner cette règle. Cette correction relève du backend et n'a pas été appliquée ici.
