# UI_GUIDELINES.md — Règles d'Interface Utilisateur

---

## 1. Objectif de l'interface

L'interface doit servir **deux maîtres** :

1. L'utilisateur (clarté, calme, plaisir)
2. L'IA (pouvoir d'intervenir, de modifier, de créer du contenu à la volée)

L'utilisateur ne doit jamais sentir que l'interface est "cassée" ou "//chargée" quand l'IA agit.

---

## 2. Structure globale de l'application

```
┌─────────────────────────────────────┐
│           App Bar / Header          │
├─────────────────────────────────────┤
│                                     │
│                                     │
│         Zone de contenu             │
│      (Cours / Chat / Projet)        │
│                                     │
│                                     │
├─────────────────────────────────────┤
│     Bottom Nav ou Floating Chat     │
└─────────────────────────────────────┘
```

### Navigation principale
- **Aujourd'hui / Home** : Ce que l'IA recommande maintenant
- **Parcours** : Vue d'ensemble du chemin personnalisé
- **Projets** : Projets en cours et terminés
- **Chat** : Conversation libre avec l'IA
- **Profil** : Progression, paramètres, objectifs

Le chat doit être accessible **depuis n'importe où** (bouton flottant ou gesture).

---

## 3. Écrans clés

### 3.1 Onboarding
1. Écran de bienvenue (marque + promesse)
2. Entretien conversationnel (questions naturelles)
3. Test intelligent (exercices progressifs)
4. Révélation du niveau + parcours proposé
5. Première notion

**Règle :** L'onboarding doit ressembler à une conversation, pas à un formulaire.

### 3.2 Home / Aujourd'hui
- Message personnalisé de l'IA
- Prochaine notion recommandée (grande carte)
- Progression globale (discrète)
- Accès rapide au chat

### 3.3 Écran de Cours / Notion
Structure typique :
1. Titre de la notion
2. Introduction (texte + éventuellement illustration)
3. Théorie (sections collapsibles si long)
4. Exemples interactifs
5. Zone d'exercice / éditeur
6. Actions IA (Demander une explication, Générer un schéma, etc.)
7. Bouton "Je pense avoir compris" → déclenche vérification

### 3.4 Chat
- Bulles de conversation claires
- Support du code (blocs avec coloration)
- Support des images / schémas générés
- Suggestions de réponses rapides (chips)
- Indicateur "l'IA réfléchit..."

### 3.5 Éditeur de code
- Minimaliste
- Coloration syntaxique
- Bouton "Corriger / Expliquer" toujours visible
- Sortie / console intégrée
- Possibilité de prévisualiser (HTML/CSS/JS)

---

## 4. Règles de composition

### Espacement
- Toujours privilégier l'espace vertical généreux
- Éviter les listes denses
- Un seul focus principal par écran

### Cartes
- Utiliser les cartes **avec parcimonie**
- Préférer le contenu directement sur le fond blanc
- Quand carte : radius élevé + ombre très légère

### Typographie
- Titres courts et percutants
- Paragraphes de maximum 4-5 lignes
- Utiliser le gras avec modération

### Couleur
- L'orange est réservé aux actions importantes et aux accents
- Ne pas sur-utiliser l'orange
- Le gris et le blanc dominent

---

## 5. États et feedback

| État | Traitement |
|------|------------|
| Chargement IA | Animation discrète + message contextuel ("Je prépare un exemple...") |
| Succès | Checkmark + micro-animation + message positif |
| Erreur utilisateur | Explication claire + suggestion de correction (jamais juste "Incorrect") |
| Erreur système | Message honnête + possibilité de réessayer |
| Progression bloquée | Explication + proposition de révision |

---

## 6. Interventions de l'IA dans l'UI

L'IA peut :
- Injecter une question au milieu d'un cours
- Ouvrir l'éditeur automatiquement
- Afficher un schéma généré
- Proposer un quiz
- Modifier le prochain contenu
- Afficher une prévisualisation HTML

**Règle d'or :** Toute intervention doit sembler naturelle et utile, jamais intrusive.

---

## 7. Responsive & orientations

- Priorité : portrait mobile
- Support tablette (layout plus large, dual pane possible)
- Gestion correcte des claviers (éditeur de code)

---

## 8. Accessibilité & inclusivité

- Contrastes respectés
- Tailles de police scalables
- Support des lecteurs d'écran
- Pas de pièges de couleur uniquement
- Langage inclusif dans tous les textes

---

## 9. Micro-copy

### Ton
- Bienveillant
- Clair
- Professionnel mais chaleureux
- Jamais condescendant
- Jamais trop familier ("Hey mon pote")

### Exemples
- ✅ "Tu as presque réussi. Regarde cette petite différence..."
- ❌ "Faux ! Essaie encore."
- ✅ "Je vais te montrer ça autrement."
- ❌ "Tu n'as pas compris."

---

## 10. Checklist UI avant release d'un écran

- [ ] Beaucoup d'espace blanc ?
- [ ] Un seul focus principal ?
- [ ] Orange utilisé avec parcimonie ?
- [ ] Animations fluides et utiles ?
- [ ] Textes clairs et courts ?
- [ ] États de chargement / erreur / succès gérés ?
- [ ] Accessible ?
- [ ] Cohérent avec le Design System ?
