# COMPONENT_LIBRARY.md — Bibliothèque Complète de Composants

---

## 1. Principes

- Un seul composant par besoin (pas de duplication)
- Tous les composants respectent le Design System
- Tous supportent les états : default, hover/press, focus, disabled, loading, error
- Tous sont accessibles
- Tous ont des animations d'entrée/sortie définies

---

## 2. Catalogue exhaustif

### 2.1 Actions

#### Button
| Propriété | Type | Description |
|-----------|------|-------------|
| variant | primary / secondary / ghost / destructive | Style |
| size | sm / md / lg | Taille |
| label | String | Texte |
| icon | IconData? | Icône optionnelle |
| loading | bool | Affiche un spinner |
| disabled | bool | |
| onPressed | VoidCallback | |

**États animés :** scale on press, loading morph, success check.

#### IconButton
Même logique, carré, pour actions secondaires.

#### FloatingActionButton (Chat)
Toujours accessible, badge éventuel de notification.

---

### 2.2 Inputs

#### TextField / TextFormField
- Label flottant ou placeholder
- Support erreur + texte d'aide
- Clear button optionnel
- Variante search

#### ChatInput
- Multi-line auto-expand
- Bouton d'envoi
- Bouton pièce jointe / code (futur)
- Suggestions chips au-dessus

#### CodeEditor
- Coloration syntaxique
- Numéros de ligne
- Plis
- Minimap optionnelle (tablette)
- Thème lié à l'app
- Callbacks : onChanged, onRun, onAskAI

---

### 2.3 Affichage de contenu

#### MarkdownBody
Rendu markdown sécurisé avec support code blocks.

#### CodeBlock
- Langage
- Bouton copier
- Thème
- Ligne highlightable

#### MessageBubble
- isUser / isAI
- Contenu riche (texte + composants enfants)
- Timestamp optionnel
- Actions (copier, régénérer...)

#### DiagramView
- Mermaid / SVG
- Zoom / pan léger
- Fullscreen possible

#### IllustrationContainer
- Image + légende
- Aspect ratio
- Skeleton pendant chargement

#### QuizQuestion
- Énoncé
- Types : single, multiple, code, free-text
- Feedback immédiat ou différé
- Explication après réponse

#### ExerciseCard
- Énoncé
- Starter code
- Bouton "Ouvrir dans l'éditeur"
- Indices progressifs
- Validation

#### ProgressIndicator
- Linear / Circular
- Déterminé / Indéterminé
- Avec label (ex: 3/8)

#### MasteryBadge
- Niveau (seen → expert)
- Animation d'apparition
- Couleur selon niveau

#### Timeline
- Événements de progression
- Date + description

#### EmptyState
- Illustration
- Titre
- Description
- Primary CTA
- Secondary CTA optionnel

---

### 2.4 Navigation & Structure

#### AppBar / TopBar
- Titre
- Actions
- Eventuel leading (back)

#### BottomNavigationBar
- 4-5 destinations max
- Badge sur Chat possible

#### BottomSheet
- Grab handle
- Contenu scrollable
- Persistent ou modal

#### TabBar
- Pour sous-sections d'une notion

---

### 2.5 Feedback

#### Toast / SnackBar
- Success / Error / Info
- Action optionnelle
- Durée

#### Dialog / Modal
- Titre + contenu + actions
- Usage rare (préférer bottom sheets)

#### Skeleton
- Shimmer
- Formes adaptées au contenu attendu

#### LoadingOverlay
- Pour les actions bloquantes courtes

---

### 2.6 Pédagogie spécifique

#### NotionHeader
- Titre
- Temps estimé
- Indicateur de maîtrise
- Prérequis

#### SectionBlock
- Titre de section
- Contenu collapsible
- Ancre

#### PrerequisiteList
- Liste des prérequis avec statut

#### HintButton
- Affiche les indices un par un

#### SolutionReveal
- Demande confirmation avant d'afficher

---

## 3. Règles de composition

1. Préférer la composition à la création de nouveaux composants
2. Tout nouveau composant doit être documenté ici
3. Les composants doivent exposer le minimum d'API nécessaire
4. Les styles viennent exclusivement des tokens du Design System

---

## 4. Critères d'acceptation

- [ ] Tous les composants listés existent ou ont un ticket
- [ ] Chaque composant a ses états définis
- [ ] Accessibilité vérifiée (semantics, contrastes, tailles de tap)
- [ ] Animations documentées dans MICRO_INTERACTIONS.md
