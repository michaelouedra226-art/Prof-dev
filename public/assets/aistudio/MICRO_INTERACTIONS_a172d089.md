# MICRO_INTERACTIONS.md — Micro-Interactions & Motion Design

---

## 1. Philosophie

Chaque interaction doit fournir un **feedback clair, rapide et agréable**.  
Les animations servent la compréhension et le plaisir, jamais la décoration gratuite.

**Principes :**
- 200–350ms pour la majorité des transitions
- Courbes naturelles (`ease-out`, springs légers)
- Respect de `prefers-reduced-motion`
- Haptiques utilisés avec parcimonie et pertinence

---

## 2. Catalogue des micro-interactions

### 2.1 Boutons
| Interaction | Animation | Haptique |
|-------------|-----------|----------|
| Press | Scale 0.96–0.98 + légère opacité | Light impact |
| Release | Retour élastique | - |
| Loading | Spinner ou morph en progress | - |
| Success | Checkmark scale + fade | Success |
| Disabled | Opacité réduite, pas d'animation de press | - |

### 2.2 Cartes & Listes
| Interaction | Animation |
|-------------|-----------|
| Apparition | Fade + slide up 12–16dp (stagger 40–60ms) |
| Disparition | Fade + scale down léger |
| Swipe (si applicable) | Follow finger + threshold |
| Réordonnancement | Animated container |

### 2.3 Chat
| Interaction | Animation |
|-------------|-----------|
| Nouveau message IA | Fade + slide up |
| Nouveau message utilisateur | Slide from bottom / right |
| Typing indicator | 3 dots bounce |
| Code block apparition | Expand height |
| Copie de code | Brief highlight + toast |

### 2.4 Exercices & Quiz
| Interaction | Animation |
|-------------|-----------|
| Sélection de réponse | Highlight border + scale |
| Bonne réponse | Green flash + check + confetti léger (optionnel) |
| Mauvaise réponse | Shake horizontal léger + rouge |
| Passage à la question suivante | Cross-fade ou slide |
| Progression quiz | Progress bar animée |

### 2.5 Progression & Succès
| Interaction | Animation |
|-------------|-----------|
| Notion maîtrisée | Badge scale + glow + haptique |
| Niveau supérieur | Full-screen léger ou bottom sheet célébration |
| Série (streak) | Flame animation discrète |
| Objectif quotidien atteint | Check + message encourageant |

### 2.6 Éditeur de code
| Interaction | Animation |
|-------------|-----------|
| Ouverture | Expand from button / fade |
| Erreur de compilation | Underline + highlight ligne |
| Correction par l'IA | Diff animé (lignes qui changent) |
| Exécution | Bouton morph en stop + console slide up |

### 2.7 Navigation
| Interaction | Animation |
|-------------|-----------|
| Changement d'onglet | Cross-fade ou shared axis |
| Ouverture de notion | Shared element ou fade through |
| Bottom sheet | Slide up + scrim |
| Retour | Predictive back (Android) / standard |

### 2.8 Chargement
| État | Traitement |
|------|------------|
| Skeleton | Shimmer sur les zones de contenu |
| IA réfléchit | Typing indicator + message contextuel rotatif |
| Génération d'image | Placeholder + progress |
| Pull to refresh | Standard platform |

---

## 3. Haptiques (Android)

| Type | Usage |
|------|-------|
| Light | Press bouton, sélection |
| Medium | Succès d'exercice, déblocage |
| Heavy | Erreur importante (rare) |
| Selection | Changement d'onglet, chips |
| Success | Validation importante |
| Error | Échec de validation |

Toujours respecter les réglages système d'haptique.

---

## 4. Reduced Motion

Si l'utilisateur a activé la réduction des animations :
- Remplacer les slides par des fades
- Supprimer les springs
- Garder uniquement les feedbacks essentiels (couleurs, checkmarks)

---

## 5. Performance

- Utiliser les animations natives (ImplicitlyAnimatedWidget, Animate, etc.)
- Éviter les rebuilds inutiles pendant les animations
- Préférer `Transform` et `Opacity` aux changements de layout quand possible
- Tester sur des appareils d'entrée de gamme

---

## 6. Critères d'acceptation

- [ ] Tous les boutons ont un feedback press
- [ ] Les succès et erreurs ont un feedback visuel + haptique
- [ ] Les listes apparaissent avec un léger stagger
- [ ] Le typing indicator est présent pendant les réponses IA
- [ ] `prefers-reduced-motion` est respecté
- [ ] Aucune animation ne bloque l'interaction
