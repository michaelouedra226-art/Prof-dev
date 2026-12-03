# DESIGN_SYSTEM.md — Système de Design

---

## 1. Philosophie de design

**Minimaliste. Premium. Calme. Orienté concentration.**

L'interface doit inspirer la confiance et la clarté.  
Elle doit disparaître pour laisser place au contenu et à la relation avec l'IA.

### Principes
1. **Beaucoup d'espace blanc** — La respiration est un luxe.
2. **Peu de cartes** — Éviter la surcharge visuelle.
3. **Coins très arrondis** — Douceur et modernité.
4. **Hiérarchie claire** — L'œil doit savoir où regarder immédiatement.
5. **Feedback fluide** — Animations subtiles et naturelles.
6. **Orange comme signature** — Couleur d'énergie et de chaleur, sans agressivité.

---

## 2. Palette de couleurs

### Couleurs principales

| Nom | Hex | Usage |
|-----|-----|-------|
| **Orange Primary** | `#FF6B00` | Actions principales, accents, CTA |
| **Orange Soft** | `#FF8C33` | Hover / pressed states |
| **Orange Light** | `#FFF0E6` | Backgrounds légers, highlights |
| **White** | `#FFFFFF` | Fond principal |
| **Off-White** | `#FAFAFA` | Fond secondaire, surfaces |
| **Gray 50** | `#F5F5F5` | Séparateurs légers |
| **Gray 100** | `#E8E8E8` | Bordures |
| **Gray 400** | `#9E9E9E` | Texte secondaire |
| **Gray 700** | `#424242` | Texte principal |
| **Gray 900** | `#1A1A1A` | Titres, texte fort |
| **Success** | `#22C55E` | Validation, réussite |
| **Error** | `#EF4444` | Erreurs |
| **Warning** | `#F59E0B` | Avertissements |
| **Info** | `#3B82F6` | Informations |

### Mode sombre (à prévoir)

| Nom | Hex |
|-----|-----|
| Background | `#0F0F0F` |
| Surface | `#1A1A1A` |
| Primary | `#FF7A1A` |
| Text Primary | `#F5F5F5` |
| Text Secondary | `#A3A3A3` |

---

## 3. Typographie

### Police principale
**Inter** (ou équivalent système moderne : SF Pro sur iOS, Roboto / Google Sans sur Android)

### Échelle typographique

| Style | Taille | Poids | Line Height | Usage |
|-------|--------|-------|-------------|-------|
| Display | 32-40sp | Bold (700) | 1.2 | Titres de section majeurs |
| Title 1 | 24-28sp | SemiBold (600) | 1.25 | Titres d'écran |
| Title 2 | 20sp | SemiBold (600) | 1.3 | Sous-titres |
| Title 3 | 17sp | Medium (500) | 1.35 | Titres de cartes |
| Body | 16sp | Regular (400) | 1.5 | Texte principal |
| Body Small | 14sp | Regular (400) | 1.45 | Texte secondaire |
| Caption | 12sp | Regular (400) | 1.4 | Labels, métadonnées |
| Overline | 11sp | Medium (500) | 1.3 | Catégories, tags |

---

## 4. Espacements

Système basé sur **4pt** (ou 4dp).

| Token | Valeur | Usage |
|-------|--------|-------|
| space-1 | 4dp | Très petit |
| space-2 | 8dp | Petit |
| space-3 | 12dp | Moyen-petit |
| space-4 | 16dp | Standard |
| space-5 | 20dp | Moyen |
| space-6 | 24dp | Grand |
| space-8 | 32dp | Très grand |
| space-10 | 40dp | Section |
| space-12 | 48dp | Grandes séparations |
| space-16 | 64dp | Hero / marges importantes |

**Règle :** Préférer toujours plus d'espace que pas assez.

---

## 5. Rayons de bordure (Border Radius)

| Token | Valeur | Usage |
|-------|--------|-------|
| radius-sm | 8dp | Petits éléments |
| radius-md | 12dp | Boutons, inputs |
| radius-lg | 16dp | Cartes |
| radius-xl | 20dp | Grandes cartes |
| radius-2xl | 24dp | Modales, sheets |
| radius-full | 9999dp | Pills, avatars |

**Philosophie :** Coins **très arrondis**. C'est une signature visuelle.

---

## 6. Ombres

Très légères. Le design repose plus sur l'espace et la couleur que sur les ombres.

| Token | Valeur |
|-------|--------|
| shadow-sm | `0 1px 2px rgba(0,0,0,0.04)` |
| shadow-md | `0 4px 12px rgba(0,0,0,0.06)` |
| shadow-lg | `0 8px 24px rgba(0,0,0,0.08)` |

---

## 7. Iconographie

- Style : **Outline** (trait) pour la plupart des icônes
- Épaisseur : 1.5px – 2px
- Taille standard : 24dp
- Couleur : hérite du texte ou Primary

Bibliothèque recommandée : **Lucide** ou **Phosphor** (outline).

---

## 8. Composants de base (aperçu)

Voir `COMPONENTS.md` pour le détail complet.

- Boutons (Primary, Secondary, Ghost, Destructive)
- Inputs (Text, Search, Code)
- Cards (très peu utilisées, seulement quand nécessaire)
- Chips / Tags
- Progress indicators (linéaire + circulaire)
- Bottom sheets
- Toasts / Snackbars
- Chat bubbles
- Code blocks
- Illustration containers

---

## 9. Motion & Animation

### Principes
- Durée courte : 200-350ms
- Courbe : `ease-out` ou `spring` légère
- Pas d'animations gratuites
- Feedback immédiat sur toute interaction

### Tokens de durée
| Token | Valeur |
|-------|--------|
| duration-fast | 150ms |
| duration-normal | 250ms |
| duration-slow | 350ms |

### Exemples d'animations
- Apparition de messages de chat : fade + slide up léger
- Ouverture d'éditeur : expand doux
- Validation d'exercice : scale + checkmark
- Transition entre notions : shared element ou fade croisé

---

## 10. Accessibilité

- Contraste minimum WCAG AA
- Tailles de touch targets ≥ 48dp
- Support dynamique de la taille de police
- Labels pour les lecteurs d'écran
- Pas d'information uniquement par la couleur

---

## 11. Grille et layout

- Marges latérales standard : 20-24dp
- Contenu centré sur tablette / grands écrans (max-width ~600-680dp pour le contenu principal)
- Bottom navigation ou floating action selon le contexte
- Chat accessible via bouton flottant ou onglet dédié

---

## 12. Références d'inspiration (esprit)

- Linear (clarté et modernité)
- Arc Browser (douceur)
- Things 3 (minimalisme premium)
- Claude.ai / ChatGPT interfaces (espace et conversation)
- Notion (légèreté typographique)

**Mais avec notre identité orange et notre focus apprentissage.**
