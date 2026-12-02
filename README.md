Pas de push direct sur `dev` ou `main`, on passe par des PR.

1. Créer ta branche depuis `dev` : `feature/...` ou `fix/...`
2. Commiter comme on veut, pousser, ouvrir une PR vers `dev`
3. Le titre de la PR doit ressembler à `feat: ajoute le mode cuisine` ou
   `fix: corrige les quantités`, sinon c'est bloqué
4. Si c'est vert, on merge. Tous les commits sont regroupés en un seul et la
   branche est supprimée du repos

## Publier une version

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
