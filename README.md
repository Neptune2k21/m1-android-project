# ESGI-M1-JetpackCompose

[![codecov](https://codecov.io/gh/Neptune2k21/m1-android-project/branch/dev/graph/badge.svg)](https://app.codecov.io/gh/Neptune2k21/m1-android-project)

Projet réalisé dans le cadre du module de développement Android en Jetpack
Compose du Master 1 de l'ESGI, encadré par M. Ramzy Kermad.

**Table complète** est une application Android qui répond à une question de
tous les jours : qu'est-ce qu'on mange ce soir, et qu'est-ce qu'on boit avec ?
Chaque jour, elle dresse une table complète, avec un plat, le verre qui lui
va et un dessert, choisis selon le régime, le matériel de cuisine et les
envies de chacun. On ouvre la recette, on la cuisine pas à pas, on compose un
menu pour recevoir, et la liste de courses se remplit toute seule, rangée par
rayon. Tout reste consultable hors ligne.

<table>
  <tr>
    <td><img src="docs/ecrans/carte-du-jour.png" width="200" alt="Carte du jour"></td>
    <td><img src="docs/ecrans/fiche-recette.png" width="200" alt="Fiche recette"></td>
    <td><img src="docs/ecrans/accords.png" width="200" alt="Accords, la table dressée"></td>
    <td><img src="docs/ecrans/mode-cuisine.png" width="200" alt="Mode cuisine"></td>
  </tr>
  <tr>
    <td align="center">Carte du jour</td>
    <td align="center">Fiche recette</td>
    <td align="center">Accords</td>
    <td align="center">Mode cuisine</td>
  </tr>
  <tr>
    <td><img src="docs/ecrans/menu.png" width="200" alt="Composer un menu"></td>
    <td><img src="docs/ecrans/courses.png" width="200" alt="Liste de courses"></td>
    <td><img src="docs/ecrans/explorer.png" width="200" alt="Explorer"></td>
    <td><img src="docs/ecrans/accords-sombre.png" width="200" alt="Accords en thème sombre"></td>
  </tr>
  <tr>
    <td align="center">Menu</td>
    <td align="center">Courses</td>
    <td align="center">Explorer</td>
    <td align="center">Thème sombre</td>
  </tr>
</table>

## Fonctionnalités

Le détail des besoins, des écrans et des priorités est dans le
[cahier des charges](docs/cahier-charges/CisseMamadou_TheoRobert.pdf).

La v1.0.0 couvre toutes les exigences du chapitre 2 du cahier. Au premier
lancement, l'app demande l'âge, le régime, le matériel et le choix des
boissons, puis s'en sert partout : la carte du jour, la recherche et les
accords ne proposent que ce qui convient, et sans alcool si on l'a choisi. La
fiche recette ajuste les quantités au nombre de convives, et le mode cuisine
déroule les étapes avec leurs minuteurs. Les accords dressent la table avec un
vin, un cocktail et un dessert. Les menus composés et les recettes
s'ajoutent à une liste de courses fusionnée par rayon, et les favoris, les
menus et les courses restent disponibles sans réseau.

Les évolutions du chapitre 3 (météo, Nutri-Score, scan en magasin,
planification, coût) ne sont pas dans cette version.

## Installer l'app

Chaque version publiée a son APK signé dans les
[releases](https://github.com/Neptune2k21/m1-android-project/releases).
Il faut Android 8.0 (API 26) ou plus récent.

## Développer

La stack technique, le démarrage rapide, les tests, l'organisation du code et
la gestion du projet (issues, sprints, branches, versions) sont décrits dans
[CONTRIBUTING.md](CONTRIBUTING.md).

## Sources des données

- [TheMealDB](https://www.themealdb.com/) pour les plats et
  [TheCocktailDB](https://www.thecocktaildb.com/) pour les cocktails, avec la
  clé de test publique `1`. Les contenus sont affichés tels que les API les
  renvoient, en anglais.
- Les drapeaux viennent de [REST Countries](https://restcountries.com/).
- Le catalogue des vins, les règles d'accord, les régimes, les rayons et les
  régions de la carte du monde ont été rédigés par l'équipe. Ils sont dans
  `app/src/main/assets`.

## Licence

Le code de ce dépôt n'est pas libre. Il a été écrit pour un projet
d'études et reste la propriété de ses auteurs. Il peut être consulté et
évalué dans ce cadre, mais toute réutilisation, redistribution ou exploitation
commerciale est interdite sans leur accord écrit. Voir [LICENSE](LICENSE).

Les éléments tiers gardent leur propre licence :

- les bibliothèques sont open source, la plupart sous Apache 2.0, et leur
  liste complète se lit dans l'app, depuis la page À propos ;
- les polices Onest et Schibsted Grotesk sont sous SIL Open Font License 1.1 ;
- les photos des vins viennent de Wikimedia Commons, sous CC0 ou dans le
  domaine public ([crédits](app/src/main/assets/vins/PHOTOS.md)).

L'icône, les illustrations et l'animation du splash ont été dessinées par
l'équipe et relèvent de la licence du projet.

## Contributeurs

<table>
  <tr>
    <td align="center">
      <a href="https://github.com/Neptune2k21">
        <img src="https://github.com/Neptune2k21.png?size=200" width="100" alt="Mamadou Cisse"><br>
        <b>Mamadou Cisse</b>
      </a><br>
      <sub>@Neptune2k21</sub>
    </td>
    <td align="center">
      <a href="https://github.com/78TURIAN">
        <img src="https://github.com/78TURIAN.png?size=200" width="100" alt="Theo Robert"><br>
        <b>Theo Robert</b>
      </a><br>
      <sub>@78TURIAN</sub>
    </td>
  </tr>
</table>
