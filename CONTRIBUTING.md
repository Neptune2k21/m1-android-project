# Contribuer à Table complète

Ce guide sert à reprendre le projet : la stack technique, le démarrage rapide,
les tests, l'organisation du code et la gestion du projet.

## Stack technique

[![SkillIcons](https://skillicons.dev/icons?i=kotlin,androidstudio,gradle,githubactions,git,github,py,latex)](https://skillicons.dev)<br/>

Kotlin 2.4.21 sur Android 8.0 et plus (API 26, cible 37), compilé avec
Gradle 9.6.0 et AGP 9.4.1. GitHub Actions s'occupe de la CI et des releases,
Python convertit les illustrations, et LaTeX met en page le cahier des charges.

Les bibliothèques de l'app :

<table>
  <tr>
    <td align="center" valign="top" width="96"><img src="docs/stack/compose.svg" width="48" alt=""><br><sub><b>Compose</b><br>BOM 2026.02.01</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/material.svg" width="48" alt=""><br><sub><b>Material 3</b><br>Compose</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/navigation.svg" width="48" alt=""><br><sub><b>Navigation</b><br>2.10.2</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/hilt.svg" width="48" alt=""><br><sub><b>Hilt</b><br>2.60.1</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/reseau.svg" width="48" alt=""><br><sub><b>Retrofit</b><br>OkHttp 5.5.1</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/serialization.svg" width="48" alt=""><br><sub><b>Serialization</b><br>1.13.0</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/coroutines.svg" width="48" alt=""><br><sub><b>Coroutines</b><br>1.11.0</sub></td>
  </tr>
  <tr>
    <td align="center" valign="top" width="96"><img src="docs/stack/room.svg" width="48" alt=""><br><sub><b>Room</b><br>2.8.5</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/datastore.svg" width="48" alt=""><br><sub><b>DataStore</b><br>1.3.0</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/coil.svg" width="48" alt=""><br><sub><b>Coil</b><br>3.6.3</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/rive.svg" width="48" alt=""><br><sub><b>Rive</b><br>11.16.3</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/tests.svg" width="48" alt=""><br><sub><b>JUnit 4</b><br>MockK · Turbine</sub></td>
    <td align="center" valign="top" width="96"><img src="docs/stack/kover.svg" width="48" alt=""><br><sub><b>Kover</b><br>0.9.11</sub></td>
  </tr>
</table>

Les versions font foi dans [gradle/libs.versions.toml](gradle/libs.versions.toml).
Les pictogrammes des bibliothèques sont dans [docs/stack](docs/stack) ; ceux de
Compose, Material et Rive reprennent leurs logos depuis Simple Icons.

## Démarrage rapide

Il faut Android Studio ou le SDK Android, et un JDK 17 ou plus pour lancer
Gradle. Le démon Gradle tourne en JDK 25, que Gradle télécharge seul s'il
manque.

```bash
git clone https://github.com/Neptune2k21/m1-android-project.git
cd m1-android-project
./gradlew assembleDebug   # APK dans app/build/outputs/apk/debug/
./gradlew installDebug    # installe sur l'appareil ou l'émulateur branché
```

Le splash est une animation Rive. Sur un émulateur, il faut le rendu GPU
(`emulator -avd <nom> -gpu host`), sinon le splash reste vide.

Le build `release` est minifié par R8. Avant de publier, il faut le tester sur
un émulateur, car R8 casse parfois ce que les tests en debug ne voient pas.
En local, sans keystore, il n'est pas signé, et la version affichée est `dev`.

## Tests

```bash
./gradlew test                       # tests unitaires
./gradlew koverHtmlReportDebug       # rapport de couverture
./gradlew koverVerifyDebug           # échoue sous 70 % des lignes
./gradlew connectedDebugAndroidTest  # tests d'interface, sur un émulateur
./gradlew lintDebug                  # lint Android
```

- Les **tests unitaires** sont dans `app/src/test`. Ils couvrent les
  ViewModels (avec Turbine pour lire les `StateFlow`), les repositories, les
  mappers et les règles métier : accords, régimes, fusion des courses,
  lecture des quantités.
- Les **tests d'interface** sont dans `app/src/androidTest`. Ils tournent
  avec `HiltTestRunner`, qui remplace l'application par celle de Hilt pour
  injecter des doublures.
- Le **rapport de couverture** s'ouvre depuis
  `app/build/reports/kover/htmlDebug/index.html`. Les composables et le code
  généré par Hilt et Room en sont exclus.

À chaque pull request, GitHub Actions lance `assembleDebug test lintDebug`,
publie le rapport Kover en artefact et vérifie le seuil de 70 %. Le rapport
part aussi sur [Codecov](https://app.codecov.io/gh/Neptune2k21/m1-android-project),
dont le bot commente la PR avec l'évolution de la couverture et les fichiers
touchés. La config est dans [codecov.yml](codecov.yml).

## Architecture

Une seule activité, une interface entièrement en Compose, sans layout XML, et
Navigation Compose pour passer d'un écran à l'autre. Chaque écran suit le
modèle MVVM :

```mermaid
flowchart LR
    E[Écran<br>composable] -- actions --> VM[ViewModel]
    VM -- StateFlow d'état --> E
    VM -- appels --> R[Repository]
    R -- Flow --> VM
    R --> API[API REST<br>Retrofit]
    R --> Room[Room<br>cache, favoris, menus, courses]
    R --> DS[DataStore<br>profil, réglages]
    R --> JSON[Assets JSON<br>vins, accords, rayons]
```

- Le **composable** affiche un état et remonte les actions. Il ne connaît
  que son ViewModel.
- Le **ViewModel** expose un `StateFlow` d'état d'écran : chargement, contenu
  ou erreur (`core/state/UiState.kt`).
- Le **repository** est la seule porte d'accès aux données. Chacun a une
  interface et une implémentation, liées par un module Hilt, ce qui permet de
  le remplacer par une doublure dans les tests.
- **Room est la source de vérité** : les écrans observent la base, et le
  réseau ne fait que la mettre à jour. Les fiches ouvertes restent 30 jours
  en cache, et sans limite tant qu'elles servent dans un favori, un menu ou
  la carte du jour. C'est ce qui permet de suivre tout le parcours hors ligne.

### Organisation du code

Le code tient dans un seul module Gradle, sous
`app/src/main/java/com/example/m1_android_project`. Il est découpé en paquets
par fonctionnalité, et chaque paquet garde ensemble ses écrans et ses
ViewModels :

| Paquet | Contenu |
|---|---|
| `premierlancement` | Âge, régime, matériel, boissons |
| `carte` | Carte du jour et envies |
| `recette`, `cuisine` | Fiche recette et mode cuisine |
| `accords`, `vin`, `cocktail` | Table dressée, fiches vin et cocktail |
| `explorer` | Recherche, filtres, carte du monde |
| `menu`, `courses`, `favoris` | Menus composés, liste de courses, favoris |
| `reglages`, `apropos` | Profil, thème, sources et licences |

Ce qui est partagé se trouve dans `core` :

| Paquet | Contenu |
|---|---|
| `core/model` | Modèles métier, sans dépendance Android |
| `core/data` | Repositories et catalogues lus dans les assets |
| `core/network` | Clients Retrofit de TheMealDB et TheCocktailDB, et `Sources.kt` qui centralise toutes les URL externes |
| `core/database` | Base Room : entités, DAO, mappers |
| `core/preferences` | Stockage DataStore du profil et des réglages |
| `core/di` | Modules Hilt |
| `core/navigation` | Routes, onglets, transitions |
| `core/designsystem` | Thème (couleurs, typographie, formes, espacements), composants et icônes dessinées |
| `core/state`, `core/ui` | États d'écran, erreurs, composables partagés |

Un seul module suffit à deux développeurs. Plusieurs modules apporteraient
plus de configuration que de bénéfices.

### Données et ressources

- Les données rédigées par l'équipe sont dans `app/src/main/assets` :
  `vins.json`, `accords.json`, `regimes.json`, `rayons.json` et
  `regions.json`. Leurs choix sont expliqués dans `ACCORDS.md` et `RAYONS.md`.
- Les illustrations et l'icône sont dessinées en SVG dans
  [design/illustrations](design/illustrations). Après une modification, on
  régénère les vector drawables avec
  `python3 design/illustrations/vers_drawable.py`. On ne retouche jamais les
  XML à la main.
- Tous les textes de l'interface sont dans `res/values/strings.xml`. Les
  contenus des API ne sont jamais traduits.
- Toute adresse externe passe par `core/network/Sources.kt`.

## Gestion de projet

Le projet a été mené à deux, sur GitHub, du cahier des charges jusqu'à la
release.

### Issues et étiquettes

Chaque tâche est une
[issue](https://github.com/Neptune2k21/m1-android-project/issues) rédigée de
la même façon : un objectif, une liste de choses à faire, et une condition
« terminé quand » qui dit comment vérifier le résultat. Ses étiquettes la
situent :

| Famille | Rôle | Exemples |
|---|---|---|
| `prio:` | Priorité reprise du cahier | `prio:haute` requis pour la démo, `prio:moyenne`, `prio:basse` |
| `type:` | Nature du travail, comme les commits | `type:feat`, `type:fix`, `type:test`, `type:docs` |
| `zone:` | Partie de l'app concernée | `zone:recette`, `zone:courses`, `zone:accords` |
| `couche:` | Couche de l'architecture touchée | `couche:ui`, `couche:viewmodel`, `couche:repository` |
| `transverse:` | Exigence qui traverse les écrans | `transverse:hors-ligne`, `transverse:mode-sombre`, `transverse:alcool` |

Celui qui commence une issue s'y assigne tout de suite : l'assignation dit
qui fait quoi, et évite de travailler à deux sur la même chose.

### Sprints et versions

Chaque milestone est un sprint court avec un seul objectif, et chaque sprint
terminé devient une version :

| Version | Objectif |
|---|---|
| v0 | Le socle : thème, composants, API, cache, navigation |
| v0.1.0 | Le splash et le premier lancement |
| v0.2.0 à v0.6.0 | Un objectif par sprint : fiches, accords, mode cuisine et courses, recherche, menus et favoris |
| v1.0.0 | Toutes les exigences de priorité haute sur le parcours de démo, en clair, en sombre et hors ligne |
| v1.0.x | Remise au propre des écrans par rapport aux maquettes |

Au début de chaque sprint, nous fixons d'abord les contrats partagés
(modèles, interfaces des repositories), puis chacun avance sur sa piste
sans bloquer l'autre.

### Branches et pull requests

Personne ne pousse directement sur `dev` ou `main`, tout passe par une PR.

1. La branche part de `dev` : `feature/...` ou `fix/...`
2. Les commits sont libres. La PR va vers `dev`
3. Son titre suit Conventional Commits, comme `feat: ajoute le mode cuisine`
   ou `fix: corrige les quantités`, sinon la CI la bloque
4. La CI compile, lance les tests et le lint, et vérifie la couverture
5. Quand c'est vert et relu par l'autre, la PR est mergée : ses commits sont
   regroupés en un seul et la branche est supprimée

### Publier une version

Une version = un milestone terminé (`v0.1.0`, `v0.2.0`…). Pour la mettre sur
`main`, il faut l'accord de l'autre :

```bash
git fetch origin
git switch -c release/v0.1.0 origin/dev
git rebase origin/main
git push -u origin release/v0.1.0
```

Puis une PR vers `main`, par exemple `chore: publie la v0.1.0`.

- Tant que la PR est ouverte, un commentaire montre les notes de la version :
  la description du milestone, puis les PR mergées depuis la version
  précédente, rangées par type (Nouveautés, Corrections, Refacto…)
- Au merge, la CI construit l'APK signé, crée le tag `v0.1.0` sur `main` et
  publie la release avec ses notes. Avant la v1, chaque version est une
  pré-release

La version vient du nom de la branche, il n'y a rien à changer dans le code.
En local, la version affichée est `dev`.

Pour revenir sur une version : `git switch --detach v0.1.0`. Pour voir ce qui
a changé entre deux : `git diff v0.1.0 v0.2.0`, ou le lien en bas des notes.
Android refuse d'installer une version plus ancienne par-dessus une plus
récente : désinstaller d'abord.

Le keystore de signature n'est pas dans le repo. Il est dans les secrets
GitHub (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`),
et sa sauvegarde est gardée hors ligne.
