# VISUAL_GENERATION.md — Génération Visuelle

---

## 1. Objectif

L'IA peut enrichir les explications avec des supports visuels générés à la volée :
- Illustrations
- Schémas / diagrammes
- Visualisations HTML
- Descriptions d'animations

---

## 2. Types de visuels

| Type | Usage typique | Outil |
|------|---------------|-------|
| Illustration | Concepts abstraits, métaphores | `generate_image` |
| Diagramme | Flux, architecture, relations | `generate_diagram` |
| Visualisation HTML | Structures de données interactives, DOM | `generate_html_visualization` |
| Animation | Étapes d'un algorithme, transitions | `generate_animation_description` |

---

## 3. Style des visuels

- Cohérent avec le Design System (blanc, orange, minimal)
- Clair et lisible sur mobile
- Peu de texte dans l'image
- Focus sur la compréhension

---

## 4. Règles

1. Générer un visuel seulement s'il apporte une vraie valeur
2. Toujours accompagner d'une explication textuelle
3. Préférer les diagrammes structurés aux images purement décoratives
4. Optimiser pour le temps de génération (l'utilisateur attend)

---

## 5. Exemple d'utilisation

Utilisateur bloqué sur les listes chaînées →  
L'IA génère un schéma étape par étape de l'insertion d'un nœud + explication.
