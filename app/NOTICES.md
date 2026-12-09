# Sources et notices de la page À propos

Les adresses des sources de données et des photographies sont centralisées dans `core/network/Sources.kt`.

Les notices des dépendances sont générées par le plugin Gradle AboutLibraries 15.3.0 à partir des dépendances résolues pour la variante construite. La ressource `R.raw.aboutlibraries` est incluse au build : les noms, versions et textes de licence se consultent sans réseau, sans ajouter de bibliothèque de collecte à l’exécution. Une mise à jour des dépendances régénère ces données.

Les tests Android `AProposTest` contrôlent notamment la présence de Rive, Coil et Retrofit, les notices non vides et les deux licences de polices. Ils lisent les ressources de l’APK; aucun test ne dépend d’un fichier temporaire ou de plan.

## Ressources graphiques

- Onest : copyright 2021 The Onest Project Authors; licence originale embarquée dans `assets/licences/onest.txt`. Source : https://raw.githubusercontent.com/google/fonts/main/ofl/onest/OFL.txt
- Schibsted Grotesk : copyright 2023 The Schibsted-Grotesk Project Authors; licence originale embarquée dans `assets/licences/schibsted.txt`. Source : https://raw.githubusercontent.com/google/fonts/main/ofl/schibstedgrotesk/OFL.txt
- Photographies des vins : crédits, sources, statut et conditions de téléchargement dans `assets/vins/PHOTOS.md`; ces crédits sont également affichés dans À propos.

Les textes originaux des licences restent en anglais. Le reste de la page utilise les ressources françaises du projet.
