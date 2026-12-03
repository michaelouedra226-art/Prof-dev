# VISUAL_ENGINE.md — Règles de Génération Visuelle

---

## 1. Objectif

Définir **précisément** quand et comment utiliser chaque technologie de rendu visuel afin que l'IA et le Render Engine prennent toujours la bonne décision.

---

## 2. Matrice de décision

| Besoin pédagogique | Technologie recommandée | Alternative | Interdit |
|--------------------|-------------------------|-------------|----------|
| Schéma de flux simple | Mermaid | SVG | Image bitmap |
| Architecture / relations | Mermaid ou SVG | - | - |
| Structure de données (liste, arbre, graphe) | HTML/CSS interactif ou Canvas | SVG | Image statique seule |
| Illustration conceptuelle / métaphore | Image générée (Imagen) | - | - |
| Étapes d'un algorithme | Animation (description + player) ou Canvas | Séquence d'images | Texte seul |
| Prévisualisation HTML/CSS/JS | WebView / HTML | - | - |
| Coloration syntaxique de code | Composant natif CodeBlock | - | - |
| Timeline de progression | Composant Timeline natif | HTML | - |
| Formulaire / Quiz | Composants natifs | - | HTML form non contrôlé |
| Icône simple | SVG ou Icon font | - | Image lourde |

---

## 3. Règles détaillées par technologie

### 3.1 Mermaid
**Quand l'utiliser :**
- Flowcharts
- Diagrammes de séquence
- Mindmaps simples
- Entity Relationship légers
- Git graphs

**Règles :**
- Maximum ~30-40 nœuds pour la lisibilité mobile
- Toujours fournir un titre
- Utiliser les couleurs du Design System si possible
- Prévoir un fallback texte

### 3.2 SVG
**Quand l'utiliser :**
- Icônes custom
- Schémas très contrôlés
- Illustrations vectorielles légères
- Animations CSS sur SVG

**Règles :**
- Inline de préférence (pour le theming)
- Accessible (title, aria)
- Taille raisonnable

### 3.3 HTML + CSS
**Quand l'utiliser :**
- Visualisations interactives (DOM, box model, flex/grid)
- Tableaux de données complexes
- Composants pédagogiques riches non disponibles en natif
- Prévisualisation de code front-end

**Règles :**
- Sandbox strict (pas de scripts non autorisés)
- Responsive
- Cohérent avec le thème clair/sombre
- Performance mobile

### 3.4 Image générée
**Quand l'utiliser :**
- Métaphores visuelles
- Illustrations de concepts abstraits
- Scènes / analogies
- Quand un diagramme structuré n'est pas adapté

**Règles :**
- Style cohérent (minimal, orange accents, fond clair)
- Éviter le texte dans l'image (illisibilité)
- Toujours accompagner d'une légende textuelle
- Cache agressif

### 3.5 Canvas / CustomPaint
**Quand l'utiliser :**
- Visualisations d'algorithmes (tri, parcours de graphe...)
- Animations frame par frame
- Dessins génératifs pédagogiques

**Règles :**
- Performance 60fps si animé
- Possibilité de pause / step-by-step
- Accessible via description alternative

### 3.6 Animation déclarative
**Quand l'utiliser :**
- Transitions d'état
- Apparition/disparition de composants
- Feedback de succès/erreur
- Guidage de l'attention

Voir `MICRO_INTERACTIONS.md`.

---

## 4. Arbres de décision (exemples)

### Besoin : "Expliquer une liste chaînée"

```
Est-ce un concept structurel ?
  OUI → Préférer schéma (Mermaid ou SVG) + éventuellement animation d'insertion
  NON → Image métaphore
```

### Besoin : "Montrer le résultat d'un code HTML"

```
Toujours → Prévisualisation HTML (WebView sandboxée)
```

### Besoin : "Montrer les étapes d'un algorithme de tri"

```
Nombre d'étapes < 15 et besoin d'interactivité ?
  OUI → Canvas / animation step-by-step
  NON → Séquence de diagrammes Mermaid + texte
```

---

## 5. Conventions de style visuel

- Fond clair dominant
- Orange (`#FF6B00`) comme couleur d'accent
- Typographie lisible même dans les schémas
- Marges généreuses
- Pas de surcharge visuelle
- Mode sombre supporté (inversion intelligente ou assets dédiés)

---

## 6. Performance

| Technologie | Budget temps de génération | Cache |
|-------------|----------------------------|-------|
| Mermaid | < 100ms (client) | Oui |
| SVG simple | Immédiat | Oui |
| HTML | Immédiat | Oui |
| Image générée | 1-4s | Obligatoire |
| Animation complexe | Pré-générée ou lazy | Oui |

---

## 7. Critères d'acceptation

- [ ] L'IA choisit toujours la technologie la plus appropriée selon la matrice
- [ ] Aucun schéma critique n'est livré uniquement en image bitmap illisible
- [ ] Toutes les visualisations sont lisibles sur un écran de 360dp de large
- [ ] Le mode sombre est géré
- [ ] Un fallback textuel existe pour chaque visuel important
