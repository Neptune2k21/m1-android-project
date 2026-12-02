#!/usr/bin/env bash
set -euo pipefail

version=$1
jusqua=$2
depot=${GITHUB_REPOSITORY:-$(gh repo view --json nameWithOwner -q .nameWithOwner)}


depuis=$(git describe --tags --abbrev=0 --match 'v[0-9]*' "$jusqua^" 2>/dev/null || true)
plage=${depuis:+$depuis..}$jusqua

declare -A titres=(
  [feat]="Nouveautés" [fix]="Corrections" [perf]="Performances" [refactor]="Refacto"
  [test]="Tests" [docs]="Documentation" [outils]="Outillage"
)
declare -A lignes=()

while IFS=$'\t' read -r sha sujet; do
  [[ $sujet =~ ^([a-z]+)(\([a-z0-9-]+\))?!?:\ (.+)$ ]] || continue
  type=${BASH_REMATCH[1]}
  texte=${BASH_REMATCH[3]}
  case $type in build | ci | chore | style | revert) type=outils ;; esac
  [[ -n ${titres[$type]:-} && $texte != "initialisation repos" ]] || continue

  login=$(gh api "repos/$depot/commits/$sha" -q '.author.login // empty' 2>/dev/null || true)
  lignes[$type]+="- ${texte^}${login:+ — @$login}"$'\n'
done < <(git log --no-merges --reverse --format=$'%H\t%s' "$plage")


gh api "repos/$depot/milestones?state=all&per_page=100" | jq -r --arg version "$version" --arg depuis "$depuis" '
  def v: ltrimstr("v") | split(".") | map(tonumber) | (. + [0, 0, 0])[0:3];
  map(select(.title | test("^v[0-9]+(\\.[0-9]+){0,2}$")))
  | map(select((.title | v) <= ($version | v) and ($depuis == "" or (.title | v) > ($depuis | v))))
  | sort_by(.title | v)
  | if length > 0 then (map("- [\(.title)](\(.html_url)) : \(.description)") | join("\n")) + "\n" else empty end'

for type in feat fix perf refactor test docs outils; do
  if [[ -n ${lignes[$type]:-} ]]; then
    printf '## %s\n\n%s\n' "${titres[$type]}" "${lignes[$type]}"
  fi
done

if [[ -n $depuis ]]; then
  printf '**Tous les changements** : https://github.com/%s/compare/%s...%s\n' "$depot" "$depuis" "$version"
fi
