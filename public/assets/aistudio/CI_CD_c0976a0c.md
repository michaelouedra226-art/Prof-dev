# CI_CD.md — Intégration et Déploiement Continus

---

## 1. Principe non négociable

> **Le projet doit toujours rester compilable.**  
> Aucun commit ne doit casser la compilation, les tests unitaires critiques ou le lint.

---

## 2. Outil obligatoire

**GitHub Actions** est obligatoire.

Tous les workflows doivent vivre dans `.github/workflows/`.

---

## 3. Workflows minimums requis

### 3.1 `ci.yml` — Intégration Continue

Déclenché sur : `push` et `pull_request` vers `main` et `develop`

Jobs obligatoires :

| Job | Description | Échec bloquant |
|-----|-------------|----------------|
| `lint` | Analyse statique (Dart analyzer / ktlint / etc.) | Oui |
| `test` | Tests unitaires + tests de widgets critiques | Oui |
| `build_debug_apk` | Compilation APK debug | Oui |
| `build_aab` | Compilation Android App Bundle (release candidate) | Oui sur main |

### 3.2 `release.yml`

Déclenché sur : tags `v*.*.*` ou workflow_dispatch

- Build AAB signé
- Build APK
- Upload des artifacts
- Création de GitHub Release
- (Optionnel) Déploiement interne Play Store

### 3.3 Cache

Mise en cache obligatoire de :
- Dépendances (pub cache, gradle, etc.)
- Build intermediates quand c'est sûr

---

## 4. Artifacts

À chaque CI réussie sur `main` :
- APK debug
- AAB
- Rapports de tests
- Rapports de couverture (si configuré)

Durée de rétention : minimum 30 jours.

---

## 5. Règles de branche

| Branche | Protection |
|---------|------------|
| `main` | Require CI pass + review |
| `develop` | Require CI pass |
| Features | CI sur PR |

---

## 6. Qualité du code

- Le linter ne doit jamais être contourné (`// ignore` doit être justifié et rare)
- Couverture de tests : objectif progressif (commencer par les chemins critiques)
- Aucun secret dans le code (utiliser GitHub Secrets)

---

## 7. Mobile spécifique

- Compilation Android obligatoire à chaque PR
- (Plus tard) Compilation iOS sur runners macOS
- Gestion des signing configs via secrets
- Versioning automatique (ou semi-automatique) à partir des tags

---

## 8. Checklist d'acceptation CI

- [ ] `ci.yml` existe et passe sur chaque PR
- [ ] Un APK est produit
- [ ] Un AAB est produit sur main
- [ ] Le lint est bloquant
- [ ] Les tests unitaires critiques sont bloquants
- [ ] Le cache est configuré
- [ ] Les artifacts sont uploadés
- [ ] Aucun secret n'est commité

---

## 9. Politique "Never Break Main"

Si `main` est rouge :
1. Hotfix immédiat ou revert
2. Analyse post-mortem légère
3. Amélioration des tests si nécessaire
