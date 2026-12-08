# Plan — Issue #56 : Parcourir la carte du monde

Branche : `feat/carte-monde-regions-56`.

## Objectif

Dans Explorer > Plats, remplacer le filtre pays par un accès à la carte du monde. Regrouper les pays par Europe, Asie, Afrique, Amérique et Océanie. Chaque pays ouvre Explorer avec son filtre actif et retirable.

## Données confirmées

La collecte MealDB du 8 décembre 2026 a interrogé les 195 valeurs `strCountry` de `list.php?a=list` avec `filter.php?a={strCountry}` : **63 pays avec recettes, 132 sans résultat, 0 erreur HTTP**. `filter.php?a=` attend le nom du pays (ex. `France`), pas l'origine culinaire (ex. `French`). Le résultat et les candidats sont consignés dans `countries-with-meals.tmp.json`.

`app/src/main/assets/regions.json` contient les 63 pays et un plat emblématique choisi parmi les recettes effectivement retournées pour chacun. Les identifiants sont vérifiés dans la collecte ; un test de catalogue devra les valider et les éventuels changements de l'API seront à surveiller.

## Contrat et affichage

- `region` : un des cinq groupes validés ;
- `countryCode` : code ISO pour le drapeau ;
- `countryName` : nom français affiché, directement (« France »), sans préfixe « cuisine » ;
- `mealDbCountry` : valeur exacte pour `filter.php?a=` (« France », « India », « United States ») ;
- `mealDbArea` : origine culinaire interne portée par les fiches (« French », « Indian », « American »), jamais utilisée comme libellé de pays ;
- `signatureMealId` et `signatureMealName` : plat emblématique retenu.

Dans Explorer, chaque recette emblématique conserve son encart vert, le drapeau et le libellé « Emblématique », même lorsqu'elle apparaît par une recherche ou un filtre autre que le pays. La reconnaissance se fait par identifiant MealDB, jamais par nom.

## Suite de l'implémentation

1. Écrire les tests du catalogue : JSON lisible, 63 pays et codes uniques, cinq régions valides, une recette existante dans la collecte par pays, cohérence des valeurs MealDB.
2. Implémenter le catalogue local et son repository, sans réseau au runtime.
3. Créer l'écran Carte du monde, avec groupes, drapeaux et plats emblématiques ; le rendre accessible depuis Explorer à la place du filtre pays.
4. Brancher le clic pays vers Explorer > Plats avec filtre actif et retirable. Le retour système revient à la carte du monde, puis à Explorer ; l'onglet Carte reste accessible normalement et l'entrée Explorer sans raccourci conserve son comportement.
5. Mettre en évidence les plats emblématiques dans tous les résultats Explorer.
6. Tester la navigation, le retour, le retrait du filtre et les thèmes clair/sombre ; refactoriser les duplications démontrées.
