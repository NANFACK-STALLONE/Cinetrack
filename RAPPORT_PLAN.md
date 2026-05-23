# Plan du mini-rapport

## 1. Thematique choisie

Application : ActionVault.

Thematique : films d'action. Ce choix permet une identite visuelle forte avec des couleurs rouges, sombres et jaunes, et une collection orientee vers les films dynamiques.

## 2. Description des ecrans

- Splash : affiche le nom et le logo.
- Ma collection : liste locale des films sauvegardes avec affiche, statut et note personnelle.
- Recherche TMDB : recherche un film par titre via l'API TMDB.
- Detail : affiche les donnees TMDB et permet d'ajouter les donnees personnelles.
- Parametres : sauvegarde le nom utilisateur, la thematique et la cle API TMDB.

## 3. Choix techniques

- `RecyclerView` et `CardView` pour les listes.
- `HttpURLConnection` et `JSONObject` / `JSONArray` pour l'appel API.
- Glide pour charger les affiches distantes.
- `SharedPreferences` pour les parametres.
- Fichier interne JSON pour la collection personnelle.
- `Intent` pour passer un film entre les activites.

## 4. Difficultes rencontrees

- Gestion de la cle API sans la mettre en dur dans le code.
- Gestion du cas sans connexion internet.
- Conservation des donnees personnelles entre deux lancements.

## 5. Limites et ameliorations

- Ajouter une base Room pour remplacer le fichier JSON.
- Synchroniser la collection avec le backend Spring Boot.
- Ajouter des filtres par statut et par note.
