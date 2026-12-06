# Rayons de la liste de courses

Aucune API ne range les ingrédients par rayon : `rayons.json` est rédigé par l'équipe.

- Même lecture que `regimes.json` : mots entiers, au singulier ou en s/es, et des exceptions qui écartent une règle.
- Les règles se lisent dans l'ordre du fichier et la première qui reconnaît le nom l'emporte. L'écran, lui, suit l'ordre d'un magasin (`Rayon` dans `Rayons.kt`), avec « Autres » à la fin.
- L'épicerie apparaît deux fois. D'abord les formes transformées (stock, powder, dried, sauce…), avant les produits frais, pour que « Garlic Powder » ou « Red Pepper Flakes » aillent en épicerie. Puis le garde-manger (pepper, rice, beans…), après les produits frais, pour que « Red Pepper » ou « Green Beans » restent en fruits et légumes.
- Le rayon ne se stocke pas : il se recalcule à l'affichage, donc une correction ici reclasse toute la liste, articles déjà ajoutés compris.
- Mesuré le 6 décembre 2026 sur les 992 ingrédients de `list.php?i=list` de TheMealDB : 98,6 % classés. Restent en « Autres » l'eau (volontairement, on ne l'achète pas), quelques fautes de frappe de l'API (« Hazlenuts », « Avacado ») et des produits rares.
