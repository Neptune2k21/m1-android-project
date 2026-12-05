# Règles d’accord

Ces associations sont rédigées par l’équipe : aucune API ne fournit d’accord mets-boissons.

- `accords.json` couvre les 14 catégories MealDB relevées pendant la préparation de l’issue #44.
- Correspondance exacte : catégorie + `origineCulinaire` (`strArea`), puis catégorie seule, puis `defaut`.
- Chaque liste ordonnée contient un principal, suivi des alternatives. Aucun tirage aléatoire.
- Les vins utilisent les IDs de `vins.json`. Le catalogue de vins décrit des cépages, sans origine géographique garantie : une exception pays traduit un choix éditorial, pas une certification d’origine du vin.
- Les cocktails utilisent les IDs bruts de TheCocktailDB dans le JSON. Le repository expose des IDs `cocktaildb:...` compatibles avec les routes et `BoissonRepository`.
- La priorité `Vin`, `Cocktail` ou `Mixte` sert aux consommateurs. Le profil sans alcool reçoit `SansAlcool`, des vins/cocktails vides et les mocktails dans leur ordre initial.
- Le statut des boissons a été relevé avec `https://www.thecocktaildb.com/api/json/v1/1/lookup.php?i=ID` lors de la préparation du plan. Seul `Non alcoholic` est accepté pour les mocktails. `Optional alcohol` est exclu.
- Les règles et métadonnées sont locales ; les fiches et photos restent chargées par les repositories existants. Un ID d’accord ne garantit donc pas que sa fiche soit déjà en cache.
- Les catégories Vegan/Vegetarian ne constituent pas une vérification des ingrédients de boissons ni des procédés de fabrication des vins.

## Boissons sans alcool

- Elles viennent toutes de TheCocktailDB, avec leur photo : 35 des 58 boissons « Non alcoholic », relues avec `lookup.php` le 5 décembre 2026. Sont écartés les chocolats chauds hors dessert, les noms trompeurs pour un mineur (« … Daiquiri », « Spiking coffee »), les sodas de marque et les punchs de fête.
- Chaque règle donne une boisson phare puis quatre ou cinq alternatives, choisies sur leurs ingrédients : agrumes pour les fruits de mer, punchs épicés pour les viandes rouges, pêche et pomme pour le porc, cafés glacés pour les desserts.
- `regions` ajoute en tête les boissons typiques d'une région culinaire (`Regions.kt`) : lassis et chai pour l'Asie du Sud, thé glacé thaï pour l'Extrême-Orient, punchs tropicaux pour les Caraïbes, limeade pour l'Amérique latine. Elle part du pays du plat, toujours connu, et non de `strArea`.
- La table dressée sert la première boisson qui convient au régime du profil (un lassi n'est jamais proposé à un végétalien), puis une autre de la liste, fixe pour un plat mais différente d'un plat à l'autre.

Les tests JVM lisent l’asset sans réseau, contrôlent les références de vins, la couverture des catégories, les exceptions, le repli et les restrictions d’alcool. Lors d’un changement éditorial, vérifier les nouvelles fiches CocktailDB et maintenir les métadonnées avant de modifier les listes.
