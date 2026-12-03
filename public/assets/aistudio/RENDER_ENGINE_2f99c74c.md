# RENDER_ENGINE.md — Moteur de Rendu Piloté par l'IA

---

## 1. Vision

Le Render Engine est le composant qui transforme les **intentions de l'IA** en **interface utilisateur concrète**.

L'IA ne renvoie pas seulement du texte.  
Elle renvoie un **arbre de rendu** (Render Tree) que l'application interprète et affiche.

```mermaid
graph LR
    A[Agent IA] -->|Render Instructions| B[Render Engine]
    B --> C[Composants Flutter/Compose]
    B --> D[WebView / HTML]
    B --> E[CustomPaint / Canvas]
    B --> F[SVG / Images]
    B --> G[Animations]
    C & D & E & F & G --> H[Écran final]
```

---

## 2. Ce que l'IA peut renvoyer

| Type de payload | Description | Exemple d'usage |
|-----------------|-------------|-----------------|
| `text` | Texte markdown / riche | Explications |
| `component` | Composant natif | Button, Card, Quiz, CodeEditor |
| `html` | Fragment HTML + CSS | Visualisation interactive, tableau |
| `svg` | SVG inline ou généré | Schéma simple, icône animée |
| `mermaid` | Code Mermaid | Diagrammes de flux, séquence |
| `image` | URL ou base64 d'image générée | Illustration conceptuelle |
| `canvas_commands` | Instructions de dessin | Visualisation d'algorithme |
| `animation` | Description d'animation | Étapes d'un processus |
| `quiz` | Structure de quiz complète | Vérification de compréhension |
| `exercise` | Énoncé + starter code + tests | Pratique |
| `form` | Formulaire dynamique | Collecte d'informations |
| `timeline` | Timeline d'événements | Historique de progression |
| `tree` | Arbre (FS, DOM, call stack...) | Structures de données |
| `layout` | Instructions de mise en page | Réorganisation de l'écran |

---

## 3. Format des instructions de rendu

L'Agent renvoie un objet structuré (via function calling ou réponse structurée) :

```json
{
  "render": {
    "target": "main_content | sidebar | overlay | replace_current",
    "clear_previous": false,
    "components": [
      {
        "type": "markdown",
        "content": "Voici une meilleure façon de voir les listes..."
      },
      {
        "type": "diagram",
        "engine": "mermaid",
        "code": "graph TD\n  A[Liste] --> B[Élément 0]..."
      },
      {
        "type": "button",
        "label": "Essayer avec un exemple",
        "action": "start_exercise",
        "payload": { "exercise_id": "generated_123" }
      },
      {
        "type": "code_editor",
        "language": "python",
        "initial_code": "ma_liste = [1, 2, 3]\nprint(ma_liste[0])",
        "height": "medium"
      }
    ]
  }
}
```

---

## 4. Cibles de rendu (Targets)

| Target | Comportement |
|--------|--------------|
| `main_content` | Zone principale de l'écran de cours / chat |
| `overlay` | Superposition (bottom sheet, modal, popup) |
| `inline` | Insertion à l'endroit du curseur / message |
| `replace_current` | Remplace entièrement le contenu actuel |
| `sidebar` | Panneau latéral (tablette) |
| `floating` | Élément flottant temporaire |

---

## 5. Cycle de vie d'un rendu

1. L'Agent décide d'une action visuelle
2. Il émet des instructions de rendu (via outil `render_ui` ou équivalent)
3. Le backend / le client valide et sécurise le payload
4. Le Render Engine parse l'arbre
5. Les composants sont instanciés / mis à jour
6. Les animations d'entrée sont jouées
7. L'utilisateur interagit
8. Les interactions remontent vers l'Agent

---

## 6. Sécurité du Render Engine

- Whitelist stricte des types de composants autorisés
- Sanitization de tout HTML / SVG
- Pas d'exécution de JavaScript arbitraire dans les WebViews pédagogiques (sauf sandbox contrôlé)
- Limitation de la profondeur de l'arbre de rendu
- Timeout sur les rendus complexes

---

## 7. Fallback

Si un type de rendu n'est pas supporté par la version actuelle de l'app :
- Afficher une version textuelle dégradée
- Logger l'événement pour amélioration future
- Ne jamais crasher

---

## 8. Critères d'acceptation

- [ ] L'IA peut injecter un schéma Mermaid au milieu d'une explication
- [ ] L'IA peut ouvrir un éditeur de code avec du code pré-rempli
- [ ] L'IA peut afficher un quiz complet sans changer d'écran
- [ ] L'IA peut masquer une section trop complexe et la remplacer par une version simplifiée
- [ ] Tous les composants rendus respectent le Design System
